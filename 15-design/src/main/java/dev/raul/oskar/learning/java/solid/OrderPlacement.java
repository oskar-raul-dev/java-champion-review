package dev.raul.oskar.learning.java.solid;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/**
 * El {@link LegacyOrderService} después del refactor. Cada responsabilidad tiene su tipo (SRP) y las dependencias
 * entran por el constructor como interfaces (DIP): una prueba pasa un {@link Clock} fijo y repositorios en memoria,
 * sin tocar estado global. Esta clase solo orquesta.
 */
public final class OrderPlacement {

    /** Un pedido válido: los datos ya validados (un record con validación en el constructor compacto). */
    public record OrderRequest(Pricing pricing, String email, long unitCents, int quantity) {
        public OrderRequest {
            Objects.requireNonNull(pricing, "pricing");
            if (quantity <= 0) {
                throw new IllegalArgumentException("cantidad inválida: " + quantity);
            }
            if (email == null || !email.contains("@")) {
                throw new IllegalArgumentException("email inválido: " + email);
            }
        }
    }

    /** Dónde se guardan los pedidos (ISP: solo lo que este servicio necesita). */
    public interface OrderRepository {
        String nextId();

        void save(String id, long totalCents);
    }

    /** A quién se avisa. */
    public interface Notifier {
        void orderPlaced(String email, String orderId, long totalCents);
    }

    private final OrderRepository orders;
    private final Notifier notifier;
    private final Clock clock;

    public OrderPlacement(OrderRepository orders, Notifier notifier, Clock clock) {
        this.orders = orders;
        this.notifier = notifier;
        this.clock = clock;
    }

    public String place(OrderRequest request) {
        long total = Pricing.total(request.pricing(), request.unitCents(), request.quantity(), LocalDate.now(clock));
        String id = orders.nextId();
        orders.save(id, total);
        notifier.orderPlaced(request.email(), id, total);
        return id;
    }
}
