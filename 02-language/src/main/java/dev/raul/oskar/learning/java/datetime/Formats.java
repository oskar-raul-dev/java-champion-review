package dev.raul.oskar.learning.java.datetime;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Formatear y parsear. Dos trampas clásicas: {@code YYYY} es el año de la <em>semana</em> ISO (el 28 de diciembre de
 * 2026 cae en la semana 1 de 2027) y {@code yyyy} es el año <em>de la era</em>, que con {@code ResolverStyle.STRICT}
 * no basta para armar una fecha sin la era; el patrón correcto para un año proléptico es {@code uuuu}.
 * {@link DateTimeFormatter} es inmutable y seguro entre hilos, a diferencia de {@code SimpleDateFormat}.
 */
public final class Formats {

    public static final DateTimeFormatter ISO_STRICT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private Formats() {
    }

    public static String format(LocalDate date, String pattern) {
        return date.format(DateTimeFormatter.ofPattern(pattern, Locale.ROOT));
    }

    public static LocalDate parseStrict(String text, String pattern) {
        return LocalDate.parse(text, DateTimeFormatter.ofPattern(pattern).withResolverStyle(ResolverStyle.STRICT));
    }

    public static LocalDate parseSmart(String text, String pattern) {
        return LocalDate.parse(text, DateTimeFormatter.ofPattern(pattern)); // SMART, el valor por defecto
    }

    public static String spanishLong(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' uuuu", Locale.forLanguageTag("es-MX")));
    }
}
