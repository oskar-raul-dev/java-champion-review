package dev.raul.oskar.learning.java.junit.legacy;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collection;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * Pruebas parametrizadas en JUnit 4: un runner propio, los datos en un método estático y los parámetros por
 * constructor (o campos). Como el runner es único por clase, no se puede combinar con otro runner (por ejemplo, el de
 * Mockito o el de Spring): el límite que motivó el modelo de extensiones de Jupiter.
 */
@RunWith(Parameterized.class)
public class DiscountParameterizedTest {

    @Parameters(name = "{0} unidades → {1} %")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {{1, 0}, {9, 0}, {10, 5}, {49, 5}, {50, 10}, {100, 15}});
    }

    private final int quantity;
    private final int expected;

    public DiscountParameterizedTest(int quantity, int expected) {
        this.quantity = quantity;
        this.expected = expected;
    }

    @Test
    public void bulkDiscount() {
        assertEquals(expected, PriceCalculator.discountPercent(quantity));
    }
}
