package dev.raul.oskar.learning.java.mockito;

/**
 * Una regla estática y una clase {@code final}: lo que Mockito 1 y 2 no podían mockear, y que Mockito 5 mockea con
 * el mock maker <em>inline</em> (por defecto) y {@code MockedStatic}.
 */
public final class TaxRules {

    private TaxRules() {
    }

    /** IVA del 16 % en centavos, redondeado hacia abajo. */
    public static long taxFor(long cents) {
        return cents * 16 / 100;
    }
}
