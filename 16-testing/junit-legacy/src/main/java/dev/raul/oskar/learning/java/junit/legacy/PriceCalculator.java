package dev.raul.oskar.learning.java.junit.legacy;

/**
 * El código que prueban las suites legadas (JUnit 3 y 4) y su versión migrada (Jupiter): un cálculo de precio con
 * descuento por volumen, como el de {@code unittesting}, para que lo que cambie sea solo la forma de las pruebas.
 */
public final class PriceCalculator {

    private PriceCalculator() {
    }

    public static long totalCents(long unitCents, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("cantidad inválida: " + quantity);
        }
        long gross = unitCents * quantity;
        return gross * (100 - discountPercent(quantity)) / 100;
    }

    public static int discountPercent(int quantity) {
        if (quantity >= 100) {
            return 15;
        }
        if (quantity >= 50) {
            return 10;
        }
        return quantity >= 10 ? 5 : 0;
    }
}
