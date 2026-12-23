package dev.raul.oskar.learning.java.tutorials.clibuild.domain;

import java.util.ArrayList;
import java.util.List;

/** Un carrito mínimo: líneas con precio en centavos y el total. */
public final class Cart {

    /**
     * Una línea del carrito.
     *
     * @param sku       el código del producto
     * @param quantity  las unidades
     * @param unitCents el precio unitario en centavos
     */
    public record Line(String sku, int quantity, long unitCents) {
    }

    private final List<Line> lines = new ArrayList<>();

    /** Un carrito vacío (explícito: -Xlint avisa del constructor por defecto en un paquete exportado). */
    public Cart() {
    }

    /**
     * Agrega una línea.
     *
     * @param sku       el código del producto
     * @param quantity  las unidades
     * @param unitCents el precio unitario en centavos
     * @return este carrito, para encadenar
     */
    public Cart add(String sku, int quantity, long unitCents) {
        lines.add(new Line(sku, quantity, unitCents));
        return this;
    }

    /**
     * El total del carrito.
     *
     * @return la suma de cantidad por precio de todas las líneas, en centavos
     */
    public long totalCents() {
        return lines.stream().mapToLong(l -> l.quantity() * l.unitCents()).sum();
    }
}
