package dev.raul.oskar.learning.java.pitest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * La suite buena: cada aserción mata mutantes concretos (anotados al lado). PIT la usa en el build
 * ({@code mutationThreshold}).
 */
class ShippingRulesTest {

    private final List<String> audited = new ArrayList<>();
    private final ShippingRules rules = new ShippingRules(audited::add);

    @Test
    void freeShippingStartsExactlyAtTheThreshold() {
        assertThat(rules.costCents(50_000, 500, false)).isZero();            // >= → > sobrevivía sin este caso
        assertThat(rules.costCents(49_999, 500, false)).isEqualTo(9_900);    // >= → < y el retorno 0
    }

    @Test
    void theFirstKiloHasAFixedPrice() {
        assertThat(rules.costCents(0, 1_000, false)).isEqualTo(9_900);       // no mata <= → <: equivalente (extraKg = 0)
        assertThat(rules.costCents(0, 1_001, false)).isEqualTo(12_400);      // una fracción cuenta como kilo
    }

    @Test
    void eachExtraKiloOrFractionAddsItsPrice() {
        assertThat(rules.costCents(0, 2_000, false)).isEqualTo(12_400);      // + 999 → - 999 o sin redondeo
        assertThat(rules.costCents(0, 3_500, false)).isEqualTo(17_400);      // * → / en extraKg * precio
    }

    @Test
    void expressIsAlwaysCharged() {
        assertThat(rules.costCents(50_000, 500, true)).isEqualTo(15_000);    // con envío gratis también
        assertThat(rules.costCents(0, 500, true)).isEqualTo(24_900);         // += → -=
    }

    @Test
    void everyCostIsAudited() {
        rules.costCents(0, 500, false);
        assertThat(audited).containsExactly("envío 9900");                   // quitar la llamada void
    }

    @Test
    void invalidInputIsRejected() {
        assertThatIllegalArgumentException().isThrownBy(() -> rules.costCents(-1, 500, false));
        assertThatIllegalArgumentException().isThrownBy(() -> rules.costCents(0, 0, false));   // <= → <
        assertThat(rules.costCents(0, 1, false)).isEqualTo(9_900);
    }

    @Test
    void zoneDistanceIsSymmetric() {
        assertThat(ShippingRules.zoneDistance(5, 2)).isEqualTo(3);
        assertThat(ShippingRules.zoneDistance(2, 5)).isEqualTo(3);
        assertThat(ShippingRules.zoneDistance(4, 4)).isZero(); // no mata >= → >: es equivalente
    }
}
