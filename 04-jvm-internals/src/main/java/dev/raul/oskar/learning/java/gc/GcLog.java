package dev.raul.oskar.learning.java.gc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lee logs de GC en los dos formatos: el de Java 8 ({@code -XX:+PrintGCDetails}) y el unified logging de 9 en
 * adelante ({@code -Xlog:gc}). Solo las líneas de resumen: una por recolección.
 */
public final class GcLog {

    /**
     * Una recolección. {@code pause} dice si fue stop-the-world; los ciclos concurrentes de ZGC no lo son y su
     * duración es la del ciclo completo, con la aplicación corriendo. {@code heapMb} es -1 si el log no lo da.
     */
    public record GcEvent(int id, String kind, List<String> causes, long beforeMb, long afterMb, long heapMb,
                          double millis, boolean pause) {

        public boolean full() {
            return kind.contains("Full");
        }

        /** Lo que liberó; si es casi cero en una pausa completa, el heap está lleno de objetos vivos. */
        public long freedMb() {
            return beforeMb - afterMb;
        }
    }

    /**
     * Resumen de un log: lo que se mira primero. {@code collections} cuenta ciclos distintos ({@code GC(n)}); un
     * ciclo de Shenandoah tiene cuatro pausas cortas. Los <em>allocation stalls</em> de ZGC no son pausas del GC,
     * pero el hilo que asigna se queda esperando igual.
     */
    public record Summary(int collections, int fullCollections, int pauses, double totalPauseMillis,
                          double maxPauseMillis, int allocationStalls, double stallMillis) {
    }

    // Una causa entre paréntesis, que puede llevar "()" dentro: (System.gc())
    private static final String CAUSE_TEXT = "\\((?:[^()]|\\(\\))+\\)";
    // [0.021s][info][gc] GC(0) Pause Young (Allocation Failure) 18M->1M(61M) 0.368ms
    // [0.246s][info][gc] GC(1) Pause Init Mark (unload classes) 0.012ms                     (Shenandoah: sin tamaños)
    private static final Pattern UNIFIED_PAUSE = Pattern.compile(
            "GC\\((\\d+)\\) (Pause [A-Z]\\w*(?: [A-Z]\\w*)*)((?: " + CAUSE_TEXT + ")*)"
                    + "(?: (\\d+)M->(\\d+)M\\((\\d+)M\\))? ([\\d.]+)ms");
    // [0.056s][info][gc] GC(0) Major Collection (Warmup) 26M(10%)->62M(24%) 0.009s        (ZGC generacional, 21)
    // [0.055s][info][gc] GC(0) Garbage Collection (Allocation Stall) 64M(100%)->10M(16%)  (ZGC de una generación)
    private static final Pattern ZGC_CYCLE = Pattern.compile(
            "GC\\((\\d+)\\) ((?:Major|Minor) Collection|Garbage Collection)((?: \\([^)]+\\))*) "
                    + "(\\d+)M\\(\\d+%\\)->(\\d+)M\\(\\d+%\\)(?: ([\\d.]+)s)?");
    // [0.100s][info][gc] Allocation Stall (main) 9.773ms        (ZGC: el hilo esperó memoria libre)
    private static final Pattern ALLOCATION_STALL = Pattern.compile("\\] Allocation Stall \\([^)]*\\) ([\\d.]+)ms");
    // 2026-12-23T00:05:25.381-0500: [GC (Allocation Failure) [PSYoungGen: 16384K->608K(18944K)] 16384K->616K(62976K), 0.0005100 secs] [Times: ...]
    private static final Pattern JDK8 = Pattern.compile(
            "\\[(Full GC|GC) \\(([^)]+)\\)\\s+(\\d+)K->(\\d+)K\\((\\d+)K\\)(?:,\\s*)+([\\d.]+) secs\\]");
    private static final Pattern JDK8_DETAIL = Pattern.compile("\\[[A-Za-z ]+: [^\\[\\]]*\\]");
    private static final Pattern CAUSE = Pattern.compile("\\(((?:[^()]|\\(\\))+)\\)");

    private GcLog() {
    }

    public static List<GcEvent> parse(List<String> lines) {
        List<GcEvent> events = new ArrayList<>();
        int jdk8Id = 0;
        for (String line : lines) {
            Optional<GcEvent> event = unified(line).or(() -> zgc(line));
            if (event.isEmpty()) {
                event = jdk8(line, jdk8Id);
                if (event.isPresent()) {
                    jdk8Id++; // Java 8 no numera las recolecciones
                }
            }
            event.ifPresent(events::add);
        }
        return events;
    }

    public static Summary summarize(List<String> lines) {
        List<GcEvent> events = parse(lines);
        List<GcEvent> pauses = events.stream().filter(GcEvent::pause).toList();
        List<Double> stalls = lines.stream()
                .map(ALLOCATION_STALL::matcher)
                .filter(Matcher::find)
                .map(m -> Double.parseDouble(m.group(1)))
                .toList();
        return new Summary((int) events.stream().mapToInt(GcEvent::id).distinct().count(),
                (int) events.stream().filter(GcEvent::full).count(),
                pauses.size(),
                pauses.stream().mapToDouble(GcEvent::millis).sum(),
                pauses.stream().map(GcEvent::millis).max(Comparator.naturalOrder()).orElse(0.0),
                stalls.size(),
                stalls.stream().mapToDouble(Double::doubleValue).sum());
    }

    static Optional<GcEvent> unified(String line) {
        Matcher m = UNIFIED_PAUSE.matcher(line);
        if (!m.find()) {
            return Optional.empty();
        }
        return Optional.of(new GcEvent(Integer.parseInt(m.group(1)), m.group(2), causes(m.group(3)),
                mb(m.group(4)), mb(m.group(5)), mb(m.group(6)), Double.parseDouble(m.group(7)), true));
    }

    static Optional<GcEvent> zgc(String line) {
        Matcher m = ZGC_CYCLE.matcher(line);
        if (!m.find()) {
            return Optional.empty();
        }
        double millis = m.group(6) == null ? 0 : Double.parseDouble(m.group(6)) * 1000;
        return Optional.of(new GcEvent(Integer.parseInt(m.group(1)), m.group(2), causes(m.group(3)),
                Long.parseLong(m.group(4)), Long.parseLong(m.group(5)), -1, millis, false));
    }

    static Optional<GcEvent> jdk8(String line, int id) {
        // Quitar los detalles por generación ([PSYoungGen: ...], [Metaspace: ...], [Times: ...]) deja el total
        Matcher m = JDK8.matcher(JDK8_DETAIL.matcher(line).replaceAll(""));
        if (!m.find()) {
            return Optional.empty();
        }
        return Optional.of(new GcEvent(id, m.group(1), List.of(m.group(2)),
                Long.parseLong(m.group(3)) / 1024, Long.parseLong(m.group(4)) / 1024, Long.parseLong(m.group(5)) / 1024,
                Double.parseDouble(m.group(6)) * 1000, true));
    }

    private static long mb(String group) {
        return group == null ? -1 : Long.parseLong(group);
    }

    private static List<String> causes(String group) {
        List<String> causes = new ArrayList<>();
        Matcher m = CAUSE.matcher(group);
        while (m.find()) {
            causes.add(m.group(1));
        }
        return List.copyOf(causes);
    }
}
