package dev.raul.oskar.learning.java.reflection;

import java.util.List;

/** Recorrido de la lección {@code reflection}: inspeccionar una clase y un {@code @Transactional} casero. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("Campos de Product: " + Inspector.fields(Product.class));
        var log = new Transactions.Log();
        OrderApi orders = Transactions.proxy(OrderApi.class, new Orders(), log);
        orders.placeAll(List.of("CAF-0001", "TAZ-0001"));
        System.out.println("Transacciones: " + log.events + " (las llamadas internas no pasaron por el proxy)");
    }
}
