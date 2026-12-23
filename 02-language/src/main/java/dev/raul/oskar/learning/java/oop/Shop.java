package dev.raul.oskar.learning.java.oop;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Un pedazo de la Tienda ({@code docs/Casos.md}) modelado con lo moderno: ids tipados con records, invariantes en
 * una fábrica, estados como {@code enum} con comportamiento, y medios de pago como jerarquía {@code sealed}.
 */
public final class Shop {

    private Shop() {
    }

    /** Id tipado (EJ-62): un {@code OrderId} no se confunde con un {@code CustomerId}, aunque los dos sean {@code long}. */
    public record OrderId(long value) {
        public OrderId {
            if (value <= 0) {
                throw new IllegalArgumentException("id de pedido no positivo: " + value);
            }
        }

        @Override
        public String toString() {
            return "ORD-%08d".formatted(value);
        }
    }

    public record CustomerId(long value) {
    }

    /** Línea con precio congelado en centavos (el dinero de verdad es la lección {@code basics}). */
    public record OrderLine(String sku, int quantity, long unitPriceCents) {
        public OrderLine {
            Objects.requireNonNull(sku, "sku");
            if (quantity <= 0) {
                throw new IllegalArgumentException("cantidad no positiva en " + sku + ": " + quantity);
            }
            if (unitPriceCents < 0) {
                throw new IllegalArgumentException("precio negativo en " + sku);
            }
        }

        public long totalCents() {
            return Math.multiplyExact(unitPriceCents, quantity);
        }
    }

    /** Estados del flujo, cada uno con sus transiciones permitidas (cuerpo por constante). */
    public enum OrderStatus {
        PLACED {
            @Override
            Set<OrderStatus> next() {
                return EnumSet.of(RESERVED, CANCELLED);
            }
        },
        RESERVED {
            @Override
            Set<OrderStatus> next() {
                return EnumSet.of(PAID, CANCELLED);
            }
        },
        PAID {
            @Override
            Set<OrderStatus> next() {
                return EnumSet.of(SHIPPED, CANCELLED);
            }
        },
        SHIPPED {
            @Override
            Set<OrderStatus> next() {
                return EnumSet.of(DELIVERED);
            }
        },
        DELIVERED {
            @Override
            Set<OrderStatus> next() {
                return EnumSet.noneOf(OrderStatus.class);
            }
        },
        CANCELLED {
            @Override
            Set<OrderStatus> next() {
                return EnumSet.noneOf(OrderStatus.class);
            }
        };

        abstract Set<OrderStatus> next();

        public boolean canMoveTo(OrderStatus target) {
            return next().contains(target);
        }
    }

    /**
     * Un pedido que no puede existir inválido: la única forma de crearlo es {@link #place}, que valida las
     * invariantes 1 y 2 de {@code docs/Casos.md}. El constructor canónico del record repite la validación, porque
     * un record siempre lo expone.
     */
    public record Order(OrderId id, CustomerId customer, List<OrderLine> lines, OrderStatus status) {
        public Order {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(customer, "customer");
            lines = List.copyOf(lines); // copia defensiva: nadie cambia las líneas desde fuera
            if (lines.isEmpty()) {
                throw new IllegalArgumentException("un pedido necesita al menos una línea");
            }
            Objects.requireNonNull(status, "status");
        }

        public static Order place(OrderId id, CustomerId customer, List<OrderLine> lines) {
            return new Order(id, customer, lines, OrderStatus.PLACED);
        }

        public long totalCents() {
            return lines.stream().mapToLong(OrderLine::totalCents).reduce(0, Math::addExact);
        }

        public Order moveTo(OrderStatus target) {
            if (!status.canMoveTo(target)) {
                throw new IllegalStateException(id + ": " + status + " → " + target + " no está permitido");
            }
            return new Order(id, customer, lines, target);
        }
    }

    /** Medios de pago: jerarquía cerrada; el compilador sabe que no hay otros. */
    public sealed interface PaymentMethod permits Card, Transfer, Cash {
    }

    public record Card(String last4) implements PaymentMethod {
    }

    public record Transfer(String clabe) implements PaymentMethod {
    }

    public record Cash() implements PaymentMethod {
    }

    /** {@code switch} exhaustivo sobre una jerarquía sellada [21]: sin {@code default}; un medio nuevo no compila aquí. */
    public static long feeCents(PaymentMethod method, long amountCents) {
        return switch (method) {
            case Card c -> Math.round(amountCents * 0.035);
            case Transfer t -> 500;
            case Cash c -> 0;
        };
    }

    /** {@code EnumMap}: un arreglo indexado por {@code ordinal}, con el orden de declaración (EJ-37). */
    public static Map<OrderStatus, Integer> countByStatus(List<Order> orders) {
        Map<OrderStatus, Integer> counts = new EnumMap<>(OrderStatus.class);
        for (Order o : orders) {
            counts.merge(o.status(), 1, Integer::sum);
        }
        return counts;
    }
}
