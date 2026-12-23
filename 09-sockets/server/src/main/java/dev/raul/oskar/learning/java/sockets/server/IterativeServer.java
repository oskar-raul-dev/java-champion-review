package dev.raul.oskar.learning.java.sockets.server;

import java.net.Socket;

/** Modelo 1, iterativo: atiende una conexión entera antes de aceptar la siguiente. El segundo cliente espera. */
final class IterativeServer extends AbstractBlockingServer {

    @Override
    protected void handle(Socket socket) {
        BlockingEcho.serve(socket); // en el mismo hilo del accept
    }
}
