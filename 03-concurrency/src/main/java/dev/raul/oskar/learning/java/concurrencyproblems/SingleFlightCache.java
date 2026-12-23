package dev.raul.oskar.learning.java.concurrencyproblems;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/**
 * Caché <em>single-flight</em> contra la estampida: cuando una entrada vence y mil peticiones llegan a la vez, solo una
 * va a la base y las demás esperan su resultado. Se guarda el {@code CompletableFuture}, no el valor; si la carga
 * falla, el futuro se quita para que el siguiente reintente.
 */
public final class SingleFlightCache<K, V> {

    private final ConcurrentMap<K, CompletableFuture<V>> inFlight = new ConcurrentHashMap<>();
    private final Function<K, V> loader;
    private final AtomicInteger loads = new AtomicInteger();

    public SingleFlightCache(Function<K, V> loader) {
        this.loader = loader;
    }

    public V get(K key) {
        CompletableFuture<V> created = new CompletableFuture<>();
        CompletableFuture<V> existing = inFlight.putIfAbsent(key, created);
        if (existing != null) {
            return existing.join(); // otro hilo ya está cargando: esperar su resultado
        }
        try {
            loads.incrementAndGet();
            V value = loader.apply(key);
            created.complete(value);
            return value;
        } catch (RuntimeException e) {
            inFlight.remove(key, created); // no cachear el error: el siguiente reintenta
            created.completeExceptionally(e);
            throw e;
        }
    }

    public int loads() {
        return loads.get();
    }
}
