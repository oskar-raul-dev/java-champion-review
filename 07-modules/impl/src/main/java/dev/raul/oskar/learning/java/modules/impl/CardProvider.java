package dev.raul.oskar.learning.java.modules.impl;

import dev.raul.oskar.learning.java.modules.api.PaymentProvider;

/** Tarjeta: 2.9 % de comisión. Pública, pero su paquete no se exporta. */
public final class CardProvider implements PaymentProvider {

    /** El ServiceLoader necesita un constructor público sin argumentos (o un método {@code provider()}). */
    public CardProvider() {
    }

    @Override
    public String name() {
        return "tarjeta";
    }

    @Override
    public int feeBasisPoints() {
        return 290;
    }
}
