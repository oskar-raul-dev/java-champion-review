package dev.raul.oskar.learning.java.logging.conflicts;

import org.slf4j.LoggerFactory;

/** Un programa mínimo con SLF4J para correrlo en JVMs hijas con classpaths "rotos". */
public final class Hello {

    private Hello() {
    }

    public static void main(String[] args) {
        LoggerFactory.getLogger("hola").info("hola desde la JVM hija");
    }
}
