package dev.raul.oskar.learning.java.testingtools;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

/**
 * Un cliente HTTP de tipos de cambio con tiempo de espera y reintentos ante 5xx. Mockear el {@code HttpClient} no
 * prueba nada de esto; WireMock levanta un servidor HTTP de verdad que responde lo que la prueba programe (lento, 500,
 * cuerpo raro).
 */
public final class ExchangeRates {

    private final HttpClient client = HttpClient.newHttpClient();
    private final URI base;
    private final Duration timeout;
    private final int attempts;

    public ExchangeRates(URI base, Duration timeout, int attempts) {
        this.base = base;
        this.timeout = timeout;
        this.attempts = attempts;
    }

    /** {@code GET /rates/USD/MXN} responde {@code rate=17.25}. */
    public BigDecimal rate(String from, String to) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(base.resolve("/rates/" + from + "/" + to)).timeout(timeout).GET().build();
        IOException last = null;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() >= 500) {
                    last = new IOException("HTTP " + response.statusCode());
                    continue; // un 5xx se reintenta
                }
                if (response.statusCode() != 200) {
                    throw new IllegalArgumentException("par desconocido: " + from + "/" + to); // un 4xx, no
                }
                String body = response.body().strip();
                if (!body.startsWith("rate=")) {
                    throw new IOException("respuesta inesperada: " + body);
                }
                return new BigDecimal(body.substring("rate=".length()));
            } catch (HttpTimeoutException e) {
                last = e; // un tiempo de espera vencido también
            }
        }
        throw last;
    }
}
