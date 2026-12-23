package dev.raul.oskar.learning.java.architecture.domain;

/** Los <b>eventos de dominio</b>: hechos que ya ocurrieron, en pasado, inmutables. */
public sealed interface DomainEvent {
    record OrderPlaced(OrderId orderId, String customer, long totalCents) implements DomainEvent {
    }
}
