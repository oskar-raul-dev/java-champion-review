package dev.raul.oskar.learning.java.httpraw;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.SimpleFileServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.Executors;

/**
 * Los servidores que trae el JDK: {@code com.sun.net.httpserver.HttpServer} (desde Java 6, en el módulo
 * {@code jdk.httpserver}) y {@code SimpleFileServer} [18], la API detrás de la herramienta {@code jwebserver}.
 */
public final class JdkServers {

    private JdkServers() {
    }

    /** El mismo "hola" que el servidor a mano, con la API del JDK: él lee y escribe el HTTP. */
    public static HttpServer hello() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/hola", exchange -> {
            byte[] body = ("hola desde " + exchange.getProtocol()).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            exchange.sendResponseHeaders(200, body.length);
            try (var out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
        return server;
    }

    /** Un servidor de archivos estáticos de un directorio, como {@code jwebserver -d dir}. */
    public static HttpServer files(Path directory) {
        HttpServer server = SimpleFileServer.createFileServer(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0),
                directory.toAbsolutePath(), SimpleFileServer.OutputLevel.NONE);
        server.start();
        return server;
    }
}
