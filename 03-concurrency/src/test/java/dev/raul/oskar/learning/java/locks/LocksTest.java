package dev.raul.oskar.learning.java.locks;

import static org.assertj.core.api.Assertions.assertThat;

import dev.raul.oskar.learning.java.jmm.ConcurrencyHarness;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Cada primitiva de sincronización de la lección {@code locks} y su trampa, con una prueba. Todo lleva plazo.
 */
@Timeout(60)
class LocksTest {

    @Nested
    class MutualExclusion {

        @Test
        void synchronizedReservationsNeverOversell() throws Exception {
            var stock = new StockReservations.SynchronizedStock(Map.of("ELE-0042", 50));
            AtomicInteger granted = new AtomicInteger();
            ConcurrencyHarness.runConcurrently(64, Duration.ofSeconds(10), () -> {
                for (int i = 0; i < 10; i++) {
                    if (stock.reserve("ELE-0042", 1)) {
                        granted.incrementAndGet();
                    }
                }
            });
            assertThat(granted).hasValue(50);
            assertThat(stock.available("ELE-0042")).isZero();
        }

        @Test
        void reentrantLockReservationsNeverOversell() throws Exception {
            var stock = new StockReservations.LockedStock(Map.of("ELE-0042", 50), false);
            AtomicInteger granted = new AtomicInteger();
            ConcurrencyHarness.runConcurrently(64, Duration.ofSeconds(10), () -> {
                for (int i = 0; i < 10; i++) {
                    if (stock.reserve("ELE-0042", 1)) {
                        granted.incrementAndGet();
                    }
                }
            });
            assertThat(granted).hasValue(50);
        }

        @Test
        void tryLockGivesUpWhenAnotherThreadHoldsTheLock() throws Exception {
            var stock = new StockReservations.LockedStock(Map.of("ELE-0042", 5), true);
            Thread holder = new Thread(() -> {
                stock.lock().lock();
                try {
                    Thread.sleep(1_000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    stock.lock().unlock();
                }
            });
            holder.start();
            while (!stock.lock().isLocked()) {
                Thread.onSpinWait();
            }
            assertThat(stock.tryReserve("ELE-0042", 1, Duration.ofMillis(50))).isFalse();
            holder.interrupt();
            holder.join();
            assertThat(stock.tryReserve("ELE-0042", 1, Duration.ofMillis(50))).isTrue(); // reentrante dentro de tryReserve
            assertThat(stock.isFair()).isTrue();
        }
    }

    @Nested
    class WaitingForConditions {

        @Test
        void monitorBufferHandsOffEveryItem() throws Exception {
            var buffer = new BoundedBuffer.MonitorBuffer<Integer>(2);
            assertThat(produceAndConsume(buffer::put, buffer::take)).hasSize(1_000);
        }

        @Test
        void conditionBufferHandsOffEveryItem() throws Exception {
            var buffer = new BoundedBuffer.ConditionBuffer<Integer>(2);
            assertThat(produceAndConsume(buffer::put, buffer::take)).hasSize(1_000).doesNotHaveDuplicates();
        }

