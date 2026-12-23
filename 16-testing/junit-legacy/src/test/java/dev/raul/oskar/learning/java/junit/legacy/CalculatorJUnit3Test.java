package dev.raul.oskar.learning.java.junit.legacy;

import junit.framework.TestCase;

/**
 * JUnit 3 (2002): heredar de {@link TestCase}, métodos que empiezan con {@code test} (convención de nombres, el
 * "patrón" que EJ-39 critica: un typo como {@code tsetTotal} no corre y nadie se entera) y {@code setUp}/{@code tearDown}.
 * Corre hoy gracias al motor Vintage.
 */
public class CalculatorJUnit3Test extends TestCase {

    private long unitCents;

    @Override
    protected void setUp() {
        unitCents = 12_000;
    }

    public void testTotalWithoutDiscount() {
        assertEquals(24_000, PriceCalculator.totalCents(unitCents, 2));
    }

    public void testInvalidQuantityThrows() {
        try {
            PriceCalculator.totalCents(unitCents, 0);
            fail("debía lanzar");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("cantidad"));
        }
    }

    /** Sin el prefijo "test": JUnit 3 no lo corre, y no avisa. */
    public void totalWithDiscountTypo() {
        fail("nunca se ejecuta");
    }
}
