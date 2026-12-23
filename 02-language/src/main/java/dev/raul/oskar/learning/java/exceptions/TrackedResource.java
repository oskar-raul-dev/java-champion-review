package dev.raul.oskar.learning.java.exceptions;

import java.util.List;

/**
 * Un recurso que anota en una bitácora cuándo trabaja y cuándo se cierra, y que puede fallar en cualquiera de los
 * dos momentos. Sirve para ver el orden de cierre y las excepciones suprimidas de try-with-resources.
 */
public final class TrackedResource implements AutoCloseable {

    private final String name;
    private final List<String> log;
    private final boolean failOnClose;

    public TrackedResource(String name, List<String> log, boolean failOnClose) {
        this.name = name;
        this.log = log;
        this.failOnClose = failOnClose;
        log.add("open " + name);
    }

    public void work(boolean fail) {
        log.add("work " + name);
        if (fail) {
            throw new IllegalStateException("falla al trabajar con " + name);
        }
    }

    @Override
    public void close() {
        log.add("close " + name);
        if (failOnClose) {
            throw new IllegalStateException("falla al cerrar " + name);
        }
    }
}
