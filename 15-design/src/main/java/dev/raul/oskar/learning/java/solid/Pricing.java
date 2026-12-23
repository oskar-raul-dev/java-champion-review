package dev.raul.oskar.learning.java.solid;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * OCP con tipos sellados: cada tipo de cliente es un record con su regla. Quién agrega casos decide la forma:
 *
 * <ul>
 *   <li>Si los tipos de cliente los agrega el equipo (pocos, conocidos), {@code sealed} + {@code switch} exhaustivo:
 *       el compilador señala cada {@code switch} que falta actualizar.</li>
 *   <li>Si los agrega un tercero (un plugin), una interfaz abierta con polimorfismo: {@link #discountedCents} vive
 *       en cada implementación y nadie edita un {@code switch}.</li>
 * </ul>
 *
 * Es el <em>expression problem</em>: es fácil agregar operaciones o es fácil agregar tipos, no las dos cosas.
 */
public sealed interface Pricing permits Pricing.Regular, Pricing.Vip, Pricing.Employee {

    /** El precio tras el descuento del tipo de cliente. */
    long discountedCents(long grossCents);

    /** Si este tipo de cliente recibe la promoción de los martes. */
    boolean getsTuesdayPromotion();

    record Regular() implements Pricing {
        @Override
        public long discountedCents(long grossCents) {
            return grossCents;
        }

        @Override
        public boolean getsTuesdayPromotion() {
            return true;
        }
    }

    record Vip() implements Pricing {
        @Override
        public long discountedCents(long grossCents) {
            return grossCents * 90 / 100;
        }

        @Override
        public boolean getsTuesdayPromotion() {
            return true;
        }
    }

    record Employee() implements Pricing {
        @Override
        public long discountedCents(long grossCents) {
            return grossCents * 70 / 100;
        }

        @Override
        public boolean getsTuesdayPromotion() {
            return false; // el error del legado, corregido (y decidido con negocio, no por el refactor)
        }
    }

    /** El total completo: descuento del tipo, promoción de los martes y envío si no llega al mínimo. */
    static long total(Pricing pricing, long unitCents, int quantity, LocalDate today) {
        long total = pricing.discountedCents(unitCents * quantity);
        if (pricing.getsTuesdayPromotion() && today.getDayOfWeek() == DayOfWeek.TUESDAY) {
            total = total * 95 / 100;
        }
        return total < 50_000 ? total + 9_900 : total;
    }

    /** Del texto del legado al tipo: el único lugar que conoce los nombres. */
    static Pricing of(String customerType) {
        return switch (customerType) {
            case "REGULAR" -> new Regular();
            case "VIP" -> new Vip();
            case "EMPLOYEE" -> new Employee();
            default -> throw new IllegalArgumentException("tipo de cliente desconocido: " + customerType);
        };
    }

    /** Una operación nueva sobre los tipos sellados: el {@code switch} exhaustivo no necesita {@code default}. */
    static String label(Pricing pricing) {
        return switch (pricing) {
            case Regular r -> "Cliente";
            case Vip v -> "Cliente VIP";
            case Employee e -> "Empleado";
        };
    }
}
