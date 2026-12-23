package dev.raul.oskar.learning.java.datetime;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Los tipos de {@code java.time} [8] y para qué sirve cada uno. La regla de la Tienda: instantes en UTC
 * ({@link Instant}) para guardar y comparar; fechas y horas locales solo para mostrar o para reglas de negocio en una
 * zona concreta (el corte de las 14:00 en el almacén).
 */
public final class TimeTypes {

    public static final ZoneId WAREHOUSE = ZoneId.of("America/Mexico_City");
    public static final ZoneId NEW_YORK = ZoneId.of("America/New_York");

    private TimeTypes() {
    }

    /** El mismo instante visto en dos zonas: distinta hora local, mismo {@link Instant}. */
    public static boolean sameInstant(Instant instant) {
        ZonedDateTime cdmx = instant.atZone(WAREHOUSE);
        ZonedDateTime ny = instant.atZone(NEW_YORK);
        return cdmx.toInstant().equals(ny.toInstant()) && !cdmx.toLocalTime().equals(ny.toLocalTime());
    }

    /**
     * {@link Period} cuenta días de calendario; {@link Duration} cuenta segundos. Sumar "un día" en el día del cambio
     * de horario da horas distintas: {@code P1D} respeta la hora local, {@code PT24H} no.
     */
    public static ZonedDateTime[] addOneDayBothWays(ZonedDateTime start) {
        return new ZonedDateTime[] {start.plus(Period.ofDays(1)), start.plus(Duration.ofHours(24))};
    }

    /** {@link LocalDateTime} no es un instante: sin zona, "las 10:00" no dice cuándo pasó. */
    public static Instant interpret(LocalDateTime local, ZoneId zone) {
        return local.atZone(zone).toInstant();
    }

    /** Edad o antigüedad: {@link Period} entre dos fechas (años, meses y días), no dividir días entre 365. */
    public static Period between(LocalDate from, LocalDate to) {
        return Period.between(from, to);
    }

    public static LocalTime cutoff() {
        return LocalTime.of(14, 0);
    }
}
