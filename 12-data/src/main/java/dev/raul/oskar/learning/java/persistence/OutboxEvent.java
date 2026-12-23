package dev.raul.oskar.learning.java.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;

/**
 * Patrón outbox: el evento se guarda en la misma transacción que el pedido, en una tabla. Un relay lo lee después y
 * lo publica (por polling o con CDC). Así no hay pedido sin evento ni evento sin pedido; el consumidor tiene que ser
 * idempotente porque el relay puede publicar dos veces.
 */
@Entity
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "outbox_seq")
    @SequenceGenerator(name = "outbox_seq", sequenceName = "outbox_seq", allocationSize = 50)
    private Long id;

    @Column(nullable = false)
    private long aggregateId;

    @Column(nullable = false)
    private String type;

    private boolean published;

    protected OutboxEvent() {
    }

    public OutboxEvent(long aggregateId, String type) {
        this.aggregateId = aggregateId;
        this.type = type;
    }

    public long getAggregateId() {
        return aggregateId;
    }

    public String getType() {
        return type;
    }

    public boolean isPublished() {
        return published;
    }

    public void markPublished() {
        this.published = true;
    }
}
