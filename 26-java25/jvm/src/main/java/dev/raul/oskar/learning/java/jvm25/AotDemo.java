package dev.raul.oskar.learning.java.jvm25;

import java.util.HashMap;
import java.util.Map;

/** Una app de arranque pequeño para la caché AOT de Leyden (JEP 483 [24] y JEP 514 [25]). */
public final class AotDemo {

    private AotDemo() {
    }

    public static void main(String[] args) {
        Map<String, Integer> stock = new HashMap<>();
        for (int i = 0; i < 1_000; i++) {
            stock.put("SKU-" + i, i);
        }
        System.out.println("listo con " + stock.size() + " productos");
    }
}
