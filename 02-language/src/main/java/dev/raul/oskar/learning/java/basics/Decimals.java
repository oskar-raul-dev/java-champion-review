package dev.raul.oskar.learning.java.basics;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * {@code BigDecimal} sin trampas: cómo se construye, cómo se compara y cómo se divide.
 */
public final class Decimals {

    private Decimals() {
    }

    /** {@code new BigDecimal(0.1)} guarda el binario exacto de {@code 0.1}; {@code valueOf} usa su texto. */
    public static BigDecimal[] fromDouble(double value) {
        return new BigDecimal[] {new BigDecimal(value), BigDecimal.valueOf(value)};
    }

    /** {@code equals} compara valor <b>y escala</b>; {@code compareTo}, solo valor. */
    public static boolean[] equalsVersusCompareTo(String a, String b) {
        BigDecimal x = new BigDecimal(a);
        BigDecimal y = new BigDecimal(b);
        return new boolean[] {x.equals(y), x.compareTo(y) == 0};
    }

    /** Dividir sin escala ni redondeo lanza {@code ArithmeticException} si el resultado es periódico. */
    public static BigDecimal divideExact(BigDecimal a, BigDecimal b) {
        return a.divide(b);
    }

    /** Con escala y redondeo explícitos, la división siempre termina. */
    public static BigDecimal divide(BigDecimal a, BigDecimal b, int scale, RoundingMode mode) {
        return a.divide(b, scale, mode);
    }

    /** Con un {@code MathContext}: precisión en dígitos significativos, no en decimales. */
    public static BigDecimal divide(BigDecimal a, BigDecimal b, MathContext context) {
        return a.divide(b, context);
    }

    /** {@code HALF_EVEN} redondea al par en el empate ({@code 2.5 → 2}); {@code HALF_UP}, hacia arriba ({@code 2.5 → 3}). */
    public static BigDecimal round(String value, RoundingMode mode) {
        return new BigDecimal(value).setScale(0, mode);
    }
}
