package dev.raul.oskar.learning.java.gc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.offset;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import dev.raul.oskar.learning.java.gc.FlagMigration.Verdict;
import dev.raul.oskar.learning.java.gc.GcLog.GcEvent;
import dev.raul.oskar.learning.java.memory.HeapHog;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Los recolectores se eligen al arrancar la JVM, así que casi todo aquí corre en JVMs hijas ({@link ChildJvm}). Las
 * líneas de log de {@link Logs} son reales: salieron de Zulu 21.0.12 y Zulu 8u502 en macOS.
 */
class GcTest {

    private static final Path HOME = Jdks.current().home();
    private static final int FEATURE = Jdks.current().feature();
    private static final long GB = 1024L * 1024 * 1024;

    @Nested
    class Catalog {

        @Test
        void cmsWasRemovedInFourteen() {
            assertThat(GcKind.CMS.availableIn(8)).isTrue();
            assertThat(GcKind.CMS.availableIn(11)).isTrue(); // deprecado desde 9, pero ahí
            assertThat(GcKind.CMS.availableIn(14)).isFalse();
            assertThat(GcKind.CMS.availableIn(21)).isFalse();
            assertThatIllegalArgumentException().isThrownBy(() -> GcKind.CMS.flags(21));
        }

        @Test
        void zgcNeededUnlockingUntilFifteen() {
            assertThat(GcKind.ZGC.flags(11)).containsExactly("-XX:+UnlockExperimentalVMOptions", "-XX:+UseZGC");
            assertThat(GcKind.ZGC.flags(21)).containsExactly("-XX:+UseZGC");
            assertThat(GcKind.EPSILON.experimentalIn(21)).isTrue(); // Epsilon nunca dejó de ser experimental
        }

        @Test
        void ergonomicsPicksByVersionAndMachineSize() {
            assertThat(GcKind.defaultFor(21, 8, 16 * GB)).isEqualTo(GcKind.G1);
            assertThat(GcKind.defaultFor(8, 8, 16 * GB)).isEqualTo(GcKind.PARALLEL);
            assertThat(GcKind.defaultFor(21, 1, 16 * GB)).isEqualTo(GcKind.SERIAL); // un contenedor de 1 CPU
            assertThat(GcKind.defaultFor(21, 4, GB)).isEqualTo(GcKind.SERIAL);      // o con 1 GB
        }
    }

    @Nested
    class Logs {

        @Test
        void unifiedLoggingYoungPause() {
            GcEvent e = GcLog.unified("[0.023s][info][gc] GC(0) Pause Young (Normal) (G1 Evacuation Pause) 24M->1M(64M) 0.422ms")
                    .orElseThrow();
            assertThat(e.kind()).isEqualTo("Pause Young");
            assertThat(e.causes()).containsExactly("Normal", "G1 Evacuation Pause");
            assertThat(e.freedMb()).isEqualTo(23);
            assertThat(e.heapMb()).isEqualTo(64);
            assertThat(e.millis()).isEqualTo(0.422);
        }

        @Test
        void aFullPauseThatFreesNothingMeansTheHeapIsFullOfLiveObjects() {
            GcEvent e = GcLog.unified("[0.025s][info][gc] GC(5) Pause Full (G1 Compaction Pause) 61M->61M(64M) 1.470ms")
                    .orElseThrow();
            assertThat(e.full()).isTrue();
            assertThat(e.freedMb()).isZero(); // el siguiente paso es el OutOfMemoryError
        }

        @Test
        void shenandoahPausesHaveNoSizesAndZgcCyclesAreNotPauses() {
            GcEvent shenandoah = GcLog.unified("[0.246s][info][gc] GC(1) Pause Init Mark (unload classes) 0.012ms").orElseThrow();
            assertThat(shenandoah.kind()).isEqualTo("Pause Init Mark");
            assertThat(shenandoah.heapMb()).isEqualTo(-1);

            GcEvent zgc = GcLog.zgc("[0.056s][info][gc] GC(0) Major Collection (Warmup) 26M(10%)->62M(24%) 0.009s").orElseThrow();
            assertThat(zgc.pause()).isFalse(); // 9 ms de ciclo concurrente, con la aplicación corriendo
            assertThat(zgc.millis()).isEqualTo(9.0);
            assertThat(GcLog.zgc("[0.055s][info][gc] GC(0) Garbage Collection (Allocation Stall) 64M(100%)->10M(16%)"))
                    .get().extracting(GcEvent::afterMb).isEqualTo(10L);
        }

