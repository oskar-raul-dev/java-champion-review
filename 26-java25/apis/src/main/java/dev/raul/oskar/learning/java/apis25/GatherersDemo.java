package dev.raul.oskar.learning.java.apis25;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Gatherer;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

/**
 * Stream Gatherers [24] (JEP 485): operaciones intermedias propias, como {@code collect} lo es para las terminales.
 * Antes de 24, "agrupar de a tres", "ventana deslizante" o "deduplicar consecutivos" obligaban a salir del stream o a
 * escribir un {@code Spliterator} (lo que hace el ⚡ de {@code functional} en 21).
 */
public final class GatherersDemo {

    private GatherersDemo() {
    }

    /** Lotes de tamaño fijo: pedidos de 3 en 3 para mandarlos en grupos. */
    public static List<List<String>> batches(List<String> orders, int size) {
        return orders.stream().gather(Gatherers.windowFixed(size)).toList();
    }

    /** Ventana deslizante: promedio móvil de ventas de los últimos 3 días. */
    public static List<Double> movingAverage(List<Integer> dailySales, int window) {
        return dailySales.stream()
                .gather(Gatherers.windowSliding(window))
                .map(w -> w.stream().mapToInt(Integer::intValue).average().orElseThrow())
                .toList();
    }

    /** {@code scan}: el total acumulado, día por día. */
    public static List<Long> runningTotal(List<Integer> dailySales) {
        return dailySales.stream().gather(Gatherers.scan(() -> 0L, (acc, x) -> acc + x)).toList();
    }

    /**
     * {@code mapConcurrent}: aplica una función en hilos virtuales con como mucho {@code maxConcurrency} a la vez, y
     * mantiene el orden de entrada. Es el "fan-out con límite" de la lección {@code loom}, dentro de un stream.
     */
    public static List<String> fetchAll(List<String> skus, int maxConcurrency, Duration latency) {
        return skus.stream().gather(Gatherers.mapConcurrent(maxConcurrency, sku -> {
            try {
                Thread.sleep(latency);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return sku + ":ok";
        })).toList();
    }

    /** Un gatherer propio: quita los elementos consecutivos repetidos (como {@code uniq} de Unix), con estado. */
    public static <T, K> Gatherer<T, ?, T> dedupConsecutiveBy(Function<? super T, ? extends K> key) {
        class State {
            K last;
            boolean seen;
        }
        return Gatherer.<T, State, T>ofSequential(
                State::new,
                (state, element, downstream) -> {
                    K k = key.apply(element);
                    if (state.seen && Objects.equals(k, state.last)) {
                        return true; // repetido: no se emite, pero se sigue
                    }
                    state.seen = true;
                    state.last = k;
                    return downstream.push(element); // false si el de abajo ya no quiere más (corto circuito)
                });
    }

    public static List<String> uniqEvents(Stream<String> events) {
        return events.gather(dedupConsecutiveBy(Function.identity())).toList();
    }
}
