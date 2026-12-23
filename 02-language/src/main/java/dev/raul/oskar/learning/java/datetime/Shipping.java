package dev.raul.oskar.learning.java.datetime;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Set;

/**
 * Reglas de envío que dependen de "ahora", con un {@link Clock} inyectado: la prueba fija el instante en lugar de
 * esperar a que sea martes a las 13:59. El corte es a las 14:00 <em>en la zona del almacén</em>, de lunes a sábado.
 */
public final class Shipping {

    private final Clock clock;
    private final Set<LocalDate> holidays;

    public Shipping(Clock clock, Set<LocalDate> holidays) {
        this.clock = clock;
        this.holidays = Set.copyOf(holidays);
    }

    /** ¿Sale hoy un pedido hecho ahora? */
    public boolean shipsToday() {
        ZonedDateTime now = ZonedDateTime.now(clock).withZoneSameInstant(TimeTypes.WAREHOUSE);
        return isWorkingDay(now.toLocalDate()) && now.toLocalTime().isBefore(TimeTypes.cutoff());
    }

    public boolean isWorkingDay(LocalDate date) {
        return date.getDayOfWeek() != DayOfWeek.SUNDAY && !holidays.contains(date);
    }

    /** El siguiente día hábil a partir de una fecha (incluida si es hábil). */
    public LocalDate nextWorkingDay(LocalDate from) {
        LocalDate d = from;
        while (!isWorkingDay(d)) {
            d = d.plusDays(1);
        }
        return d;
    }
}
