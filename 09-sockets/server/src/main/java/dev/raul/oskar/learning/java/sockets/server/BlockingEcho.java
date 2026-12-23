package dev.raul.oskar.learning.java.sockets.server;

import dev.raul.oskar.learning.java.sockets.protocol.Frames;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.time.Duration;

/**
 * La atención bloqueante de una conexión, compartida por los modelos 1, 2, 3 y 6: leer una trama, devolverla, hasta
 * que el cliente cierre. {@code SO_TIMEOUT} evita que un cliente mudo retenga el hilo para siempre;
 * {@code TCP_NODELAY} apaga el algoritmo de Nagle, que retrasa los paquetes chicos para juntarlos.
 */
final class BlockingEcho {

    static final Duration IDLE_TIMEOUT = Duration.ofSeconds(30);

    private BlockingEcho() {
    }

    static void serve(Socket socket) {
        try (socket) {
            socket.setSoTimeout((int) IDLE_TIMEOUT.toMillis());
            socket.setTcpNoDelay(true);
            var in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
            var out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            String message;
            while ((message = Frames.read(in)) != null) {
                Frames.write(out, message);
            }
        } catch (IOException e) {
            // cliente que se fue o que no respetó el protocolo: se cierra su conexión, el servidor sigue
        }
    }
}
