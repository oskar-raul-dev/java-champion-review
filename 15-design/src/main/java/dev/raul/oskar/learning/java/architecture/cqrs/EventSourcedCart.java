package dev.raul.oskar.learning.java.architecture.cqrs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <b>Event Sourcing</b>: el estado del carrito no se guarda; se guardan los eventos (lo que pasó) y el estado se
 * reconstruye aplicándolos en orden. <b>CQRS</b>: la escritura (comandos que producen eventos) y la lectura (una
 * proyección que resume los eventos para consultar rápido) son modelos separados.
 */
public final class EventSourcedCart {

    public sealed interface CartEvent permits ItemAdded, ItemRemoved {
    }

    public record ItemAdded(String cartId, String sku, int quantity) implements CartEvent {
    }

    public record ItemRemoved(String cartId, String sku) implements CartEvent {
    }

    /** El almacén de eventos: solo se agregan, nunca se modifican. */
    public static final class EventStore {
        private final List<CartEvent> log = new ArrayList<>();

        public void append(CartEvent e) {
            log.add(e);
        }

        public List<CartEvent> stream(String cartId) {
            return log.stream().filter(e -> switch (e) {
                case ItemAdded a -> a.cartId().equals(cartId);
                case ItemRemoved r -> r.cartId().equals(cartId);
            }).toList();
        }

        public List<CartEvent> all() {
            return List.copyOf(log);
        }
    }

    private EventSourcedCart() {
    }

    /** Reconstruye el estado de un carrito a partir de sus eventos. */
    public static Map<String, Integer> rebuild(List<CartEvent> events) {
        Map<String, Integer> state = new HashMap<>();
        for (CartEvent e : events) {
            switch (e) {
                case ItemAdded a -> state.merge(a.sku(), a.quantity(), Integer::sum);
                case ItemRemoved r -> state.remove(r.sku());
            }
        }
        return state;
    }

    /** Una proyección de lectura: cuántas unidades de cada SKU hay en todos los carritos, para un tablero. */
    public static Map<String, Integer> unitsInCarts(List<CartEvent> events) {
        Map<String, Map<String, Integer>> perCart = new HashMap<>();
        for (CartEvent e : events) {
            switch (e) {
                case ItemAdded a -> perCart.computeIfAbsent(a.cartId(), k -> new HashMap<>()).merge(a.sku(), a.quantity(), Integer::sum);
                case ItemRemoved r -> perCart.getOrDefault(r.cartId(), new HashMap<>()).remove(r.sku());
            }
        }
        Map<String, Integer> totals = new HashMap<>();
        perCart.values().forEach(cart -> cart.forEach((sku, q) -> totals.merge(sku, q, Integer::sum)));
        return totals;
    }
}
