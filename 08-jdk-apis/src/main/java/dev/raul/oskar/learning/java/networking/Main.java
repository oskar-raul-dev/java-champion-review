package dev.raul.oskar.learning.java.networking;

import com.sun.net.httpserver.HttpServer;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;

/** Recorrido de la lección {@code networking}: DNS, UDP, HTTP y TLS, todo dentro de esta máquina. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("localhost → " + List.of(InetAddress.getAllByName("localhost")));
        System.out.println("¿http://2130706433/ es pública? " + Addresses.isPublic(URI.create("http://2130706433/")));

        try (StockBeacon beacon = new StockBeacon(Map.of("CAF-0001", 12))) {
            Duration timeout = Duration.ofMillis(200);
            System.out.println("UDP: " + StockBeacon.ask(beacon.address(), "CAF-0001", 3, timeout));
            System.out.println("UDP sin respuesta: " + StockBeacon.ask(beacon.address(), "NO-EXISTE", 2, timeout));
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/prices/CAF-0001", exchange -> {
            exchange.sendResponseHeaders(200, 6);
            exchange.getResponseBody().write("120.00".getBytes());
            exchange.close();
        });
        server.start();
        URI base = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
        try (PriceClient client = new PriceClient(base, Duration.ofSeconds(5))) {
            System.out.println("HTTP: " + client.prices(List.of("CAF-0001", "TAZ-0001")));
        } finally {
            server.stop(0);
        }

        Path directory = Files.createTempDirectory("tls");
        Path store = directory.resolve("tienda.p12");
        try {
            Tls.selfSigned(store, "cambiame", "localhost");
            SSLContext context = Tls.context(store, "cambiame".toCharArray());
            SSLEngine client = context.createSSLEngine("localhost", 443);
            System.out.println("Saludo TLS, bytes por mensaje: " + Tls.handshake(client, context.createSSLEngine()));
            System.out.println(client.getSession().getProtocol() + " · " + client.getSession().getCipherSuite());
        } finally {
            Files.deleteIfExists(store);
            Files.delete(directory);
        }
    }
}
