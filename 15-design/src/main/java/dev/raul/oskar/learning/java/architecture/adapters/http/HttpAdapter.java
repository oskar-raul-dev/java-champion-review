package dev.raul.oskar.learning.java.architecture.adapters.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import dev.raul.oskar.learning.java.architecture.application.PlaceOrder;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Adaptador de entrada HTTP con el {@code HttpServer} del JDK: traduce una petición a una llamada al caso de uso y el
 * resultado (o el error) a una respuesta. No tiene reglas: si mañana es un servlet o gRPC, el dominio no se entera.
 * {@code POST /pedidos?cliente=ana&CAF-0001=2&TAZ-0001=1}.
 */
public final class HttpAdapter implements AutoCloseable {

    private final HttpServer server;

    public HttpAdapter(PlaceOrder placeOrder) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/pedidos", exchange -> handle(exchange, placeOrder));
        server.setExecutor(java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor());
    }

    public int start() {
        server.start();
        return server.getAddress().getPort();
    }

    private static void handle(HttpExchange exchange, PlaceOrder placeOrder) throws IOException {
        try (exchange) {
            if (!exchange.getRequestMethod().equals("POST")) {
                respond(exchange, 405, "solo POST");
                return;
            }
            Map<String, String> params = query(exchange.getRequestURI().getRawQuery());
            String customer = params.remove("cliente");
            Map<String, Integer> quantities = new LinkedHashMap<>();
            params.forEach((sku, qty) -> quantities.put(sku, Integer.parseInt(qty)));
            try {
                long id = placeOrder.place(customer, quantities);
                respond(exchange, 201, "pedido " + id);
            } catch (IllegalArgumentException | IllegalStateException e) {
                respond(exchange, 422, e.getMessage()); // un error del dominio no es un 500
            }
        }
    }

    private static Map<String, String> query(String raw) {
        Map<String, String> params = new LinkedHashMap<>();
        if (raw != null) {
            for (String pair : raw.split("&")) {
                String[] kv = pair.split("=", 2);
                params.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
            }
        }
        return params;
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
