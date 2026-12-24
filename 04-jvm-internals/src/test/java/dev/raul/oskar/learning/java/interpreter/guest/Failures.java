package dev.raul.oskar.learning.java.interpreter.guest;

import java.util.List;

/** Hito 7: excepciones, las propias, las del anfitrión y las que lanza la JVM. */
public final class Failures {

    private Failures() {
    }

    public static String caught(int kind) {
        try {
            return "bien " + fail(kind);
        } catch (ArithmeticException | NullPointerException e) {
            return "uno " + e.getClass().getSimpleName();
        } catch (IndexOutOfBoundsException e) {
            return "dos " + e.getClass().getSimpleName();
        } catch (RuntimeException e) {
            return "tres " + e.getClass().getSimpleName();
        }
    }

    public static int fail(int kind) {
        int zero = 0;
        String nothing = null;
        Object text = "texto";
        return switch (kind) {
            case 0 -> 1 / zero;
            case 1 -> nothing.length();
            case 2 -> new int[] {1, 2}[kind];
            case 3 -> (Integer) text;
            case 4 -> List.of(1).get(4);
            case 5 -> new int[-kind].length;
            case 6 -> Integer.parseInt("seis");
            case 7 -> throw new IllegalStateException("siete");
            default -> kind;
        };
    }

    /** El orden en que corren los {@code finally}, también al salir con {@code return} y con una excepción. */
    public static String order(boolean fails) {
        StringBuilder log = new StringBuilder();
        try {
            log.append(steps(log, fails));
        } catch (IllegalStateException e) {
            log.append(" atrapada:").append(e.getMessage());
        } finally {
            log.append(" fin");
        }
        return log.toString();
    }

    private static String steps(StringBuilder log, boolean fails) {
        for (int i = 0; ; i++) {
            try {
                if (i == 1) {
                    continue;
                }
                if (i == 2 && fails) {
                    throw new IllegalStateException("i=" + i);
                }
                if (i == 3) {
                    return " return";
                }
            } finally {
                log.append(" f").append(i);
            }
        }
    }

    public static void outer() {
        inner("sin nadie que la atrape");
    }

    private static void inner(String message) {
        throw new IllegalArgumentException(message);
    }

    public static int overflow() {
        try {
            return Calls.endless(0);
        } catch (StackOverflowError e) {
            return -1;
        }
    }

    public static int unstoppable() {
        while (true) {
            try {
                Flow.forever();
            } catch (Throwable e) {
                return -1; // el presupuesto no es cosa del programa: aquí no se llega
            }
        }
    }
}
