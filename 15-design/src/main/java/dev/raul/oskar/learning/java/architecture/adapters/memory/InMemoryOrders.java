package dev.raul.oskar.learning.java.architecture.adapters.memory;

import dev.raul.oskar.learning.java.architecture.domain.Catalog;
import dev.raul.oskar.learning.java.architecture.domain.Order;
import dev.raul.oskar.learning.java.architecture.domain.OrderId;
import dev.raul.oskar.learning.java.architecture.domain.OrderRepository;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Adaptadores en memoria: para las pruebas del caso de uso y para correr sin base. */
public final class InMemoryOrders implements OrderRepository {

    private final Map<OrderId, Order> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public OrderId nextId() {
        return new OrderId(sequence.incrementAndGet());
    }

    @Override
    public void save(Order order) {
        store.put(order.id(), order);
    }

    @Override
    public Optional<Order> byId(OrderId id) {
        return Optional.ofNullable(store.get(id));
    }

    /** Un catálogo fijo. */
    public static Catalog catalog(Map<String, Long> prices) {
        Map<String, Long> copy = Map.copyOf(prices);
        return sku -> copy.containsKey(sku) ? OptionalLong.of(copy.get(sku)) : OptionalLong.empty();
    }
}
