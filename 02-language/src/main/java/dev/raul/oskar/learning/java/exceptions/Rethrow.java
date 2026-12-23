package dev.raul.oskar.learning.java.exceptions;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.function.Function;

/**
 * Multi-catch y rethrow preciso [7], y lo que pasa con las checked dentro de una lambda.
 */
public final class Rethrow {

    private Rethrow() {
    }

    /** Lanza una de dos checked según el texto. */
    static void parse(String text) throws IOException, URISyntaxException {
        if (text.startsWith("io")) {
            throw new FileNotFoundException(text);
        }
        if (text.startsWith("uri")) {
            throw new URISyntaxException(text, "mal formada");
        }
    }

    /** Multi-catch: un solo bloque para dos tipos no relacionados; {@code e} es implícitamente {@code final}. */
    public static String multiCatch(String text) {
        try {
            parse(text);
            return "ok";
        } catch (IOException | URISyntaxException e) {
            return e.getClass().getSimpleName();
        }
    }

    /**
     * Rethrow preciso: se atrapa {@code Exception}, pero como {@code e} no se reasigna, javac sabe que solo puede ser
     * una de las dos checked de {@code parse} y deja declarar exactamente esas.
     */
    public static void preciseRethrow(String text) throws IOException, URISyntaxException {
        try {
            parse(text);
        } catch (Exception e) {
            // aquí iría el registro del error
            throw e;
        }
    }

    /** Las interfaces funcionales del JDK no declaran checked: hay que envolverlas en una unchecked. */
    public static Function<String, String> unchecked() {
        return text -> {
            try {
                parse(text);
                return "ok";
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(e); // [8]
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException(e);
            }
        };
    }
}
