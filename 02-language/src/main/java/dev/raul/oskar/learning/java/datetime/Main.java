package dev.raul.oskar.learning.java.datetime;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

/** Recorrido de la lección {@code datetime}: DST, un día que no dura 24 horas y el año de la semana. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("02:30 del 14 de marzo de 2027 en Nueva York (no existe): " + Dst.inTheGap());
        ZonedDateTime[] overlap = Dst.inTheOverlap();
        System.out.println("01:30 del 1 de noviembre de 2026, dos veces: " + overlap[0] + " y " + overlap[1]);
        ZonedDateTime[] day = TimeTypes.addOneDayBothWays(
                ZonedDateTime.of(LocalDateTime.of(2027, 3, 13, 12, 0), TimeTypes.NEW_YORK));
        System.out.println("Sábado 12:00 + P1D = " + day[0].toLocalTime() + "; + PT24H = " + day[1].toLocalTime());
        LocalDate dec28 = LocalDate.of(2026, 12, 28);
        System.out.println("28-12-2026 con yyyy: " + Formats.format(dec28, "yyyy") + "; con YYYY: " + Formats.format(dec28, "YYYY"));
        System.out.println("Almacén en julio de 2021: " + Dst.warehouseOffsetInJuly(2021) + "; de 2026: " + Dst.warehouseOffsetInJuly(2026));
    }
}
