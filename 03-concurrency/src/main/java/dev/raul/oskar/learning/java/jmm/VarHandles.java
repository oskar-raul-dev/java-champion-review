package dev.raul.oskar.learning.java.jmm;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * {@code VarHandle} [9]: acceso a un campo con el modo de memoria que elijas (plano, opaque, acquire/release,
 * volatile) y operaciones atómicas como CAS, sin pagar un objeto {@code AtomicLong} por campo. Es lo que usan por
 * dentro las clases de {@code java.util.concurrent}.
 */
public final class VarHandles {

    private static final VarHandle COUNT;

    static {
        try {
            COUNT = MethodHandles.lookup().findVarHandle(VarHandles.class, "count", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @SuppressWarnings("unused") // se accede por el VarHandle
    private volatile long count;

    /** Incremento con un bucle CAS explícito: lee, calcula y solo escribe si nadie cambió el valor en medio. */
    public long incrementWithCas() {
        long current;
        do {
            current = (long) COUNT.getVolatile(this);
        } while (!COUNT.compareAndSet(this, current, current + 1));
        return current + 1;
    }

    /** {@code getAndAdd}: lo mismo en una instrucción (en x86, {@code lock xadd}). */
    public long incrementWithGetAndAdd() {
        return (long) COUNT.getAndAdd(this, 1L) + 1;
    }

    /** Escritura con semántica release y lectura acquire: suficiente para publicar, más barata que volatile completo. */
    public void publish(long value) {
        COUNT.setRelease(this, value);
    }

    public long readAcquire() {
        return (long) COUNT.getAcquire(this);
    }
}
