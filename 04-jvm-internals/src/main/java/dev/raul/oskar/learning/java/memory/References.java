package dev.raul.oskar.learning.java.memory;

import java.lang.ref.Cleaner;
import java.lang.ref.PhantomReference;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Referencias que no impiden que el GC recoja un objeto: débiles (se limpian en el siguiente GC), suaves (se limpian
 * antes de un {@code OutOfMemoryError}) y fantasma (solo avisan de que el objeto ya no es alcanzable). {@code Cleaner}
 * [9] usa las fantasma para liberar recursos sin {@code finalize}, deprecado en 9 y marcado para borrar en 18.
 */
public final class References {

    private References() {
    }

    /**
     * Pide GC hasta que la referencia se limpie o se agoten los intentos ({@code System.gc()} es solo una sugerencia).
     * {@code refersTo(null)} [16] pregunta sin crear una referencia fuerte, como haría {@code get()}.
     */
    public static boolean clearedAfterGc(Reference<?> ref, int attempts) throws InterruptedException {
        for (int i = 0; i < attempts; i++) {
            if (ref.refersTo(null)) {
                return true;
            }
            System.gc();
            Thread.sleep(20);
        }
        return ref.refersTo(null);
    }

    /** Una referencia débil a un objeto que nadie más retiene: el GC la limpia. */
    public static boolean weakIsClearedWhenUnreachable() throws InterruptedException {
        WeakReference<byte[]> ref = new WeakReference<>(new byte[1024]);
        return clearedAfterGc(ref, 50);
    }

    /** Mientras haya una referencia fuerte, la débil sobrevive cualquier GC. */
    public static boolean weakSurvivesWhileStronglyReachable() throws InterruptedException {
        byte[] strong = new byte[1024];
        WeakReference<byte[]> ref = new WeakReference<>(strong);
        boolean cleared = clearedAfterGc(ref, 5);
        Reference.reachabilityFence(strong); // mantiene strong vivo hasta aquí aunque ya no se use
        return !cleared;
    }

    /** Una fantasma llega a su {@code ReferenceQueue} cuando el objeto deja de ser alcanzable; {@code get()} siempre es {@code null}. */
    public static boolean phantomIsEnqueued() throws InterruptedException {
        ReferenceQueue<Object> queue = new ReferenceQueue<>();
        PhantomReference<Object> ref = new PhantomReference<>(new Object(), queue);
        boolean alwaysNull = ref.get() == null;
        for (int i = 0; i < 50; i++) {
            System.gc();
            if (queue.remove(20) == ref) {
                return alwaysNull;
            }
        }
        return false;
    }

    /** Un recurso que se libera con {@code Cleaner}: explícitamente con {@code close}, o como red de seguridad tras el GC. */
    public static final class TempFileHandle implements AutoCloseable {
        private static final Cleaner CLEANER = Cleaner.create();
        private final Cleaner.Cleanable cleanable;

        public TempFileHandle(AtomicBoolean released) {
            // La acción no debe referenciar a this: si lo hiciera, el objeto nunca sería inalcanzable.
            this.cleanable = CLEANER.register(this, () -> released.set(true));
        }

        @Override
        public void close() {
            cleanable.clean(); // idempotente: corre una sola vez
        }
    }
}
