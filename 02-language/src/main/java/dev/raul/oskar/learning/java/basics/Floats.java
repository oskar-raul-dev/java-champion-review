package dev.raul.oskar.learning.java.basics;

/**
 * {@code double} y sus bordes: representación binaria, {@code NaN}, {@code -0.0} y el numérico extremo (overflow a
 * {@code Infinity}, underflow a {@code 0.0}, y cómo evitarlos calculando en logaritmos).
 */
public final class Floats {

    private Floats() {
    }

    /** {@code 0.1} no existe en binario: {@code 0.1 + 0.2} es {@code 0.30000000000000004}. */
    public static double pointOnePlusPointTwo() {
        return 0.1 + 0.2;
    }

    /** Comparar {@code double} con tolerancia relativa, nunca con {@code ==}. */
    public static boolean nearlyEqual(double a, double b, double relativeTolerance) {
        if (a == b) {
            return true; // incluye infinitos iguales
        }
        double diff = Math.abs(a - b);
        return diff <= relativeTolerance * Math.max(Math.abs(a), Math.abs(b));
    }

    /**
     * {@code NaN} no es igual a nada, ni a sí mismo, y toda comparación con él es {@code false}: una alerta
     * {@code if (value > threshold)} con {@code value = NaN} nunca salta.
     */
    public static boolean alertFires(double value, double threshold) {
        return value > threshold;
    }

    /** La versión segura: un {@code NaN} también dispara la alerta. */
    public static boolean alertFiresSafely(double value, double threshold) {
        return Double.isNaN(value) || value > threshold;
    }

    /** {@code n!} con {@code long}: correcto hasta 20!, basura (negativa) desde 21!. */
    public static long factorialLong(int n) {
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    /** {@code n!} con {@code double}: aproximado hasta 170!, {@code Infinity} desde 171!. */
    public static double factorialDouble(int n) {
        double result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    /** {@code log10(n!)} sumando logaritmos: nunca se desborda (200! tiene 375 dígitos). */
    public static double log10Factorial(int n) {
        double sum = 0;
        for (int i = 2; i <= n; i++) {
            sum += Math.log10(i);
        }
        return sum;
    }

    /**
     * Probabilidad de Poisson {@code P(X = k) = e^-λ λ^k / k!}. La fórmula directa da {@code NaN} con λ y k grandes
     * ({@code 0 * Infinity / Infinity}); en logaritmos es estable.
     */
    public static double poissonNaive(double lambda, int k) {
        return Math.exp(-lambda) * Math.pow(lambda, k) / factorialDouble(k);
    }

    /** La misma probabilidad, calculada en logaritmos y exponenciada al final. */
    public static double poissonLog(double lambda, int k) {
        double logP = -lambda + k * Math.log(lambda) - log10Factorial(k) * Math.log(10);
        return Math.exp(logP);
    }
}
