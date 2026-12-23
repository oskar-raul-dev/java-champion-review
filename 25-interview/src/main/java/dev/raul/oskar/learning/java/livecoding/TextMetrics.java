package dev.raul.oskar.learning.java.livecoding;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * El problema tipo "métricas de un texto en una sola pasada": palabras, distintas, la más larga y el largo mínimo,
 * máximo y promedio. Las trampas que se evalúan: palabras con tildes y emojis (Unicode), mayúsculas, el mínimo
 * inicializado en 0 (siempre gana) y el texto vacío (división entre cero).
 */
public final class TextMetrics {

    /** Una palabra son letras Unicode, con apóstrofo o guion interno ("sabe-lo-todo", "O'Neill"). */
    private static final Pattern WORD = Pattern.compile("\\p{L}+(?:['’-]\\p{L}+)*");

    /** Las métricas; si no hay palabras, los largos están vacíos en lugar de inventar un 0. */
    public record Metrics(int words, int distinct, String longest, int minLength, int maxLength, double averageLength) {
    }

    private TextMetrics() {
    }

    public static Metrics of(String text) {
        Matcher m = WORD.matcher(text);
        Set<String> distinct = new HashSet<>();
        int words = 0;
        long totalLength = 0;
        int min = Integer.MAX_VALUE; // no 0: con 0, ninguna palabra sería más corta
        int max = 0;
        String longest = "";
        while (m.find()) {
            String word = m.group().toLowerCase(Locale.ROOT);
            int length = word.codePointCount(0, word.length()); // letras, no unidades UTF-16
            words++;
            totalLength += length;
            distinct.add(word);
            min = Math.min(min, length);
            if (length > max) {
                max = length;
                longest = word; // la primera en aparecer gana los empates
            }
        }
        if (words == 0) {
            return new Metrics(0, 0, "", 0, 0, 0.0);
        }
        return new Metrics(words, distinct.size(), longest, min, max, (double) totalLength / words);
    }
}
