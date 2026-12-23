package dev.raul.oskar.learning.java.strings;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * {@code java.util.regex} sin trampas: patrones compilados una vez, grupos con nombre, cuantificadores y
 * {@code split}.
 */
public final class Regexes {

    /** SKU de la tienda: tres letras de categoría y cuatro dígitos ({@code docs/Casos.md}). */
    private static final Pattern SKU = Pattern.compile("[A-Z]{3}-\\d{4}");

    /** Id de pedido con grupo con nombre [7]. */
    private static final Pattern ORDER_ID = Pattern.compile("ORD-(?<number>\\d{8})");

    private Regexes() {
    }

    /**
     * Valida con el {@code Pattern} compilado una sola vez (EJ-6). {@code String.matches} compila el patrón en cada
     * llamada: en un bucle es el costo escondido.
     */
    public static boolean isSku(String text) {
        return SKU.matcher(text).matches();
    }

    /** {@code matches} exige que todo el texto encaje; {@code find} busca en cualquier parte. */
    public static List<Boolean> matchesVersusFind(String text) {
        Matcher m = SKU.matcher(text);
        boolean whole = m.matches();
        boolean somewhere = m.reset().find();
        return List.of(whole, somewhere);
    }

    /** Extrae el número de un id de pedido con el grupo {@code number}. */
    public static Optional<Long> orderNumber(String text) {
        Matcher m = ORDER_ID.matcher(text);
        return m.find() ? Optional.of(Long.parseLong(m.group("number"))) : Optional.empty();
    }

    /** Codicioso ({@code .+}) frente a perezoso ({@code .+?}): cuánto se come antes de soltar. */
    public static List<String> greedyVersusLazy(String html) {
        return List.of(html.replaceAll("<.+>", "X"), html.replaceAll("<.+?>", "X"));
    }

    /**
     * El cuantificador posesivo ({@code *+}) nunca devuelve lo que se comió: {@code a*+a} no encaja con {@code aaa}
     * porque no queda una {@code a} para el final. Es la herramienta contra el backtracking catastrófico.
     */
    public static List<Boolean> greedyVersusPossessive(String text) {
        return List.of(text.matches("a*a"), text.matches("a*+a"));
    }

    /**
     * Las tres trampas de {@code split}: quita las cadenas vacías del final (salvo con límite negativo), conserva la
     * vacía del inicio cuando el texto empieza con el separador, y su argumento es una regex ({@code "."} parte en
     * todo).
     */
    public static List<List<String>> splitTraps() {
        return List.of(
                Arrays.asList("a,b,,".split(",")),
                Arrays.asList("a,b,,".split(",", -1)),
                Arrays.asList(",a".split(",")),
                Arrays.asList("1.5".split(".")),
                Arrays.asList("1.5".split(Pattern.quote("."))));
    }
}
