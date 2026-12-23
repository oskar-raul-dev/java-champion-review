package dev.raul.oskar.learning.java.classloading;

import java.util.ArrayList;
import java.util.List;

/**
 * Cuándo corre el {@code <clinit>} (el bloque {@code static}) de una clase: en el primer <em>uso activo</em> (crear
 * una instancia, llamar a un método estático, leer o escribir un campo estático que no sea constante). Cargar la
 * clase, crear un arreglo de ella o leer una constante en tiempo de compilación no la inicializan.
 */
public final class InitOrder {

    /** Lo que cada {@code <clinit>} anota al correr. */
    public static final List<String> LOG = new ArrayList<>();

    private InitOrder() {
    }

    /** Una clase con una constante, un campo estático normal y un bloque {@code static}. */
    public static class Catalog {
        public static final String CURRENCY = "MXN";       // constante: javac la copia en quien la usa
        public static int loaded = 0;                     // no constante: leerla inicializa la clase

        static {
            LOG.add("Catalog");
        }

        public static int size() {
            return 3;
        }
    }

    /** Una subclase: inicializarla inicializa antes a su padre. */
    public static class DigitalCatalog extends Catalog {
        static {
            LOG.add("DigitalCatalog");
        }

        public static int downloads = 0;
    }

    /** Una interfaz con un campo que no es constante: su inicialización es aparte de la de quien la implementa. */
    public interface Rates {
        int VAT = vat(); // no es constante en tiempo de compilación: necesita <clinit>

        private static int vat() {
            LOG.add("Rates");
            return 16;
        }
    }

    /** Implementa {@code Rates} pero no la inicializa (las interfaces sin métodos default no se inicializan con la clase). */
    public static class Shop implements Rates {
        static {
            LOG.add("Shop");
        }
    }
}
