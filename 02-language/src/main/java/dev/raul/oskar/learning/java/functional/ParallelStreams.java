package dev.raul.oskar.learning.java.functional;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;

/**
 * Parallel streams corren en el {@code ForkJoinPool.commonPool()} (paralelismo = núcleos − 1) y en el hilo que llama.
 * Ese pool es compartido por toda la JVM: una tarea bloqueante (E/S, una consulta) en un parallel stream deja sin
 * hilos a todos los demás (EJ-48).
 */
public final class ParallelStreams {

    private ParallelStreams() {
    }

    /** Qué hilos tocaron el trabajo, sin el número del worker. */
    public static Set<String> threadsUsed(int elements) {
        Set<String> names = ConcurrentHashMap.newKeySet();
        IntStream.range(0, elements).parallel().forEach(i -> names.add(Thread.currentThread().getName().replaceAll("\\d+$", "N")));
        return names;
    }

    public static int commonPoolParallelism() {
        return ForkJoinPool.commonPool().getParallelism();
    }

    /**
     * El truco conocido (y no documentado como garantía): un parallel stream lanzado <em>desde</em> una tarea de otro
     * {@code ForkJoinPool} usa ese pool. Sirve para aislar trabajo pesado del pool común.
     */
    public static Set<String> threadsInCustomPool(int elements, int parallelism) throws Exception {
        ForkJoinPool pool = new ForkJoinPool(parallelism);
        try {
            return pool.submit(() -> threadsUsed(elements)).get();
        } finally {
            pool.shutdown();
        }
    }

    /** Un efecto secundario sin sincronizar en un parallel stream pierde actualizaciones (EJ-46). */
    public static int unsafeSum(int elements) {
        int[] sum = {0};
        IntStream.range(0, elements).parallel().forEach(i -> sum[0]++);
        return sum[0];
    }

    /** La versión correcta: una reducción. */
    public static int safeSum(int elements) {
        return IntStream.range(0, elements).parallel().map(i -> 1).sum();
    }
}
