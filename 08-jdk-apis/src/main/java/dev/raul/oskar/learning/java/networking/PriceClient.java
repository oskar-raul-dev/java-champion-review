package dev.raul.oskar.learning.java.networking;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/** Precios por HTTP con {@link HttpClient} [11]: un cliente para toda la app, porque dentro vive el pool. */
public final class PriceClient implements AutoCloseable {

    private final HttpClient client;
    private final URI base;
    private final Duration timeout;

    public PriceClient(URI base, Duration timeout) {
        this.base = base;
        this.timeout = timeout;
        client = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .followRedirects(HttpClient.Redirect.NORMAL) // por defecto es NEVER
                .build();
    }

    /** El precio, o vacío si no existe. Un 404 no es una excepción: hay que mirar el código. */
    public Optional<String> price(String sku) throws IOException, InterruptedException {
        return parse(client.send(request(sku), BodyHandlers.ofString()));
    }

    /** Todas las peticiones a la vez; el resultado conserva el orden de {@code skus}. */
    public List<Optional<String>> prices(List<String> skus) {
        List<CompletableFuture<Optional<String>>> pending = skus.stream()
                .map(sku -> client.sendAsync(request(sku), BodyHandlers.ofString()).thenApply(PriceClient::parse))
                .toList(); // toList antes de join: si no, el stream perezoso las haría una por una
        return pending.stream().map(CompletableFuture::join).toList();
    }

    private HttpRequest request(String sku) {
        return HttpRequest.newBuilder(base.resolve("/prices/" + sku))
                .timeout(timeout) // sin esto, un servidor mudo te deja esperando para siempre
                .build();
    }

    private static Optional<String> parse(HttpResponse<String> response) {
        return switch (response.statusCode()) {
            case 200 -> Optional.of(response.body());
            case 404 -> Optional.empty();
            default -> throw new IllegalStateException("Respuesta inesperada: " + response.statusCode());
        };
    }

    @Override
    public void close() {
        client.close(); // [21]; antes no había forma de cerrarlo
    }
}
