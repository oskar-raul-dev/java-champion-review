package dev.raul.oskar.learning.java.strings;

/**
 * Identidad frente a igualdad de cadenas: el pool de literales, {@code intern()} y las constantes de compilación.
 *
 * <p>Cada método devuelve si dos referencias son <em>el mismo objeto</em> ({@code ==}); las pruebas demuestran
 * cuándo el compilador o la JVM comparten la instancia y cuándo no.
 */
public final class StringPool {

    /** Constante de compilación: {@code static final} con un literal; javac la pliega donde se usa. */
    static final String JA = "ja";

    private StringPool() {
    }

    /** Dos literales iguales apuntan a la misma instancia del pool (JLS 3.10.5). */
    public static boolean literalsShareInstance() {
        String a = "java";
        String b = "java";
        return a == b;
    }

    /** {@code new String(...)} crea siempre un objeto nuevo en el heap, aunque el texto ya esté en el pool. */
    public static boolean newStringIsDistinct() {
        String literal = "java";
        String created = new String("java");
        return literal != created;
    }

    /** Concatenar constantes se resuelve al compilar: el resultado es el mismo literal del pool. */
    public static boolean constantConcatenationIsFolded() {
        final String local = "ja"; // variable constante (JLS 4.12.4): final e inicializada con una constante
        return (JA + "va") == "java" && (local + "va") == "java";
    }

    /** Concatenar en tiempo de ejecución crea un objeto nuevo, fuera del pool. */
    public static boolean runtimeConcatenationIsNotPooled(String prefix) {
        return (prefix + "va") != "java";
    }

    /** {@code intern()} devuelve la instancia canónica del pool. */
    public static boolean internReturnsCanonical(String prefix) {
        return (prefix + "va").intern() == "java";
    }
}
