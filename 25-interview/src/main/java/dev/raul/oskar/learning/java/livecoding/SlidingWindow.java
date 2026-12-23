package dev.raul.oskar.learning.java.livecoding;

import java.util.HashMap;
import java.util.Map;

/**
 * Ventana deslizante: en lugar de recalcular cada ventana desde cero (O(n·k)), se suma lo que entra y se resta lo que
 * sale (O(n)). El ring buffer es la misma idea con memoria fija: los últimos N valores de un stream infinito.
 */
public final class SlidingWindow {

    private SlidingWindow() {
    }

    /** La suma máxima de {@code k} elementos consecutivos. */
    public static long maxSumOfWindow(int[] values, int k) {
        if (k <= 0 || k > values.length) {
            throw new IllegalArgumentException("ventana inválida: " + k + " para " + values.length + " elementos");
        }
        long window = 0;
        for (int i = 0; i < k; i++) {
            window += values[i];
        }
        long best = window;
        for (int i = k; i < values.length; i++) {
            window += values[i] - values[i - k]; // entra uno, sale otro
            best = Math.max(best, window);
        }
        return best;
    }

    /** El largo de la subcadena más larga sin caracteres repetidos (por code point, no por {@code char}). */
    public static int longestWithoutRepeats(String text) {
        int[] cps = text.codePoints().toArray();
        Map<Integer, Integer> lastSeen = new HashMap<>();
        int start = 0;
        int best = 0;
        for (int i = 0; i < cps.length; i++) {
            Integer previous = lastSeen.put(cps[i], i);
            if (previous != null && previous >= start) {
                start = previous + 1; // la ventana salta justo después de la repetición
            }
            best = Math.max(best, i - start + 1);
        }
        return best;
    }

    /** Promedio móvil de los últimos N valores, con memoria fija: un arreglo circular y la suma corriente. */
    public static final class MovingAverage {
        private final long[] ring;
        private int next;
        private int size;
        private long sum;

        public MovingAverage(int capacity) {
            if (capacity <= 0) {
                throw new IllegalArgumentException("capacidad inválida: " + capacity);
            }
            this.ring = new long[capacity];
        }

        public double add(long value) {
            if (size == ring.length) {
                sum -= ring[next]; // sale el más viejo
            } else {
                size++;
            }
            ring[next] = value;
            sum += value;
            next = (next + 1) % ring.length;
            return (double) sum / size;
        }
    }
}
