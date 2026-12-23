package dev.raul.oskar.learning.java.resilience;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Cache-aside con dos plazos: {@code fresh} (dentro de él se devuelve sin llamar) y {@code staleIfError} (si el
 * proveedor falla, se devuelve el valor viejo en lugar del error). Es una decisión de negocio: mostrar un precio de
 * hace 10 minutos o una página de error. La caché es local: con varias réplicas, cada una tiene su copia y pueden
 * mostrar precios distintos (la pregunta 🎤 de la lección).
 */
public final class StaleCache<K, V> {

    private record Entry<V>(V value, Instant storedAt) {
    }

    private final Map<K, Entry<V>> entries = new ConcurrentHashMap<>();
    private final Function<K, V> loader;
    private final Duration fresh;
    private final Duration staleIfError;
    private final Clock clock;

    public StaleCache(Function<K, V> loader, Duration fresh, Duration staleIfError, Clock clock) {
        this.loader = loader;
        this.fresh = fresh;
        this.staleIfError = staleIfError;
        this.clock = clock;
    }

    public V get(K key) {
        Instant now = clock.instant();
        Entry<V> cached = entries.get(key);
        if (cached != null && now.isBefore(cached.storedAt().plus(fresh))) {
            return cached.value(); // fresco
        }
        try {
            V value = loader.apply(key);
            entries.put(key, new Entry<>(value, now));
            return value;
        } catch (RuntimeException e) {
            if (cached != null && now.isBefore(cached.storedAt().plus(staleIfError))) {
                return cached.value(); // viejo, pero mejor que un error
            }
            throw e;
        }
    }
}
