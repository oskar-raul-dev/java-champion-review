package dev.raul.oskar.learning.java.junit.legacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.rules.TestName;

/**
 * JUnit 4 (2006): anotaciones en lugar de herencia y convenciones; {@code @Test(expected, timeout)}; reglas
 * ({@code @Rule}) para comportamiento reutilizable alrededor de cada prueba. Sus límites: un solo {@code @RunWith} por
 * clase y reglas que no componen bien entre sí; Jupiter los reemplazó con extensiones.
 */
public class CalculatorJUnit4Test {

    /** Una carpeta temporal que se borra al terminar cada prueba: en Jupiter es {@code @TempDir}. */
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /** El nombre de la prueba en curso: en Jupiter, un parámetro {@code TestInfo}. */
    @Rule
    public TestName name = new TestName();

    /** Una regla propia que mide la duración: lo que el ⚡ reemplaza con una extensión. */
    @Rule
    public TimingRule timing = new TimingRule();

    private long unitCents;

    @Before
    public void setUp() {
        unitCents = 12_000;
    }

    @Test
    public void totalWithBulkDiscount() {
        assertEquals(114_000, PriceCalculator.totalCents(unitCents, 10));
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidQuantity() {
        PriceCalculator.totalCents(unitCents, -1);
    }

    @Test(timeout = 1_000)
    public void fastEnough() {
        assertEquals(0, PriceCalculator.discountPercent(1));
    }

    @Test
    public void temporaryFolderRule() throws IOException {
        File receipt = folder.newFile("recibo.txt");
        Files.writeString(receipt.toPath(), "total 24000");
        assertTrue(receipt.exists());
        assertEquals("temporaryFolderRule", name.getMethodName());
    }

    @Test
    public void assumptionsSkipInsteadOfFail() {
        assumeTrue("solo en macOS o Linux", !System.getProperty("os.name").startsWith("Windows"));
        assertEquals(5, PriceCalculator.discountPercent(10));
    }
}
