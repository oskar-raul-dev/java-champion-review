package dev.raul.oskar.learning.java.concurrencyproblems;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * La pregunta de entrevista: "si {@code save()} se llama antes de {@code publish()}, ¿cómo puede ocurrir un error de
 * base de datos después de publicar la orden?". Porque {@code save()} dentro de una transacción no es definitivo
 * hasta el commit, y el commit puede fallar (una restricción diferida, un deadlock, la conexión que se cae). Si se
 * publicó antes del commit, el mundo se enteró de un pedido que no existe. El patrón <em>outbox</em> guarda el evento
 * en la misma transacción y lo publica un relevo después del commit; los consumidores deduplican por id.
 */
public final class Outbox {

    private Outbox() {
    }

    public record OrderPlaced(String eventId, String orderId) {
    }

    /** Una "base" en memoria con transacciones: los cambios se ven solo después del commit, que puede fallar. */
    public static final class FakeDatabase {
        final Map<String, String> orders = new LinkedHashMap<>();
        final List<OrderPlaced> outbox = new ArrayList<>();
        private boolean failNextCommit;

        public void failNextCommit() {
            failNextCommit = true;
        }

        public Transaction begin() {
            return new Transaction(this);
        }
    }

    public static final class Transaction {
        private final FakeDatabase db;
        private final Map<String, String> pendingOrders = new LinkedHashMap<>();
        private final List<OrderPlaced> pendingOutbox = new ArrayList<>();

        Transaction(FakeDatabase db) {
            this.db = db;
        }

        public void saveOrder(String orderId) {
            pendingOrders.put(orderId, "PLACED");
        }

        public void saveOutbox(OrderPlaced event) {
            pendingOutbox.add(event);
        }

        public void commit() {
            if (db.failNextCommit) {
                db.failNextCommit = false;
                throw new IllegalStateException("commit falló: could not serialize access");
            }
            db.orders.putAll(pendingOrders);
            db.outbox.addAll(pendingOutbox);
        }
    }

    /** Roto: publica dentro de la transacción, antes del commit. */
    public static void placeAndPublishInline(FakeDatabase db, String orderId, Consumer<OrderPlaced> broker) {
        Transaction tx = db.begin();
        tx.saveOrder(orderId);
        broker.accept(new OrderPlaced("EVT-" + orderId, orderId)); // el evento sale…
        tx.commit();                                                // …y el commit puede fallar después
    }

    /** Outbox: el evento se guarda en la misma transacción; nada sale hasta el commit. */
    public static void placeWithOutbox(FakeDatabase db, String orderId) {
        Transaction tx = db.begin();
        tx.saveOrder(orderId);
        tx.saveOutbox(new OrderPlaced("EVT-" + orderId, orderId));
        tx.commit();
    }

    /** El relevo publica lo que hay en la outbox. Puede publicar dos veces (si cae antes de marcar): al menos una vez. */
    public static int relay(FakeDatabase db, Consumer<OrderPlaced> broker, boolean crashBeforeMarking) {
        List<OrderPlaced> pending = List.copyOf(db.outbox);
        pending.forEach(broker);
        if (!crashBeforeMarking) {
            db.outbox.removeAll(pending);
        }
        return pending.size();
    }

    /** Consumidor idempotente: recuerda los ids procesados y descarta los repetidos. */
    public static final class IdempotentConsumer implements Consumer<OrderPlaced> {
        private final Set<String> processed = ConcurrentHashMap.newKeySet();
        private final List<String> effects = new ArrayList<>();

        @Override
        public synchronized void accept(OrderPlaced event) {
            if (processed.add(event.eventId())) {
                effects.add("correo de confirmación para " + event.orderId());
            }
        }

        public synchronized List<String> effects() {
            return List.copyOf(effects);
        }
    }
}
