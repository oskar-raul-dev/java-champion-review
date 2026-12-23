package dev.raul.oskar.learning.java.patterns;

import java.time.DayOfWeek;

/**
 * Del {@code switch} sentencia al {@code switch} expresión [14]: flechas sin caída entre casos, varios valores por
 * caso, {@code yield} para bloques, y exhaustividad: un {@code switch} expresión sobre un {@code enum} sin
 * {@code default} obliga a cubrir todos los valores (y falla al compilar si se agrega uno y nadie lo maneja).
 */
public final class Switches {

    private Switches() {
    }

    /** El estilo viejo, con el error clásico: falta un {@code break} y el sábado "cae" al caso del domingo. */
    @SuppressWarnings("fallthrough")
    public static int deliveryDaysOld(DayOfWeek day) {
        int days;
        switch (day) {
            case FRIDAY:
                days = 3;
                break;
            case SATURDAY:
                days = 2; // falta break: sigue con SUNDAY
            case SUNDAY:
                days = 1;
                break;
            default:
                days = 1;
        }
        return days;
    }

    /** El mismo cálculo como expresión: sin caída, sin variable a medio asignar, sin {@code default}. */
    public static int deliveryDays(DayOfWeek day) {
        return switch (day) {
            case FRIDAY -> 3;
            case SATURDAY -> 2;
            case MONDAY, TUESDAY, WEDNESDAY, THURSDAY, SUNDAY -> 1; // todos los valores: exhaustivo
        };
    }

    /** {@code yield} devuelve el valor de un caso con bloque. */
    public static String shippingLabel(String country, int grams) {
        return switch (country) {
            case "MX" -> grams <= 1_000 ? "Estándar" : "Paquetería";
            case "US", "CA" -> {
                String base = grams <= 1_000 ? "International Light" : "International";
                yield base + " (" + country + ")";
            }
            default -> throw new IllegalArgumentException("no enviamos a " + country);
        };
    }
}
