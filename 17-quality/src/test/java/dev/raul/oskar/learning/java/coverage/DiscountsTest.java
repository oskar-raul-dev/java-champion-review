package dev.raul.oskar.learning.java.coverage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import dev.raul.oskar.learning.java.coverage.Discounts.Coupon;
import dev.raul.oskar.learning.java.coverage.Discounts.Tier;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Las pruebas de comportamiento de {@link Discounts}: son las que mide el agente de JaCoCo en el build, y las que
 * sostienen la regla del 90 % de ramas del paquete ({@code check} en el pom).
 */
class DiscountsTest {

    @Test
    void vipDiscountNeedsBothConditions() {
        assertThat(Discounts.apply(200_000, true, null)).isEqualTo(180_000);
        assertThat(Discounts.apply(100_000, true, null)).isEqualTo(100_000);   // VIP, pero no más de 1,000
        assertThat(Discounts.apply(200_000, false, null)).isEqualTo(200_000);  // más de 1,000, pero no VIP
    }

    @Test
    void theCouponIsAppliedAfterTheVipDiscount() {
        assertThat(Discounts.apply(200_000, true, new Coupon("BIEN10", 10))).isEqualTo(162_000);
        assertThatIllegalArgumentException().isThrownBy(() -> new Coupon("MAL", 60));
        assertThatIllegalArgumentException().isThrownBy(() -> new Coupon("MAL", 0));
    }

    @Test
    void enumAndStringSwitches() {
        assertThat(Discounts.bonusPoints(Tier.BASIC)).isZero();
        assertThat(Discounts.bonusPoints(Tier.GOLD)).isEqualTo(5);
        assertThat(Discounts.bonusPoints(Tier.PLATINUM)).isEqualTo(10);
        assertThat(Discounts.region("CDMX")).isEqualTo("centro");
        assertThat(Discounts.region("EDOMEX")).isEqualTo("centro");
        assertThat(Discounts.region("NL")).isEqualTo("norte");
        assertThat(Discounts.region("JAL")).isEqualTo("otra");
    }

    @Test
    void firstLineReadsAndCloses(@TempDir Path tmp) throws IOException {
        Path file = Files.writeString(tmp.resolve("pedido.txt"), "CAF-0001\nTAZ-0001\n");
        assertThat(Discounts.firstLine(file)).isEqualTo("CAF-0001");
    }
}
