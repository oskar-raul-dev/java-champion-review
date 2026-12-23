package dev.raul.oskar.learning.java.gof;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToLongFunction;

/**
 * Patrones de comportamiento: Strategy, Observer, Template Method, Command, State, Chain of Responsibility y Visitor
 * frente a sealed + switch. Varios se reducen a una lambda en Java 8+: el patrón sigue ahí, sin la ceremonia.
 */
public final class Behavioral {

    private Behavioral() {
    }

    /** Un pedido mínimo para los ejemplos. */
    public record Order(String id, String country, long subtotalCents, int items) {
    }

    // --- Strategy ----------------------------------------------------------------------------------------------

    /**
     * Strategy como interfaz funcional: cada forma de calcular el envío es una lambda. Antes de Java 8 eran clases
     * ({@code StandardShipping implements ShippingStrategy}); el JDK la usa en {@code Comparator}.
     */
    public static final ToLongFunction<Order> FLAT = order -> 9_900;
    public static final ToLongFunction<Order> PER_ITEM = order -> 2_500L * order.items();
    public static final ToLongFunction<Order> FREE_OVER_500 = order -> order.subtotalCents() >= 50_000 ? 0 : 9_900;

    public static long total(Order order, ToLongFunction<Order> shipping) {
        return order.subtotalCents() + shipping.applyAsLong(order);
    }

    // --- Observer ----------------------------------------------------------------------------------------------

    /**
     * Observer: el pedido avisa a quien se suscribió sin conocerlo. La lista es {@link CopyOnWriteArrayList} para
     * que un oyente pueda desuscribirse mientras se notifica; y {@code subscribe} devuelve cómo desuscribirse, para
     * no dejar la fuga de oyentes de la lección {@code memory}.
     */
    public static final class OrderEvents {
        private final List<Consumer<String>> listeners = new CopyOnWriteArrayList<>();

        public Runnable subscribe(Consumer<String> listener) {
            listeners.add(listener);
            return () -> listeners.remove(listener);
        }

        public void publish(String event) {
            listeners.forEach(l -> l.accept(event));
        }

        public int listenerCount() {
            return listeners.size();
        }
    }

    // --- Template Method ---------------------------------------------------------------------------------------

    /**
     * Template Method: el algoritmo fijo en la clase base ({@link #render}) y los pasos variables en subclases. Así
     * funcionan {@code AbstractList} (implementas {@code get} y {@code size}, el resto sale gratis) y
     * {@code HttpServlet.service}.
     */
    public abstract static class Report {
        public final String render(List<Order> orders) {
            StringBuilder out = new StringBuilder(header());
            for (Order o : orders) {
                out.append(row(o));
            }
            return out.append(footer(orders)).toString();
        }

        protected abstract String header();

        protected abstract String row(Order order);

        protected String footer(List<Order> orders) {
            return ""; // un "gancho": paso opcional con implementación por defecto
        }
    }

    public static final class CsvReport extends Report {
        @Override
        protected String header() {
            return "id,pais,subtotal\n";
        }

        @Override
        protected String row(Order o) {
            return o.id() + "," + o.country() + "," + o.subtotalCents() + "\n";
        }
    }

    /** La alternativa por composición: el mismo esqueleto recibe los pasos como funciones. */
    public static String renderWith(List<Order> orders, String header, Function<Order, String> row) {
        StringBuilder out = new StringBuilder(header);
        orders.forEach(o -> out.append(row.apply(o)));
        return out.toString();
    }

    // --- Command -----------------------------------------------------------------------------------------------

    /** Command con deshacer: cada operación del carrito es un objeto que sabe hacerse y deshacerse. */
    public interface CartCommand {
        void execute(List<String> cart);

        void undo(List<String> cart);
    }

    public record AddItem(String sku) implements CartCommand {
        @Override
        public void execute(List<String> cart) {
            cart.add(sku);
        }

        @Override
        public void undo(List<String> cart) {
            cart.remove(cart.lastIndexOf(sku));
        }
    }

    public static final class Cart {
        private final List<String> items = new ArrayList<>();
        private final Deque<CartCommand> history = new ArrayDeque<>();

        public void run(CartCommand command) {
            command.execute(items);
            history.push(command);
        }

        public void undo() {
            if (!history.isEmpty()) {
                history.pop().undo(items);
            }
        }

        public List<String> items() {
            return List.copyOf(items);
        }
    }

    // --- State -------------------------------------------------------------------------------------------------

    /**
     * State con {@code enum}: cada estado sabe a cuáles puede pasar. Una transición inválida (cancelar un pedido
     * enviado) falla en un solo lugar en lugar de en {@code if} repartidos.
     */
    public enum OrderState {
        PLACED, PAID, SHIPPED, DELIVERED, CANCELLED;

        public OrderState pay() {
            return move(this == PLACED, PAID, "pagar");
        }

        public OrderState ship() {
            return move(this == PAID, SHIPPED, "enviar");
        }

        public OrderState deliver() {
            return move(this == SHIPPED, DELIVERED, "entregar");
        }

        public OrderState cancel() {
            return move(this == PLACED || this == PAID, CANCELLED, "cancelar");
        }

        private OrderState move(boolean allowed, OrderState next, String action) {
            if (!allowed) {
                throw new IllegalStateException("no se puede " + action + " un pedido " + this);
            }
            return next;
        }
    }

    // --- Chain of Responsibility -------------------------------------------------------------------------------

    /** Un validador devuelve el error o nada; la cadena se detiene en el primero que falla. */
    @FunctionalInterface
    public interface OrderCheck {
        Optional<String> check(Order order);
    }

    /** Chain of Responsibility como lista de funciones (los filtros de servlets, los {@code Handler} de JUL). */
    public static Optional<String> firstFailure(Order order, List<OrderCheck> chain) {
        for (OrderCheck check : chain) {
            Optional<String> failure = check.check(order);
            if (failure.isPresent()) {
                return failure;
            }
        }
        return Optional.empty();
    }

    // --- Visitor frente a sealed + switch ----------------------------------------------------------------------

    /** El Visitor clásico: doble despacho para agregar operaciones sin tocar las clases de los elementos. */
    public interface ItemVisitor<R> {
        R visitProduct(Structural.Product product);

        R visitBundle(Structural.Bundle bundle);
    }

    public static <R> R accept(Structural.CatalogItem item, ItemVisitor<R> visitor) {
        // con sealed, el "accept" ya no necesita estar en cada clase: un switch exhaustivo hace el despacho
        return switch (item) {
            case Structural.Product p -> visitor.visitProduct(p);
            case Structural.Bundle b -> visitor.visitBundle(b);
        };
    }

    /** La versión moderna: una operación nueva es una función con un switch exhaustivo, sin interfaz visitante. */
    public static int countProducts(Structural.CatalogItem item) {
        return switch (item) {
            case Structural.Product p -> 1;
            case Structural.Bundle b -> b.items().stream().mapToInt(Behavioral::countProducts).sum();
        };
    }
}
