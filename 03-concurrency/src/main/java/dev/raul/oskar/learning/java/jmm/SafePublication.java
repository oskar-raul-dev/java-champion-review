package dev.raul.oskar.learning.java.jmm;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Publicación segura e inicialización perezosa: double-checked locking (roto sin {@code volatile}, correcto con él),
 * el holder idiom, y la fuga de {@code this} desde el constructor.
 */
public final class SafePublication {

    private SafePublication() {
    }

    /** Double-checked locking correcto: sin {@code volatile}, otro hilo podría ver la referencia antes que los campos. */
    public static final class LazyConfig<T> {
        private final Supplier<T> factory;
        private volatile T instance;
        private int creations;

        public LazyConfig(Supplier<T> factory) {
            this.factory = factory;
        }

        public T get() {
            T result = instance;               // una sola lectura volatile en el camino rápido
            if (result == null) {
                synchronized (this) {
                    result = instance;
                    if (result == null) {
                        creations++;
                        instance = result = factory.get();
                    }
                }
            }
            return result;
        }

        public synchronized int creations() {
            return creations;
        }
    }

    /**
     * Holder idiom: la JVM inicializa la clase anidada la primera vez que se usa, una sola vez y con happens-before
     * (JLS §12.4.2). Perezoso, seguro y sin sincronización explícita.
     */
    public static final class Catalog {
        private Catalog() {
        }

        private static final class Holder {
            static final List<String> SKUS = List.of("ELE-0001", "HOG-0002");
        }

        public static List<String> skus() {
            return Holder.SKUS;
        }
    }

    /** Un registro de oyentes al que el constructor de abajo se registra antes de tiempo. */
    public static final class EventRegistry {
        private final List<String> seen = new ArrayList<>();

        void register(Listener listener) {
            seen.add(listener.describe()); // llama al oyente en cuanto se registra
        }

        public List<String> seen() {
            return seen;
        }
    }

    /**
     * Fuga de {@code this}: se registra en el constructor, antes de asignar {@code name}. El registro lo ve a medio
     * construir (aquí en el mismo hilo; con otro hilo, ni siquiera el {@code final} lo protege).
     */
    public static final class Listener {
        private final String name;

        public Listener(EventRegistry registry, String name) {
            registry.register(this);        // ¡this escapa!
            this.name = name;
        }

        String describe() {
            return "listener " + name;
        }
    }
}
