package dev.raul.oskar.learning.java.sockets.loadgenerator;

import dev.raul.oskar.learning.java.sockets.client.EchoClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generador de carga: N conexiones abiertas a la vez (cada una en un hilo virtual, así el generador no es el cuello de
 * botella), cada una manda M mensajes y mide la latencia de cada eco. Todas esperan a estar conectadas antes de
 * empezar a enviar, para medir el servidor con N conexiones simultáneas de verdad.
 */
public final class LoadGenerator {

    /** Resultado: latencias en microsegundos, errores, tiempo total y el máximo de hilos vivos del proceso. */
    public record Report(int connections, int messages, long errors, long p50Micros, long p99Micros, long maxMicros,
                         Duration elapsed) {

        public double throughputPerSecond() {
            return messages / Math.max(elapsed.toNanos() / 1e9, 1e-9);
        }
    }

    private LoadGenerator() {
    }

    public static Report run(String host, int port, int connections, int messagesPerConnection, Duration timeout)
            throws InterruptedException {
        long[] latencies = new long[connections * messagesPerConnection];
        AtomicInteger next = new AtomicInteger();
        AtomicInteger errors = new AtomicInteger();
        CountDownLatch connected = new CountDownLatch(connections);
        long start = System.nanoTime();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> tasks = new ArrayList<>();
            for (int c = 0; c < connections; c++) {
                int id = c;
                tasks.add(pool.submit(() -> {
                    try (var client = new EchoClient(host, port, timeout, timeout)) {
                        connected.countDown();
                        connected.await();
                        for (int m = 0; m < messagesPerConnection; m++) {
                            String msg = "conn-" + id + "-msg-" + m;
                            long t0 = System.nanoTime();
                            if (!client.echo(msg).equals(msg)) {
                                errors.incrementAndGet();
                            }
                            latencies[next.getAndIncrement()] = (System.nanoTime() - t0) / 1_000;
                        }
                    } catch (Exception e) {
                        connected.countDown(); // que los demás no esperen por esta
                        errors.incrementAndGet();
                    }
                    return null;
                }));
            }
        }
        Duration elapsed = Duration.ofNanos(System.nanoTime() - start);
        long[] measured = Arrays.copyOf(latencies, next.get());
        Arrays.sort(measured);
        return new Report(connections, measured.length, errors.get(), percentile(measured, 50), percentile(measured, 99),
                measured.length == 0 ? 0 : measured[measured.length - 1], elapsed);
    }

    static long percentile(long[] sorted, int p) {
        if (sorted.length == 0) {
            return 0;
        }
        int index = (int) Math.ceil(p / 100.0 * sorted.length) - 1;
        return sorted[Math.max(0, Math.min(index, sorted.length - 1))];
    }
}
