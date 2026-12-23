package dev.raul.oskar.learning.java.locks;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.StampedLock;

/**
 * {@code ReadWriteLock}: muchos lectores o un escritor. La trampa: <b>no se puede subir de lectura a escritura</b>
 * (el escritor espera a que se vayan los lectores, incluido él mismo: interbloqueo inmediato); bajar de escritura a
 * lectura sí. Y {@code StampedLock}: lectura optimista sin bloquear, validada después.
 */
public final class ReadWriteTraps {

    private ReadWriteTraps() {
    }

    /** Intenta subir de lectura a escritura con un plazo: devuelve {@code false} porque nunca lo consigue. */
    public static boolean upgradeReadToWrite(long timeoutMillis) throws InterruptedException {
        ReentrantReadWriteLock rw = new ReentrantReadWriteLock();
        rw.readLock().lock();
        try {
            boolean acquired = rw.writeLock().tryLock(timeoutMillis, TimeUnit.MILLISECONDS);
            if (acquired) {
                rw.writeLock().unlock();
            }
            return acquired;
        } finally {
            rw.readLock().unlock();
        }
    }

    /** Bajar de escritura a lectura sí se puede: tomar la de lectura antes de soltar la de escritura. */
    public static boolean downgradeWriteToRead() {
        ReentrantReadWriteLock rw = new ReentrantReadWriteLock();
        rw.writeLock().lock();
        rw.readLock().lock();      // permitido mientras se tiene la de escritura
        rw.writeLock().unlock();   // ahora solo la de lectura
        boolean holdsRead = rw.getReadHoldCount() == 1 && !rw.isWriteLocked();
        rw.readLock().unlock();
        return holdsRead;
    }

    /** Lista de precios con lectura optimista: casi siempre no bloquea; si hubo una escritura en medio, reintenta con lock. */
    public static final class PriceBoard {
        private final StampedLock lock = new StampedLock();
        private final Map<String, Long> prices = new TreeMap<>();
        private int optimisticFailures;

        public void update(String sku, long cents) {
            long stamp = lock.writeLock();
            try {
                prices.put(sku, cents);
            } finally {
                lock.unlockWrite(stamp);
            }
        }

        public long price(String sku) {
            long stamp = lock.tryOptimisticRead();
            Long value = prices.get(sku);         // puede leer un estado a medias…
            if (!lock.validate(stamp)) {           // …así que se valida antes de usarlo
                synchronized (this) {
                    optimisticFailures++;
                }
                stamp = lock.readLock();
                try {
                    value = prices.get(sku);
                } finally {
                    lock.unlockRead(stamp);
                }
            }
            return value == null ? -1 : value;
        }

        public synchronized int optimisticFailures() {
            return optimisticFailures;
        }

        /** {@code StampedLock} no es reentrante: pedir la escritura teniendo la lectura se bloquea para siempre. */
        public boolean isReentrant() {
            long read = lock.readLock();
            try {
                return lock.tryWriteLock() != 0; // tryWriteLock no espera: devuelve 0 si no puede
            } finally {
                lock.unlockRead(read);
            }
        }
    }
}
