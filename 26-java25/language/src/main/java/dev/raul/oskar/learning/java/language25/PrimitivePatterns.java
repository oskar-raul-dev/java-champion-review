package dev.raul.oskar.learning.java.language25;

/**
 * Patrones primitivos en {@code switch} e {@code instanceof} [pv 23–25] (JEP 507): {@code switch} sobre {@code long},
 * {@code double} o {@code boolean}, patrones de tipo primitivo con guardas, e {@code instanceof} que pregunta si un
 * valor <em>cabe</em> en otro tipo sin perder información ({@code x instanceof byte b}).
 */
@SuppressWarnings("preview")
public final class PrimitivePatterns {

    private PrimitivePatterns() {
    }

    /** Un {@code switch} sobre un {@code long} con guardas: antes solo se podía con {@code int} y constantes. */
    public static String sizeClass(long grams) {
        return switch (grams) {
            case long g when g <= 0 -> "inválido";
            case long g when g < 1_000 -> "sobre";
            case long g when g < 20_000 -> "caja";
            case long g -> "flete";
        };
    }

    /** ¿Cabe este {@code int} en un {@code byte} sin perder información? */
    public static boolean fitsInByte(int value) {
        return value instanceof byte b && b == value;
    }

    /** {@code switch} sobre {@code boolean}. */
    public static String flag(boolean express) {
        return switch (express) {
            case true -> "exprés";
            case false -> "normal";
        };
    }
}
