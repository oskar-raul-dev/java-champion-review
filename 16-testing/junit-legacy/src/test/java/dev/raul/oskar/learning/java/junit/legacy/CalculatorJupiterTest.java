package dev.raul.oskar.learning.java.junit.legacy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * La suite de JUnit 4 migrada a Jupiter, prueba por prueba: {@code @Before} → {@code @BeforeEach};
 * {@code @Test(expected)} → {@code assertThrows}; {@code @Test(timeout)} → {@code assertTimeoutPreemptively} (o
 * {@code @Timeout}); {@code TemporaryFolder} → {@code @TempDir}; {@code TestName} → {@code TestInfo};
 * {@code Parameterized} → {@code @ParameterizedTest}; {@code Assume} → {@code Assumptions}.
 */
class CalculatorJupiterTest {

    private long unitCents;

    @BeforeEach
    void setUp() {
        unitCents = 12_000;
    }

    @Test
    void totalWithBulkDiscount() {
        assertThat(PriceCalculator.totalCents(unitCents, 10)).isEqualTo(114_000);
    }

    @Test
    void invalidQuantity() {
        assertThatIllegalArgumentException().isThrownBy(() -> PriceCalculator.totalCents(unitCents, -1));
    }

    @Test
    void fastEnough() {
        assertTimeoutPreemptively(Duration.ofSeconds(1), () -> PriceCalculator.discountPercent(1));
    }

    @Test
    void temporaryFolder(@TempDir Path folder, TestInfo info) throws IOException {
        Path receipt = Files.writeString(folder.resolve("recibo.txt"), "total 24000");
        assertThat(receipt).exists();
        assertThat(info.getTestMethod()).get().extracting(m -> m.getName()).isEqualTo("temporaryFolder");
    }

    @Test
    void assumptionsSkipInsteadOfFail() {
        assumeTrue(!System.getProperty("os.name").startsWith("Windows"), "solo en macOS o Linux");
        assertThat(PriceCalculator.discountPercent(10)).isEqualTo(5);
    }

    @ParameterizedTest(name = "{0} unidades → {1} %")
    @CsvSource({"1, 0", "9, 0", "10, 5", "49, 5", "50, 10", "100, 15"})
    void bulkDiscount(int quantity, int expected) {
        assertThat(PriceCalculator.discountPercent(quantity)).isEqualTo(expected);
    }
}
