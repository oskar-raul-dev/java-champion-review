package dev.raul.oskar.learning.java.sockets.loadgenerator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.sockets.client.EchoClient;
import dev.raul.oskar.learning.java.sockets.server.EchoServer;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Pruebas de integración de la lección: cliente, servidores y generador de carga juntos. */
@Timeout(120)
class SocketsTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    @ParameterizedTest
    @EnumSource(value = EchoServer.Model.class, names = {"THREAD_PER_CONNECTION", "NIO_SELECTOR", "NIO2_ASYNC", "VIRTUAL_THREADS"})
    void scalableModelsServe200SimultaneousConnectionsWithoutErrors(EchoServer.Model model) throws Exception {
        try (EchoServer server = model.create()) {
            var report = LoadGenerator.run("127.0.0.1", server.start(), 200, 20, TIMEOUT);
            assertThat(report.errors()).isZero();
            assertThat(report.messages()).isEqualTo(200 * 20);
            assertThat(report.p99Micros()).isLessThan(TIMEOUT.toNanos() / 1_000);
        }
    }

    @Test
    void aBoundedPoolRejectsWhatDoesNotFitInThreadsPlusQueue() throws Exception {
        try (EchoServer server = EchoServer.Model.BOUNDED_POOL.create()) { // 16 hilos + 64 en cola
            var report = LoadGenerator.run("127.0.0.1", server.start(), 200, 20, TIMEOUT);
            assertThat(report.errors()).isGreaterThanOrEqualTo(200 - 16 - 64); // las conexiones largas lo agotan
        }
    }

    @Test
    void virtualThreadsDoNotCostAnOsThreadPerConnection() throws Exception {
        int connections = 300;
        int perConnection = extraOsThreads(EchoServer.Model.THREAD_PER_CONNECTION, connections);
        int virtual = extraOsThreads(EchoServer.Model.VIRTUAL_THREADS, connections);
        assertThat(perConnection).isGreaterThanOrEqualTo(connections);       // un hilo del sistema por conexión
        assertThat(virtual).isLessThan(Runtime.getRuntime().availableProcessors() * 2 + 10); // los carriers y poco más
    }

    /** Cuántos hilos de plataforma de más tiene la JVM con {@code n} conexiones abiertas a la vez. */
    private static int extraOsThreads(EchoServer.Model model, int n) throws IOException {
        var threads = ManagementFactory.getThreadMXBean(); // solo cuenta hilos de plataforma
        try (EchoServer server = model.create()) {
            int port = server.start();
            int before = threads.getThreadCount();
            List<EchoClient> clients = new ArrayList<>();
            try {
                for (int i = 0; i < n; i++) {
                    var c = new EchoClient("127.0.0.1", port, TIMEOUT, TIMEOUT);
                    c.echo("hola"); // la conexión ya está siendo atendida
                    clients.add(c);
                }
                return threads.getThreadCount() - before;
            } finally {
                for (EchoClient c : clients) {
                    c.close();
                }
            }
        }
    }

    @Test
    void aHalfCloseLetsTheServerFinishAndCloseItsSide() throws IOException {
        try (EchoServer server = EchoServer.Model.VIRTUAL_THREADS.create();
             var client = new EchoClient("127.0.0.1", server.start(), TIMEOUT, TIMEOUT)) {
            assertThat(client.echo("último mensaje")).isEqualTo("último mensaje");
            client.finishWriting();                   // FIN: ya no escribo
            assertThat(client.serverClosed()).isTrue(); // el servidor vio el fin y cerró su lado
        }
    }

    @Test
    void theReadTimeoutCutsAServerThatNeverAnswers() throws IOException {
        try (var mute = new ServerSocket(0)) {
            Thread acceptor = Thread.ofVirtual().start(() -> {
                try {
                    Socket s = mute.accept(); // acepta y no responde nunca
                    Thread.sleep(5_000);
                    s.close();
                } catch (IOException | InterruptedException ignored) {
                    // fin de la prueba
                }
            });
            try (var client = new EchoClient("127.0.0.1", mute.getLocalPort(), TIMEOUT, Duration.ofMillis(200))) {
                long start = System.nanoTime();
                assertThatThrownBy(() -> client.echo("¿hay alguien?")).isInstanceOf(SocketTimeoutException.class);
                assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(2));
            }
            acceptor.interrupt();
        }
    }

    @Test
    void percentilesAreComputedOnTheSortedLatencies() {
        long[] sorted = new long[100];
        for (int i = 0; i < 100; i++) {
            sorted[i] = i + 1;
        }
        assertThat(LoadGenerator.percentile(sorted, 50)).isEqualTo(50);
        assertThat(LoadGenerator.percentile(sorted, 99)).isEqualTo(99);
        assertThat(LoadGenerator.percentile(new long[0], 99)).isZero();
    }
}
