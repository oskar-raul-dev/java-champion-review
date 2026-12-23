package dev.raul.oskar.learning.java.httpraw;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.function.Function;

/**
 * Un servidor HTTP/1.1 sobre {@link ServerSocket}: acepta conexiones, atiende cada una en una tarea del executor que
 * le pasen (hilos de plataforma o virtuales) y repite petición-respuesta mientras la conexión siga viva (keep-alive).
 */
public final class RawServer implements AutoCloseable {

    private final ServerSocket server;
    private final ExecutorService executor;
    private final Function<HttpRequest, HttpResponse> handler;
    private final Thread acceptor;

    public RawServer(ExecutorService executor, Function<HttpRequest, HttpResponse> handler) throws IOException {
        this.server = new ServerSocket(0, 512, InetAddress.getLoopbackAddress());
        this.executor = executor;
        this.handler = handler;
        this.acceptor = Thread.ofPlatform().name("aceptador").daemon().start(this::acceptLoop);
    }

    public int port() {
        return server.getLocalPort();
    }

    private void acceptLoop() {
        while (!server.isClosed()) {
            try {
                Socket socket = server.accept();
                executor.execute(() -> serve(socket));
            } catch (IOException e) {
                return; // el servidor se cerró
            }
        }
    }

    private void serve(Socket socket) {
        try (socket; InputStream in = new BufferedInputStream(socket.getInputStream());
             OutputStream out = new BufferedOutputStream(socket.getOutputStream())) {
            while (true) {
                HttpRequest request;
                try {
                    request = HttpParser.read(in);
                } catch (HttpParser.BadRequest e) {
                    HttpResponse.text(400, "Bad Request", e.getMessage()).writeTo(out, false);
                    return;
                }
                if (request == null) {
                    return; // el cliente cerró
                }
                HttpResponse response;
                try {
                    response = handler.apply(request);
                } catch (RuntimeException e) {
                    response = HttpResponse.text(500, "Internal Server Error", "error");
                }
                boolean keepAlive = request.keepAlive();
                response.writeTo(out, keepAlive);
                if (!keepAlive) {
                    return;
                }
            }
        } catch (SocketException e) {
            // el cliente cortó la conexión a media respuesta
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    @Override
    public void close() throws IOException {
        server.close();
        executor.shutdownNow();
        acceptor.interrupt();
    }
}
