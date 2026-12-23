package dev.raul.oskar.learning.java.livecoding;

import java.util.List;

/**
 * Recorrido de la lección {@code livecoding}: los problemas tipo, probados con {@link Check} como en una plataforma de
 * entrevistas, sin JUnit.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Check c = new Check();
        var metrics = TextMetrics.of("El café de Ñuñoa: ¡qué café!");
        c.check("palabras", metrics.words(), 6);
        c.check("distintas", metrics.distinct(), 5);
        c.check("más larga", metrics.longest(), "ñuñoa");
        c.check("vacío", TextMetrics.of("  ¡!  ").words(), 0);
        c.check("top-2", TopK.mostFrequent(List.of("taza", "café", "té", "café", "taza", "café"), 2), List.of("café", "taza"));
        c.check("ventana", SlidingWindow.maxSumOfWindow(new int[] {1, -2, 3, 10, -4, 7}, 3), 13L);
        c.check("sin repetir", SlidingWindow.longestWithoutRepeats("abcabcbb"), 3);
        c.checkThrows("ventana inválida", IllegalArgumentException.class, () -> SlidingWindow.maxSumOfWindow(new int[] {1}, 2));
        System.out.println(c.summary());
    }
}