        @Test
        void javaEightPrintGcDetails() {
            List<GcEvent> events = GcLog.parse(List.of(
                    "2026-12-23T00:05:25.381-0500: [GC (Allocation Failure) [PSYoungGen: 16384K->608K(18944K)] "
                            + "16384K->616K(62976K), 0.0005100 secs] [Times: user=0.00 sys=0.00, real=0.00 secs] ",
                    "[GC (Allocation Failure) [ParNew: 17472K->470K(19648K), 0.0006919 secs] 17472K->470K(63360K), "
                            + "0.0007269 secs] [Times: user=0.00 sys=0.00, real=0.00 secs] ",
                    "[Full GC (Allocation Failure) [PSYoungGen: 3072K->3072K(4608K)] [ParOldGen: 10506K->10495K(11264K)] "
                            + "13579K->13567K(15872K), [Metaspace: 2671K->2671K(1056768K)], 0.0015276 secs] "
                            + "[Times: user=0.01 sys=0.00, real=0.00 secs]"));
            assertThat(events).extracting(GcEvent::id).containsExactly(0, 1, 2);
            assertThat(events.get(0).heapMb()).isEqualTo(61);   // 62976K, el total y no la generación joven
            assertThat(events.get(1).millis()).isCloseTo(0.7269, offset(1e-9)); // segundos × 1000: no es exacto en double
            assertThat(events.get(2).full()).isTrue();
            assertThat(events.get(2).beforeMb()).isEqualTo(13);
        }

        @Test
        void summaryCountsCyclesPausesAndStalls() {
            GcLog.Summary s = GcLog.summarize(List.of(
                    "[0.246s][info][gc] GC(1) Pause Init Mark (unload classes) 0.012ms",
                    "[0.247s][info][gc] GC(1) Pause Final Mark (unload classes) 0.083ms",
                    "[0.300s][info][gc] GC(2) Pause Full (System.gc()) 40M->10M(64M) 2.500ms",
                    "[0.100s][info][gc] Allocation Stall (main) 9.773ms",
                    "[0.139s][info][gc] Allocation Stall (main) 7.365ms",
                    "[0.140s][info][gc] Using G1"));
            assertThat(s.collections()).isEqualTo(2);
            assertThat(s.pauses()).isEqualTo(3);
            assertThat(s.fullCollections()).isEqualTo(1);
            assertThat(s.maxPauseMillis()).isEqualTo(2.5);
            assertThat(s.allocationStalls()).isEqualTo(2);
            assertThat(s.stallMillis()).isCloseTo(17.138, offset(1e-9));
        }
    }

    @Nested
    class Collectors {

        /** Los nombres de {@code GarbageCollectorMXBean} cambian con cada recolector: los dashboards dependen de ellos. */
        private static final Map<GcKind, List<String>> BEANS = Map.of(
                GcKind.SERIAL, List.of("Copy", "MarkSweepCompact"),
                GcKind.PARALLEL, List.of("PS Scavenge", "PS MarkSweep"),
                GcKind.G1, List.of("G1 Young Generation", "G1 Old Generation"),
                GcKind.ZGC, FEATURE >= 23                                       // generacional por defecto desde 23
                        ? List.of("ZGC Minor Cycles", "ZGC Major Cycles")
                        : List.of("ZGC Cycles", "ZGC Pauses"),                  // sin -XX:+ZGenerational en 21
                GcKind.SHENANDOAH, List.of("Shenandoah Cycles", "Shenandoah Pauses"));

        @ParameterizedTest
        @EnumSource(value = GcKind.class, names = {"SERIAL", "PARALLEL", "G1", "ZGC", "SHENANDOAH"})
        void theSameWorkloadRunsOnEveryCollector(GcKind kind) {
            List<String> flags = new ArrayList<>(kind.flags(FEATURE));
            flags.addAll(List.of("-Xmx256m", "-Xlog:gc"));
            ChildJvm.Result result = ChildJvm.run(HOME, flags, GarbageWorkload.class.getName());
            assumeTrue(result.exitCode() == 0 || !result.output().contains("Unrecognized"),
                    kind + " no viene en esta build"); // Shenandoah falta en las builds de Oracle
            assertThat(result.exitCode()).as(result.output()).isZero();
            assertThat(result.lines()).anyMatch(l -> l.contains("[gc] Using "));
            assertThat(collectorNames(result)).containsAll(BEANS.get(kind));
            assertThat(GcLog.summarize(result.lines()).collections()).isPositive();
        }

        @Test
        void epsilonNeverCollects() {
            List<String> epsilon = GcKind.EPSILON.flags(FEATURE);
            List<String> small = new ArrayList<>(epsilon);
            small.add("-Xmx64m");
            ChildJvm.Result dies = ChildJvm.run(HOME, small, GarbageWorkload.class.getName());
            assertThat(dies.exitCode()).isNotZero();   // ~2 MB vivos, pero 2 GB asignados y nada se recoge
            assertThat(dies.output()).contains("OutOfMemoryError");

            List<String> enough = new ArrayList<>(epsilon);
            enough.add("-Xmx512m");
            ChildJvm.Result survives = ChildJvm.run(HOME, enough, GarbageWorkload.class.getName(), "200000");
            assertThat(survives.exitCode()).isZero();
            assertThat(survives.output()).contains("collector: Epsilon Heap 0");
        }

