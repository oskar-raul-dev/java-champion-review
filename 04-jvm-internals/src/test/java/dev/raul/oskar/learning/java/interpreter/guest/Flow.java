package dev.raul.oskar.learning.java.interpreter.guest;

/** Hito 3: comparaciones, bucles y {@code switch}. */
public final class Flow {

    private Flow() {
    }

    public static int gcd(int a, int b) {
        while (b != 0) {
            int rest = a % b;
            a = b;
            b = rest;
        }
        return a;
    }

    public static int primes(int limit) {
        int count = 0;
        search:
        for (int i = 2; i <= limit; i++) {
            for (int j = 2; j * j <= i; j++) {
                if (i % j == 0) {
                    continue search;
                }
            }
            count++;
        }
        return count;
    }

    public static int dense(int day) {
        return switch (day) {
            case 1 -> 10;
            case 2 -> 20;
            case 3, 4 -> 30;
            default -> -1;
        };
    }

    public static int sparse(int code) {
        return switch (code) {
            case -500 -> 1;
            case 200 -> 2;
            case 40_000 -> 3;
            default -> 0;
        };
    }

    /** Con {@code NaN}, toda comparación es falsa: por eso existen {@code dcmpl} y {@code dcmpg}. */
    public static int compare(double a, double b) {
        int result = 0;
        if (a < b) {
            result += 1;
        }
        if (a > b) {
            result += 2;
        }
        if (a >= b) {
            result += 4;
        }
        if (!(a <= b)) {
            result += 8;
        }
        return result;
    }

    public static boolean isLeap(long year) {
        return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0);
    }

    public static int forever() {
        int i = 0;
        while (true) {
            i++;
        }
    }
}
