package dev.raul.oskar.learning.java.mapping;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import lombok.Cleanup;
import lombok.SneakyThrows;
import lombok.extern.java.Log;

/**
 * Dos atajos de Lombok que conviene conocer y usar poco: {@code @SneakyThrows} lanza una excepción comprobada sin
 * declararla (el compilador no se entera; la JVM no distingue comprobadas de no comprobadas) y {@code @Cleanup}, un
 * try-with-resources más viejo. {@code @Log} crea un logger de {@code java.util.logging}.
 */
@Log
public final class Sneaky {

    private Sneaky() {
    }

    @SneakyThrows(IOException.class)
    public static String firstLine(String text) {
        @Cleanup BufferedReader reader = new BufferedReader(new StringReader(text));
        String line = reader.readLine();
        if (line == null) {
            throw new IOException("texto vacío"); // comprobada, y el método no dice "throws IOException"
        }
        log.fine(() -> "primera línea: " + line);
        return line;
    }
}
