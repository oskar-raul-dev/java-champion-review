package dev.raul.oskar.learning.java.gradle.money;

import dev.raul.oskar.learning.java.gradle.rounding.Rounding;

/** Dinero en centavos; usa {@code rounding} por dentro, sin exponerla en su API pública. */
public record Money(long cents) {

    public Money withTax(int percent) {
        return new Money(cents + Rounding.percentOf(cents, percent));
    }
}
