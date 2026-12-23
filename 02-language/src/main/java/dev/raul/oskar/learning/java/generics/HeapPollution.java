package dev.raul.oskar.learning.java.generics;

import java.util.ArrayList;
import java.util.List;

/**
 * Contaminación del heap: una variable de tipo {@code List<String>} que apunta a algo con un {@code Integer} adentro.
 * Pasa con tipos crudos y con varargs genéricos, compila con un aviso {@code unchecked} y explota lejos, donde se lee
 * el elemento, con un {@link ClassCastException} que no apunta al culpable.
 */
public final class HeapPollution {

    private HeapPollution() {
    }

    /** Con un tipo crudo, el compilador ya no puede comprobar nada (avisos suprimidos a propósito). */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List<String> pollute() {
        List<String> skus = new ArrayList<>(List.of("CAF-0001"));
        List raw = skus;
        raw.add(42); // entra un Integer a una List<String>
        return skus;
    }

    /**
     * Varargs genérico inseguro: devuelve el arreglo de varargs, cuyo tipo real en runtime es {@code Object[]} cuando
     * se llama desde otro método genérico. El llamador espera {@code String[]} y recibe un {@code ClassCastException}.
     */
    @SafeVarargs // mentira a propósito: este método NO es seguro (expone el arreglo)
    @SuppressWarnings("varargs") // javac la detecta y avisa "could cause heap pollution": aquí el aviso es la lección
    static <T> T[] unsafeToArray(T... items) {
        return items;
    }

    static <T> T[] pair(T a, T b) {
        return unsafeToArray(a, b); // aquí T se borra a Object: se crea un Object[]
    }

    public static String[] pairOfStrings() {
        return pair("CAF-0001", "TAZ-0001"); // ClassCastException: Object[] no es String[]
    }

    /** Varargs genérico seguro: no escribe en el arreglo ni lo deja escapar, solo lo lee. */
    @SafeVarargs
    public static <T> List<T> listOf(T... items) {
        List<T> copy = new ArrayList<>(items.length);
        for (T item : items) { // solo lee el arreglo: pasarlo entero a otro método haría avisar a javac
            copy.add(item);
        }
        return List.copyOf(copy);
    }
}
