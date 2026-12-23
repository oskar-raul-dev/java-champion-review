package dev.raul.oskar.learning.java.concurrency25;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.concurrency25.StructuredCheckout.FakeService;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.StructuredTaskScope;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(60)
@SuppressWarnings("preview")
class Concurrency25Test {

    @Nested
    class ScopedValues {

        @Test
        void aValueExistsOnlyInsideTheBlockThatBindsIt() throws Exception {
            String line = RequestContext.handle("REQ-7", "ana", () -> RequestContext.logLine("pagando"));
            assertThat(line).isEqualTo("[REQ-7] pagando");
            assertThat(RequestContext.currentRequestOrThrow()).isEqualTo("no ligado");
            assertThat(RequestContext.logLine("sin contexto")).isEqualTo("[sin-petición] sin contexto");
        }

        @Test
        void rebindingIsLocalToTheInnerBlock() throws Exception {
            assertThat(RequestContext.nested()).isEqualTo("interna/externa");
        }

        @Test
        void concurrentRequestsDoNotSeeEachOther() throws Exception {
            try (var executor = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
                var futures = java.util.stream.IntStream.range(0, 1_000)
                        .mapToObj(i -> executor.submit(() -> RequestContext.handle("REQ-" + i, "c" + i, () -> {
                            Thread.sleep(1);
                            return RequestContext.REQUEST_ID.get();
                        })))
                        .toList();
                for (int i = 0; i < futures.size(); i++) {
                    assertThat(futures.get(i).get()).isEqualTo("REQ-" + i);
                }
            }
        }

        @Test
        void subtasksInheritTheBindings() throws Exception {
            assertThat(StructuredCheckout.requestIdsSeenBySubtasks()).containsExactly("REQ-42", "REQ-42", "REQ-42");
        }
    }

    @Nested
    class StructuredConcurrency {

        @Test
        void theThreeCallsRunInParallel() throws InterruptedException {
            var service = new FakeService(Duration.ofMillis(200), false);
            long start = System.nanoTime();
            var quote = StructuredCheckout.quote(service, service, service);
            assertThat(quote).isEqualTo(new StructuredCheckout.Quote(12_000, 7, 9_900));
            assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofMillis(500)); // no 600
        }

        @Test
        void oneFailureCancelsTheSiblings() {
            var slow = new FakeService(Duration.ofSeconds(2), false);
            var failing = new FakeService(Duration.ofMillis(50), true);
            long start = System.nanoTime();
            assertThatThrownBy(() -> StructuredCheckout.quote(slow, failing, slow))
                    .isInstanceOf(StructuredTaskScope.FailedException.class)
                    .hasCauseInstanceOf(IllegalStateException.class);
            assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(1)); // no esperó 2 s
            assertThat(slow.completed()).isZero(); // las lentas se interrumpieron
        }

        @Test
        void completableFuturesLetTheSiblingsRunToTheEnd() {
            var slow = new FakeService(Duration.ofMillis(500), false);
            var failing = new FakeService(Duration.ofMillis(50), true);
            assertThatThrownBy(() -> StructuredCheckout.quoteWithFutures(slow, failing, slow))
                    .isInstanceOf(CompletionException.class);
            assertThat(slow.completed()).isEqualTo(2); // siguieron trabajando para nada
        }

        @Test
        void theFastestHealthyReplicaWins() throws InterruptedException {
            var down = new FakeService(Duration.ofMillis(10), true);
            var fast = new FakeService(Duration.ofMillis(100), false);
            var slow = new FakeService(Duration.ofSeconds(2), false);
            long start = System.nanoTime();
            assertThat(StructuredCheckout.fastestReplica(List.of(down, fast, slow))).isEqualTo(12_000);
            assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(1));
            assertThat(slow.completed()).isZero(); // cancelada al ganar la rápida
        }
    }

    @Nested
    class Pinning {

        @Test
        void synchronizedNoLongerPinsVirtualThreads() {
            Duration d = PinningGone.sleepInsideSynchronized(200, Duration.ofMillis(20));
            int carriers = Runtime.getRuntime().availableProcessors();
            assertThat(d).isLessThan(Duration.ofMillis(200L * 20 / carriers / 2)); // en 21 sería mayor que esto
        }
    }
}
