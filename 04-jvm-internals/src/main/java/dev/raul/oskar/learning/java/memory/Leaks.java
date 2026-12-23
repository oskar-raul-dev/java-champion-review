package dev.raul.oskar.learning.java.memory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Catálogo de fugas de memoria: objetos que ya no sirven pero siguen alcanzables desde una raíz (un campo estático,
 * un hilo vivo), así que el GC no puede recogerlos. La memoria sube despacio y la vieja nunca baja tras un GC
 * completo.
 */
public final class Leaks {

    private Leaks() {
    }

    /** Fuga 1: un mapa estático que se llena y nunca se vacía (la "caché" sin expulsión). */
    public static final class StaticCache {
        static final Map<String, byte[]> CACHE = new HashMap<>();

        public static void remember(String orderId) {
            CACHE.put(orderId, new byte[1024]);
        }

        public static int size() {
            return CACHE.size();
        }

        public static void clear() {
            CACHE.clear();
        }
    }

    /** Fuga 2: oyentes que se registran y nunca se quitan; cada uno retiene a su pantalla. */
    public static final class EventBus {
        private final List<Consumer<String>> listeners = new ArrayList<>();

        public void register(Consumer<String> listener) {
            listeners.add(listener);
        }

        public void unregister(Consumer<String> listener) {
            listeners.remove(listener);
        }

        public int listenerCount() {
            return listeners.size();
        }
    }

    /** Una pantalla que se suscribe al bus; si nadie la desuscribe, el bus la mantiene viva. */
    public static final class OrderScreen {
        final byte[] widgets = new byte[10_000];
        private final Consumer<String> listener = event -> widgets[0]++;

        public OrderScreen(EventBus bus) {
            bus.register(listener);
        }

        public void close(EventBus bus) {
            bus.unregister(listener);
        }
    }

    /**
     * Fuga 3: un stream infinito de eventos agregado a un mapa "para estadísticas" que nunca expulsa. La alternativa
     * acotada es un búfer circular con los últimos N.
     */
    public static final class RecentEvents {
        private final Deque<String> ring = new ArrayDeque<>();
        private final int capacity;

        public RecentEvents(int capacity) {
            this.capacity = capacity;
        }

        public void add(String event) {
            if (ring.size() == capacity) {
                ring.removeFirst();
            }
            ring.addLast(event);
        }

        public int size() {
            return ring.size();
        }
    }
}
