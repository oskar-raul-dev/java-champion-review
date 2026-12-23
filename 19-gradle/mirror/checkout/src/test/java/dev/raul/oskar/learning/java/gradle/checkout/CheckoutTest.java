package dev.raul.oskar.learning.java.gradle.checkout;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CheckoutTest {

    @Test
    void totalIncludesTax() {
        assertThat(Checkout.total(32_500).cents()).isEqualTo(37_700);
    }

    @Test
    void theHighestSlf4jWonTheConflict() {
        // checkout pidió 1.7.36 y money 2.0.20: en Gradle gana la más alta (en Maven, la más cercana: 1.7.36)
        assertThat(org.slf4j.Logger.class.getPackage().getImplementationVersion()).startsWith("2.");
    }
}
