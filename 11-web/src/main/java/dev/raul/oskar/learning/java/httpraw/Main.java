package dev.raul.oskar.learning.java.httpraw;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/** Recorrido de la lección {@code httpraw}: una petición escrita a mano y la respuesta tal como viaja. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        try (RawServer server = new RawServer(Executors.newVirtualThreadPerTaskExecutor(),
                request -> HttpResponse.text(200, "OK", "hola, " + request.target()));
             Socket socket = new Socket(InetAddress.getLoopbackAddress(), server.port())) {
            OutputStream out = socket.getOutputStream();
            out.write("GET /pedidos HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
            out.flush();
            InputStream in = socket.getInputStream();
            System.out.println(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }
}
