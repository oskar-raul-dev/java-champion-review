package dev.raul.oskar.learning.java.resilience;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Timeouts en todo. El valor por defecto de casi todo en Java es "esperar para siempre": {@code HttpClient} sin
 * {@code timeout}, {@code Future.get()} sin plazo, {@code Socket} sin {@code setSoTimeout}. Un proveedor que acepta la
 * conexión y nunca responde deja el hilo colgado indefinidamente, y con suficientes peticiones, el pool entero.
 */
public final class Timeouts {

    private Timeouts() {
    }

    /** Un "proveedor" que acepta conexiones y nunca responde: el peor caso, peor que uno caído. */
    public static final class BlackHole implements AutoCloseable {
        private final ServerSocket server;
        private final List<Socket> accepted = new ArrayList<>();
        private final Thread acceptor;

        public BlackHole() throws IOException {
            server = new ServerSocket(0);
            acceptor = new Thread(() -> {
                try {
                    while (!server.isClosed()) {
                        Socket s = server.accept();
                        synchronized (accepted) {
                            accepted.add(s); // la conexión queda abierta y muda
                        }
                    }
                } catch (IOException closed) {
                    // cerrado al terminar
                }
            }, "black-hole");
            acceptor.setDaemon(true);
            acceptor.start();
        }

        public URI uri() {
            return URI.create("http://127.0.0.1:" + server.getLocalPort() + "/precios");
        }

        @Override
        public void close() throws IOException {
            server.close();
            synchronized (accepted) {
                for (Socket s : accepted) {
                    s.close();
                }
            }
        }
    }

    /** Petición HTTP con plazo de conexión (en el cliente) y plazo total de la respuesta (en la petición). */
    public static String get(URI uri, Duration connectTimeout, Duration requestTimeout) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder().connectTimeout(connectTimeout).build();
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(requestTimeout).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).body(); // HttpTimeoutException al vencer
    }

    /** Cualquier llamada con plazo: {@code orTimeout} completa el futuro con {@code TimeoutException} al vencer. */
    public static <T> CompletableFuture<T> withTimeout(Supplier<T> call, Duration timeout) {
        return CompletableFuture.supplyAsync(call).orTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS);
    }
}
