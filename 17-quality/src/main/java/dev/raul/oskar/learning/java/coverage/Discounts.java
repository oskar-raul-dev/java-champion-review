package dev.raul.oskar.learning.java.coverage;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * El código que mide la lección: una condición compuesta en una sola línea (100 % de líneas, ramas a medias), un
 * {@code switch} sobre un enum y otro sobre strings, un try-with-resources y un record. Los últimos cuatro generan
 * bytecode que el programador no escribió; JaCoCo lo filtra para no pedir pruebas de ramas imposibles.
 */
public final class Discounts {

    /** Nivel del cliente. */
    public enum Tier { BASIC, GOLD, PLATINUM }

    /** Un cupón de descuento: de 1 a 50 %. */
    public record Coupon(String code, int percent) {
        public Coupon {
            if (percent < 1 || percent > 50) {
                throw new IllegalArgumentException("porcentaje inválido: " + percent);
            }
        }
    }

    private Discounts() {
    }

    /** 10 % a clientes VIP en compras de más de 1,000 MXN, y después el cupón si hay. */
    public static long apply(long totalCents, boolean vip, Coupon coupon) {
        long result = totalCents;
        if (vip && totalCents > 100_000) { // dos condiciones en una línea: cuatro ramas
            result -= result / 10;
        }
        if (coupon != null) {
            result -= result * coupon.percent() / 100;
        }
        return result;
    }

    /** Puntos extra por nivel: un switch de enum (el compilador agrega una rama por defecto que nunca ocurre). */
    public static int bonusPoints(Tier tier) {
        return switch (tier) {
            case BASIC -> 0;
            case GOLD -> 5;
            case PLATINUM -> 10;
        };
    }

    /** Región por estado: un switch de strings se compila como hashCode + equals, con ramas que nadie escribió. */
    public static String region(String state) {
        return switch (state) {
            case "CDMX", "EDOMEX" -> "centro";
            case "NL" -> "norte";
            default -> "otra";
        };
    }

    /** La primera línea de un archivo: el try-with-resources genera ramas de cierre y excepciones suprimidas. */
    public static String firstLine(Path file) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            return reader.readLine();
        }
    }
}
