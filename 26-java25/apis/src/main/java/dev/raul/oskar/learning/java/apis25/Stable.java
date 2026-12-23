package dev.raul.oskar.learning.java.apis25;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Stable Values [pv 25] (JEP 502): un valor que se calcula una vez, perezosamente y de forma segura entre hilos, y que
 * la JVM puede tratar como constante (plegarlo en el código compilado). Reemplaza al "holder" estático y al
 * double-checked locking con {@code volatile} (lecciones {@code jmm} y {@code gof}).
 */
@SuppressWarnings("preview")
public final class Stable {

    public static final AtomicInteger LOADS = new AtomicInteger();

    /** El catálogo se carga la primera vez que alguien lo pide, y nunca más. */
    private static final Supplier<String> CATALOG = StableValue.supplier(() -> {
        LOADS.incrementAndGet();
        return "catálogo con 200 productos";
    });

    private Stable() {
    }

    public static String catalog() {
        return CATALOG.get();
    }
}
