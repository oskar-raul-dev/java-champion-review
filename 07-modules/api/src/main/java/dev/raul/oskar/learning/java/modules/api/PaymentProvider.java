package dev.raul.oskar.learning.java.modules.api;

import dev.raul.oskar.learning.java.modules.api.internal.Rounding;

/**
 * Un medio de pago: el contrato de servicio que las implementaciones proveen con {@code provides … with} y la
 * aplicación descubre con {@code ServiceLoader}. Ninguno de los tres módulos conoce las clases concretas de los otros.
 */
public interface PaymentProvider {

    /** El nombre del medio de pago. */
    String name();

    /** La comisión en basis points (1/100 de 1 %). */
    int feeBasisPoints();

    /** La comisión en centavos, redondeada con la regla interna de la API. */
    default long feeCents(long amountCents) {
        return Rounding.halfEven(amountCents * feeBasisPoints(), 10_000);
    }
}
