package dev.raul.oskar.learning.java.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

/**
 * Stock con locking optimista: {@code @Version} hace que cada {@code UPDATE} lleve {@code WHERE version = ?} y
 * sume 1. Si otra transacción cambió la fila antes, el UPDATE toca 0 filas y Hibernate lanza
 * {@code OptimisticLockException} al hacer flush. Es la versión JPA de {@link StockLocking.Strategy#OPTIMISTIC}.
 */
@Entity
public class StockItem {

    @Id
    private String sku;

    private int available;

    @Version
    private long version;

    protected StockItem() {
    }

    public StockItem(String sku, int available) {
        this.sku = sku;
        this.available = available;
    }

    public void reserve(int quantity) {
        if (quantity > available) {
            throw new IllegalStateException("sin stock de " + sku + ": quedan " + available);
        }
        available -= quantity;
    }

    public String getSku() {
        return sku;
    }

    public int getAvailable() {
        return available;
    }

    public long getVersion() {
        return version;
    }
}
