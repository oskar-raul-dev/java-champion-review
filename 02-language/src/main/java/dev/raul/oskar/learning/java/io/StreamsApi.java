package dev.raul.oskar.learning.java.io;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousFileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * Los métodos que se agregaron a {@link InputStream} para no escribir más el bucle de siempre:
 * {@code transferTo} [9], {@code readAllBytes} [9] y {@code readNBytes} [11]. Y la lectura asíncrona de archivos con
 * {@link AsynchronousFileChannel}.
 */
public final class StreamsApi {

    private StreamsApi() {
    }

    public static byte[] copyAll(InputStream in) throws IOException {
        var out = new ByteArrayOutputStream();
        in.transferTo(out); // el bucle read/write de toda la vida, en una línea
        return out.toByteArray();
    }

    /** Lee exactamente {@code n} bytes (o menos si el flujo termina antes), algo que {@code read(buf)} no garantiza. */
    public static byte[] header(InputStream in, int n) throws IOException {
        return in.readNBytes(n);
    }

    public static String readAsync(Path file) throws IOException, InterruptedException, ExecutionException {
        try (AsynchronousFileChannel channel = AsynchronousFileChannel.open(file, StandardOpenOption.READ)) {
            ByteBuffer buffer = ByteBuffer.allocate((int) channel.size());
            Future<Integer> pending = channel.read(buffer, 0); // vuelve enseguida; la lectura sigue en otro hilo
            pending.get();
            buffer.flip();
            return java.nio.charset.StandardCharsets.UTF_8.decode(buffer).toString();
        }
    }
}
