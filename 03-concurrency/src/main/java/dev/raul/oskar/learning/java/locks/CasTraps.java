package dev.raul.oskar.learning.java.locks;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicStampedReference;

/**
 * CAS ({@code compareAndSet}) y sus dos trampas: la función de {@code updateAndGet} puede ejecutarse varias veces
 * (así que no debe tener efectos secundarios), y el problema ABA.
 */
public final class CasTraps {

    private CasTraps() {
    }

    /** Cuenta cuántas veces se ejecutó la función de actualización: con contención, más que las actualizaciones. */
    public static final class CountingUpdater {
        private final AtomicLong value = new AtomicLong();
        private final AtomicInteger functionCalls = new AtomicInteger();

        public void add(long delta) {
            value.updateAndGet(v -> {
                functionCalls.incrementAndGet(); // efecto secundario a propósito: se repite en cada reintento
                return v + delta;
            });
        }

        public long value() {
            return value.get();
        }

        public int functionCalls() {
            return functionCalls.get();
        }
    }

    /**
     * ABA: un hilo lee "A", otro cambia a "B" y de vuelta a "A", y el CAS del primero tiene éxito aunque el estado
     * cambió en medio. Con un {@code AtomicReference} el CAS no se entera.
     */
    public static boolean abaGoesUnnoticed() {
        AtomicReference<String> top = new AtomicReference<>("A");
        String seen = top.get();             // hilo 1 lee A
        top.set("B");                        // hilo 2: A → B
        top.set("A");                        // hilo 2: B → A (¡pero es otra historia!)
        return top.compareAndSet(seen, "C"); // hilo 1: tiene éxito
    }

    /** Con un sello (versión) junto al valor, el CAS detecta que hubo cambios en medio. */
    public static boolean stampedReferenceDetectsAba() {
        AtomicStampedReference<String> top = new AtomicStampedReference<>("A", 0);
        int[] stampHolder = new int[1];
        String seen = top.get(stampHolder);
        int seenStamp = stampHolder[0];
        top.compareAndSet("A", "B", 0, 1);
        top.compareAndSet("B", "A", 1, 2);
        return top.compareAndSet(seen, "C", seenStamp, seenStamp + 1); // falla: el sello ya es 2
    }
}
