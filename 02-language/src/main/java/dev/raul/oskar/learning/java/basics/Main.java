package dev.raul.oskar.learning.java.basics;

import java.math.RoundingMode;
import java.util.Arrays;

/**
 * Recorrido corto de la lección {@code basics}. Los casos completos están en {@code BasicsTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("== Enteros ==");
        System.out.println("MAX_VALUE + 1 = " + Integers.silentOverflow(Integer.MAX_VALUE, 1));
        System.out.println("abs(MIN_VALUE) = " + Integers.abs(Integer.MIN_VALUE));
        System.out.println("-7 % 3 y floorMod: " + Arrays.toString(Integers.remainderAndFloorMod(-7, 3)));

        System.out.println("== double ==");
        System.out.println("0.1 + 0.2 = " + Floats.pointOnePlusPointTwo());
        System.out.println("21! con long = " + Floats.factorialLong(21));
        System.out.println("171! con double = " + Floats.factorialDouble(171));
        System.out.println("alerta con NaN: " + Floats.alertFires(Double.NaN, 10) + ", segura: "
                + Floats.alertFiresSafely(Double.NaN, 10));

        System.out.println("== Dinero ==");
        System.out.println("new BigDecimal(0.1) = " + Decimals.fromDouble(0.1)[0]);
        System.out.println("2.5 HALF_EVEN = " + Decimals.round("2.5", RoundingMode.HALF_EVEN) + ", HALF_UP = "
                + Decimals.round("2.5", RoundingMode.HALF_UP));
        Money total = Money.of("100", Money.MXN);
        System.out.println(total + " entre 3 = " + total.allocate(3));

        System.out.println("== Boxing ==");
        System.out.println("127 == 127: " + Boxing.sameInstance(127) + ", 128 == 128: " + Boxing.sameInstance(128));
        System.out.println("true ? 1 : 2.0 = " + Boxing.ternaryPromotes(true));
    }
}
