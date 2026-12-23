package dev.raul.oskar.learning.java.sockets.protocol;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Decodificador incremental para E/S no bloqueante. En NIO, un {@code read} devuelve lo que haya llegado: medio
 * mensaje, tres mensajes y medio, o solo dos bytes de la longitud. El decodificador acumula lo recibido y entrega
 * los mensajes completos; lo que sobra queda para la próxima lectura. Hay uno por conexión (tiene estado).
 */
public final class FrameDecoder {

    private ByteBuffer pending = ByteBuffer.allocate(1024);

    /** Agrega bytes recibidos y devuelve los mensajes que quedaron completos (puede ser ninguno). */
    public List<String> feed(ByteBuffer received) throws IOException {
        ensureRoom(received.remaining());
        pending.put(received);
        pending.flip(); // de escritura a lectura
        List<String> messages = new ArrayList<>();
        while (pending.remaining() >= 4) {
            pending.mark();
            int length = pending.getInt();
            if (length < 0 || length > Frames.MAX_FRAME_BYTES) {
                throw new IOException("longitud de trama inválida: " + length);
            }
            if (pending.remaining() < length) {
                pending.reset(); // el mensaje todavía no llegó entero: se devuelve la longitud al búfer
                break;
            }
            byte[] bytes = new byte[length];
            pending.get(bytes);
            messages.add(new String(bytes, StandardCharsets.UTF_8));
        }
        pending.compact(); // lo no consumido al principio; de vuelta a escritura
        return messages;
    }

    private void ensureRoom(int incoming) {
        if (pending.remaining() < incoming) {
            ByteBuffer bigger = ByteBuffer.allocate(Math.max(pending.capacity() * 2, pending.position() + incoming));
            pending.flip();
            bigger.put(pending);
            pending = bigger;
        }
    }
}
