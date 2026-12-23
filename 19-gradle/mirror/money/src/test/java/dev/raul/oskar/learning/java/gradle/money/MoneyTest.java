package dev.raul.oskar.learning.java.gradle.money;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void taxIsAddedWithBankersRounding() {
        assertThat(new Money(10_000).withTax(16)).isEqualTo(new Money(11_600));
        assertThat(new Money(1).withTax(50)).isEqualTo(new Money(1));  // 0.5 → 0 (al par)
        assertThat(new Money(3).withTax(50)).isEqualTo(new Money(5));  // 1.5 → 2 (al par)
    }

    @Test
    void zeroStaysZero() {
        assertThat(new Money(0).withTax(16)).isEqualTo(new Money(0));
    }
}
