package dev.raul.oskar.learning.java.interpreter.guest;

/** Hito 2: sin saltos ni llamadas. */
public final class Arithmetic {

    private Arithmetic() {
    }

    public static int add(int a, int b) {
        return a + b;
    }

    public static int mix(int a, int b) {
        int c = a * 31 + b;
        c -= 1_000_000;
        c++;
        return (c ^ b) << 3 | a >>> 28 & ~b;
    }

    public static long longs(long a, int shift) {
        return (a << shift) - a / 7 + a % 5 + (a >> 2) + (a >>> 60);
    }

    public static double doubles(double a, float b) {
        return a / b - a % 3 + -b * 0.1;
    }

    public static int narrow(int a) {
        return (byte) a + (short) (a * 3) + (char) (a - 7);
    }

    public static int toInt(double a) {
        return (int) a;
    }

    public static boolean yes() {
        return true;
    }

    public static char next(char c) {
        return (char) (c + 1);
    }

    /** {@code dup2}: el valor de una asignación compuesta con {@code long}. */
    public static long chained(long a) {
        long b;
        long c = b = a + 1;
        return b * c;
    }
}
