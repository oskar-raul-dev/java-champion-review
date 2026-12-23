package dev.raul.oskar.learning.java.gof;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Patrones creacionales en Java moderno: Singleton con {@code enum}, Factory Method como fábrica estática con nombre
 * y Builder para objetos con muchos opcionales (y cuándo basta un record).
 */
public final class Creational {

    private Creational() {
    }

    /**
     * Singleton con {@code enum} (EJ-3): una instancia garantizada por la JVM, a prueba de reflexión y de
     * serialización, y perezosa (se crea al inicializar la clase). El problema no es el patrón sino el <em>estado
     * global</em>: las pruebas que lo usan se afectan entre sí (ver {@link #ORDER_IDS} y {@code GofTest}).
     */
    public enum OrderIds {
        INSTANCE;

        private final AtomicLong next = new AtomicLong(1);

        public String next() {
            return String.format("ORD-%08d", next.getAndIncrement());
        }
    }

    /** La alternativa que se prueba bien: la misma lógica como objeto normal, inyectado (y uno solo por configuración). */
    public static final class OrderIdGenerator {
        private final AtomicLong next;

        public OrderIdGenerator(long start) {
            this.next = new AtomicLong(start);
        }

        public String next() {
            return String.format("ORD-%08d", next.getAndIncrement());
        }
    }

    /** Referencia al singleton para mostrar el estado compartido entre llamadas. */
    public static final OrderIds ORDER_IDS = OrderIds.INSTANCE;

    /** Un medio de pago; las fábricas estáticas deciden la clase concreta (EJ-1). */
    public sealed interface PaymentMethod permits Card, Transfer, Cash {

        /**
         * Factory Method como fábrica estática: tiene nombre, puede devolver un subtipo y puede cachear. Es el
         * patrón de {@code List.of}, {@code Optional.of} y {@code Path.of}.
         */
        static PaymentMethod parse(String text) {
            if (text.startsWith("CARD:")) {
                return new Card(text.substring(5));
            }
            if (text.startsWith("CLABE:")) {
                return new Transfer(text.substring(6));
            }
            if (text.equals("CASH")) {
                return Cash.INSTANCE;
            }
            throw new IllegalArgumentException("medio de pago desconocido: " + text);
        }
    }

    public record Card(String last4) implements PaymentMethod {
    }

    public record Transfer(String clabe) implements PaymentMethod {
    }

    /** Sin estado: una sola instancia basta (la fábrica la reusa). */
    public enum Cash implements PaymentMethod {
        INSTANCE
    }

    /**
     * Builder (EJ-2): un objeto inmutable con dos obligatorios y varios opcionales, sin un constructor de siete
     * parámetros ni setters. Si todos los campos fueran obligatorios, un record con constructor compacto bastaría.
     */
    public static final class Order {
        private final String customer;
        private final List<String> skus;
        private final String coupon;
        private final boolean gift;
        private final String note;

        private Order(Builder b) {
            this.customer = b.customer;
            this.skus = List.copyOf(b.skus);
            this.coupon = b.coupon;
            this.gift = b.gift;
            this.note = b.note;
        }

        public static Builder builder(String customer) {
            return new Builder(customer);
        }

        public String customer() {
            return customer;
        }

        public List<String> skus() {
            return skus;
        }

        public String coupon() {
            return coupon;
        }

        public boolean gift() {
            return gift;
        }

        public String note() {
            return note;
        }

        public static final class Builder {
            private final String customer;
            private final List<String> skus = new ArrayList<>();
            private String coupon;
            private boolean gift;
            private String note = "";

            private Builder(String customer) {
                this.customer = Objects.requireNonNull(customer, "customer");
            }

            public Builder sku(String sku) {
                skus.add(sku);
                return this;
            }

            public Builder coupon(String coupon) {
                this.coupon = coupon;
                return this;
            }

            public Builder gift(boolean gift) {
                this.gift = gift;
                return this;
            }

            public Builder note(String note) {
                this.note = note;
                return this;
            }

            /** Valida las reglas entre campos en un solo lugar, al final. */
            public Order build() {
                if (skus.isEmpty()) {
                    throw new IllegalStateException("un pedido necesita al menos un producto");
                }
                if (gift && note.isBlank()) {
                    throw new IllegalStateException("un regalo necesita una nota");
                }
                return new Order(this);
            }
        }
    }
}
