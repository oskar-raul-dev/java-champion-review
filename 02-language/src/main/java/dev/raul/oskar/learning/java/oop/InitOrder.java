package dev.raul.oskar.learning.java.oop;

import java.util.ArrayList;
import java.util.List;

/**
 * El orden de inicialización, registrado paso a paso: {@code static} de la superclase, {@code static} de la
 * subclase, y por cada {@code new}: campos y bloques de instancia de la superclase, su constructor, campos y bloques
 * de la subclase, su constructor. Y la trampa: un método sobrescrito llamado desde el constructor de la superclase
 * ve los campos de la subclase todavía sin inicializar.
 */
public final class InitOrder {

    /** Bitácora de lo que se ejecutó, en orden. Se limpia con {@link #reset()}. */
    static final List<String> LOG = new ArrayList<>();

    private InitOrder() {
    }

    /** Crea un {@code Child} y devuelve todo lo que se ejecutó (los {@code static} solo la primera vez). */
    public static List<String> createChild() {
        new Child();
        return List.copyOf(LOG);
    }

    public static void reset() {
        LOG.clear();
    }

    static class Parent {
        static {
            LOG.add("Parent static");
        }

        private final String parentField = log("Parent field");

        {
            LOG.add("Parent instance block");
        }

        Parent() {
            LOG.add("Parent constructor");
            describe(); // llama a la versión sobrescrita de Child antes de que Child se inicialice
        }

        void describe() {
            LOG.add("Parent describe " + parentField);
        }
    }

    static final class Child extends Parent {
        static {
            LOG.add("Child static");
        }

        private final String name = log("Child field");

        {
            LOG.add("Child instance block");
        }

        Child() {
            super();
            LOG.add("Child constructor");
        }

        @Override
        void describe() {
            LOG.add("Child describe name=" + name); // name todavía es null
        }
    }

    private static String log(String step) {
        LOG.add(step);
        return step;
    }
}
