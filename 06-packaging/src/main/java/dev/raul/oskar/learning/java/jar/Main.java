package dev.raul.oskar.learning.java.jar;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Recorrido de la lección {@code jar}: escribir un JAR por API y leer su central directory a mano. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Path jar = Files.createTempFile("tienda", ".jar");
        Jars.write(jar, Jars.manifest(Map.of("Main-Class", "tienda.App", "Implementation-Version", "1.0")),
                Map.of("tienda/App.class", new byte[] {(byte) 0xCA, (byte) 0xFE}, "precios.txt", "CAF-0001=120.00\n".repeat(50).getBytes()),
                null, false);
        for (ZipReader.Entry e : ZipReader.centralDirectory(jar)) {
            System.out.printf("%-22s %-8s %5d → %5d bytes%n", e.name(), e.deflated() ? "deflated" : "stored", e.size(), e.compressedSize());
        }
        Files.delete(jar);
    }
}
