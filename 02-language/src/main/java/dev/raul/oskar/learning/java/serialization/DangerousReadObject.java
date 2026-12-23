package dev.raul.oskar.learning.java.serialization;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Una clase "de librería" cuyo {@code readObject} hace algo con sus campos: aquí, "ejecutar un comando" (cuenta las
 * ejecuciones en lugar de correrlo). Si está en el classpath, cualquier flujo de bytes que la mencione la ejecuta al
 * deserializar, aunque el código esperara un {@code Order}: el cast llega <em>después</em> de {@code readObject}. Las
 * cadenas de gadgets reales (commons-collections, 2015) encadenan varias clases así hasta llegar a
 * {@code Runtime.exec}.
 */
public final class DangerousReadObject implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final AtomicInteger EXECUTIONS = new AtomicInteger();

    private final String command;

    public DangerousReadObject(String command) {
        this.command = command;
    }

    @Serial
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        EXECUTIONS.incrementAndGet(); // en una cadena real: Runtime.getRuntime().exec(command)
    }

    public String command() {
        return command;
    }
}
