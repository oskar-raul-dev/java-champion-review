package dev.raul.oskar.learning.java.architecture.domain;

/** <b>Value Object</b>: una línea con precio congelado; inmutable y validada al construirse. */
public record OrderLine(String sku, int quantity, long unitCents) {
    public OrderLine {
        if (quantity <= 0) {
            throw new IllegalArgumentException("cantidad inválida: " + quantity);
        }
        if (unitCents < 0) {
            throw new IllegalArgumentException("precio inválido: " + unitCents);
        }
    }

    public long subtotalCents() {
        return quantity * unitCents;
    }
}
