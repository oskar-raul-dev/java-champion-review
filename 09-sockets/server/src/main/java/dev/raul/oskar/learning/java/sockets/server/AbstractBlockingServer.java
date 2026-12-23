package dev.raul.oskar.learning.java.sockets.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicLong;

/** El bucle de {@code accept} común a los modelos bloqueantes; cada uno decide qué hacer con cada {@link Socket}. */
abstract class AbstractBlockingServer implements EchoServer {

    private ServerSocket server;
    private Thread acceptor;
    protected final AtomicLong served = new AtomicLong();

    @Override
    public int start() throws IOException {
        server = new ServerSocket(0, 1_024); // backlog: conexiones completadas esperando el accept
        acceptor = new Thread(this::acceptLoop, getClass().getSimpleName() + "-accept");
        acceptor.start();
        return server.getLocalPort();
    }

    private void acceptLoop() {
        while (!server.isClosed()) {
            try {
                Socket socket = server.accept();
                served.incrementAndGet();
                handle(socket);
            } catch (IOException closed) {
                return;
            }
        }
    }

    /** Qué hacer con cada conexión aceptada. */
    protected abstract void handle(Socket socket) throws IOException;

    @Override
    public long connectionsServed() {
        return served.get();
    }

    @Override
    public void close() throws IOException {
        server.close();
        try {
            acceptor.join(5_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        shutdown();
    }

    protected void shutdown() {
    }
}
