package dev.raul.oskar.learning.java.language25;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Variables y patrones sin nombre {@code _} [22] (JEP 456): dicen "esto no se usa" y el compilador lo garantiza. Antes
 * se inventaban nombres ({@code ignored}, {@code unused}) que la lectura tenía que verificar.
 */
public final class Unnamed {

    public record Point(int x, int y) {
    }

    public record Line(Point from, Point to) {
    }

    private Unnamed() {
    }

    /** {@code catch (… _)}: la excepción importa por su tipo, no por su valor. */
    public static int parseOrZero(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException _) {
            return 0;
        }
    }

    /** En patrones de record: solo interesa la x de los extremos. */
    public static int horizontalLength(Line line) {
        return switch (line) {
            case Line(Point(var x1, _), Point(var x2, _)) -> Math.abs(x2 - x1);
        };
    }

    /** En lambdas: el valor del mapa no importa, solo cuántas claves hay por inicial. */
    public static Map<Character, Long> keysByInitial(Map<String, Integer> stock) {
        return stock.entrySet().stream()
                .collect(Collectors.groupingBy(e -> e.getKey().charAt(0), Collectors.counting()));
    }

    /** Variable local sin nombre: el efecto importa, el valor no. */
    public static int countAll(List<String> items) {
        int count = 0;
        for (String _ : items) {
            count++;
        }
        return count;
    }
}
