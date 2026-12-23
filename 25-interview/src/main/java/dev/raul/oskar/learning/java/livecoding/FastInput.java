package dev.raul.oskar.learning.java.livecoding;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;

/**
 * Lectura rápida de la entrada estándar: {@link BufferedReader} y {@link StringTokenizer}. {@code Scanner} usa
 * expresiones regulares por cada token y es varias veces más lento con un millón de números, lo que en una
 * plataforma con límite de tiempo es la diferencia entre aprobar y "Time Limit Exceeded".
 */
public final class FastInput {

    private final BufferedReader reader;
    private StringTokenizer tokens = new StringTokenizer("");

    public FastInput(InputStream in) {
        this.reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8), 1 << 16);
    }

    /** El siguiente token, o {@code null} al final de la entrada. */
    public String next() {
        try {
            while (!tokens.hasMoreTokens()) {
                String line = reader.readLine();
                if (line == null) {
                    return null;
                }
                tokens = new StringTokenizer(line);
            }
            return tokens.nextToken();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public int nextInt() {
        return Integer.parseInt(next());
    }

    public long nextLong() {
        return Long.parseLong(next());
    }
}
