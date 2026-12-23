package dev.raul.oskar.learning.java.httpraw;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HttprawTest {

    private static InputStream bytes(String raw) {
        return new ByteArrayInputStream(raw.getBytes(StandardCharsets.ISO_8859_1));
    }

    /** Una respuesta leída a mano del socket: línea de estado, cabeceras y cuerpo. */
    record Raw(String statusLine, List<String> headers, String body) {
    }

    private static Raw readResponse(InputStream in) throws Exception {
        String status = HttpParser.line(in);
        List<String> headers = new ArrayList<>();
        int length = -1;
        boolean chunked = false;
        for (String h = HttpParser.line(in); h != null && !h.isEmpty(); h = HttpParser.line(in)) {
            headers.add(h);
            if (h.toLowerCase().startsWith("content-length:")) {
                length = Integer.parseInt(h.substring(15).strip());
            }
            chunked |= h.equalsIgnoreCase("Transfer-Encoding: chunked");
        }
        byte[] body = chunked ? HttpParser.chunked(in) : in.readNBytes(Math.max(length, 0));
        return new Raw(status, headers, new String(body, StandardCharsets.UTF_8));
    }

    private static RawServer echoServer(ExecutorService executor) throws Exception {
        return new RawServer(executor, request -> switch (request.target()) {
            case "/stream" -> HttpResponse.streamed("uno ", "dos ", "tres");
            case "/fallo" -> throw new IllegalStateException("bug");
            default -> HttpResponse.text(200, "OK", request.method() + " " + request.target() + " " + request.bodyText());
        });
    }

    @Nested
    class Parsing {

        @Test
        void requestLineHeadersAndAContentLengthBody() throws Exception {
            var request = HttpParser.read(bytes("POST /pedidos HTTP/1.1\r\nHost: tienda\r\ncontent-length: 8\r\n\r\nCAF-0001"));
            assertThat(request.method()).isEqualTo("POST");
            assertThat(request.target()).isEqualTo("/pedidos");
            assertThat(request.header("Content-Length")).contains("8"); // sin distinguir mayúsculas
            assertThat(request.bodyText()).isEqualTo("CAF-0001");
            assertThat(request.keepAlive()).isTrue(); // HTTP/1.1: keep-alive por defecto
        }

        @Test
        void aChunkedBodyIsReassembled() throws Exception {
            String raw = "POST /carga HTTP/1.1\r\nTransfer-Encoding: chunked\r\n\r\n"
                    + "4\r\nCAF-\r\n"
                    + "4;ext=1\r\n0001\r\n"      // una extensión de trozo, que se ignora
                    + "0\r\nX-Final: si\r\n\r\n"; // trozo vacío y una cabecera final
            assertThat(HttpParser.read(bytes(raw)).bodyText()).isEqualTo("CAF-0001");
        }

        @Test
        void http10ClosesUnlessAskedAndGarbageIsABadRequest() throws Exception {
            assertThat(HttpParser.read(bytes("GET / HTTP/1.0\r\n\r\n")).keepAlive()).isFalse();
            assertThat(HttpParser.read(bytes("GET / HTTP/1.0\r\nConnection: keep-alive\r\n\r\n")).keepAlive()).isTrue();
            assertThatThrownBy(() -> HttpParser.read(bytes("HOLA\r\n\r\n"))).isInstanceOf(HttpParser.BadRequest.class);
            assertThat(HttpParser.read(bytes(""))).isNull(); // el cliente cerró sin mandar nada
        }
    }

    @Nested
    class OverASocket {

        @Test
        void keepAliveServesSeveralRequestsOnOneConnection() throws Exception {
            try (RawServer server = echoServer(Executors.newVirtualThreadPerTaskExecutor());
                 Socket socket = new Socket(InetAddress.getLoopbackAddress(), server.port())) {
                OutputStream out = socket.getOutputStream();
                InputStream in = socket.getInputStream();
                out.write("GET /uno HTTP/1.1\r\nHost: x\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
                Raw first = readResponse(in);
                out.write("POST /dos HTTP/1.1\r\nHost: x\r\nContent-Length: 3\r\nConnection: close\r\n\r\nabc".getBytes(StandardCharsets.ISO_8859_1));
                Raw second = readResponse(in);
                assertThat(first.statusLine()).isEqualTo("HTTP/1.1 200 OK");
                assertThat(first.headers()).contains("Connection: keep-alive", "Content-Length: 9");
                assertThat(first.body()).isEqualTo("GET /uno ");
                assertThat(second.body()).isEqualTo("POST /dos abc");
                assertThat(second.headers()).contains("Connection: close");
                assertThat(in.read()).isEqualTo(-1); // el servidor cerró después de "Connection: close"
            }
        }

        @Test
        void errorsBecomeStatusCodes() throws Exception {
            try (RawServer server = echoServer(Executors.newVirtualThreadPerTaskExecutor())) {
                for (var c : List.of(new String[] {"HOLA\r\n\r\n", "HTTP/1.1 400 Bad Request"},
                        new String[] {"GET /fallo HTTP/1.1\r\nConnection: close\r\n\r\n", "HTTP/1.1 500 Internal Server Error"})) {
                    try (Socket socket = new Socket(InetAddress.getLoopbackAddress(), server.port())) {
                        socket.getOutputStream().write(c[0].getBytes(StandardCharsets.ISO_8859_1));
                        assertThat(readResponse(socket.getInputStream()).statusLine()).isEqualTo(c[1]);
                    }
                }
            }
        }

        @Test
        void aChunkedResponseOnTheWireAndThroughHttpClient() throws Exception {
            try (RawServer server = echoServer(Executors.newVirtualThreadPerTaskExecutor())) {
                try (Socket socket = new Socket(InetAddress.getLoopbackAddress(), server.port())) {
                    socket.getOutputStream().write("GET /stream HTTP/1.1\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
                    String wire = new String(socket.getInputStream().readAllBytes(), StandardCharsets.ISO_8859_1);
                    assertThat(wire).contains("Transfer-Encoding: chunked\r\n").contains("\r\n4\r\nuno \r\n").endsWith("0\r\n\r\n");
                }
                HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
                var response = client.send(java.net.http.HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + server.port() + "/stream")).build(),
                        BodyHandlers.ofString());
                assertThat(response.body()).isEqualTo("uno dos tres"); // el cliente del JDK los junta
                var post = client.send(java.net.http.HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + server.port() + "/eco"))
                        .POST(BodyPublishers.ofString("hola")).build(), BodyHandlers.ofString());
                assertThat(post.body()).isEqualTo("POST /eco hola");
            }
        }

        @Test
        void virtualThreadsServeSlowRequestsConcurrently() throws Exception {
            int requests = 100;
            long virtual = timeSlowRequests(Executors.newVirtualThreadPerTaskExecutor(), requests);
            long pool = timeSlowRequests(Executors.newFixedThreadPool(10), requests);
            assertThat(virtual).isLessThan(1_500);              // 100 × 200 ms a la vez: poco más de 200 ms
            assertThat(pool).isGreaterThanOrEqualTo(1_800);     // 10 hilos: 10 tandas de 200 ms
        }

        private long timeSlowRequests(ExecutorService serverExecutor, int requests) throws Exception {
            try (RawServer server = new RawServer(serverExecutor, request -> {
                try {
                    Thread.sleep(200); // una consulta lenta a otro servicio
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return HttpResponse.text(200, "OK", "listo");
            }); ExecutorService clients = Executors.newVirtualThreadPerTaskExecutor()) {
                long start = System.nanoTime();
                List<Future<String>> results = new ArrayList<>();
                for (int i = 0; i < requests; i++) {
                    results.add(clients.submit(() -> {
                        try (Socket s = new Socket(InetAddress.getLoopbackAddress(), server.port())) {
                            s.getOutputStream().write("GET / HTTP/1.1\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
                            return readResponse(s.getInputStream()).body();
                        }
                    }));
                }
                for (Future<String> f : results) {
                    assertThat(f.get()).isEqualTo("listo");
                }
                return Duration.ofNanos(System.nanoTime() - start).toMillis();
            }
        }
    }

    @Nested
    class JdkHttpServers {

        @Test
        void theBuiltInHttpServer() throws Exception {
            HttpServer server = JdkServers.hello();
            try {
                var response = HttpClient.newHttpClient().send(java.net.http.HttpRequest.newBuilder(
                        URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/hola")).build(), BodyHandlers.ofString());
                assertThat(response.statusCode()).isEqualTo(200);
                assertThat(response.body()).isEqualTo("hola desde HTTP/1.1");
            } finally {
                server.stop(0);
            }
        }

        @Test
        void theSimpleFileServerBehindJwebserver(@TempDir Path dir) throws Exception {
            Files.writeString(dir.resolve("catalogo.txt"), "CAF-0001,Café de Chiapas\n");
            HttpServer server = JdkServers.files(dir);
            try {
                String base = "http://127.0.0.1:" + server.getAddress().getPort();
                HttpClient client = HttpClient.newHttpClient();
                var file = client.send(java.net.http.HttpRequest.newBuilder(URI.create(base + "/catalogo.txt")).build(), BodyHandlers.ofString());
                assertThat(file.body()).startsWith("CAF-0001");
                assertThat(file.headers().firstValue("Content-Type")).hasValueSatisfying(t -> assertThat(t).startsWith("text/plain"));
                var missing = client.send(java.net.http.HttpRequest.newBuilder(URI.create(base + "/no.txt")).build(), BodyHandlers.ofString());
                assertThat(missing.statusCode()).isEqualTo(404);
            } finally {
                server.stop(0);
            }
        }
    }
}
