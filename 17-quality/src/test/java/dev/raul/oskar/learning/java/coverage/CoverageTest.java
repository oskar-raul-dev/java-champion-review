package dev.raul.oskar.learning.java.coverage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;

import dev.raul.oskar.learning.java.coverage.Discounts.Coupon;
import dev.raul.oskar.learning.java.coverage.Discounts.Tier;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.invoke.MethodHandles;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.jacoco.core.analysis.ICounter;
import org.jacoco.core.analysis.IClassCoverage;
import org.jacoco.core.analysis.IMethodCoverage;
import org.jacoco.core.data.ExecutionData;
import org.jacoco.core.data.ExecutionDataReader;
import org.jacoco.core.data.ExecutionDataStore;
import org.jacoco.core.data.ExecutionDataWriter;
import org.jacoco.core.data.SessionInfoStore;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CoverageTest {

    private static Object call(Class<?> type, String name, Object... args) throws Exception {
        Method method = Arrays.stream(type.getMethods()).filter(m -> m.getName().equals(name)).findFirst().orElseThrow();
        return method.invoke(null, args);
    }

    private static IMethodCoverage method(IClassCoverage coverage, String name) {
        return coverage.getMethods().stream().filter(m -> m.getName().equals(name)).findFirst().orElseThrow();
    }

    /** Las sondas: lo que el agente inserta en cada clase al cargarla. */
    @Nested
    class Probes {

        @Test
        void theInstrumentedClassCarriesAProbeArrayInAConstant() throws Exception {
            try (CoverageLab lab = new CoverageLab(Discounts.class)) {
                Class<?> instrumented = lab.load(Discounts.class);
                assertThat(instrumented).isNotSameAs(Discounts.class);
                // En clases de Java 11+ el boolean[] de sondas vive en una constante dinámica (condy), no en un campo:
                // $jacocoInit es su método de arranque, con la firma de un bootstrap (Lookup, String, Class)
                assertThat(instrumented.getDeclaredFields()).isEmpty();
                Method init = instrumented.getDeclaredMethod("$jacocoInit", MethodHandles.Lookup.class, String.class, Class.class);
                assertThat(init.getReturnType()).isEqualTo(boolean[].class);
                // El agente instrumenta al cargar, en memoria: el .class en disco no cambia
                assertThat(new String(CoverageLab.original(Discounts.class), StandardCharsets.ISO_8859_1)).doesNotContain("$jacoco");
                assertThat(lab.instrumentedBytes(Discounts.class).length).isGreaterThan(CoverageLab.original(Discounts.class).length);
            }
        }

        @Test
        void runningCodeTurnsProbesOn() throws Exception {
            try (CoverageLab lab = new CoverageLab(Discounts.class)) {
                call(lab.load(Discounts.class), "bonusPoints", Tier.GOLD);
                ExecutionData data = lab.collect().get(org.jacoco.core.internal.data.CRC64.classId(CoverageLab.original(Discounts.class)));
                boolean[] probes = data.getProbes();
                long on = java.util.stream.IntStream.range(0, probes.length).filter(i -> probes[i]).count();
                assertThat(on).isPositive().isLessThan(probes.length); // solo las del camino ejecutado
            }
        }
    }

    /** Qué mide cada contador, con el mismo análisis que hace el reporte. */
    @Nested
    class Counters {

        @Test
        void everyLineCanBeGreenWhileBranchesAreMissing() throws Exception {
            try (CoverageLab lab = new CoverageLab(Discounts.class, Coupon.class)) {
                Class<?> discounts = lab.load(Discounts.class);
                Class<?> coupon = lab.load(Coupon.class);
                Object tenPercent = coupon.getConstructors()[0].newInstance("BIEN10", 10);
                call(discounts, "apply", 200_000L, true, tenPercent); // VIP y más de 1,000, con cupón
                call(discounts, "apply", 50_000L, false, null);       // ni VIP ni cupón

                IMethodCoverage apply = method(lab.analyze(Discounts.class), "apply");
                assertThat(apply.getLineCounter().getMissedCount()).isZero();       // todas las líneas ejecutadas…
                assertThat(apply.getBranchCounter().getMissedCount()).isEqualTo(1); // …y falta "VIP sin pasar de 1,000"
                int ifLine = apply.getFirstLine() + 1; // la primera línea con código es "long result = totalCents;"
                assertThat(apply.getLine(ifLine).getStatus()).isEqualTo(ICounter.PARTLY_COVERED); // el diamante amarillo
                assertThat(apply.getLine(ifLine).getBranchCounter().getTotalCount()).isEqualTo(4);
            }
        }

        @Test
        void cyclomaticComplexityCountsDecisions() throws Exception {
            try (CoverageLab lab = new CoverageLab(Discounts.class)) {
                IClassCoverage coverage = lab.analyze(Discounts.class);
                // apply: tres decisiones (vip, total > 100,000 y coupon != null) + 1
                assertThat(method(coverage, "apply").getComplexityCounter().getTotalCount()).isEqualTo(4);
                assertThat(method(coverage, "bonusPoints").getComplexityCounter().getTotalCount()).isEqualTo(3);
            }
        }
    }

    /** Los filtros: el bytecode que el compilador agrega no cuenta. */
    @Nested
    class Filters {

        @Test
        void enumAndStringSwitchesNeedOnlyTheCasesYouWrote() throws Exception {
            try (CoverageLab lab = new CoverageLab(Discounts.class)) {
                Class<?> discounts = lab.load(Discounts.class);
                for (Tier tier : Tier.values()) {
                    call(discounts, "bonusPoints", tier);
                }
                for (String state : List.of("CDMX", "EDOMEX", "NL", "JAL")) {
                    call(discounts, "region", state);
                }
                IClassCoverage coverage = lab.analyze(Discounts.class);
                // sin filtros quedarían la rama MatchException del enum y las de hashCode/equals del string
                assertThat(method(coverage, "bonusPoints").getBranchCounter().getMissedCount()).isZero();
                assertThat(method(coverage, "region").getBranchCounter().getMissedCount()).isZero();
            }
        }

        @Test
        void tryWithResourcesHidesItsSyntheticBranches(@TempDir Path tmp) throws Exception {
            Path file = Files.writeString(tmp.resolve("pedido.txt"), "CAF-0001\n");
            try (CoverageLab lab = new CoverageLab(Discounts.class)) {
                call(lab.load(Discounts.class), "firstLine", file);
                IMethodCoverage firstLine = method(lab.analyze(Discounts.class), "firstLine");
                assertThat(firstLine.getBranchCounter().getTotalCount()).isZero(); // las ramas de close() no se cuentan
                assertThat(firstLine.getLineCounter().getMissedCount()).isZero();
            }
        }

        @Test
        void recordsCountOnlyWhatYouWrote() throws Exception {
            try (CoverageLab lab = new CoverageLab(Coupon.class)) {
                lab.load(Coupon.class).getConstructors()[0].newInstance("BIEN10", 10);
                IClassCoverage coverage = lab.analyze(Coupon.class);
                assertThat(coverage.getMethods()).extracting(IMethodCoverage::getName)
                        .doesNotContain("equals", "hashCode", "toString");    // generados: filtrados
                assertThat(method(coverage, "<init>").getLineCounter().getMissedCount()).isEqualTo(1); // el throw
            }
        }
    }

    /** El formato de los datos y el agente del build. */
    @Nested
    class Data {

        @Test
        void executionDataRoundTripsThroughTheExecFormat() throws Exception {
            try (CoverageLab lab = new CoverageLab(Discounts.class)) {
                call(lab.load(Discounts.class), "bonusPoints", Tier.BASIC);
                ExecutionDataStore store = lab.collect();
                ByteArrayOutputStream exec = new ByteArrayOutputStream(); // lo que el agente vuelca en jacoco.exec
                ExecutionDataWriter writer = new ExecutionDataWriter(exec);
                store.accept(writer);

                ExecutionDataReader reader = new ExecutionDataReader(new ByteArrayInputStream(exec.toByteArray()));
                ExecutionDataStore read = new ExecutionDataStore();
                reader.setExecutionDataVisitor(read);
                reader.setSessionInfoVisitor(new SessionInfoStore());
                reader.read();
                assertThat(read.getContents()).hasSameSizeAs(store.getContents());
                assertThat(read.getContents().iterator().next().getProbes())
                        .containsExactly(store.getContents().iterator().next().getProbes());
            }
        }

        @Test
        void theBuildRunsTheTestsUnderTheJacocoAgent() {
            List<String> args = ManagementFactory.getRuntimeMXBean().getInputArguments();
            assumeThat(args).as("solo bajo Maven (prepare-agent)").anyMatch(a -> a.startsWith("-javaagent:"));
            assertThat(args).anyMatch(a -> a.contains("org.jacoco.agent") && a.contains("destfile="));
        }
    }
}
