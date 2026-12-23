package dev.raul.oskar.learning.java.oop;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * Clases anidadas: una clase interna (no {@code static}) que usa la instancia externa guarda una referencia oculta
 * en el campo sintético {@code this$0}, y así la mantiene viva (fugas con listeners y callbacks). Desde javac 18, si
 * la clase interna no usa la instancia externa, el campo se omite; con {@code --release 17} o menos, siempre está.
 */
public final class Nesting {

    private final byte[] payload = new byte[1024];

    /** Clase interna que usa la instancia externa: tiene {@code this$0}. */
    public final class UsesOuter {
        public int size() {
            return payload.length;
        }
    }

    /** Clase interna que no la usa: desde javac 18 no tiene {@code this$0}. */
    public final class IgnoresOuter {
        public int constant() {
            return 42;
        }
    }

    /** Clase anidada {@code static}: nunca tiene referencia a la externa (EJ-24). */
    public static final class Nested {
        public int constant() {
            return 42;
        }
    }

    /** Los campos sintéticos de una clase, como {@code this$0}. */
    public static List<String> syntheticFields(Class<?> type) {
        return Arrays.stream(type.getDeclaredFields()).filter(Field::isSynthetic).map(Field::getName).toList();
    }

    /** Una clase anónima que captura una variable local: el valor se copia en un campo sintético {@code val$…}. */
    public static Runnable anonymousCapturing(String message, StringBuilder out) {
        return new Runnable() {
            @Override
            public void run() {
                out.append(message);
            }
        };
    }
}
