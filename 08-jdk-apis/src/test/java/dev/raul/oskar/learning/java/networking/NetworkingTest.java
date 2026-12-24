package dev.raul.oskar.learning.java.networking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.BindException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MalformedURLException;
import java.net.NetworkInterface;
import java.net.ProxySelector;
import java.net.StandardProtocolFamily;
import java.net.StandardSocketOptions;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.http.HttpTimeoutException;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NetworkingTest {

    private static final InetAddress LOOPBACK = InetAddress.getLoopbackAddress();
    private static final Duration SHORT = Duration.ofMillis(200);

    @Nested
    class AddressesAndUrls {

        @Test
        void aNumberIsAlsoAnAddress() throws Exception {
            assertThat(InetAddress.getByName("2130706433").getHostAddress()).isEqualTo("127.0.0.1");
            assertThat(InetAddress.getByName("::ffff:127.0.0.1").isLoopbackAddress()).isTrue();
        }

        @Test
        void internalAddressesAreRejectedInAnyDisguise() throws Exception {
            for (String url : List.of("http://127.0.0.1/", "http://2130706433/", "http://[::1]/", "http://10.0.0.8/",
                    "http://192.168.1.1/", "http://169.254.169.254/latest/meta-data", "http://0.0.0.0/",
                    "http://[fd00::1]/", "mailto:ana@example.com")) {
                assertThat(Addresses.isPublic(URI.create(url))).as(url).isFalse();
            }
            assertThat(Addresses.isPublic(URI.create("http://8.8.8.8/"))).isTrue(); // un literal: sin consultar el DNS
        }

        @Test
        @SuppressWarnings("deprecation") // los constructores de URL, deprecados en [20]
        void urlAcceptsWhatUriRejects() throws Exception {
            assertThat(new URL("http://tienda.example/con espacio").getPath()).isEqualTo("/con espacio");
            assertThatThrownBy(() -> new URI("http://tienda.example/con espacio"))
                    .isInstanceOf(URISyntaxException.class);
            assertThat(new URI("http", "tienda.example", "/con espacio", null).toString())
                    .isEqualTo("http://tienda.example/con%20espacio");
            assertThatThrownBy(() -> URI.create("tienda://pedido/1").toURL())
                    .isInstanceOf(MalformedURLException.class); // URL exige un protocolo conocido
        }

        @Test
        void urlEqualsComparesResolvedHosts() throws Exception {
            URL name = URI.create("http://localhost/").toURL();
            URL number = URI.create("http://127.0.0.1/").toURL();
            assertThat(name.equals(number)).isTrue(); // equals consulta el DNS: nunca como clave de un mapa
            assertThat(name.toURI()).isNotEqualTo(number.toURI());
        }

        @Test
        void resolveDependsOnTheLastSlash() {
            assertThat(URI.create("http://t.example/api/v1").resolve("prices")).hasToString("http://t.example/api/prices");
            assertThat(URI.create("http://t.example/api/v1/").resolve("prices"))
                    .hasToString("http://t.example/api/v1/prices");
            assertThat(URI.create("http://t.example/api/v1/").resolve("/prices")).hasToString("http://t.example/prices");
        }
    }

    @Nested
    class Udp {

        @Test
        void aDatagramGoesAndAnotherComesBack() throws Exception {
            try (StockBeacon beacon = new StockBeacon(Map.of("CAF-0001", 12))) {
                assertThat(StockBeacon.ask(beacon.address(), "CAF-0001", 5, SHORT)).contains("CAF-0001=12");
                assertThat(StockBeacon.ask(beacon.address(), "XXX-0000", 2, SHORT)).isEmpty(); // ¿perdido o no existe?
            }
        }

        @Test
        void aSmallBufferCutsTheDatagramInSilence() throws Exception {
            try (DatagramSocket receiver = new DatagramSocket(0, LOOPBACK); DatagramSocket sender = new DatagramSocket()) {
                receiver.setSoTimeout(5_000);
                byte[] message = "CAF-0001=12".getBytes(StandardCharsets.UTF_8);
                sender.send(new DatagramPacket(message, message.length, receiver.getLocalSocketAddress()));
                sender.send(new DatagramPacket(message, message.length, receiver.getLocalSocketAddress()));

                DatagramPacket small = new DatagramPacket(new byte[4], 4);
                receiver.receive(small);
                assertThat(new String(small.getData(), StandardCharsets.UTF_8)).isEqualTo("CAF-");
                receiver.receive(small); // el resto no se queda esperando: esto ya es el segundo datagrama
                assertThat(new String(small.getData(), StandardCharsets.UTF_8)).isEqualTo("CAF-");
            }
        }

        @Test
        void multicastReachesEveryMemberOfTheGroup() throws Exception {
            NetworkInterface local = NetworkInterface.getByInetAddress(InetAddress.getByName("127.0.0.1"));
            InetAddress group = InetAddress.getByName("239.1.2.3");
            try (DatagramChannel first = member(0, local, group)) {
                int port = ((InetSocketAddress) first.getLocalAddress()).getPort();
                try (DatagramChannel second = member(port, local, group);
                        DatagramChannel sender = DatagramChannel.open(StandardProtocolFamily.INET)) {
                    sender.setOption(StandardSocketOptions.IP_MULTICAST_IF, local);
                    sender.send(StandardCharsets.UTF_8.encode("oferta"), new InetSocketAddress(group, port));
                    assertThat(receive(first)).isEqualTo("oferta");
                    assertThat(receive(second)).isEqualTo("oferta"); // se mandó una sola vez
                }
            }
        }

        private static DatagramChannel member(int port, NetworkInterface local, InetAddress group) throws IOException {
            DatagramChannel channel = DatagramChannel.open(StandardProtocolFamily.INET)
                    .setOption(StandardSocketOptions.SO_REUSEADDR, true) // varios en el mismo puerto
                    .bind(new InetSocketAddress(port));
            channel.join(group, local);
            return channel;
        }

        private static String receive(DatagramChannel channel) throws IOException {
            channel.socket().setSoTimeout(5_000);
            DatagramPacket packet = new DatagramPacket(new byte[64], 64);
            channel.socket().receive(packet);
            return new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
        }
    }

    @Nested
    class Http {

        private HttpServer server;
        private ExecutorService executor;
        private final BlockingQueue<String> seen = new LinkedBlockingQueue<>();

        @BeforeEach
        void start() throws IOException {
            executor = Executors.newVirtualThreadPerTaskExecutor();
            server = HttpServer.create(new InetSocketAddress(LOOPBACK, 0), 0);
            server.setExecutor(executor);
            server.start();
        }

        @AfterEach
        void stop() {
            server.stop(0);
            executor.shutdownNow();
        }

        private URI uri(String path) {
            return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + path);
        }

        private void answer(String path, int status, String body) {
            server.createContext(path, exchange -> {
                seen.add(exchange.getRequestURI() + " upgrade=" + exchange.getRequestHeaders().getFirst("Upgrade"));
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                if (status == 302) {
                    exchange.getResponseHeaders().add("Location", body);
                }
                exchange.sendResponseHeaders(status, bytes.length);
                exchange.getResponseBody().write(bytes);
                exchange.close();
            });
        }

        @Test
        void theOldClientThrowsOn404AndNeverTimesOut() throws Exception {
            answer("/nada", 404, "no existe");
            HttpURLConnection connection = (HttpURLConnection) uri("/nada").toURL().openConnection();
            assertThat(connection.getReadTimeout()).isZero(); // cero: espera infinita
            assertThatThrownBy(connection::getInputStream).isInstanceOf(FileNotFoundException.class);
            try (InputStream error = connection.getErrorStream()) { // el cuerpo está en otro stream
                assertThat(new String(error.readAllBytes(), StandardCharsets.UTF_8)).isEqualTo("no existe");
            }
        }

        @Test
        void theNewClientReturnsTheStatus() throws Exception {
            answer("/prices/CAF-0001", 200, "120.00");
            try (PriceClient client = new PriceClient(uri("/"), Duration.ofSeconds(5))) {
                assertThat(client.price("CAF-0001")).contains("120.00");
                assertThat(client.price("XXX-0000")).isEmpty();
            }
        }

        @Test
        void asyncRequestsTravelTogether() throws Exception {
            int count = 8;
            CountDownLatch all = new CountDownLatch(count);
            server.createContext("/prices/", exchange -> {
                all.countDown();
                try { // nadie responde hasta que llegaron todas: en serie, esto nunca pasaría
                    boolean together = all.await(5, TimeUnit.SECONDS);
                    exchange.sendResponseHeaders(together ? 200 : 500, -1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                exchange.close();
            });
            List<String> skus = java.util.stream.IntStream.range(0, count).mapToObj(i -> "SKU-" + i).toList();
            try (PriceClient client = new PriceClient(uri("/"), Duration.ofSeconds(20))) {
                assertThat(client.prices(skus)).hasSize(count).allMatch(Optional::isPresent);
            }
        }

        @Test
        void aSilentServerNeedsATimeout() throws Exception {
            CountDownLatch release = new CountDownLatch(1);
            server.createContext("/prices/", exchange -> {
                try {
                    release.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                exchange.close();
            });
            try (PriceClient client = new PriceClient(uri("/"), SHORT)) {
                assertThatThrownBy(() -> client.price("CAF-0001")).isInstanceOf(HttpTimeoutException.class);
            } finally {
                release.countDown();
            }
        }

        @Test
        void redirectsAreNotFollowedByDefault() throws Exception {
            answer("/viejo", 302, "/nuevo");
            answer("/nuevo", 200, "aquí");
            HttpRequest request = HttpRequest.newBuilder(uri("/viejo")).build();
            try (HttpClient strict = HttpClient.newHttpClient();
                    HttpClient normal = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()) {
                assertThat(strict.send(request, BodyHandlers.ofString()).statusCode()).isEqualTo(302);
                HttpResponse<String> response = normal.send(request, BodyHandlers.ofString());
                assertThat(response.body()).isEqualTo("aquí");
                assertThat(response.previousResponse()).isPresent(); // guarda el camino
            }
        }

        @Test
        void http2IsOfferedAndTheServerDecides() throws Exception {
            answer("/v", 200, "ok");
            try (HttpClient client = HttpClient.newHttpClient()) {
                assertThat(client.version()).isEqualTo(HttpClient.Version.HTTP_2);
                var response = client.send(HttpRequest.newBuilder(uri("/v")).build(), BodyHandlers.ofString());
                assertThat(seen.poll(5, TimeUnit.SECONDS)).isEqualTo("/v upgrade=h2c"); // la oferta, sin TLS
                assertThat(response.version()).isEqualTo(HttpClient.Version.HTTP_1_1); // este servidor no lo habla
            }
        }

        @Test
        void aProxyReceivesTheWholeUrlAndResolvesTheName() throws Exception {
            answer("/precio", 200, "por el proxy");
            try (HttpClient client = HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1)
                    .proxy(ProxySelector.of(new InetSocketAddress("127.0.0.1", server.getAddress().getPort())))
                    .build()) {
                // .invalid no existe en ningún DNS: quien busca el nombre es el proxy, no nosotros
                var request = HttpRequest.newBuilder(URI.create("http://tienda.invalid/precio")).build();
                assertThat(client.send(request, BodyHandlers.ofString()).body()).isEqualTo("por el proxy");
                assertThat(seen.poll(5, TimeUnit.SECONDS)).startsWith("http://tienda.invalid/precio");
            }
        }
    }

    @Test
    void aWebSocketStartsAsHttpAndThenBothSidesTalk() throws Exception {
        BlockingQueue<String> received = new LinkedBlockingQueue<>();
        try (EchoWebSocket server = new EchoWebSocket(); HttpClient client = HttpClient.newHttpClient()) {
            CompletableFuture<Integer> closed = new CompletableFuture<>();
            WebSocket socket = client.newWebSocketBuilder().buildAsync(server.uri(), new WebSocket.Listener() {
                @Override
                public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                    received.add(data.toString());
                    webSocket.request(1); // contrapresión: sin pedir el siguiente, no llega
                    return null;
                }

                @Override
                public CompletionStage<?> onClose(WebSocket webSocket, int status, String reason) {
                    closed.complete(status);
                    return null;
                }
            }).get(5, TimeUnit.SECONDS);
            socket.sendText("hola", true).get(5, TimeUnit.SECONDS);
            socket.sendText("adiós", true).get(5, TimeUnit.SECONDS);
            assertThat(received.poll(5, TimeUnit.SECONDS)).isEqualTo("HOLA");
            assertThat(received.poll(5, TimeUnit.SECONDS)).isEqualTo("ADIÓS");
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "").get(5, TimeUnit.SECONDS);
            assertThat(closed.get(5, TimeUnit.SECONDS)).isEqualTo(WebSocket.NORMAL_CLOSURE);
        }
    }

    @Test
    void aUnixSocketIsAFileWithoutAPort() throws Exception {
        Path directory = Files.createTempDirectory(Path.of("/tmp"), "uds"); // la ruta no puede pasar de ~100 bytes
        Path path = directory.resolve("s");
        try (LocalChannel server = new LocalChannel(path)) {
            Thread.ofVirtual().start(() -> {
                try {
                    server.serveOne();
                } catch (IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
            });
            assertThat(path).exists();
            assertThat(LocalChannel.call(path, "tienda")).isEqualTo("hola, tienda");
            assertThatThrownBy(() -> new LocalChannel(path)).isInstanceOf(BindException.class);
        } finally {
            Files.delete(directory);
        }
    }

    @Nested
    class SecureSockets {

        private static SSLContext context;

        @BeforeAll
        static void certificate(@TempDir Path directory) throws Exception {
            Path store = directory.resolve("tienda.p12");
            Tls.selfSigned(store, "cambiame", "tienda.example");
            context = Tls.context(store, "cambiame".toCharArray());
        }

        @Test
        void aHandshakeNeedsNoNetwork() throws Exception {
            SSLEngine client = context.createSSLEngine("tienda.example", 443);
            SSLEngine server = context.createSSLEngine();
            List<String> flights = Tls.handshake(client, server);
            assertThat(client.getSession().getProtocol()).isEqualTo("TLSv1.3");
            assertThat(flights.getFirst()).startsWith("cliente"); // ClientHello
            assertThat(client.getSession().getCipherSuite()).isEqualTo(server.getSession().getCipherSuite());

            ByteBuffer wire = ByteBuffer.allocate(client.getSession().getPacketBufferSize());
            client.wrap(StandardCharsets.UTF_8.encode("tarjeta 4111"), wire);
            assertThat(new String(wire.array(), StandardCharsets.ISO_8859_1)).doesNotContain("4111");
        }

        /** Un servidor que acepta una conexión y manda "ok"; el cliente se conecta con el contexto y los ajustes dados. */
        private String connect(SSLContext clientContext, SSLParameters parameters) throws Exception {
            try (SSLServerSocket server =
                    (SSLServerSocket) context.getServerSocketFactory().createServerSocket(0, 1, LOOPBACK)) {
                Thread.ofVirtual().start(() -> {
                    try (var socket = server.accept()) {
                        socket.getOutputStream().write("ok".getBytes(StandardCharsets.US_ASCII));
                    } catch (IOException e) {
                        // el cliente rechazó el certificado
                    }
                });
                try (SSLSocket socket = (SSLSocket) clientContext.getSocketFactory()
                        .createSocket("localhost", server.getLocalPort())) {
                    socket.setSoTimeout(5_000);
                    if (parameters != null) {
                        socket.setSSLParameters(parameters);
                    }
                    return new String(socket.getInputStream().readNBytes(2), StandardCharsets.US_ASCII);
                }
            }
        }

        @Test
        void anUnknownCertificateIsRejected() {
            assertThatThrownBy(() -> connect(SSLContext.getDefault(), null))
                    .isInstanceOf(SSLHandshakeException.class)
                    .hasMessageContaining("PKIX path building failed");
        }

        @Test
        void aPlainSslSocketDoesNotCheckTheName() throws Exception {
            // El certificado es de tienda.example y nos conectamos a localhost: nadie se queja
            assertThat(connect(context, null)).isEqualTo("ok");

            SSLParameters https = new SSLParameters();
            https.setEndpointIdentificationAlgorithm("HTTPS"); // lo que HttpClient hace siempre
            assertThatThrownBy(() -> connect(context, https))
                    .isInstanceOf(SSLHandshakeException.class)
                    .hasMessageContaining("localhost");
        }
    }
}
