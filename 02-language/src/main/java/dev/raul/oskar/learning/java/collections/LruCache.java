package dev.raul.oskar.learning.java.collections;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Una caché LRU en diez líneas: {@code LinkedHashMap} en <em>modo de acceso</em> ({@code accessOrder = true}) mueve
 * cada entrada leída al final, y {@code removeEldestEntry} saca la primera (la menos usada) al pasarse de capacidad.
 * No es segura entre hilos.
 */
public final class LruCache<K, V> extends LinkedHashMap<K, V> {

    private static final long serialVersionUID = 1L;
    private final int capacity;

    public LruCache(int capacity) {
        super(16, 0.75f, true);
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacidad no positiva: " + capacity);
        }
        this.capacity = capacity;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}
