package dev.raul.oskar.learning.java.sockets.server;

import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Modelo 3, pool de hilos con cola acotada: límite explícito de recursos. Pero una conexión ocupa un hilo mientras
 * esté abierta, aunque no mande nada: con {@code threads} clientes inactivos conectados, los demás esperan en la cola
 * o se rechazan. Por eso este modelo sirve para peticiones cortas, no para conexiones largas como un chat.
 */
final class BoundedPoolServer extends AbstractBlockingServer {

    private final ThreadPoolExecutor pool;

    BoundedPoolServer(int threads, int queueCapacity) {
        this.pool = new ThreadPoolExecutor(threads, threads, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(queueCapacity), new ThreadPoolExecutor.AbortPolicy());
    }

    @Override
    protected void handle(Socket socket) throws IOException {
        try {
            pool.execute(() -> BlockingEcho.serve(socket));
        } catch (RejectedExecutionException full) {
            socket.close(); // pool y cola llenos: se rechaza la conexión en vez de acumularla
        }
    }

    @Override
    protected void shutdown() {
        pool.shutdownNow();
    }
}
