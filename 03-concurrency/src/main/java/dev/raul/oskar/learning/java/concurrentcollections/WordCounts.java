package dev.raul.oskar.learning.java.concurrentcollections;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.LockSupport;

/**
 * Contar ventas por SKU desde varios hilos. Un mapa concurrente hace atómica <em>cada</em> operación, no la
 * secuencia: {@code get} seguido de {@code put} es check-then-act y pierde incrementos aunque el mapa sea un
 * {@link ConcurrentHashMap}. Las operaciones compuestas atómicas ({@code merge}, {@code compute}) o un
 * {@link LongAdder} por clave sí cuentan bien.
 */
public final class WordCounts {

    private WordCounts() {
    }

    /** El error: leer, sumar en Java y escribir; dos hilos leen 5 y los dos escriben 6. */
    public static void incrementBroken(Map<String, Long> counts, String sku) {
        Long current = counts.get(sku);
        LockSupport.parkNanos(1_000); // ensancha la ventana entre leer y escribir
        counts.put(sku, current == null ? 1 : current + 1);
    }

    /** {@code merge} es atómico en {@code ConcurrentHashMap}: lee, combina y escribe con el bin bloqueado. */
    public static void incrementMerge(ConcurrentHashMap<String, Long> counts, String sku) {
        counts.merge(sku, 1L, Long::sum);
    }

    /** {@code compute}: lo mismo, con una función que ve el valor actual (o {@code null}). */
    public static void incrementCompute(ConcurrentHashMap<String, Long> counts, String sku) {
        counts.compute(sku, (k, v) -> v == null ? 1 : v + 1);
    }

    /**
     * {@code computeIfAbsent} crea el contador una vez y {@link LongAdder} reparte la contención entre celdas: el
     * más rápido con muchos hilos sobre pocas claves.
     */
    public static void incrementAdder(ConcurrentHashMap<String, LongAdder> counts, String sku) {
        counts.computeIfAbsent(sku, k -> new LongAdder()).increment();
    }
}
