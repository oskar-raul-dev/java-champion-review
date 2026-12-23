package dev.raul.oskar.learning.java.strings;

import java.util.List;

/**
 * La API de {@code String} que llegó después de Java 8: {@code strip}, {@code isBlank}, {@code lines},
 * {@code repeat} [11]; {@code indent}, {@code transform} [12]; text blocks y {@code formatted} [15].
 */
public final class ModernStringApi {

    private ModernStringApi() {
    }

    /**
     * {@code trim()} quita todo carácter {@code <= U+0020} (espacio y controles ASCII); {@code strip()} [11] quita lo
     * que {@link Character#isWhitespace(int)} considera espacio, como {@code U+2003} (EM SPACE). Ninguno de los dos
     * quita el NBSP ({@code U+00A0}): no es "whitespace" para Java.
     */
    public static List<String> trimVersusStrip(String text) {
        return List.of(text.trim(), text.strip());
    }

    /** {@code isBlank} [11] usa la misma definición que {@code strip}; {@code isEmpty} solo mira la longitud. */
    public static boolean isBlank(String text) {
        return text.isBlank();
    }

    /** {@code lines()} [11] parte en {@code \n}, {@code \r} y {@code \r\n}, sin dejar una línea vacía al final. */
    public static List<String> lines(String text) {
        return text.lines().toList();
    }

    /** Un recibo de la tienda con text block [15] y {@code formatted}; el margen común se quita al compilar. */
    public static String receipt(String orderId, String customer, String total) {
        return """
                Pedido: %s
                Cliente: %s
                Total: %s MXN
                """.formatted(orderId, customer, total);
    }

    /** {@code indent} [12] agrega (o quita, con negativo) espacios por línea y normaliza el fin de línea a {@code \n}. */
    public static String indent(String text, int n) {
        return text.indent(n);
    }

    /** {@code repeat} [11] y {@code transform} [12] encadenados: una regla de separación de ancho fijo. */
    public static String rule(String symbol, int width) {
        return symbol.repeat(width).transform(s -> "+" + s + "+");
    }
}
