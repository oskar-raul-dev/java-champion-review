package dev.raul.oskar.learning.java.apache;

import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.apache.commons.text.similarity.LevenshteinDistance;

/** Texto con commons-lang3 y commons-text: lo que {@link String} todavía no trae. */
public final class Texts {

    private Texts() {
    }

    /** {@code " Café  de Olla "} → {@code "cafe-de-olla"}. Un {@code null} da la cadena vacía. */
    public static String slug(String name) {
        return StringUtils.normalizeSpace(StringUtils.stripAccents(StringUtils.defaultString(name)))
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
    }

    /** El "¿quisiste decir…?": el candidato más parecido, si está a dos ediciones o menos. */
    public static Optional<String> suggest(String typed, Collection<String> candidates) {
        LevenshteinDistance distance = new LevenshteinDistance(2); // con umbral: -1 si se pasa, y deja de calcular
        record Match(String candidate, int edits) {
        }
        return candidates.stream().map(c -> new Match(c, distance.apply(typed, c))).filter(m -> m.edits() >= 0)
                .min(Comparator.comparingInt(Match::edits)).map(Match::candidate);
    }

    /**
     * Rellena {@code ${nombre}} solo con {@code values}, y falla si falta uno. No usa
     * {@link StringSubstitutor#createInterpolator()}, que además lee archivos y propiedades del sistema.
     */
    public static String fill(String template, Map<String, ?> values) {
        return new StringSubstitutor(values).setEnableUndefinedVariableException(true).replace(template);
    }
}
