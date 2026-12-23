package dev.raul.oskar.learning.java.sockets.server;

import java.net.Socket;

/**
 * Modelo 2, un hilo de plataforma por conexión: simple y concurrente, con un techo. Cada hilo reserva su pila (~1 MB
 * de memoria virtual) y es un hilo del sistema; con decenas de miles de conexiones, se acaban la memoria o los hilos
 * ({@code unable to create native thread}).
 */
final class ThreadPerConnectionServer extends AbstractBlockingServer {

    @Override
    protected void handle(Socket socket) {
        Thread worker = new Thread(() -> BlockingEcho.serve(socket), "conn-" + served.get());
        worker.setDaemon(true);
        worker.start();
    }
}
