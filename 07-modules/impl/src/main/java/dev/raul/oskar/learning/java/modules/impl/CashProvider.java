package dev.raul.oskar.learning.java.modules.impl;

import dev.raul.oskar.learning.java.modules.api.PaymentProvider;

/** Efectivo: sin comisión. Usa el método estático {@code provider()}, la otra forma que acepta el ServiceLoader. */
public final class CashProvider implements PaymentProvider {

    private static final CashProvider INSTANCE = new CashProvider();

    private CashProvider() {
    }

    /** El ServiceLoader prefiere este método si existe: permite devolver un singleton. */
    public static CashProvider provider() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "efectivo";
    }

    @Override
    public int feeBasisPoints() {
        return 0;
    }
}
