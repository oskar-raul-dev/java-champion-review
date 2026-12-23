package dev.raul.oskar.learning.java.functional;

import java.util.ArrayList;
import java.util.List;
import java.util.Spliterator;
import java.util.stream.Stream;

/**
 * Cómo fluye un stream: es perezoso (sin operación terminal no pasa nada), procesa elemento por elemento a través de
 * toda la tubería (no etapa por etapa), corta en cuanto puede, y las operaciones con estado ({@code sorted},
 * {@code distinct}) son una barrera que consume todo antes de seguir.
 */
public final class StreamMechanics {

    private StreamMechanics() {
    }

    /** Registra cada paso: el resultado muestra el recorrido "vertical" y el cortocircuito de {@code findFirst}. */
    public static List<String> traceFindFirst(List<String> skus) {
        List<String> log = new ArrayList<>();
        skus.stream()
                .peek(s -> log.add("ve " + s))
                .filter(s -> s.startsWith("ELE"))
                .map(s -> {
                    log.add("mapea " + s);
                    return s.toLowerCase();
                })
                .findFirst()
                .ifPresent(s -> log.add("encontró " + s));
        return log;
    }

    /** Sin operación terminal, nada se ejecuta. */
    public static List<String> withoutTerminalOperation(List<String> skus) {
        List<String> log = new ArrayList<>();
        Stream<String> pipeline = skus.stream().peek(log::add).map(String::toUpperCase);
        log.add("tubería armada: " + (pipeline != null)); // nunca se consume
        return log;
    }

    /** {@code sorted} necesita todos los elementos antes de emitir el primero: todos los "ve" antes del primer "emite". */
    public static List<String> traceSorted(List<String> skus) {
        List<String> log = new ArrayList<>();
        skus.stream()
                .peek(s -> log.add("ve " + s))
                .sorted()
                .limit(1)
                .forEach(s -> log.add("emite " + s));
        return log;
    }

    /** Las características del {@code Spliterator} de la fuente deciden optimizaciones (por ejemplo, {@code count} sin recorrer). */
    public static List<Boolean> characteristics(java.util.Collection<?> source) {
        Spliterator<?> sp = source.spliterator();
        return List.of(sp.hasCharacteristics(Spliterator.SIZED), sp.hasCharacteristics(Spliterator.ORDERED),
                sp.hasCharacteristics(Spliterator.DISTINCT), sp.hasCharacteristics(Spliterator.SORTED));
    }

    /**
     * Con una fuente {@code SIZED} y sin operaciones que cambien el tamaño, {@code count()} [9] ni siquiera recorre los
     * elementos: el {@code peek} no se ejecuta.
     */
    public static int peekCallsDuringCount(List<String> skus) {
        int[] calls = {0};
        skus.stream().peek(s -> calls[0]++).count();
        return calls[0];
    }
}
