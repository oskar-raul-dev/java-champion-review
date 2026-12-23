package dev.raul.oskar.learning.java.io;

import java.nio.charset.StandardCharsets;

/** Recorrido de la lección {@code io}: mojibake, el ciclo de un búfer y la codificación por defecto. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        byte[] utf8 = "café".getBytes(StandardCharsets.UTF_8);
        System.out.println("UTF-8 leído como UTF-8: " + Encodings.decode(utf8, StandardCharsets.UTF_8)
                + "; como ISO-8859-1: " + Encodings.decode(utf8, StandardCharsets.ISO_8859_1));
        System.out.println("Codificación por defecto: " + Encodings.platformDefault() + " (UTF-8 desde Java 18)");
        for (Buffers.State s : Buffers.lifecycle()) {
            System.out.println("  búfer: " + s);
        }
    }
}
