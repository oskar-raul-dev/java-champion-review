package dev.raul.oskar.learning.java.interpreter.guest;

/** Hito 4: llamadas estáticas, recursión y estado estático. */
public final class Calls {

    private static final int[] NOTHING = null;
    private static int calls;
    private static long seed = 7L * 6;

    private Calls() {
    }

    public static int fibonacci(int n) {
        return n < 2 ? n : fibonacci(n - 1) + fibonacci(n - 2);
    }

    public static boolean isEven(int n) {
        return n == 0 || isOdd(n - 1);
    }

    private static boolean isOdd(int n) {
        return n != 0 && isEven(n - 1);
    }

    /** Un {@code long} ocupa dos variables locales: {@code c} está en la 3. */
    private static double wide(int a, long b, int c, double d) {
        return a - b + c * d;
    }

    public static double callsWide() {
        return wide(1, 10_000_000_000L, 3, 0.5);
    }

    public static int count() {
        calls++;
        calls++;
        return calls;
    }

    public static long seed() {
        return seed; // el valor lo pone <clinit>
    }

    public static boolean nothing() {
        return NOTHING == null;
    }

    public static int endless(int n) {
        return endless(n + 1) + 1;
    }
}
