package dev.raul.oskar.learning.java.logging.conflicts;

import org.apache.commons.logging.LogFactory;
import org.slf4j.LoggerFactory;

/** Recorrido del módulo {@code conflicts}: tres APIs de logging (SLF4J, JUL y Commons Logging) con un solo backend. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Bridges.routeJulToSlf4j();
        LoggerFactory.getLogger("app").info("desde SLF4J");
        java.util.logging.Logger.getLogger("tomcat").info("desde JUL, por el puente");
        LogFactory.getLog("libreria.vieja").info("desde Commons Logging 1.4, que encuentra SLF4J solo");
    }
}
