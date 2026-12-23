package dev.raul.oskar.learning.java.pitest;

import java.util.function.Consumer;

/**
 * Las reglas de envío de la Tienda: el código sobre el que se corre PIT. Tiene límites ({@code >=}, {@code <=}),
 * aritmética, un booleano, una llamada {@code void} y un caso de mutante equivalente: todo lo que los mutadores por
 * defecto cambian.
 */
public final class ShippingRules {

    /** Desde este subtotal (500 MXN) el envío estándar es gratis. */
    public static final long FREE_FROM_CENTS = 50_000;
    /** El primer kilo. */
    public static final long BASE_CENTS = 9_900;
    /** Cada kilo adicional o fracción. */
    public static final long PER_EXTRA_KG_CENTS = 2_500;
    /** El recargo exprés, que se cobra siempre. */
    public static final long EXPRESS_CENTS = 15_000;

    private final Consumer<String> audit;

    public ShippingRules(Consumer<String> audit) {
        this.audit = audit;
    }

    public long costCents(long subtotalCents, int weightGrams, boolean express) {
        if (subtotalCents < 0 || weightGrams <= 0) {
            throw new IllegalArgumentException("subtotal o peso inválidos");
        }
        long cost;
        if (subtotalCents >= FREE_FROM_CENTS) {
            cost = 0;
        } else if (weightGrams <= 1_000) {
            cost = BASE_CENTS;
        } else {
            int extraKg = (weightGrams - 1_000 + 999) / 1_000; // kilos adicionales, redondeando hacia arriba
            cost = BASE_CENTS + extraKg * PER_EXTRA_KG_CENTS;
        }
        if (express) {
            cost += EXPRESS_CENTS;
        }
        audit.accept("envío " + cost); // una llamada void: PIT la quita y mira si alguna prueba lo nota
        return cost;
    }

    /**
     * La distancia entre dos zonas. El mutante "conditionals boundary" ({@code >=} → {@code >}) es
     * <b>equivalente</b>: cuando {@code from == to}, las dos ramas dan 0. Ninguna prueba puede matarlo.
     */
    public static int zoneDistance(int from, int to) {
        return from >= to ? from - to : to - from;
    }
}
