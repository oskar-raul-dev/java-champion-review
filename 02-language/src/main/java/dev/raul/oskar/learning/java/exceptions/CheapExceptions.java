package dev.raul.oskar.learning.java.exceptions;

/**
 * El costo de una excepción está casi todo en {@code fillInStackTrace}, que recorre la pila. Para excepciones de
 * control de flujo muy frecuentes (y solo entonces), se puede crear sin stack trace con el constructor protegido de
 * cuatro argumentos [7].
 */
public final class CheapExceptions {

    private CheapExceptions() {
    }

    /** Excepción sin stack trace ni supresión: barata de crear, inútil para depurar. */
    public static final class Rejected extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public Rejected(String message) {
            super(message, null, false, false);
        }
    }

    /** Crea una excepción normal a cierta profundidad de la pila y devuelve cuántos marcos capturó. */
    public static int stackDepth(int depth) {
        if (depth > 0) {
            return stackDepth(depth - 1);
        }
        return new IllegalStateException().getStackTrace().length;
    }

    /** La versión sin stack trace: siempre cero marcos, a cualquier profundidad. */
    public static int cheapStackDepth(int depth) {
        if (depth > 0) {
            return cheapStackDepth(depth - 1);
        }
        return new Rejected("x").getStackTrace().length;
    }
}
