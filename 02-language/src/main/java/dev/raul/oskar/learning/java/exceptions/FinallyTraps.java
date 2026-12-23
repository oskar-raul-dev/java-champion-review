package dev.raul.oskar.learning.java.exceptions;

import java.util.List;

/**
 * Las trampas de {@code finally}: un {@code return} ahí se traga la excepción, y el valor de un {@code return} se
 * evalúa antes de que corra el {@code finally} (aunque el objeto devuelto todavía puede cambiar).
 */
public final class FinallyTraps {

    private FinallyTraps() {
    }

    /** El {@code return} del {@code finally} descarta la excepción: el llamador recibe {@code "finally"} y nada más. */
    @SuppressWarnings("finally") // -Xlint:finally avisa justo esto: "finally clause cannot complete normally"
    public static String returnInFinallySwallows() {
        try {
            throw new IllegalStateException("se pierde");
        } finally {
            return "finally";
        }
    }

    /** El {@code return} del {@code try} se evalúa primero: cambiar la variable en el {@code finally} no lo afecta. */
    public static int returnValueIsEvaluatedFirst() {
        int x = 1;
        try {
            return x;
        } finally {
            x = 2;
        }
    }

    /** …pero si se devuelve una referencia, el objeto sí puede cambiar en el {@code finally}. */
    public static List<String> mutableResultChangesInFinally(List<String> result) {
        try {
            result.add("try");
            return result;
        } finally {
            result.add("finally");
        }
    }

    /** Una excepción en el {@code finally} reemplaza a la del {@code try}. */
    @SuppressWarnings("finally")
    public static void exceptionInFinallyReplaces() {
        try {
            throw new IllegalStateException("original");
        } finally {
            throw new IllegalArgumentException("del finally");
        }
    }
}
