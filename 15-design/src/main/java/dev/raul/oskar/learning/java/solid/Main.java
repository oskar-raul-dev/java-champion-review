package dev.raul.oskar.learning.java.solid;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

/** Recorrido de la lección {@code solid}: el legado y el refactor dan lo mismo, salvo el error corregido. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Clock tuesday = Clock.fixed(Instant.parse("2026-12-22T15:00:00Z"), ZoneId.of("America/Mexico_City"));
        OrderPlacement placement = ShopWiring.production(tuesday);
        for (String type : new String[] {"REGULAR", "VIP", "EMPLOYEE"}) {
            var request = new OrderPlacement.OrderRequest(Pricing.of(type), "ana@example.com", 30_000, 2);
            String id = placement.place(request);
            System.out.printf("%-8s → %s (%s)%n", type, id, Pricing.label(request.pricing()));
        }
        System.out.println("Cuadrado mutable estirado a 5×4: área " + Shapes.stretch(new Shapes.MutableSquare(3))
                + " (un rectángulo daría 20)");
    }
}
