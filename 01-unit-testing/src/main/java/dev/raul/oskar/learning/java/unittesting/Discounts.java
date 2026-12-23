package dev.raul.oskar.learning.java.unittesting;

/**
 * Descuento por volumen: una tabla de reglas con bordes, el caso típico de prueba parametrizada (un {@code @CsvSource}
 * con cada borde en lugar de diez métodos casi iguales).
 */
public final class Discounts {

    private Discounts() {
    }

    /** 0 % de 1 a 9 unidades, 5 % de 10 a 49, 10 % de 50 a 99 y 15 % desde 100. */
    public static int bulkPercent(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("cantidad inválida: " + quantity);
        }
        if (quantity >= 100) {
            return 15;
        }
        if (quantity >= 50) {
            return 10;
        }
        return quantity >= 10 ? 5 : 0;
    }
}
