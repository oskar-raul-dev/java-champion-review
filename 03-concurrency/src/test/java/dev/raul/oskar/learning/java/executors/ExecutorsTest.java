package dev.raul.oskar.learning.java.executors;

import static org.assertj.core.api.Assertions.assertThat;

import dev.raul.oskar.learning.java.jmm.ConcurrencyHarness;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Cada comportamiento de los pools y de {@code CompletableFuture} de la lección {@code executors}, con una prueba.
 */
@Timeout(60)
class ExecutorsTest {

    private final ExecutorService io = Executors.newFixedThreadPool(20, Pools.namedThreadFactory("io"));

    @AfterEach
    void closePool() {
        io.close();
    }

    @Nested
    class Growth {

        @Test
        void coreThenQueueThenMaxThenReject() throws InterruptedException {
            assertThat(PoolGrowth.trace(2, 4, 2, 7)).containsExactly(
                    new PoolGrowth.Step(1, 1, 0, false),
                    new PoolGrowth.Step(2, 2, 0, false),   // hasta core
                    new PoolGrowth.Step(3, 2, 1, false),   // luego la cola
                    new PoolGrowth.Step(4, 2, 2, false),
                    new PoolGrowth.Step(5, 3, 2, false),   // cola llena: hilos hasta max
                    new PoolGrowth.Step(6, 4, 2, false),
                    new PoolGrowth.Step(7, 4, 2, true));   // todo lleno: rechazo
        }

        @Test
        void unboundedQueueNeverGrowsPastCore() throws InterruptedException {
            assertThat(PoolGrowth.trace(2, 4, -1, 100).getLast()).isEqualTo(new PoolGrowth.Step(100, 2, 98, false));
        }

        @Test
        void callerRunsPolicyPushesBackOnTheProducer() throws InterruptedException {
            List<String> threads = PoolGrowth.callerRunsThreads(10);
            assertThat(threads).hasSize(10).contains("worker-1");
            assertThat(threads).anyMatch(name -> !name.startsWith("worker-")); // el hilo que envía ejecutó alguna
        }
    }

    @Nested
    class Lifecycle {

        @Test
        void executorServiceIsAutoCloseable() throws Exception {
            assertThat(Pools.squaresWithTryWithResources(List.of(1, 2, 3, 4))).containsExactly(1, 4, 9, 16);
        }

        @Test
        void submitKeepsTheExceptionInsideTheFuture() throws InterruptedException {
            assertThat(Pools.submitHidesTheException()).isEqualTo("en el get(): falló el cobro");
        }

        @Test
        void subtasksInTheSamePoolStarveButItIsNotADeadlock() throws Exception {
            assertThat(Pools.starvesWithSubtasksInTheSamePool(Duration.ofMillis(300))).isTrue();
            assertThat(ConcurrencyHarness.deadlockedThreads()).isEmpty();
        }

        @Test
        void aFailingPeriodicTaskStopsForever() throws Exception {
            assertThat(Pools.periodicRunsBeforeSilentDeath()).isEqualTo(3);
        }

        @Test
        void gracefulShutdownReturnsTheTasksThatNeverStarted() throws InterruptedException {
            ExecutorService single = Executors.newSingleThreadExecutor();
            single.execute(() -> PoolGrowth.sleepQuietly(2_000));
            single.execute(() -> { });
            single.execute(() -> { });
            List<Runnable> pending = Pools.shutdownGracefully(single, Duration.ofMillis(100));
            assertThat(pending).hasSize(2);
            assertThat(single.isShutdown()).isTrue();
        }
    }

    @Nested
    class Completable {

        @Test
        void supplyAsyncWithoutExecutorUsesTheCommonPool() {
            assertThat(Futures.defaultExecutorThread()).startsWith("ForkJoinPool.commonPool-worker-");
        }

        @Test
        void asyncStagesRunInTheGivenExecutor() {
            List<String> threads = Futures.stageThreads(io);
            assertThat(threads.get(0)).startsWith("io-");
            assertThat(threads.get(2)).startsWith("io-");
            // threads.get(1) (thenApply) corre en el hilo que completó la etapa o en el que llamó: no se afirma cuál.
        }

        @Test
        void fanOutTakesAboutOneDelayNotTheSum() {
            long start = System.nanoTime();
            var prices = Futures.pricesInParallel(List.of("A", "B", "C", "D", "E", "F", "G", "H", "I", "J"), 200, io);
            long elapsedMillis = (System.nanoTime() - start) / 1_000_000;
            assertThat(prices).hasSize(10);
            assertThat(elapsedMillis).isLessThan(1_500); // en serie serían 2 000 ms
        }

        @Test
        void timeouts() {
            assertThat(Futures.chargeWithFallback(Duration.ofMillis(500), Duration.ofMillis(50), io))
                    .isEqualTo("pendiente de confirmar");
            assertThat(Futures.chargeOrFail(Duration.ofMillis(500), Duration.ofMillis(50), io))
                    .isEqualTo("rechazado: TimeoutException");
            assertThat(Futures.chargeOrFail(Duration.ofMillis(10), Duration.ofSeconds(5), io)).isEqualTo("aprobado");
        }

        @Test
        void failuresStayHiddenUntilSomeoneLooks() {
            assertThat(Futures.failureIsSilentUntilSomeoneLooks()).isTrue();
        }
    }

    @Nested
    class PoolSizing {

        @Test
        void littlesLaw() {
            assertThat(Sizing.littlesLaw(200, 0.05)).isEqualTo(10); // 200 pagos/s × 50 ms = 10 en vuelo
        }

        @Test
        void ioBoundPoolsAreBiggerButCappedByTheDownstream() {
            assertThat(Sizing.ioBoundPoolSize(8, 80, 20, 1_000)).isEqualTo(40);
            assertThat(Sizing.ioBoundPoolSize(8, 80, 20, 30)).isEqualTo(30);
            assertThat(Sizing.ioBoundPoolSize(8, 0, 20, 1_000)).isEqualTo(8); // CPU: los núcleos
        }

        @Test
        void availableCoresIsWhatTheJvmSees() {
            assertThat(Sizing.availableCores()).isPositive();
        }
    }
}
