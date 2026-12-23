package dev.raul.oskar.learning.java.jvm25;

import java.lang.management.ManagementFactory;

/**
 * Cuántos bytes ocupa cada objeto, medido con los bytes que asigna el hilo: con y sin <em>Compact Object Headers</em>
 * [25] (JEP 519, {@code -XX:+UseCompactObjectHeaders}), que bajan la cabecera de 12 a 8 bytes. Los objetos se guardan
 * en un arreglo para que no los borre el escape analysis.
 */
public final class ObjectSizes {

    record Small(int value) {
    }

    record Wide(long value) {
    }

    private ObjectSizes() {
    }

    public static void main(String[] args) {
        com.sun.management.ThreadMXBean threads = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        int n = 1_000_000;
        Object[] keep = new Object[n];
        for (String kind : new String[] {"Object", "Small", "Wide"}) {
            long before = threads.getCurrentThreadAllocatedBytes();
            for (int i = 0; i < n; i++) {
                keep[i] = switch (kind) {
                    case "Object" -> new Object();
                    case "Small" -> new Small(i);
                    default -> new Wide(i);
                };
            }
            long bytes = threads.getCurrentThreadAllocatedBytes() - before;
            System.out.println(kind + ": " + Math.round(bytes / (double) n) + " bytes");
        }
    }
}
