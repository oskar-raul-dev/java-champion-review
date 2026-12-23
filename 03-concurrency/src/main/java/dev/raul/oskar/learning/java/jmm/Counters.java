package dev.raul.oskar.learning.java.jmm;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * El contador compartido de la pregunta de entrevista, en cinco versiones. {@code count++} son tres pasos (leer,
 * sumar, escribir): sin atomicidad, dos hilos leen el mismo valor y una suma se pierde. {@code volatile} da
 * visibilidad y orden, no atomicidad, así que no lo arregla.
 */
public final class Counters {

    private Counters() {
    }

    public interface Counter {
        void increment();

        long get();
    }

    /** Roto: ni atomicidad ni visibilidad. */
    public static final class PlainCounter implements Counter {
        private long count;

        @Override
        public void increment() {
            count++;
        }

        @Override
        public long get() {
            return count;
        }
    }

    /** Sigue roto: cada hilo ve el último valor escrito, pero leer-sumar-escribir no es atómico. */
    public static final class VolatileCounter implements Counter {
        private volatile long count;

        @Override
        @SuppressWarnings("NonAtomicOperationOnVolatileField") // a propósito: es el bug que se demuestra
        public void increment() {
            count++;
        }

        @Override
        public long get() {
            return count;
        }
    }

    /** Correcto con un monitor: exclusión mutua y happens-before entre quien suelta y quien toma el lock. */
    public static final class SynchronizedCounter implements Counter {
        private long count;

        @Override
        public synchronized void increment() {
            count++;
        }

        @Override
        public synchronized long get() {
            return count;
        }
    }

    /** Correcto con CAS: {@code incrementAndGet} reintenta hasta que nadie más cambió el valor en medio. */
    public static final class AtomicCounter implements Counter {
        private final AtomicLong count = new AtomicLong();

        @Override
        public void increment() {
            count.incrementAndGet();
        }

        @Override
        public long get() {
            return count.get();
        }
    }

    /**
     * Correcto y más rápido con mucha contención: {@code LongAdder} reparte la suma en celdas por hilo y suma las
     * celdas al leer. {@code sum()} no es una foto atómica si hay escrituras en curso.
     */
    public static final class AdderCounter implements Counter {
        private final LongAdder count = new LongAdder();

        @Override
        public void increment() {
            count.increment();
        }

        @Override
        public long get() {
            return count.sum();
        }
    }
}
