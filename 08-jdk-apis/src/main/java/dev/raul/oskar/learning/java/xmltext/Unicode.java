package dev.raul.oskar.learning.java.xmltext;

import java.text.BreakIterator;
import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Texto de personas: qué es un carácter, cuándo dos textos son iguales y en qué orden van. */
public final class Unicode {

    private Unicode() {
    }

    /** Lo que una persona cuenta como caracteres: un emoji de familia son 11 {@code char} y uno solo de estos. */
    public static List<String> graphemes(String text) {
        BreakIterator iterator = BreakIterator.getCharacterInstance(Locale.ROOT); // no es thread-safe
        iterator.setText(text);
        List<String> result = new ArrayList<>();
        int start = iterator.first();
        for (int end = iterator.next(); end != BreakIterator.DONE; start = end, end = iterator.next()) {
            result.add(text.substring(start, end));
        }
        return result;
    }

    /** "é" puede ser un carácter o dos (e + tilde): NFC los deja igual, y entonces {@code equals} sirve. */
    public static boolean sameText(String a, String b) {
        return Normalizer.normalize(a, Normalizer.Form.NFC).equals(Normalizer.normalize(b, Normalizer.Form.NFC));
    }

    /** Orden de diccionario del idioma. {@code strength}: PRIMARY ignora tildes y mayúsculas; TERTIARY, nada. */
    public static List<String> sort(List<String> words, Locale locale) {
        return words.stream().sorted(Collator.getInstance(locale)).toList();
    }

    public static boolean looksEqual(String a, String b, Locale locale) {
        Collator collator = Collator.getInstance(locale);
        collator.setStrength(Collator.PRIMARY);
        return collator.compare(a, b) == 0;
    }
}
