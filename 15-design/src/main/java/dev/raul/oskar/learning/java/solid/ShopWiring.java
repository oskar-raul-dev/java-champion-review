package dev.raul.oskar.learning.java.solid;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * El <em>composition root</em>: el único lugar que conoce las implementaciones concretas y las conecta, a mano, sin
 * framework. Es lo que hace un contenedor de inyección de dependencias (Spring, Guice, Dagger) al arrancar.
 */
public final class ShopWiring {

    /** Un repositorio en memoria, con ids crecientes como el legado. */
    public static final class InMemoryOrders implements OrderPlacement.OrderRepository {
        private final Map<String, Long> totals = new LinkedHashMap<>();
        private int next = 1;

        @Override
        public String nextId() {
            return String.format("ORD-%08d", next++);
        }

        @Override
        public void save(String id, long totalCents) {
            totals.put(id, totalCents);
        }

        public Map<String, Long> totals() {
            return Map.copyOf(totals);
        }
    }

    /** Un "correo" que guarda los mensajes en una lista. */
    public static final class RecordingNotifier implements OrderPlacement.Notifier {
        private final List<String> sent = new ArrayList<>();

        @Override
        public void orderPlaced(String email, String orderId, long totalCents) {
            sent.add(email + ": tu pedido " + orderId + " por " + totalCents + " centavos");
        }

        public List<String> sent() {
            return List.copyOf(sent);
        }
    }

    private ShopWiring() {
    }

    public static OrderPlacement production(Clock clock) {
        return new OrderPlacement(new InMemoryOrders(), new RecordingNotifier(), clock);
    }
}
