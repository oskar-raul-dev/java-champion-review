package dev.raul.oskar.learning.java.gradle.rounding;

/** Redondeo del medio al par (bancario) de centavos: la biblioteca interna que usa {@code money}. */
public final class Rounding {

    private Rounding() {
    }

    /** {@code cents * percent / 100}, redondeado al par. */
    public static long percentOf(long cents, int percent) {
        long product = cents * percent;
        long quotient = product / 100;
        long remainder = product % 100;
        if (remainder > 50 || (remainder == 50 && quotient % 2 != 0)) {
            quotient++; // más de la mitad, o justo la mitad con cociente impar: sube al par
        }
        return quotient;
    }
}
