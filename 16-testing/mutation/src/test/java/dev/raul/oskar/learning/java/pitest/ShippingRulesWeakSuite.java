package dev.raul.oskar.learning.java.pitest;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Una suite débil a propósito: recorre todas las líneas de {@link ShippingRules} (100 % de cobertura) con aserciones
 * que casi no vigilan nada. Su nombre no termina en {@code Test} para que Surefire no la corra sola; solo la usa
 * {@code PitestTest} para mostrar que la cobertura no mide la calidad de las pruebas.
 */
class ShippingRulesWeakSuite {

    private final ShippingRules rules = new ShippingRules(message -> { });

    @Test
    void coversEveryLine() {
        assertThat(rules.costCents(80_000, 300, true)).isPositive();
        assertThat(rules.costCents(10_000, 300, false)).isPositive();
        assertThat(rules.costCents(10_000, 4_200, false)).isPositive();
        assertThat(ShippingRules.zoneDistance(1, 3)).isPositive();
        assertThat(ShippingRules.zoneDistance(3, 1)).isPositive();
        try {
            rules.costCents(-1, 1, false);
        } catch (IllegalArgumentException expected) {
            // la excepción se ejecuta, pero nadie mira cuál fue
        }
    }
}
