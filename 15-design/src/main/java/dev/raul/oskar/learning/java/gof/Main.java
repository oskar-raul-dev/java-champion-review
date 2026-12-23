package dev.raul.oskar.learning.java.gof;

import java.util.List;

/** Recorrido de la lección {@code gof}: un patrón de cada grupo, con la Tienda. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        var order = Creational.Order.builder("ana").sku("CAF-0001").sku("TAZ-0001").gift(true).note("¡Feliz año!").build();
        System.out.println("Builder: " + order.customer() + " " + order.skus() + " regalo=" + order.gift());

        var price = Structural.base().then(Structural.discount(10)).then(Structural.tax(16));
        System.out.println("Decorator: 1,000.00 con 10 % de descuento y 16 % de IVA = " + price.cents(100_000) / 100.0);

        var pack = new Structural.Bundle("desayuno", List.of(new Structural.Product("CAF-0001", 12_000),
                new Structural.Bundle("tazas", List.of(new Structural.Product("TAZ-0001", 8_500),
                        new Structural.Product("TAZ-0002", 8_500)), 10)), 5);
        System.out.println("Composite: paquete de " + Behavioral.countProducts(pack) + " productos = "
                + pack.priceCents() / 100.0);

        var mx = new Behavioral.Order("ORD-1", "MX", 45_000, 3);
        System.out.println("Strategy: envío fijo " + Behavioral.total(mx, Behavioral.FLAT) + ", por pieza "
                + Behavioral.total(mx, Behavioral.PER_ITEM));

        System.out.println("State: " + Behavioral.OrderState.PLACED.pay().ship().deliver());
    }
}
