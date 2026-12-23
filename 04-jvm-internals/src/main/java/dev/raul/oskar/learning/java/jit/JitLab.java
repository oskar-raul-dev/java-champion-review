package dev.raul.oskar.learning.java.jit;

import java.lang.management.ManagementFactory;

/**
 * Cargas de trabajo pensadas para mirar al JIT desde afuera: {@code JitTest} las corre en JVMs hijas con
 * {@code -XX:+PrintCompilation}, {@code -XX:+PrintInlining} y otras banderas, y lee lo que la JVM decidió. Cada modo
 * es un experimento: {@code java -cp target/classes ...JitLab <modo>}.
 */
public final class JitLab {

    /** Para que el JIT no pueda tirar los cálculos como código muerto. */
    static volatile long sink;

    private JitLab() {
    }

    public static void main(String[] args) {
        switch (args.length == 0 ? "hot" : args[0]) {
            case "hot" -> hot();
            case "osr" -> osr();
            case "deopt" -> deopt();
            case "ea" -> escapeAnalysis();
            case "intrinsic" -> intrinsic();
            default -> throw new IllegalArgumentException("modo desconocido: " + args[0]);
        }
    }

    /** Un método chico llamado millones de veces: se compila en C1, luego en C2, y se inlinea en su llamador. */
    static void hot() {
        long total = 0;
        for (int i = 0; i < 3_000_000; i++) {
            total += square(i);
        }
        sink = total;
    }

    static long square(long x) {
        return x * x;
    }

    /** Un solo bucle largo en un método que se llama una vez: la JVM lo compila "en caliente" a mitad del bucle (OSR). */
    static void osr() {
        long total = 0;
        for (int i = 0; i < 50_000_000; i++) {
            total += i % 7;
        }
        sink = total;
    }

    /** Una figura. */
    interface Shape {
        double area();
    }

    record Circle(double r) implements Shape {
        public double area() {
            return Math.PI * r * r;
        }
    }

    record Square(double side) implements Shape {
        public double area() {
            return side * side;
        }
    }

    /** Monomórfico mucho tiempo (C2 apuesta por Circle) y luego aparece Square: la apuesta falla y se desoptimiza. */
    static void deopt() {
        Shape circle = new Circle(1);
        Shape square = new Square(2);
        double total = 0;
        for (int i = 0; i < 2_000_000; i++) {
            total += areaOf(circle);
        }
        for (int i = 0; i < 2_000_000; i++) {
            total += areaOf(square);
        }
        sink = (long) total;
    }

    static double areaOf(Shape shape) {
        return shape.area();
    }

    /** Un punto temporal que no sale del método: con escape analysis, C2 ni siquiera lo crea en el heap. */
    record Point(long x, long y) {
        long manhattan() {
            return Math.abs(x) + Math.abs(y);
        }
    }

    static void escapeAnalysis() {
        com.sun.management.ThreadMXBean threads = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long total = 0;
        for (int i = 0; i < 5_000_000; i++) {          // calentamiento: que C2 compile distance
            total += distance(i);
        }
        long before = threads.getCurrentThreadAllocatedBytes();
        int measured = 1_000_000;
        for (int i = 0; i < measured; i++) {
            total += distance(i);
        }
        long bytes = threads.getCurrentThreadAllocatedBytes() - before;
        sink = total;
        System.out.println("bytes por iteración: " + bytes / measured);
    }

    static long distance(int i) {
        return new Point(i, -i).manhattan(); // el Point no escapa
    }

    /** {@code Integer.bitCount} es un intrínseco: C2 lo reemplaza por una instrucción del procesador (POPCNT). */
    static void intrinsic() {
        long total = 0;
        for (int i = 0; i < 3_000_000; i++) {
            total += Integer.bitCount(i);
        }
        sink = total;
    }
}