        @Test
        void aFullHeapShowsFullPausesThatFreeNothing() {
            ChildJvm.Result result = ChildJvm.run(HOME, List.of("-XX:+UseG1GC", "-Xmx64m", "-Xlog:gc"),
                    HeapHog.class.getName());
            List<GcEvent> fulls = GcLog.parse(result.lines()).stream().filter(GcEvent::full).toList();
            assertThat(fulls).isNotEmpty();
            assertThat(fulls).anyMatch(e -> e.freedMb() <= 2 && e.beforeMb() > 50); // "Pause Full 61M->61M"
            assertThat(result.output()).contains("Java heap space");
        }

        @Test
        void aSmallContainerGetsSerialAndAQuarterOfTheMemory() {
            ChildJvm.Result small = ChildJvm.version(HOME,
                    List.of("-XX:ActiveProcessorCount=1", "-XX:MaxRAM=1g", "-Xlog:gc", "-XX:+PrintFlagsFinal"));
            assertThat(small.output()).contains("Using Serial");
            assertThat(flagValue(small, "MaxHeapSize")).isEqualTo(256L * 1024 * 1024); // 25 % de 1 GB

            ChildJvm.Result bigger = ChildJvm.version(HOME,
                    List.of("-XX:ActiveProcessorCount=2", "-XX:MaxRAM=4g", "-XX:MaxRAMPercentage=75", "-Xlog:gc",
                            "-XX:+PrintFlagsFinal"));
            assertThat(bigger.output()).contains("Using G1");
            assertThat(flagValue(bigger, "MaxHeapSize")).isEqualTo(3L * GB);
        }

        private static List<String> collectorNames(ChildJvm.Result result) {
            return result.lines().stream()
                    .filter(l -> l.startsWith("collector: "))
                    .map(l -> l.substring("collector: ".length(), l.lastIndexOf(' ')))
                    .toList();
        }

        private static long flagValue(ChildJvm.Result result, String flag) {
            return result.lines().stream()
                    .filter(l -> l.matches("\\s*\\S+\\s+" + flag + "\\s+=.*"))
                    .map(l -> l.replaceAll(".*=\\s*(\\d+).*", "$1"))
                    .mapToLong(Long::parseLong)
                    .findFirst()
                    .orElseThrow();
        }
    }

    @Nested
    class FlagsFromJava8 {

        @Test
        void onJava21CmsAndPermGenStopTheJvmFromStarting() {
            Map<String, Verdict> verdicts = FlagMigration.checkAll(HOME, FlagMigration.JAVA8_FLAGS);
            assertThat(verdicts).containsEntry("-XX:+UseConcMarkSweepGC", Verdict.FAILS)
                    .containsEntry("-XX:MaxPermSize=256m", Verdict.FAILS)
                    .containsEntry("-XX:+PrintGCDateStamps", Verdict.FAILS)
                    .containsEntry("-XX:+PrintGCDetails", Verdict.WARNS)   // se traduce a -Xlog:gc*
                    .containsEntry("-Xloggc:gc.log", Verdict.WARNS)         // se traduce a -Xlog:gc:gc.log
                    .containsEntry("-XX:+UseG1GC", Verdict.ACCEPTED);
        }

        @Test
        void onJava8AndElevenTheSameFlagsStillStart() {
            Optional<Jdks.Jdk> java8 = Jdks.find(8);
            Optional<Jdks.Jdk> java11 = Jdks.find(11);
            assumeTrue(java8.isPresent() && java11.isPresent(), "hacen falta las JDKs 8 y 11 de SDKMAN");
            Path home8 = java8.get().home();
            Path home11 = java11.get().home();
            assertThat(FlagMigration.check(home8, "-XX:+UseConcMarkSweepGC")).isEqualTo(Verdict.ACCEPTED);
            assertThat(FlagMigration.check(home8, "-XX:MaxPermSize=256m")).isEqualTo(Verdict.WARNS); // ignorado desde 8
            assertThat(FlagMigration.check(home11, "-XX:+UseConcMarkSweepGC")).isEqualTo(Verdict.WARNS); // deprecado en 9
            assertThat(FlagMigration.check(home11, "-XX:+PrintGCDateStamps")).isEqualTo(Verdict.FAILS);  // ya en 9
        }

        @Test
        void installedJdksAreFoundByFeatureVersion() {
            assertThat(Jdks.find(FEATURE)).isPresent();
            assertThat(Jdks.installed()).extracting(Jdks.Jdk::feature).isSorted();
        }
    }
}
