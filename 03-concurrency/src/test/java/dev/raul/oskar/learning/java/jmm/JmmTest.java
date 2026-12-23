package dev.raul.oskar.learning.java.jmm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.time.Duration;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Cada garantía (y cada falta de garantía) del Java Memory Model de la lección {@code jmm}, con una prueba.
 * Las pruebas de carreras repiten hasta ver el fallo, con un tope, porque un entrelazado malo no ocurre siempre.
 */
@Timeout(60)
class JmmTest {

    private static final int THREADS = 8;
    private static final int INCREMENTS = 100_000;

    private static long hammer(Counters.Counter counter) throws Exception {
        ConcurrencyHarness.runConcurrently(THREADS, Duration.ofSeconds(30), () -> {
            for (int i = 0; i < INCREMENTS; i++) {
                counter.increment();
            }
        });
        return counter.get();
    }

    /** Repite hasta que el contador pierda alguna suma; devuelve si lo vio. */
    private static boolean losesUpdates(Supplier<Counters.Counter> factory) throws Exception {
        for (int attempt = 0; attempt < 20; attempt++) {
            if (hammer(factory.get()) < (long) THREADS * INCREMENTS) {
                return true;
            }
        }
        return false;
    }

    @Nested
    class Atomicity {

        @Test
        void plainCounterLosesUpdates() throws Exception {
            assumeTrue(Runtime.getRuntime().availableProcessors() > 1, "hace falta más de un núcleo");
            assertThat(losesUpdates(Counters.PlainCounter::new)).isTrue();
        }

        @Test
        void volatileDoesNotMakeIncrementAtomic() throws Exception {
            assumeTrue(Runtime.getRuntime().availableProcessors() > 1, "hace falta más de un núcleo");
            assertThat(losesUpdates(Counters.VolatileCounter::new)).isTrue();
        }

        @Test
        void synchronizedAtomicAndAdderAreExact() throws Exception {
            long expected = (long) THREADS * INCREMENTS;
            assertThat(hammer(new Counters.SynchronizedCounter())).isEqualTo(expected);
            assertThat(hammer(new Counters.AtomicCounter())).isEqualTo(expected);
            assertThat(hammer(new Counters.AdderCounter())).isEqualTo(expected);
        }

        @Test
        void varHandleCasIsExact() throws Exception {
            VarHandles counter = new VarHandles();
            ConcurrencyHarness.runConcurrently(THREADS, Duration.ofSeconds(30), () -> {
                for (int i = 0; i < 10_000; i++) {
                    counter.incrementWithCas();
                    counter.incrementWithGetAndAdd();
                }
            });
            assertThat(counter.readAcquire()).isEqualTo(THREADS * 20_000L);
        }
    }

    @Nested
    class Visibility {

        @Test
        void startAndJoinCreateHappensBefore() throws InterruptedException {
            assertThat(HappensBefore.startAndJoin(21)).isEqualTo(42);
        }

        @Test
        void aVolatileWritePublishesEverythingWrittenBefore() throws InterruptedException {
            assertThat(HappensBefore.volatilePublishes()).isEqualTo("pedido ORD-00000042 listo");
        }

        @Test
        void releaseAndAcquire() {
            VarHandles handle = new VarHandles();
            handle.publish(7);
            assertThat(handle.readAcquire()).isEqualTo(7);
        }
    }

    @Nested
    class Publication {

        @Test
        void doubleCheckedLockingCreatesOnce() throws Exception {
            var lazy = new SafePublication.LazyConfig<>(() -> "config cargada");
            ConcurrencyHarness.runConcurrently(THREADS, Duration.ofSeconds(10), () -> {
                for (int i = 0; i < 1_000; i++) {
                    assertThat(lazy.get()).isEqualTo("config cargada");
                }
            });
            assertThat(lazy.creations()).isEqualTo(1);
        }

        @Test
        void holderIdiomIsLazyAndSafe() {
            assertThat(SafePublication.Catalog.skus()).containsExactly("ELE-0001", "HOG-0002");
        }

        @Test
        void thisEscapingFromTheConstructorIsSeenHalfBuilt() {
            var registry = new SafePublication.EventRegistry();
            new SafePublication.Listener(registry, "pagos");
            assertThat(registry.seen()).containsExactly("listener null"); // ¡el final todavía no se asignaba!
        }
    }

    @Nested
    class Harness {

        @Test
        void failuresInThreadsAreReported() {
            assertThatThrownBy(() -> ConcurrencyHarness.runConcurrently(2, Duration.ofSeconds(5), () -> {
                throw new IllegalStateException("boom");
            })).hasMessage("falló un hilo").hasCauseInstanceOf(IllegalStateException.class);
        }

        @Test
        void hangingThreadsHitTheTimeout() {
            assertThatThrownBy(() -> ConcurrencyHarness.runConcurrently(1, Duration.ofMillis(200), () -> {
                try {
                    Thread.sleep(5_000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            })).isInstanceOf(TimeoutException.class);
        }

        @Test
        void noDeadlocksRightNow() {
            assertThat(ConcurrencyHarness.deadlockedThreads()).isEmpty();
        }
    }
}
