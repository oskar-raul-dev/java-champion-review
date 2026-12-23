package dev.raul.oskar.learning.java.strings;

import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/**
 * Formas de unir cadenas y lo que cuestan.
 *
 * <p>Con {@code --release 9} o más, javac compila {@code a + b} a un {@code invokedynamic} a
 * {@code StringConcatFactory} (JEP 280); con {@code --release 8}, a un {@code StringBuilder}. Fuera de un bucle,
 * {@code +} ya es óptimo; <b>dentro</b> de un bucle, cada vuelta crea una cadena nueva y copia todo lo anterior:
 * O(n²) en caracteres copiados. Se ve con {@code javap -c -p Concatenation.class}.
 */
public final class Concatenation {

    private Concatenation() {
    }

    /** La forma ingenua: {@code +=} en un bucle (EJ-63). Correcta, pero cuadrática. */
    public static String joinNaive(List<String> parts, String separator) {
        String result = "";
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                result += separator;
            }
            result += parts.get(i);
        }
        return result;
    }

    /** Un solo {@code StringBuilder} con capacidad estimada: lineal. */
    public static String joinWithBuilder(List<String> parts, String separator) {
        int capacity = parts.stream().mapToInt(String::length).sum() + separator.length() * Math.max(0, parts.size() - 1);
        StringBuilder sb = new StringBuilder(capacity);
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                sb.append(separator);
            }
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    /** {@code StringJoiner} [8]: separador, prefijo y sufijo; lo usa {@code Collectors.joining} por debajo. */
    public static String joinWithJoiner(List<String> parts, String separator) {
        StringJoiner joiner = new StringJoiner(separator, "[", "]");
        joiner.setEmptyValue("(vacío)"); // sin esto, una lista vacía daría "[]"
        parts.forEach(joiner::add);
        return joiner.toString();
    }

    /** {@code String.join} [8]: lo idiomático cuando no hace falta más control. */
    public static String joinIdiomatic(List<String> parts, String separator) {
        return String.join(separator, parts);
    }

    /** {@code Collectors.joining} [8]: lo mismo al final de un stream; usa un {@code StringJoiner} por debajo. */
    public static String joinStream(List<String> parts, String separator) {
        return parts.stream().collect(Collectors.joining(separator));
    }
}
