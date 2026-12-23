package dev.raul.oskar.learning.java.architecture.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Agregado <b>Order</b> (DDD): la raíz que protege sus invariantes. Nadie modifica las líneas desde afuera; todo pasa
 * por métodos que validan (al menos una línea, cantidades positivas, no se cambia un pedido confirmado). Cada cambio
 * relevante deja un <b>evento de dominio</b> que la aplicación publica después de guardar.
 */
public final class Order {

    public enum Status { DRAFT, PLACED }

    private final OrderId id;
    private final String customer;
    private final List<OrderLine> lines = new ArrayList<>();
    private final List<DomainEvent> events = new ArrayList<>();
    private Status status = Status.DRAFT;

    public Order(OrderId id, String customer) {
        this.id = Objects.requireNonNull(id);
        if (customer == null || customer.isBlank()) {
            throw new IllegalArgumentException("el pedido necesita un cliente");
        }
        this.customer = customer;
    }

    /** Reconstruye un pedido guardado (lo usan los repositorios); no genera eventos. */
    public static Order restore(OrderId id, String customer, Status status, List<OrderLine> lines) {
        Order o = new Order(id, customer);
        o.lines.addAll(lines);
        o.status = status;
        return o;
    }

    public void add(OrderLine line) {
        if (status != Status.DRAFT) {
            throw new IllegalStateException("el pedido " + id.value() + " ya se confirmó");
        }
        lines.add(line);
    }

    public void place() {
        if (lines.isEmpty()) {
            throw new IllegalStateException("un pedido necesita al menos una línea");
        }
        status = Status.PLACED;
        events.add(new DomainEvent.OrderPlaced(id, customer, totalCents()));
    }

    public long totalCents() {
        return lines.stream().mapToLong(OrderLine::subtotalCents).sum();
    }

    /** Los eventos pendientes de publicar; se vacían al leerlos. */
    public List<DomainEvent> pullEvents() {
        List<DomainEvent> pending = List.copyOf(events);
        events.clear();
        return pending;
    }

    public OrderId id() {
        return id;
    }

    public String customer() {
        return customer;
    }

    public Status status() {
        return status;
    }

    public List<OrderLine> lines() {
        return List.copyOf(lines);
    }
}
