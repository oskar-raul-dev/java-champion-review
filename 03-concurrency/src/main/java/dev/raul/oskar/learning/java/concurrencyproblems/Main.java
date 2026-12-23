package dev.raul.oskar.learning.java.concurrencyproblems;

import java.util.ArrayList;
import java.util.List;

/**
 * Recorrido corto de la lección {@code concurrencyproblems}. Los casos completos están en
 * {@code ConcurrencyProblemsTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("== Publicar antes del commit ==");
        var db = new Outbox.FakeDatabase();
        List<Outbox.OrderPlaced> broker = new ArrayList<>();
        db.failNextCommit();
        try {
            Outbox.placeAndPublishInline(db, "ORD-00000042", broker::add);
        } catch (IllegalStateException e) {
            System.out.println("el commit falló: " + e.getMessage());
        }
        System.out.println("pedidos en la base: " + db.orders.keySet() + ", eventos publicados: " + broker);

        System.out.println("== Con outbox ==");
        var db2 = new Outbox.FakeDatabase();
        List<Outbox.OrderPlaced> broker2 = new ArrayList<>();
        db2.failNextCommit();
        try {
            Outbox.placeWithOutbox(db2, "ORD-00000042");
        } catch (IllegalStateException e) {
            System.out.println("el commit falló, pero no salió nada");
        }
        Outbox.placeWithOutbox(db2, "ORD-00000043");
        Outbox.relay(db2, broker2::add, false);
        System.out.println("pedidos: " + db2.orders.keySet() + ", eventos: " + broker2);
    }
}
