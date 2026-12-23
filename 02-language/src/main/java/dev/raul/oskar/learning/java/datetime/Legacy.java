package dev.raul.oskar.learning.java.datetime;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * El mundo de antes de 8 y cómo cruzar al nuevo. {@code Date} es mutable y su {@code toString} usa la zona de la JVM;
 * los meses de {@code Calendar} empiezan en 0; y {@code SimpleDateFormat} guarda estado interno al parsear, así que
 * una instancia compartida entre hilos da resultados equivocados o excepciones.
 */
public final class Legacy {

    private Legacy() {
    }

    /**
     * Parsea las mismas cinco fechas desde 8 hilos con un {@code SimpleDateFormat} compartido; devuelve los
     * resultados distintos que obtuvo (incluidos errores). Correcto sería un conjunto de exactamente cinco fechas.
     */
    public static Set<String> parseConcurrently(boolean shared) throws InterruptedException {
        SimpleDateFormat sharedFormat = new SimpleDateFormat("yyyy-MM-dd");
        String[] inputs = {"2026-01-15", "2026-02-20", "2026-03-25", "2026-04-30", "2026-05-05"};
        Set<String> results = ConcurrentHashMap.newKeySet();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        for (int t = 0; t < 8; t++) {
            pool.execute(() -> {
                for (int i = 0; i < 2_000; i++) {
                    String input = inputs[i % inputs.length];
                    SimpleDateFormat f = shared ? sharedFormat : new SimpleDateFormat("yyyy-MM-dd");
                    try {
                        Date d = f.parse(input);
                        String back = new SimpleDateFormat("yyyy-MM-dd").format(d);
                        results.add(back);
                    } catch (ParseException | RuntimeException e) {
                        results.add("error: " + e.getClass().getSimpleName());
                    }
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);
        return results;
    }

    public static Instant toInstant(Date date) {
        return date.toInstant(); // [8]
    }

    public static Date toDate(Instant instant) {
        return Date.from(instant);
    }

    public static ZonedDateTime toZoned(GregorianCalendar calendar) {
        return calendar.toZonedDateTime();
    }

    /** {@code Calendar.MONTH} empieza en 0: diciembre es 11. */
    public static int calendarMonthOf(int year, int month1to12, int day) {
        Calendar c = new GregorianCalendar(TimeZone.getTimeZone(ZoneId.of("UTC")));
        c.clear();
        c.set(year, month1to12 - 1, day);
        return c.get(Calendar.MONTH);
    }

    /** {@code java.sql.Timestamp} ↔ {@link LocalDateTime}: el puente de JDBC (JDBC 4.2 ya acepta los de java.time). */
    public static LocalDateTime fromTimestamp(Timestamp ts) {
        return ts.toLocalDateTime();
    }
}
