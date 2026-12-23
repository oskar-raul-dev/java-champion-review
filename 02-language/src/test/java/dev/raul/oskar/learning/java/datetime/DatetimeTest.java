package dev.raul.oskar.learning.java.datetime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Set;
import java.util.TimeZone;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DatetimeTest {

    @Nested
    class Types {

        @Test
        void oneInstantManyLocalTimes() {
            assertThat(TimeTypes.sameInstant(Instant.parse("2026-12-23T18:00:00Z"))).isTrue();
        }

        @Test
        void aDayIsNotAlways24HoursLong() {
            ZonedDateTime saturdayNoon = ZonedDateTime.of(LocalDateTime.of(2027, 3, 13, 12, 0), TimeTypes.NEW_YORK);
            ZonedDateTime[] next = TimeTypes.addOneDayBothWays(saturdayNoon);
            assertThat(next[0].toLocalTime()).isEqualTo(LocalTime.NOON);       // P1D: mismo reloj
            assertThat(next[1].toLocalTime()).isEqualTo(LocalTime.of(13, 0));  // PT24H: el domingo tiene 23 horas
            assertThat(Duration.between(saturdayNoon, next[0])).isEqualTo(Duration.ofHours(23));
        }

        @Test
        void aLocalDateTimeNeedsAZoneToBecomeAnInstant() {
            LocalDateTime tenAm = LocalDateTime.of(2026, 12, 23, 10, 0);
            assertThat(TimeTypes.interpret(tenAm, TimeTypes.WAREHOUSE)).isEqualTo(Instant.parse("2026-12-23T16:00:00Z"));
            assertThat(TimeTypes.interpret(tenAm, TimeTypes.NEW_YORK)).isEqualTo(Instant.parse("2026-12-23T15:00:00Z"));
        }

        @Test
        void periodBetweenDatesIsCalendarAware() {
            assertThat(TimeTypes.between(LocalDate.of(2024, 2, 29), LocalDate.of(2026, 12, 23)))
                    .isEqualTo(Period.of(2, 9, 24));
        }
    }

    @Nested
    class DaylightSaving {

        @Test
        void aMissingLocalTimeMovesForward() {
            assertThat(Dst.inTheGap().toLocalTime()).isEqualTo(LocalTime.of(3, 30));
            assertThat(Dst.inTheGap().getOffset()).isEqualTo(ZoneOffset.ofHours(-4));
        }

        @Test
        void aRepeatedLocalTimeHasTwoInstants() {
            ZonedDateTime[] both = Dst.inTheOverlap();
            assertThat(both[0].getOffset()).isEqualTo(ZoneOffset.ofHours(-4)); // por defecto, el primero
            assertThat(both[1].getOffset()).isEqualTo(ZoneOffset.ofHours(-5));
            assertThat(Duration.between(both[0], both[1])).isEqualTo(Duration.ofHours(1));
        }

        @Test
        void mexicoDroppedDaylightSavingIn2022() {
            assertThat(Dst.warehouseOffsetInJuly(2021)).isEqualTo(ZoneOffset.ofHours(-5));
            assertThat(Dst.warehouseOffsetInJuly(2026)).isEqualTo(ZoneOffset.ofHours(-6));
            assertThat(Dst.observesDst(TimeTypes.WAREHOUSE, 2026)).isFalse();
            assertThat(Dst.observesDst(TimeTypes.NEW_YORK, 2026)).isTrue();
        }
    }

    @Nested
    class Formatting {

        @Test
        void bigYIsTheWeekBasedYear() {
            LocalDate dec28 = LocalDate.of(2026, 12, 28);
            assertThat(Formats.format(dec28, "yyyy-MM-dd")).isEqualTo("2026-12-28");
            assertThat(Formats.format(dec28, "YYYY-MM-dd")).isEqualTo("2027-12-28"); // el error de cada fin de año
        }

        @Test
        void strictParsingNeedsUuuu() {
            assertThat(Formats.parseStrict("2026-12-23", "uuuu-MM-dd")).isEqualTo(LocalDate.of(2026, 12, 23));
            assertThatThrownBy(() -> Formats.parseStrict("2026-12-23", "yyyy-MM-dd"))
                    .isInstanceOf(DateTimeParseException.class); // yyyy es año de la era: STRICT pide la era
        }

        @ParameterizedTest
        @CsvSource({"2026-02-29", "2026-04-31", "2026-13-01"})
        void strictRejectsImpossibleDatesThatSmartWouldAdjust(String text) {
            assertThatThrownBy(() -> LocalDate.parse(text, Formats.ISO_STRICT)).isInstanceOf(DateTimeParseException.class);
        }

        @Test
        void smartResolvesTheEndOfAShortMonth() {
            assertThat(Formats.parseSmart("2026-02-30", "uuuu-MM-dd")).isEqualTo(LocalDate.of(2026, 2, 28));
        }

        @Test
        void namesDependOnTheLocale() {
            assertThat(Formats.spanishLong(LocalDate.of(2026, 12, 23))).isEqualTo("miércoles 23 de diciembre de 2026");
        }
    }

    @Nested
    class InjectedClock {

        private static Clock at(String isoInstant) {
            return Clock.fixed(Instant.parse(isoInstant), ZoneId.of("UTC"));
        }

        @Test
        void theCutoffIsInTheWarehouseZone() {
            // 19:59 UTC = 13:59 en CDMX (UTC−6): sale hoy. 20:00 UTC = 14:00: ya no.
            assertThat(new Shipping(at("2026-12-23T19:59:00Z"), Set.of()).shipsToday()).isTrue();
            assertThat(new Shipping(at("2026-12-23T20:00:00Z"), Set.of()).shipsToday()).isFalse();
        }

        @Test
        void sundaysAndHolidaysDoNotShip() {
            assertThat(new Shipping(at("2026-12-27T16:00:00Z"), Set.of()).shipsToday()).isFalse();  // domingo
            var christmas = LocalDate.of(2026, 12, 25);
            var shipping = new Shipping(at("2026-12-25T16:00:00Z"), Set.of(christmas));
            assertThat(shipping.shipsToday()).isFalse();
            assertThat(shipping.nextWorkingDay(christmas)).isEqualTo(LocalDate.of(2026, 12, 26)); // sábado sí trabaja
        }
    }

    @Nested
    class TheOldWorld {

        @Test
        void aSharedSimpleDateFormatBreaksUnderConcurrency() throws InterruptedException {
            boolean broken = false;
            for (int round = 0; round < 10 && !broken; round++) {
                broken = Legacy.parseConcurrently(true).size() != 5; // fechas de más o errores
            }
            assertThat(broken).isTrue();
            assertThat(Legacy.parseConcurrently(false)).hasSize(5); // una instancia por uso: correcto
        }

        @Test
        void conversionsBetweenBothWorlds() {
            Instant instant = Instant.parse("2026-12-23T18:00:00Z");
            assertThat(Legacy.toInstant(Legacy.toDate(instant))).isEqualTo(instant);
            var calendar = new GregorianCalendar(TimeZone.getTimeZone("America/Mexico_City"));
            calendar.setTime(Date.from(instant));
            assertThat(Legacy.toZoned(calendar).toLocalTime()).isEqualTo(LocalTime.of(12, 0));
            assertThat(Legacy.fromTimestamp(Timestamp.valueOf("2026-12-23 12:00:00")))
                    .isEqualTo(LocalDateTime.of(2026, 12, 23, 12, 0));
        }

        @Test
        void calendarMonthsStartAtZero() {
            assertThat(Legacy.calendarMonthOf(2026, 12, 23)).isEqualTo(11).isEqualTo(Calendar.DECEMBER);
        }

        @Test
        void aDateIsMutable() {
            Date date = Date.from(Instant.EPOCH);
            date.setTime(86_400_000L); // cualquiera que tenga la referencia puede cambiarla
            assertThat(date.toInstant()).isEqualTo(Instant.parse("1970-01-02T00:00:00Z"));
        }
    }
}
