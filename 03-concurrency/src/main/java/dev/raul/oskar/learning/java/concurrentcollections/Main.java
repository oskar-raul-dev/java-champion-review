package dev.raul.oskar.learning.java.concurrentcollections;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Recorrido de la lección {@code concurrentcollections}: el mismo conteo, roto y bien hecho, con 8 hilos. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Map<String, Long> broken = new ConcurrentHashMap<>();
        ConcurrentHashMap<String, Long> merged = new ConcurrentHashMap<>();
        Thread[] threads = new Thread[8];
        for (int t = 0; t < threads.length; t++) {
            threads[t] = new Thread(() -> {
                for (int i = 0; i < 2_000; i++) {
                    WordCounts.incrementBroken(broken, "CAF-0001");
                    WordCounts.incrementMerge(merged, "CAF-0001");
                }
            });
            threads[t].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        System.out.println("16,000 ventas; get + put contó " + broken.get("CAF-0001") + ", merge contó " + merged.get("CAF-0001"));
        try {
            ComputeTraps.fibonacciMemo(ComputeTraps.concurrentMemo(), 30);
        } catch (IllegalStateException e) {
            System.out.println("computeIfAbsent recursivo: " + e.getMessage());
        }
    }
}
