package dev.raul.oskar.learning.java.strings;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Texto real: tildes descompuestas, NBSP, la i turca y emojis fuera del BMP. Aquí viven los datos "sucios" de la
 * tienda ({@code docs/Casos.md}).
 */
public final class UnicodeText {

    private static final Pattern MARKS = Pattern.compile("\\p{M}+");

    /** {@code (?U)} activa {@code UNICODE_CHARACTER_CLASS}: {@code \s} incluye NBSP y {@code \w} incluye "é". */
    private static final Pattern UNICODE_SPACES = Pattern.compile("(?U)\\s+");

    private static final Pattern NON_LETTERS = Pattern.compile("\\P{L}+");

    private UnicodeText() {
    }

    /** NFD separa "ó" en "o" + acento combinante ({@code \p{M}}), que luego se borra. */
    public static String stripAccents(String text) {
        return MARKS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD)).replaceAll("");
    }

    /**
     * Normaliza un nombre de cliente: NFC (une tildes descompuestas), cualquier espacio Unicode, NBSP incluido, a
     * un espacio, y sin espacios en los bordes.
     */
    public static String normalizeName(String raw) {
        String nfc = Normalizer.normalize(raw, Normalizer.Form.NFC);
        return UNICODE_SPACES.matcher(nfc).replaceAll(" ").strip();
    }

    /** Sin {@code (?U)}, {@code \s} es solo ASCII y no atrapa el NBSP. */
    public static List<Boolean> nbspMatchesSpace() {
        return List.of("\u00A0".matches("\\s"), "\u00A0".matches("(?U)\\s"));
    }

    /** {@code toLowerCase()} sin locale usa el de la JVM: en turco, "TITLE" da "tıtle" (i sin punto). */
    public static List<String> lowerCaseByLocale(String text) {
        return List.of(text.toLowerCase(Locale.ROOT), text.toLowerCase(Locale.forLanguageTag("tr")));
    }

    /** {@code length()} cuenta unidades UTF-16; un emoji fuera del BMP son dos ({@code char} sustituto). */
    public static List<Long> lengthVersusCodePoints(String text) {
        return List.of((long) text.length(), text.codePoints().count());
    }

    /** Palabras: secuencias de letras Unicode, en minúsculas y sin tildes (base de "la palabra con mayor puntaje"). */
    public static List<String> words(String text) {
        return NON_LETTERS.splitAsStream(stripAccents(text).toLowerCase(Locale.ROOT))
                .filter(w -> !w.isEmpty())
                .toList();
    }
}
