package dev.raul.oskar.learning.java.annotationprocessing.usage;

import java.util.List;
import java.util.Optional;

/** Recorrido del módulo {@code processor-usage}: los builders y los servicios que generó el procesador. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Order.Line coffee = new Order_LineBuilder().sku("CAF-0001").quantity(10).unitCents(12_000).build();
        Order order = new OrderBuilder().customer("ana").lines(List.of(coffee)).coupon(Optional.of("NAVIDAD")).build();
        System.out.println(order);
        System.out.println("total: " + order.totalCents() + ", descuento: " + Discount.total(order));
        try {
            new Order_LineBuilder().sku("CAF-0001").build();
        } catch (IllegalStateException e) {
            System.out.println("incompleto: " + e.getMessage());
        }
    }
}
