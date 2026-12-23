package dev.raul.oskar.learning.java.io;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

/**
 * NIO.2 [7]: {@link Path} y {@link Files}. Lo que conviene saber: los métodos que devuelven un {@code Stream}
 * ({@code walk}, {@code list}, {@code lines}) tienen un archivo o directorio abierto detrás y hay que cerrarlos con
 * try-with-resources; {@code readString}/{@code writeString} [11] y {@code mismatch} [12] ahorran el código de
 * siempre; y {@code move} con {@code ATOMIC_MOVE} publica un archivo completo de una vez (nadie ve uno a medias).
 */
public final class Paths2 {

    private Paths2() {
    }

    /** Los {@code .log} de un árbol de directorios, cerrando el stream de {@code walk}. */
    public static List<Path> logFiles(Path root) throws IOException {
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(p -> p.toString().endsWith(".log")).sorted().toList();
        }
    }

    /** Escribe en un temporal y lo mueve al destino de forma atómica: quien lee ve el archivo viejo o el nuevo, entero. */
    public static void writeAtomically(Path target, String content) throws IOException {
        Path tmp = Files.createTempFile(target.getParent(), ".tmp-", ".part");
        try {
            Files.writeString(tmp, content, StandardCharsets.UTF_8);
            Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Files.deleteIfExists(tmp);
            throw e;
        }
    }

    /** {@code Files.lines} también abre el archivo: sin try-with-resources, el descriptor queda abierto. */
    public static long countErrors(Path log) {
        try (Stream<String> lines = Files.lines(log, StandardCharsets.UTF_8)) {
            return lines.filter(l -> l.contains("ERROR")).count();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
