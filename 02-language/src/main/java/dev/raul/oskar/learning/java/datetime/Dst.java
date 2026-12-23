package dev.raul.oskar.learning.java.datetime;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Horario de verano: dos veces al año, una hora local no existe (el salto de primavera) o existe dos veces (el
 * retroceso de otoño). {@link ZonedDateTime} resuelve las dos de forma definida: en el hueco, corre la hora hacia
 * adelante; en el solapamiento, elige el offset anterior (se puede pedir el posterior). México eliminó el horario de
 * verano en 2022 (salvo la frontera): la base de zonas del JDK lo sabe, y un offset fijo escrito a mano no.
 */
public final class Dst {

    private Dst() {
    }

    /** 2027-03-14 02:30 en Nueva York no existe: a las 02:00 los relojes saltan a las 03:00. */
    public static ZonedDateTime inTheGap() {
        return ZonedDateTime.of(LocalDateTime.of(2027, 3, 14, 2, 30), TimeTypes.NEW_YORK);
    }

    /** 2026-11-01 01:30 en Nueva York pasa dos veces: primero con -04:00 y luego con -05:00. */
    public static ZonedDateTime[] inTheOverlap() {
        ZonedDateTime earlier = ZonedDateTime.of(LocalDateTime.of(2026, 11, 1, 1, 30), TimeTypes.NEW_YORK);
        return new ZonedDateTime[] {earlier, earlier.withLaterOffsetAtOverlap()};
    }

    /** El offset del almacén un día de julio: -05:00 en 2021 (con horario de verano), -06:00 desde 2023. */
    public static ZoneOffset warehouseOffsetInJuly(int year) {
        return ZonedDateTime.of(LocalDateTime.of(year, 7, 15, 12, 0), TimeTypes.WAREHOUSE).getOffset();
    }

    public static boolean observesDst(ZoneId zone, int year) {
        var january = ZonedDateTime.of(LocalDateTime.of(year, 1, 15, 12, 0), zone).getOffset();
        var july = ZonedDateTime.of(LocalDateTime.of(year, 7, 15, 12, 0), zone).getOffset();
        return !january.equals(july);
    }
}
