package dev.raul.oskar.learning.java.immutability;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * El mismo pedido, inmutable de verdad (EJ-17): un record cuyos componentes son inmutables o se copian al entrar.
 *
 * <ul>
 *   <li>{@code List.copyOf}: copia inmutable (y rechaza {@code null}); si la lista ya era inmutable, no copia.</li>
 *   <li>{@link Instant} en lugar de {@code Date}: inmutable, sin copias defensivas.</li>
 *   <li>Los "cambios" devuelven otro pedido ({@link #withSku}): el original sigue igual.</li>
 * </ul>
 */
public record Order(String customer, List<String> skus, Instant placedAt) {

    public Order {
        Objects.requireNonNull(customer, "customer");
        Objects.requireNonNull(placedAt, "placedAt");
        skus = List.copyOf(skus); // copia defensiva al entrar; el accesor ya devuelve algo inmodificable
        if (skus.isEmpty()) {
            throw new IllegalArgumentException("un pedido necesita al menos un producto");
        }
    }

    public Order withSku(String sku) {
        var more = new java.util.ArrayList<>(skus);
        more.add(sku);
        return new Order(customer, more, placedAt);
    }
}
