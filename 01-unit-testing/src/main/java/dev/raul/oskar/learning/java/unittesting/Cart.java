package dev.raul.oskar.learning.java.unittesting;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Un carrito de compras: lo que prueba la lección. Tiene reglas que piden una prueba cada una (cantidades positivas,
 * el mismo SKU se acumula, el total con descuento por volumen) y estado mutable, que obliga a crear uno nuevo en cada
 * prueba ({@code @BeforeEach}).
 */
public final class Cart {

    /** Una línea: SKU, cantidad y precio unitario. */
    public record Line(String sku, int quantity, Money unitPrice) {
        public Money subtotal() {
            return unitPrice.times(quantity);
        }
    }

    private final List<Line> lines = new ArrayList<>();

    /** Agrega unidades; si el SKU ya está, suma la cantidad a su línea. */
    public void add(String sku, int quantity, Money unitPrice) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("la cantidad debe ser positiva: " + quantity);
        }
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            if (line.sku().equals(sku)) {
                lines.set(i, new Line(sku, line.quantity() + quantity, line.unitPrice()));
                return;
            }
        }
        lines.add(new Line(sku, quantity, unitPrice));
    }

    public boolean remove(String sku) {
        return lines.removeIf(l -> l.sku().equals(sku));
    }

    public Optional<Line> line(String sku) {
        return lines.stream().filter(l -> l.sku().equals(sku)).findFirst();
    }

    public List<Line> lines() {
        return List.copyOf(lines);
    }

    public int units() {
        return lines.stream().mapToInt(Line::quantity).sum();
    }

    /** El total con el descuento por volumen de {@link Discounts#bulkPercent} aplicado a cada línea. */
    public Money total() {
        Money total = Money.mxn(0);
        for (Line line : lines) {
            long subtotal = line.subtotal().cents();
            long discounted = subtotal * (100 - Discounts.bulkPercent(line.quantity())) / 100;
            total = total.plus(new Money(discounted, line.unitPrice().currency()));
        }
        return total;
    }
}
