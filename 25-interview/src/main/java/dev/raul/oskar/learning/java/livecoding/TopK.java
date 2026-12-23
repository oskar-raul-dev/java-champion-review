package dev.raul.oskar.learning.java.livecoding;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Top-k con un heap de tamaño k: O(n log k) en lugar de ordenar todo (O(n log n)). El heap es de <em>mínimos</em>:
 * en la cima está el peor de los k mejores, el que sale cuando llega uno mejor.
 */
public final class TopK {

    private TopK() {
    }

    /** Las k palabras más frecuentes; en empate, la primera alfabéticamente. */
    public static List<String> mostFrequent(List<String> words, int k) {
        if (k <= 0) {
            return List.of();
        }
        Map<String, Integer> counts = new HashMap<>();
        for (String w : words) {
            counts.merge(w, 1, Integer::sum);
        }
        // "Mejor" = más frecuente y, en empate, alfabéticamente menor; el heap guarda al peor arriba
        Comparator<Map.Entry<String, Integer>> better = Map.Entry.<String, Integer>comparingByValue()
                .thenComparing(Map.Entry.<String, Integer>comparingByKey().reversed());
        PriorityQueue<Map.Entry<String, Integer>> heap = new PriorityQueue<>(better);
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            heap.offer(e);
            if (heap.size() > k) {
                heap.poll(); // sale el peor
            }
        }
        List<String> result = new ArrayList<>(heap.size());
        while (!heap.isEmpty()) {
            result.add(heap.poll().getKey());
        }
        return result.reversed(); // [21] SequencedCollection: del mejor al peor
    }
}
