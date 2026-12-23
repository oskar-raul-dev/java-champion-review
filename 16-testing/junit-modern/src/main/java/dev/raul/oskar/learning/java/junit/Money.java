package dev.raul.oskar.learning.java.junit;

/** Un monto con moneda, para el conversor de argumentos de las pruebas parametrizadas ({@code "12.50 MXN"}). */
public record Money(long cents, String currency) {

    public static Money parse(String text) {
        String[] parts = text.trim().split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException("formato esperado: 12.50 MXN, recibido: " + text);
        }
        long cents = new java.math.BigDecimal(parts[0]).movePointRight(2).longValueExact();
        return new Money(cents, parts[1]);
    }
}
