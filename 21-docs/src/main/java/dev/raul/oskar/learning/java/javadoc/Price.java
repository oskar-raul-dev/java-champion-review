package dev.raul.oskar.learning.java.javadoc;

/**
 * Un precio en centavos con su moneda: un record se documenta con {@code @param} en el encabezado, uno por
 * componente.
 *
 * @param cents    el monto en centavos; nunca negativo
 * @param currency el código ISO 4217, por ejemplo {@value #DEFAULT_CURRENCY}
 * @since 1.0
 */
public record Price(long cents, String currency) {

    /** La moneda de la Tienda. */
    public static final String DEFAULT_CURRENCY = "MXN";

    /**
     * Valida el monto.
     *
     * @throws IllegalArgumentException si {@code cents} es negativo
     */
    public Price {
        if (cents < 0) {
            throw new IllegalArgumentException("monto negativo: " + cents);
        }
    }
}
