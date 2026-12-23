package dev.raul.oskar.learning.java.concurrencyproblems;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Check-then-act: "si no existe, crear" en dos pasos. Entre la comprobación y la creación, otro hilo hace lo mismo
 * y quedan dos clientes con el mismo email. El arreglo es hacer los dos pasos en una operación atómica: en memoria,
 * {@code putIfAbsent}; con varias réplicas, una restricción {@code UNIQUE} en la base como árbitro.
 */
public final class CheckThenAct {

    private CheckThenAct() {
    }

    public interface CustomerRegistry {
        /** Devuelve {@code true} si este llamado creó al cliente. */
        boolean register(String email);

        int size();
    }

    /** Roto: cada operación es segura por separado, pero la secuencia no es atómica. */
    public static final class BrokenRegistry implements CustomerRegistry {
        private final Map<String, Long> customers = new ConcurrentHashMap<>();
        private final AtomicInteger rowsInserted = new AtomicInteger(); // como las filas de "existsBy… + save"

        @Override
        public boolean register(String email) {
            if (customers.containsKey(email)) {     // check
                return false;
            }
            java.util.concurrent.locks.LockSupport.parkNanos(1_000_000); // la consulta a la base tarda ~1 ms: la ventana de la carrera
            rowsInserted.incrementAndGet();          // act: cada hilo que pasó el check inserta una fila
            customers.put(email, System.nanoTime());
            return true;
        }

        @Override
        public int size() {
            return rowsInserted.get();
        }
    }

    /** Correcto: una sola operación atómica decide quién gana. */
    public static final class AtomicRegistry implements CustomerRegistry {
        private final Map<String, Long> customers = new ConcurrentHashMap<>();

        @Override
        public boolean register(String email) {
            return customers.putIfAbsent(email, System.nanoTime()) == null;
        }

        @Override
        public int size() {
            return customers.size();
        }
    }
}
