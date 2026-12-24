package dev.raul.oskar.learning.java.interpreter.guest;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Hito 9: programas completos. */
public final class Finale {

    private Finale() {
    }

    public static int queens(int size) {
        return place(new int[size], 0);
    }

    private static int place(int[] columns, int row) {
        if (row == columns.length) {
            return 1;
        }
        int solutions = 0;
        for (int column = 0; column < columns.length; column++) {
            if (fits(columns, row, column)) {
                columns[row] = column;
                solutions += place(columns, row + 1);
            }
        }
        return solutions;
    }

    private static boolean fits(int[] columns, int row, int column) {
        for (int i = 0; i < row; i++) {
            if (columns[i] == column || Math.abs(columns[i] - column) == row - i) {
                return false;
            }
        }
        return true;
    }

    /** Las ventas de la Tienda por SKU, de mayor a menor. */
    public static List<String> topSales(String csv, int limit) {
        Map<String, Long> totals = new TreeMap<>();
        for (String line : csv.lines().toList()) {
            String[] cells = line.split(",");
            totals.merge(cells[0], Long.parseLong(cells[1]) * Long.parseLong(cells[2]), Long::sum);
        }
        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .toList();
    }

    /** Un intérprete dentro del intérprete: ocho instrucciones sobre una cinta. */
    public static String tape(String program) {
        int[] cells = new int[100];
        int cell = 0;
        StringBuilder output = new StringBuilder();
        for (int pc = 0; pc < program.length(); pc++) {
            switch (program.charAt(pc)) {
                case '>' -> cell++;
                case '<' -> cell--;
                case '+' -> cells[cell]++;
                case '-' -> cells[cell]--;
                case '.' -> output.append((char) cells[cell]);
                case '[' -> pc = cells[cell] == 0 ? jump(program, pc, 1) : pc;
                case ']' -> pc = cells[cell] != 0 ? jump(program, pc, -1) : pc;
                default -> throw new IllegalArgumentException("instrucción " + program.charAt(pc));
            }
        }
        return output.toString();
    }

    private static int jump(String program, int from, int step) {
        int depth = 0;
        int pc = from;
        do {
            depth += program.charAt(pc) == '[' ? 1 : program.charAt(pc) == ']' ? -1 : 0;
            pc += step;
        } while (depth != 0);
        return pc - step;
    }
}
