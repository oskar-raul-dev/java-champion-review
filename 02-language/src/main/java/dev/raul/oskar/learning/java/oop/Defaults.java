package dev.raul.oskar.learning.java.oop;

/**
 * Interfaces con métodos {@code default} y {@code static} [8] y {@code private} [9], y el diamante: si dos
 * interfaces dan el mismo {@code default}, la clase está obligada a resolverlo y elige con {@code X.super.m()}.
 */
public final class Defaults {

    private Defaults() {
    }

    public interface Discount {
        default String describe() {
            return "descuento " + rate() + "%";
        }

        int rate();

        static Discount of(int rate) {
            return () -> rate;
        }
    }

    public interface Promotion {
        default String describe() {
            return "promoción " + label();
        }

        private String label() { // [9]: código compartido entre defaults sin exponerlo
            return "de temporada";
        }
    }

    /** Implementa las dos: sin el override no compila ("inherits unrelated defaults"). */
    public static final class SeasonalDiscount implements Discount, Promotion {
        @Override
        public int rate() {
            return 15;
        }

        @Override
        public String describe() {
            return Discount.super.describe() + " + " + Promotion.super.describe();
        }
    }
}
