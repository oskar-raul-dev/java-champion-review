package dev.raul.oskar.learning.java.io;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * NIO: {@link ByteBuffer} y {@link FileChannel}. Un búfer tiene <em>posición</em> (dónde se lee o escribe),
 * <em>límite</em> (hasta dónde) y <em>capacidad</em>. Se escribe en él, {@code flip()} lo prepara para leer (límite =
 * posición, posición = 0), y {@code compact()} o {@code clear()} lo devuelve a escritura. Olvidar el {@code flip} es el
 * error clásico: se lee cero bytes.
 */
public final class Buffers {

    /** El estado de un búfer en cada paso, para verlo en las pruebas. */
    public record State(int position, int limit, int capacity) {
        static State of(ByteBuffer b) {
            return new State(b.position(), b.limit(), b.capacity());
        }
    }

    private Buffers() {
    }

    /** Escribe 3 bytes, hace flip, lee 2 y compacta: devuelve el estado tras cada paso. */
    public static State[] lifecycle() {
        ByteBuffer b = ByteBuffer.allocate(8);
        State empty = State.of(b);
        b.put((byte) 1).put((byte) 2).put((byte) 3);
        State written = State.of(b);
        b.flip();
        State flipped = State.of(b);
        b.get();
        b.get();
        State read = State.of(b);
        b.compact(); // lo no leído (1 byte) al principio, y listo para seguir escribiendo
        State compacted = State.of(b);
        return new State[] {empty, written, flipped, read, compacted};
    }

    /** Copia de archivo con {@code transferTo}: el sistema puede hacerlo sin pasar los bytes por la JVM (zero-copy). */
    public static long copy(Path from, Path to) throws IOException {
        try (FileChannel in = FileChannel.open(from, StandardOpenOption.READ);
             FileChannel out = FileChannel.open(to, StandardOpenOption.CREATE, StandardOpenOption.WRITE,
                     StandardOpenOption.TRUNCATE_EXISTING)) {
            long position = 0;
            long size = in.size();
            while (position < size) {
                position += in.transferTo(position, size - position, out);
            }
            return position;
        }
    }

    /**
     * Cuenta líneas de un archivo mapeado a memoria: el sistema operativo carga las páginas a medida que se leen, sin
     * copiarlas al heap. Limitación: un {@link MappedByteBuffer} no se puede liberar a mano; el archivo queda mapeado
     * hasta que el GC recoja el búfer (en Windows, eso impide borrarlo). FFM [22] lo resuelve con un {@code Arena}.
     */
    public static long countLinesMapped(Path file) throws IOException {
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            long lines = 0;
            long size = channel.size();
            for (long offset = 0; offset < size; offset += Integer.MAX_VALUE) {
                long length = Math.min(Integer.MAX_VALUE, size - offset);
                MappedByteBuffer map = channel.map(FileChannel.MapMode.READ_ONLY, offset, length);
                while (map.hasRemaining()) {
                    if (map.get() == '\n') {
                        lines++;
                    }
                }
            }
            return lines;
        }
    }
}
