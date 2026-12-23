package dev.raul.oskar.learning.java.concurrency25;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Structured Concurrency [pv 25] (JEP 505): las subtareas de una operación viven dentro de un bloque. Si una falla,
 * las demás se cancelan (se interrumpen) y la excepción sube al que abrió el bloque; al salir del {@code try} no queda
 * ningún hilo huérfano. Con {@code CompletableFuture}, una subtarea que falla no detiene a sus hermanas: siguen
 * consumiendo recursos aunque el resultado ya no sirva.
 */
@SuppressWarnings("preview")
public final class StructuredCheckout {

    /** Lo que junta el checkout de tres servicios. */
    public record Quote(long priceCents, int stock, long shippingCents) {
    }

    /** Un servicio simulado: tarda, y puede fallar. Cuenta cuántas veces terminó su trabajo (no fue cancelado). */
    public static final class FakeService {
        private final Duration latency;
        private final boolean fails;
        private final AtomicInteger completed = new AtomicInteger();

        public FakeService(Duration latency, boolean fails) {
            this.latency = latency;
            this.fails = fails;
        }

        public long call(long value) throws InterruptedException {
            Thread.sleep(latency); // interrumpible: así la cancela el scope
            if (fails) {
                throw new IllegalStateException("servicio caído");
            }
            completed.incrementAndGet();
            return value;
        }

        public int completed() {
            return completed.get();
        }
    }

    private StructuredCheckout() {
    }

    /** Fan-out estructurado: las tres llamadas en paralelo; si una falla, las otras se cancelan. */
    public static Quote quote(FakeService prices, FakeService stock, FakeService shipping) throws InterruptedException {
        try (var scope = StructuredTaskScope.open()) { // Joiner por defecto: todas bien, o falla con la primera
            Subtask<Long> price = scope.fork(() -> prices.call(12_000));
            Subtask<Long> units = scope.fork(() -> stock.call(7));
            Subtask<Long> ship = scope.fork(() -> shipping.call(9_900));
            scope.join(); // espera a todas; si una falló, cancela las demás y lanza FailedException
            return new Quote(price.get(), units.get().intValue(), ship.get());
        }
    }

    /** Lo mismo con {@code CompletableFuture}: el error llega, pero las hermanas siguen corriendo. */
    public static Quote quoteWithFutures(FakeService prices, FakeService stock, FakeService shipping) {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var price = CompletableFuture.supplyAsync(() -> unchecked(() -> prices.call(12_000)), executor);
            var units = CompletableFuture.supplyAsync(() -> unchecked(() -> stock.call(7)), executor);
            var ship = CompletableFuture.supplyAsync(() -> unchecked(() -> shipping.call(9_900)), executor);
            return new Quote(price.join(), units.join().intValue(), ship.join()); // el close del executor espera a todas
        }
    }

    /** Hedging: la misma consulta a varias réplicas; gana la primera que responde bien y el resto se cancela. */
    public static long fastestReplica(List<FakeService> replicas) throws InterruptedException {
        try (var scope = StructuredTaskScope.open(Joiner.<Long>anySuccessfulResultOrThrow())) {
            for (FakeService r : replicas) {
                scope.fork(() -> r.call(12_000));
            }
            return scope.join();
        }
    }

    private interface ThrowingSupplier<T> {
        T get() throws Exception;
    }

    private static <T> T unchecked(ThrowingSupplier<T> s) {
        try {
            return s.get();
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Las subtareas heredan los scoped values del hilo que abrió el scope. */
    public static List<String> requestIdsSeenBySubtasks() throws Exception {
        return ScopedValue.where(RequestContext.REQUEST_ID, "REQ-42").call(() -> {
            try (var scope = StructuredTaskScope.open(Joiner.<String>allSuccessfulOrThrow())) {
                for (int i = 0; i < 3; i++) {
                    scope.fork(() -> RequestContext.REQUEST_ID.get());
                }
                return scope.join().map(Subtask::get).toList();
            }
        });
    }
}
