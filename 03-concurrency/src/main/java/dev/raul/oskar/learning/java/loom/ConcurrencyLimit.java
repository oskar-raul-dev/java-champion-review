package dev.raul.oskar.learning.java.loom;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * Con hilos virtuales, el número de hilos ya no limita nada: si mil tareas llaman a la pasarela de pago, la
 * pasarela recibe mil llamadas a la vez. El límite lo pone un {@code Semaphore}, no un pool.
 */
public final class ConcurrencyLimit {

    private ConcurrencyLimit() {
    }

    /** Una pasarela simulada que mide cuántas llamadas recibe a la vez. */
    public static final class FakeGateway {
        private final AtomicInteger inFlight = new AtomicInteger();
        private final AtomicInteger maxInFlight = new AtomicInteger();

        public String charge(String orderId, Duration latency) throws InterruptedException {
            int now = inFlight.incrementAndGet();
            maxInFlight.accumulateAndGet(now, Math::max);
            try {
                Thread.sleep(latency);
                return "aprobado " + orderId;
            } finally {
                inFlight.decrementAndGet();
            }
        }

        public int maxInFlight() {
            return maxInFlight.get();
        }
    }

    /** Sin límite: cada hilo virtual llama cuando quiere. */
    public static int unlimited(int orders, Duration latency) {
        FakeGateway gateway = new FakeGateway();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, orders).forEach(i -> executor.submit(() -> gateway.charge("ORD-" + i, latency)));
        }
        return gateway.maxInFlight();
    }

    /** Con un semáforo de {@code permits}: la pasarela nunca ve más de {@code permits} llamadas a la vez. */
    public static int limited(int orders, Duration latency, int permits) {
        FakeGateway gateway = new FakeGateway();
        Semaphore semaphore = new Semaphore(permits);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, orders).forEach(i -> executor.submit(() -> {
                semaphore.acquire();
                try {
                    return gateway.charge("ORD-" + i, latency);
                } finally {
                    semaphore.release();
                }
            }));
        }
        return gateway.maxInFlight();
    }
}
