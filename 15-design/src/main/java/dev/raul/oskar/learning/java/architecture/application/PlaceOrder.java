package dev.raul.oskar.learning.java.architecture.application;

import dev.raul.oskar.learning.java.architecture.domain.Catalog;
import dev.raul.oskar.learning.java.architecture.domain.DomainEvent;
import dev.raul.oskar.learning.java.architecture.domain.Order;
import dev.raul.oskar.learning.java.architecture.domain.OrderLine;
import dev.raul.oskar.learning.java.architecture.domain.OrderRepository;
import java.util.Map;
import java.util.function.Consumer;

/**
 * El caso de uso "confirmar un pedido": el puerto de entrada que llaman los adaptadores (CLI, HTTP). Orquesta el
 * dominio y los puertos de salida; no tiene reglas de negocio propias (están en {@link Order}) ni detalles técnicos
 * (están en los adaptadores).
 */
public final class PlaceOrder {

    private final OrderRepository orders;
    private final Catalog catalog;
    private final Consumer<DomainEvent> publisher;

    public PlaceOrder(OrderRepository orders, Catalog catalog, Consumer<DomainEvent> publisher) {
        this.orders = orders;
        this.catalog = catalog;
        this.publisher = publisher;
    }

    /** Las cantidades por SKU; devuelve el id del pedido confirmado. */
    public long place(String customer, Map<String, Integer> quantities) {
        Order order = new Order(orders.nextId(), customer);
        quantities.forEach((sku, qty) -> {
            long price = catalog.priceOf(sku).orElseThrow(() -> new IllegalArgumentException("SKU desconocido: " + sku));
            order.add(new OrderLine(sku, qty, price));
        });
        order.place();
        orders.save(order);
        order.pullEvents().forEach(publisher); // después de guardar (con una base real: outbox, lección persistence)
        return order.id().value();
    }
}
