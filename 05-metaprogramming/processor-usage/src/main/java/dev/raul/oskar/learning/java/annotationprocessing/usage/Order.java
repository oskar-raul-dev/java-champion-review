package dev.raul.oskar.learning.java.annotationprocessing.usage;

import dev.raul.oskar.learning.java.annotationprocessing.processor.GenerateBuilder;
import java.util.List;
import java.util.Optional;

/** Un pedido de la Tienda: {@code OrderBuilder} y {@code Order_LineBuilder} se generan al compilar. */
@GenerateBuilder
public record Order(String customer, List<Line> lines, Optional<String> coupon) {

    public Order {
        lines = List.copyOf(lines);
    }

    @GenerateBuilder
    public record Line(String sku, int quantity, long unitCents) {
    }

    public long totalCents() {
        return lines.stream().mapToLong(l -> l.quantity() * l.unitCents()).sum();
    }
}
