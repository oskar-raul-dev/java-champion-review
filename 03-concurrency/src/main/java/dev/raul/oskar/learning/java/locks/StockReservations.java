package dev.raul.oskar.learning.java.locks;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Reservas de stock de la Tienda sin sobreventa ({@code docs/Casos.md}, invariante 3): la misma regla con
 * {@code synchronized} y con {@code ReentrantLock}, que agrega intentar con plazo, esperar de forma interrumpible y
 * equidad opcional.
 */
public final class StockReservations {

    private StockReservations() {
    }

    /** Con el monitor del objeto: simple, reentrante, y el lock se suelta solo al salir del bloque. */
    public static final class SynchronizedStock {
        private final Map<String, Integer> available = new HashMap<>();

        public SynchronizedStock(Map<String, Integer> initial) {
            available.putAll(initial);
        }

        /** Check-then-act atómico: comprobar y descontar dentro del mismo lock. */
        public synchronized boolean reserve(String sku, int units) {
            int current = available.getOrDefault(sku, 0);
            if (current < units) {
                return false;
            }
            available.put(sku, current - units);
            return true;
        }

        public synchronized int available(String sku) {
            return available.getOrDefault(sku, 0);
        }
    }

    /** Con {@code ReentrantLock}: lo mismo, más {@code tryLock} con plazo; el {@code unlock} va siempre en {@code finally}. */
    public static final class LockedStock {
        private final Map<String, Integer> available = new HashMap<>();
        private final ReentrantLock lock;

        public LockedStock(Map<String, Integer> initial, boolean fair) {
            available.putAll(initial);
            lock = new ReentrantLock(fair);
        }

        public boolean reserve(String sku, int units) {
            lock.lock();
            try {
                int current = available.getOrDefault(sku, 0);
                if (current < units) {
                    return false;
                }
                available.put(sku, current - units);
                return true;
            } finally {
                lock.unlock();
            }
        }

        /** Si no consigue el lock a tiempo, se rinde en lugar de esperar para siempre. */
        public boolean tryReserve(String sku, int units, Duration timeout) throws InterruptedException {
            if (!lock.tryLock(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                return false;
            }
            try {
                return reserve(sku, units); // reentrante: el mismo hilo vuelve a tomar el lock
            } finally {
                lock.unlock();
            }
        }

        public int available(String sku) {
            lock.lock();
            try {
                return available.getOrDefault(sku, 0);
            } finally {
                lock.unlock();
            }
        }

        /** Para las pruebas: retener el lock desde otro hilo. */
        ReentrantLock lock() {
            return lock;
        }

        public boolean isFair() {
            return lock.isFair();
        }
    }
}
