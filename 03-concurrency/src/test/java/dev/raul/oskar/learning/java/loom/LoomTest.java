package dev.raul.oskar.learning.java.loom;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Hilos virtuales, pinning y el límite de concurrencia de la lección {@code loom}, con pruebas. Las medidas de
 * tiempo usan márgenes amplios: comparan órdenes de magnitud, no milisegundos.
 */
@Timeout(60)
class LoomTest {

    @Nested
    class Basics {

        @Test
        void aVirtualThreadRunsOnACarrierOfItsOwnForkJoinPool() throws InterruptedException {
            assertThat(VirtualThreads.describe())
                    .startsWith("VirtualThread[#")
                    .contains(",pedido-42]")
                    .contains("@ForkJoinPool-");
            assertThat(VirtualThreads.isVirtual()).isTrue();
        }

        @Test
        void tenThousandSleepingTasksTakeAboutOneSleep() {
            Duration elapsed = VirtualThreads.manySleepingTasks(10_000, Duration.ofMillis(100));
            assertThat(elapsed).isLessThan(Duration.ofSeconds(3)); // en serie serían 1 000 s; con 200 hilos, ~5 s
        }

        @Test
        void aPlatformPoolIsLimitedByItsSize() {
            Duration elapsed = VirtualThreads.manySleepingTasksOnPlatformPool(400, Duration.ofMillis(50), 20);
            assertThat(elapsed).isGreaterThanOrEqualTo(Duration.ofMillis(900)); // 20 rondas de 50 ms
        }

        @Test
        void threadMxBeanDoesNotCountVirtualThreads() throws InterruptedException {
            int[] counts = VirtualThreads.mxBeanCountWhileVirtualThreadsAreAlive(2_000);
            assertThat(counts[1]).isLessThan(counts[0] + 100); // 2 000 vivos y el conteo casi no se mueve
        }
    }

    @Nested
    class PinningInJava21 {

        @Test
        void sleepingInsideSynchronizedPinsTheCarrier() {
            int carriers = Runtime.getRuntime().availableProcessors();
            Duration pinned = Pinning.sleepInsideSynchronized(200, Duration.ofMillis(20));
            Duration unpinned = Pinning.sleepInsideReentrantLock(200, Duration.ofMillis(20));
            // Con pinning: ~200 × 20 ms / carriers. Sin pinning: poco más de 20 ms.
            if (Runtime.version().feature() >= 24) {
                // JEP 491 (Java 24): synchronized ya no fija el carrier; con JDK 25 se ve el arreglo
                assertThat(pinned).isLessThan(Duration.ofMillis(200L * 20 / carriers / 2));
                return;
            }
            assertThat(pinned).isGreaterThanOrEqualTo(Duration.ofMillis(200L * 20 / carriers / 2));
            assertThat(pinned).isGreaterThan(unpinned.multipliedBy(3));
        }
    }

    @Nested
    class Limits {

        @Test
        void withoutASemaphoreTheGatewaySeesEveryCallAtOnce() {
            assertThat(ConcurrencyLimit.unlimited(1_000, Duration.ofMillis(50))).isGreaterThan(500);
        }

        @Test
        void aSemaphoreIsTheRealLimit() {
            assertThat(ConcurrencyLimit.limited(1_000, Duration.ofMillis(5), 10)).isEqualTo(10);
        }
    }
}
