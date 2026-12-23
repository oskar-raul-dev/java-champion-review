package dev.raul.oskar.learning.java.concurrencyproblems;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Un worker con varias réplicas que consume mensajes "cobrar pedido" con entrega <em>al menos una vez</em>: el mismo
 * mensaje puede llegar a dos réplicas. Sin protección se cobra dos veces (invariante 4 de {@code docs/Casos.md}). El
 * arreglo es reclamar la clave de idempotencia de forma atómica antes de cobrar ({@code tryClaim}); en producción, un
 * {@code INSERT} en una tabla con {@code UNIQUE} o un {@code UPDATE … WHERE status = 'PENDING'}.
 */
public final class IdempotentPayments {

    private IdempotentPayments() {
    }

    /** La pasarela cuenta cuántas veces se cobró cada pedido. */
    public static final class Gateway {
        private final Map<String, AtomicInteger> charges = new ConcurrentHashMap<>();

        public void charge(String orderId) {
            charges.computeIfAbsent(orderId, k -> new AtomicInteger()).incrementAndGet();
        }

        public int chargesFor(String orderId) {
            AtomicInteger n = charges.get(orderId);
            return n == null ? 0 : n.get();
        }
    }

    /** Roto: comprueba "¿ya se cobró?" y luego cobra; dos réplicas pasan la comprobación a la vez. */
    public static final class NaiveWorker {
        private final Map<String, Boolean> paid;
        private final Gateway gateway;

        public NaiveWorker(Map<String, Boolean> sharedPaid, Gateway gateway) {
            this.paid = sharedPaid;
            this.gateway = gateway;
        }

        public void handle(String idempotencyKey, String orderId) {
            if (!paid.getOrDefault(idempotencyKey, false)) {
                java.util.concurrent.locks.LockSupport.parkNanos(1_000_000); // la consulta a la base tarda ~1 ms: la ventana de la carrera
                gateway.charge(orderId);
                paid.put(idempotencyKey, true);
            }
        }
    }

    /** Correcto: reclama la clave con una operación atómica; solo quien la reclama cobra. */
    public static final class ClaimingWorker {
        private final Map<String, String> claims;
        private final Gateway gateway;
        private final String replica;

        public ClaimingWorker(Map<String, String> sharedClaims, Gateway gateway, String replica) {
            this.claims = sharedClaims;
            this.gateway = gateway;
            this.replica = replica;
        }

        public boolean tryClaim(String idempotencyKey) {
            return claims.putIfAbsent(idempotencyKey, replica) == null; // como un INSERT con UNIQUE
        }

        public void handle(String idempotencyKey, String orderId) {
            if (tryClaim(idempotencyKey)) {
                gateway.charge(orderId);
            }
        }
    }
}
