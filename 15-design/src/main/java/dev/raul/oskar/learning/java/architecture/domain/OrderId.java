package dev.raul.oskar.learning.java.architecture.domain;

/** Identidad del agregado como tipo propio (no un {@code long} suelto). */
public record OrderId(long value) {
    public OrderId {
        if (value <= 0) {
            throw new IllegalArgumentException("id inválido: " + value);
        }
    }
}
