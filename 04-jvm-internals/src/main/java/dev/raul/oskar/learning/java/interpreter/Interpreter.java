package dev.raul.oskar.learning.java.interpreter;

import java.util.function.Function;

/**
 * 🐉 El jefe final: ejecuta los métodos de un {@code .class} instrucción por instrucción. El enunciado, por hitos, está en
 * {@code Exercises.md}.
 *
 * <p>Las clases que da {@code classes} se interpretan (son las <em>invitadas</em>). Las demás son del <em>anfitrión</em>: se usan por
 * reflexión, tal como están en esta JVM.
 */
public final class Interpreter {

    /**
     * @param maxInstructions al pasarse, {@link BudgetExceededException}: así termina un bucle infinito
     * @param maxDepth        al pasarse, el programa invitado recibe un {@link StackOverflowError}
     */
    public record Limits(long maxInstructions, int maxDepth) {

        public static final Limits DEFAULT = new Limits(100_000_000, 500);
    }

    /**
     * @param classes del nombre interno a los bytes, o {@code null} si la clase no es invitada
     */
    public Interpreter(Function<String, byte[]> classes, Limits limits) {
        // guarda aquí lo que necesites
    }

    /**
     * Corre un método estático de una clase invitada.
     *
     * @param className nombre interno, con {@code /}
     * @param arguments con la envoltura de cada primitivo: un {@code int} llega como {@link Integer}
     * @return el resultado con la envoltura de su tipo ({@code boolean} es {@link Boolean}, no 0 o 1), o {@code null} si es {@code void}
     * @throws GuestException si el programa invitado termina con una excepción
     */
    public Object run(String className, String method, String descriptor, Object... arguments) {
        throw new UnsupportedOperationException("hito 2");
    }

    /** Cuántas instrucciones invitadas se han ejecutado, sumando todas las llamadas a {@link #run}. */
    public long executed() {
        throw new UnsupportedOperationException("hito 2");
    }
}
