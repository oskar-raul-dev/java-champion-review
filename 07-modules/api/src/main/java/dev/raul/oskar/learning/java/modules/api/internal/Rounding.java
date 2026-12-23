package dev.raul.oskar.learning.java.modules.api.internal;

/**
 * Utilidad interna de la API. Es {@code public} (otras clases de la API la usan), pero su paquete no se exporta: en el
 * module path, ningún otro módulo puede usarla, ni siquiera por reflexión. En el classpath, cualquiera podría.
 */
public final class Rounding {

    private static final String SECRET = "regla interna de redondeo";

    private Rounding() {
    }

    /** División con redondeo al par más cercano (HALF_EVEN), sin BigDecimal. */
    public static long halfEven(long numerator, long denominator) {
        long q = numerator / denominator;
        long r = numerator % denominator;
        long twice = 2 * Math.abs(r);
        if (twice > Math.abs(denominator) || (twice == Math.abs(denominator) && q % 2 != 0)) {
            q += Long.signum(numerator) * Long.signum(denominator);
        }
        return q;
    }

    static String secret() {
        return SECRET;
    }
}
