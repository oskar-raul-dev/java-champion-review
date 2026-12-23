package dev.raul.oskar.learning.java.functional;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Lambdas por dentro: javac compila el cuerpo a un método privado sintético ({@code lambda$name$0}) y en su lugar
 * deja un {@code invokedynamic} que, la primera vez, llama a {@code LambdaMetafactory} para generar una clase oculta
 * [15] que implementa la interfaz funcional. Se ve con {@code javap -c -p}.
 */
public final class Lambdas {

    private Lambdas() {
    }

    /** Las cuatro formas de method reference. */
    public static List<String> fourMethodReferences() {
        Function<String, Integer> staticRef = Integer::parseInt;              // método estático
        String prefix = "SKU-";
        Function<String, String> boundRef = prefix::concat;                   // método de una instancia concreta
        Function<String, String> unboundRef = String::toUpperCase;            // método de instancia, el receptor es el argumento
        Function<String, StringBuilder> constructorRef = StringBuilder::new;  // constructor
        return List.of(
                String.valueOf(staticRef.apply("42")),
                boundRef.apply("0042"),
                unboundRef.apply("ele"),
                constructorRef.apply("abc").reverse().toString());
    }

    /** Una lambda que no captura nada: HotSpot la evalúa a la misma instancia cada vez (detalle de implementación). */
    public static Supplier<String> nonCapturing() {
        return () -> "constante";
    }

    /** Una lambda que captura una variable: cada evaluación crea una instancia nueva con el valor copiado. */
    public static Supplier<String> capturing(String value) {
        return () -> value;
    }

    /**
     * Solo se capturan variables efectivamente finales: el valor se <b>copia</b> al crear la lambda. Para "mutar" desde
     * una lambda se captura un objeto mutable (aquí, un arreglo de un elemento), lo que casi siempre es mala idea.
     */
    public static int countWithCapturedArray(List<String> items) {
        int[] counter = {0};
        items.forEach(item -> counter[0]++);
        return counter[0];
    }
}