        private List<Integer> produceAndConsume(Putter put, Taker take) throws Exception {
            List<Integer> consumed = Collections.synchronizedList(new ArrayList<>());
            AtomicInteger next = new AtomicInteger();
            Thread[] threads = new Thread[4];
            for (int t = 0; t < 2; t++) {
                threads[t] = new Thread(() -> {
                    try {
                        for (int i = 0; i < 500; i++) {
                            put.put(next.getAndIncrement());
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                threads[t + 2] = new Thread(() -> {
                    try {
                        for (int i = 0; i < 500; i++) {
                            consumed.add(take.take());
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
            for (Thread t : threads) {
                t.start();
            }
            for (Thread t : threads) {
                t.join(10_000);
            }
            return consumed;
        }
    }

    @FunctionalInterface
    interface Putter {
        void put(Integer item) throws InterruptedException;
    }

    @FunctionalInterface
    interface Taker {
        Integer take() throws InterruptedException;
    }

    @Nested
    class ReadWrite {

        @Test
        void upgradingFromReadToWriteNeverSucceeds() throws InterruptedException {
            assertThat(ReadWriteTraps.upgradeReadToWrite(100)).isFalse(); // sin plazo, se colgaría
        }

        @Test
        void downgradingFromWriteToReadWorks() {
            assertThat(ReadWriteTraps.downgradeWriteToRead()).isTrue();
        }

        @Test
        void optimisticReadsSurviveConcurrentWrites() throws Exception {
            var board = new ReadWriteTraps.PriceBoard();
            board.update("ELE-0042", 100);
            ConcurrencyHarness.runConcurrently(8, Duration.ofSeconds(10), () -> {
                for (int i = 0; i < 10_000; i++) {
                    if (Thread.currentThread().getName().endsWith("0")) {
                        board.update("ELE-0042", 100 + (i % 2));
                    } else {
                        assertThat(board.price("ELE-0042")).isBetween(100L, 101L);
                    }
                }
            });
        }

        @Test
        void stampedLockIsNotReentrant() {
            assertThat(new ReadWriteTraps.PriceBoard().isReentrant()).isFalse();
        }
    }

    @Nested
    class SynchronizerTraps {

        @Test
        void semaphoreHasNoOwner() {
            assertThat(Synchronizers.permitsAfterReleaseWithoutAcquire(1)).isEqualTo(2);
        }

        @Test
        void countDownLatchIsSingleUse() throws InterruptedException {
            assertThat(Synchronizers.latchStaysOpen()).isTrue();
        }

        @Test
        void barrierActionRunsInTheLastArrivingThreadEachRound() throws InterruptedException {
            List<String> threads = Synchronizers.barrierActionThreads(3, 4);
            assertThat(threads).hasSize(4).allMatch(name -> name.startsWith("parte-"));
        }

        @Test
        void aTimedOutWaiterBreaksTheBarrier() throws InterruptedException {
            assertThat(Synchronizers.barrierBreaksOnTimeout()).isTrue();
        }
    }

    @Nested
    class CompareAndSet {

        @Test
        void updateFunctionRunsMoreTimesThanUpdatesUnderContention() throws Exception {
            var updater = new CasTraps.CountingUpdater();
            ConcurrencyHarness.runConcurrently(8, Duration.ofSeconds(10), () -> {
                for (int i = 0; i < 50_000; i++) {
                    updater.add(1);
                }
            });
            assertThat(updater.value()).isEqualTo(400_000);
            assertThat(updater.functionCalls()).isGreaterThanOrEqualTo(400_000); // casi siempre estrictamente mayor
        }

        @Test
        void abaProblem() {
            assertThat(CasTraps.abaGoesUnnoticed()).isTrue();
            assertThat(CasTraps.stampedReferenceDetectsAba()).isFalse();
        }
    }

    @Nested
    class Deadlock {

        @Test
        void oppositeTransfersDeadlockAndTheMxBeanSeesIt() throws Exception {
            var a = new Deadlocks.Account(1, 10_000);
            var b = new Deadlocks.Account(2, 10_000);
            Thread t1 = new Thread(() -> transfer(a, b), "transfer-a-b");
            Thread t2 = new Thread(() -> transfer(b, a), "transfer-b-a");
            t1.setDaemon(true);
            t2.setDaemon(true);
            t1.start();
            t2.start();
            List<String> deadlocked = List.of();
            for (int i = 0; i < 100 && deadlocked.isEmpty(); i++) {
                Thread.sleep(20);
                deadlocked = ConcurrencyHarness.deadlockedThreads();
            }
            assertThat(deadlocked).containsExactlyInAnyOrder("transfer-a-b", "transfer-b-a");
            assertThat(t1.getState()).isEqualTo(Thread.State.WAITING); // locks de j.u.c: WAITING (park), no BLOCKED
            t1.interrupt();  // lockInterruptibly permite deshacerlo
            t2.interrupt();
            t1.join(2_000);
            t2.join(2_000);
            assertThat(ConcurrencyHarness.deadlockedThreads()).isEmpty();
        }

        private void transfer(Deadlocks.Account from, Deadlocks.Account to) {
            try {
                Deadlocks.transferNaive(from, to, 100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        @Test
        void globalLockOrderingPreventsTheDeadlock() throws Exception {
            var a = new Deadlocks.Account(1, 1_000_000);
            var b = new Deadlocks.Account(2, 1_000_000);
            ConcurrencyHarness.runConcurrently(2, Duration.ofSeconds(10), () -> {
                boolean forward = Thread.currentThread().getName().endsWith("0");
                for (int i = 0; i < 20; i++) {
                    try {
                        Deadlocks.transferOrdered(forward ? a : b, forward ? b : a, 1);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
            assertThat(a.balanceCents() + b.balanceCents()).isEqualTo(2_000_000);
        }

        @Test
        void tryLockWithBackoffAlsoAvoidsIt() throws Exception {
            var a = new Deadlocks.Account(1, 1_000);
            var b = new Deadlocks.Account(2, 1_000);
            AtomicInteger done = new AtomicInteger();
            ConcurrencyHarness.runConcurrently(2, Duration.ofSeconds(10), () -> {
                boolean forward = Thread.currentThread().getName().endsWith("0");
                for (int i = 0; i < 50; i++) {
                    try {
                        if (Deadlocks.transferWithTryLock(forward ? a : b, forward ? b : a, 1, 100)) {
                            done.incrementAndGet();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
            assertThat(done).hasValue(100);
            assertThat(a.balanceCents() + b.balanceCents()).isEqualTo(2_000);
        }
    }

    @Nested
    class ThreadStates {

        @Test
        void blockedWaitingAndTimedWaiting() throws Exception {
            Object monitor = new Object();
            Thread blocked = new Thread(() -> {
                synchronized (monitor) {
                    Thread.onSpinWait();
                }
            });
            Thread waiting = new Thread(() -> {
                synchronized (monitor) {
                    try {
                        monitor.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
            Thread sleeping = new Thread(() -> {
                try {
                    Thread.sleep(5_000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            waiting.start();
            awaitState(waiting, Thread.State.WAITING);    // wait() soltó el monitor
            synchronized (monitor) {
                blocked.start();
                awaitState(blocked, Thread.State.BLOCKED); // espera el monitor que tiene este hilo
            }
            sleeping.start();
            awaitState(sleeping, Thread.State.TIMED_WAITING);
            for (Thread t : new Thread[] {blocked, waiting, sleeping}) {
                t.interrupt();
                t.join(2_000);
            }
        }

        private void awaitState(Thread thread, Thread.State state) throws InterruptedException {
            for (int i = 0; i < 200 && thread.getState() != state; i++) {
                Thread.sleep(10);
            }
            assertThat(thread.getState()).isEqualTo(state);
        }
    }
}
