package dev.raul.oskar.learning.java.interpreter.guest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Hito 6: arreglos, y las clases del JDK como anfitrión. */
public final class Host {

    private Host() {
    }

    public static int sieve(int limit) {
        boolean[] composite = new boolean[limit + 1];
        int count = 0;
        for (int i = 2; i <= limit; i++) {
            if (!composite[i]) {
                count++;
                for (int j = i * 2; j <= limit; j += i) {
                    composite[j] = true;
                }
            }
        }
        return count;
    }

    public static long matrix(int size) {
        long[][] cells = new long[size][size];
        for (int row = 0; row < cells.length; row++) {
            for (int column = 0; column < cells[row].length; column++) {
                cells[row][column] = (long) row * column;
            }
        }
        cells[1][2] += 5; // dup2 sobre arreglo e índice
        return cells[size - 1][size - 1] + cells[1][2];
    }

    public static int[] sorted(int... numbers) {
        int[] copy = numbers.clone();
        for (int i = 1; i < copy.length; i++) {
            for (int j = i; j > 0 && copy[j - 1] > copy[j]; j--) {
                int swap = copy[j];
                copy[j] = copy[j - 1];
                copy[j - 1] = swap;
            }
        }
        return copy;
    }

    public static String build(String name, char mark, boolean loud) {
        StringBuilder text = new StringBuilder();
        text.append("hola, ").append(name).append(mark).append(loud).append(3).append(2.5);
        return text.reverse().toString();
    }

    public static Map<String, Integer> count(String text) {
        Map<String, Integer> counts = new HashMap<>();
        for (String word : text.split(" ")) {
            Integer before = counts.get(word);
            counts.put(word, before == null ? 1 : before + 1);
        }
        return counts;
    }

    public static List<Object> boxes() {
        List<Object> boxes = new ArrayList<>();
        boxes.add(1);
        boxes.add('a');
        boxes.add(true);
        boxes.add(2L);
        boxes.add((byte) 3);
        boxes.add(new int[] {1, 2}.length);
        return boxes;
    }

    public static int onString(String day) {
        return switch (day) { // hashCode, lookupswitch y equals
            case "lunes" -> 1;
            case "martes" -> 2;
            case "Aa", "BB" -> 3; // mismo hashCode
            default -> Math.max(day.length(), Integer.parseInt("9"));
        };
    }
}
