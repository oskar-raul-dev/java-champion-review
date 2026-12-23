package dev.raul.oskar.learning.java.logging.conflicts;

import org.slf4j.bridge.SLF4JBridgeHandler;

/**
 * El "lío de dependencias" ordenado: la app usa SLF4J con Logback, pero sus librerías registran con JUL (Tomcat,
 * algunos drivers) y con Commons Logging (librerías viejas de Apache). Los puentes mandan todo a un solo backend.
 */
public final class Bridges {

    private Bridges() {
    }

    /**
     * {@code jul-to-slf4j}: quita los handlers de JUL y pone uno que reenvía a SLF4J. Cuidado con el costo: JUL arma
     * el {@code LogRecord} antes de preguntar el nivel de Logback (de ahí el {@code LevelChangePropagator}).
     */
    public static void routeJulToSlf4j() {
        SLF4JBridgeHandler.removeHandlersForRootLogger();
        SLF4JBridgeHandler.install();
    }
}
