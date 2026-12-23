package dev.raul.oskar.learning.java.sockets.server;

import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Modelo 6, un hilo virtual por conexión [21]: el código bloqueante del modelo 2, con la escala de NIO. Cuando un hilo
 * virtual se bloquea leyendo el socket, se desmonta y su carrier atiende a otro. Es posible porque desde 13 (JEP 353)
 * {@code Socket} está implementado sobre NIO y sabe estacionar al hilo virtual en lugar de bloquear al del sistema.
 */
final class VirtualThreadServer extends AbstractBlockingServer {

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    @Override
    protected void handle(Socket socket) {
        executor.execute(() -> BlockingEcho.serve(socket));
    }

    @Override
    protected void shutdown() {
        executor.shutdownNow();
    }
}
