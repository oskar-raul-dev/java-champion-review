package dev.raul.oskar.learning.java.gradle.checkout;

import dev.raul.oskar.learning.java.gradle.rounding.Rounding;

/** Usa rounding sin declararla: compila solo si money la declara con api (fuga de dependencias). */
final class Direct {

    private Direct() {
    }

    static long tax(long cents) {
        return Rounding.percentOf(cents, 16);
    }
}
