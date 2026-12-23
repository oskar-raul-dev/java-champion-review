package dev.raul.oskar.learning.java.concurrentcollections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.jmm.ConcurrencyHarness;
import java.math.BigInteger;
import java.time.Duration;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(60)
class ConcurrentCollectionsTest {

    private static final int THREADS = 8;
    private static final int PER_THREAD = 2_000;
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    @Nested
    class CheckThenActIsNotAtomic {

        @Test
        void getThenPutLosesUpdatesEvenOnAConcurrentMap() throws Exception {
            boolean lost = false;
            for (int round = 0; round < 20 && !lost; round++) {
                Map<String, Long> counts = new ConcurrentHashMap<>();
                ConcurrencyHarness.runConcurrently(THREADS, TIMEOUT, () -> {
                    for (int i = 0; i < PER_THREAD; i++) {
                        WordCounts.incrementBroken(counts, "CAF-0001");
                    }
                });
                lost = counts.get("CAF-0001") < THREADS * PER_THREAD;
            }
            assertThat(lost).isTrue();
        }

        @Test
        void mergeComputeAndLongAdderCountEverything() throws Exception {
            var merged = new ConcurrentHashMap<String, Long>();
            var computed = new ConcurrentHashMap<String, Long>();
            var adders = new ConcurrentHashMap<String, LongAdder>();
            ConcurrencyHarness.runConcurrently(THREADS, TIMEOUT, () -> {
                for (int i = 0; i < PER_THREAD; i++) {
                    String sku = i % 2 == 0 ? "CAF-0001" : "TAZ-0001";
                    WordCounts.incrementMerge(merged, sku);
                    WordCounts.incrementCompute(computed, sku);
                    WordCounts.incrementAdder(adders, sku);
                }
            });
            long expected = (long) THREADS * PER_THREAD / 2;
            assertThat(merged).containsEntry("CAF-0001", expected).containsEntry("TAZ-0001", expected);
            assertThat(computed).isEqualTo(merged);
            assertThat(adders.get("CAF-0001").sum()).isEqualTo(expected);
        }
    }

    @Nested
    class ComputeRules {

        @Test
        void recursiveComputeIfAbsentFailsFast() {
            assertThatThrownBy(() -> ComputeTraps.fibonacciMemo(ComputeTraps.concurrentMemo(), 30))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Recursive update");
            assertThatThrownBy(() -> ComputeTraps.fibonacciMemo(ComputeTraps.plainMemo(), 30))
                    .isInstanceOf(ConcurrentModificationException.class); // HashMap también lo detecta desde 9
        }

        @Test
        void computingOutsideAndStoringAfterwardsWorks() {
            assertThat(ComputeTraps.fibonacciSafe(ComputeTraps.concurrentMemo(), 90))
                    .isEqualTo(new BigInteger("2880067194370816120"));
        }

        @Test
        void aConcurrentHashMapRejectsNulls() {
            assertThatNullPointerException().isThrownBy(() -> Iteration.putNull(new ConcurrentHashMap<>()));
            Map<String, String> plain = new java.util.HashMap<>();
            Iteration.putNull(plain);
            assertThat(plain.get("CAF-0001")).isNull();
            assertThat(plain.containsKey("CAF-0001")).isTrue(); // en un HashMap, null puede ser "está con null"
        }

        @Test
        void mappingCountIsTheLongVersionOfSize() {
            var map = new ConcurrentHashMap<Integer, Integer>();
            for (int i = 0; i < 1_000; i++) {
                map.put(i, i);
            }
            assertThat(map.mappingCount()).isEqualTo(1_000L).isEqualTo(map.size());
        }
    }

    @Nested
    class IteratingWhileWriting {

        @Test
        void aSynchronizedListFailsFastUnlessYouLockIt() throws InterruptedException {
            Throwable unlocked = null;
            for (int round = 0; round < 10 && unlocked == null; round++) {
                unlocked = Iteration.iterateWhileWriting(Iteration.synchronizedList(), false);
            }
            assertThat(unlocked).isInstanceOf(ConcurrentModificationException.class);
            assertThat(Iteration.iterateWhileWriting(Iteration.synchronizedList(), true)).isNull();
        }

        @Test
        void copyOnWriteIteratesASnapshot() {
            var list = new CopyOnWriteArrayList<>(List.of("CAF-0001", "TAZ-0001"));
            assertThat(Iteration.snapshotSize(list)).isEqualTo(2);       // la foto no ve lo agregado
            assertThat(list).hasSize(4);                                   // pero la lista sí cambió
        }
    }

    @Nested
    class TheCatalog {

        @Test
        void aBoundedQueueSaysNoWhenItIsFull() {
            assertThat(Queues.offerToBoundedQueue(3, 5)).containsExactly(true, true, true, false, false);
        }

        @Test
        void aSynchronousQueueHasNoRoom() throws InterruptedException {
            assertThat(Queues.handoffWithoutConsumer(Duration.ofMillis(50))).isFalse();
        }

        @Test
        void priorityOverArrivalOrder() {
            assertThat(Queues.drainByPriority(List.of(new Queues.Job("normal", 1), new Queues.Job("urgente", 9),
                    new Queues.Job("media", 5)))).containsExactly("urgente", "media", "normal");
        }

        @Test
        void aDelayQueueReleasesOnlyWhatIsDue() throws InterruptedException {
            var retries = Queues.retries();
            retries.put(Queues.Retry.in("PAY-2", Duration.ofMillis(300)));
            retries.put(Queues.Retry.in("PAY-1", Duration.ZERO));
            assertThat(retries.poll()).extracting(Queues.Retry::paymentId).isEqualTo("PAY-1");
            assertThat(retries.poll()).isNull(); // PAY-2 todavía no vence
            assertThat(retries.poll(2, TimeUnit.SECONDS)).extracting(Queues.Retry::paymentId).isEqualTo("PAY-2");
        }

        @Test
        void aSkipListMapAnswersRangeQueries() throws Exception {
            var orders = Queues.ordersByTime();
            ConcurrencyHarness.runConcurrently(THREADS, TIMEOUT, () -> {
                for (int i = 0; i < 100; i++) {
                    long t = Thread.currentThread().threadId() * 1_000 + i;
                    orders.put(t, "pedido-" + t);
                }
            });
            assertThat(orders).hasSize(THREADS * 100);
            assertThat(orders.firstKey()).isLessThan(orders.lastKey());
            long middle = orders.firstKey() + (orders.lastKey() - orders.firstKey()) / 2;
            assertThat(List.copyOf(orders.headMap(middle).keySet())).allMatch(k -> k < middle).isSorted();
        }
    }
}
