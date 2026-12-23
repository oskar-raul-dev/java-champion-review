package dev.raul.oskar.learning.java.pitest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.pitest.mutationtest.config.PluginServices;
import org.pitest.mutationtest.config.ReportOptions;
import org.pitest.mutationtest.tooling.CombinedStatistics;
import org.pitest.mutationtest.tooling.EntryPoint;
import org.pitest.testapi.TestGroupConfig;
import org.pitest.util.Verbosity;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * PIT corrido desde una prueba con la API de {@code pitest-entry} (la misma que usan sus plugins de Maven y Gradle),
 * sobre {@link ShippingRules} con dos suites: la débil, con 100 % de cobertura de líneas, y la buena. Cada corrida
 * tarda unos segundos: lanza JVMs hijas (<em>minions</em>) que corren los mutantes.
 */
class PitestTest {

    /** Lo que importa de una corrida: los números y los mutantes vivos (método, línea y mutador). */
    record Run(CombinedStatistics stats, List<String> survivors) {
        long coveredLines() {
            return stats.getCoverageSummary().getNumberOfCoveredLines();
        }

        long lines() {
            return stats.getCoverageSummary().getNumberOfLines();
        }

        int score() {
            return stats.getMutationStatistics().getPercentageDetected();
        }
    }

    static Run pit(Class<?> suite, Path reportDir, List<String> mutators) throws Exception {
        ReportOptions options = new ReportOptions();
        options.setTargetClasses(List.of(ShippingRules.class.getName()));
        Predicate<String> onlySuite = name -> name.equals(suite.getName());
        options.setTargetTests(List.of(onlySuite));
        options.setClassPathElements(Arrays.asList(System.getProperty("java.class.path").split(File.pathSeparator)));
        options.setSourceDirs(List.of(Path.of("src/main/java")));
        options.setReportDir(reportDir.toString());
        options.setMutators(mutators);
        options.setGroupConfig(new TestGroupConfig());
        options.setNumberOfThreads(2);
        options.setVerbosity(Verbosity.QUIET);
        options.setShouldCreateTimestampedReports(false);
        options.setTimeoutConstant(4_000);
        options.setTimeoutFactor(1.25f);
        options.setFailWhenNoMutations(true);
        options.setInputEncoding(java.nio.charset.StandardCharsets.UTF_8);
        options.setOutputEncoding(java.nio.charset.StandardCharsets.UTF_8);
        options.addOutputFormats(List.of("XML"));

        var result = new EntryPoint().execute(new File("."), options, PluginServices.makeForContextLoader(), new HashMap<>());
        if (result.getError().isPresent()) {
            throw result.getError().get();
        }
        return new Run(result.getStatistics().orElseThrow(), survivors(reportDir.resolve("mutations.xml")));
    }

    static List<String> survivors(Path xml) throws Exception {
        var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.toFile());
        NodeList mutations = doc.getElementsByTagName("mutation");
        return Stream.iterate(0, i -> i < mutations.getLength(), i -> i + 1)
                .map(i -> (Element) mutations.item(i))
                .filter(m -> m.getAttribute("status").equals("SURVIVED"))
                .map(m -> text(m, "mutatedMethod") + ":" + text(m, "lineNumber") + " " + text(m, "description"))
                .collect(Collectors.toList());
    }

    private static String text(Element e, String tag) {
        return e.getElementsByTagName(tag).item(0).getTextContent();
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    class WeakVersusGood {

        Run weak;
        Run good;

        @BeforeAll
        void runPitTwice(@TempDir Path tmp) throws Exception {
            weak = pit(ShippingRulesWeakSuite.class, Files.createDirectory(tmp.resolve("weak")), List.of("DEFAULTS"));
            good = pit(ShippingRulesTest.class, Files.createDirectory(tmp.resolve("good")), List.of("DEFAULTS"));
        }

        @Test
        void fullLineCoverageDoesNotMeanGoodTests() {
            assertThat(weak.coveredLines()).isEqualTo(weak.lines()); // 100 % de líneas…
            assertThat(weak.score()).isLessThan(50);                  // …y menos de la mitad de los mutantes muertos
            assertThat(weak.survivors()).anyMatch(s -> s.contains("removed call to java/util/function/Consumer::accept"))
                    .anyMatch(s -> s.contains("changed conditional boundary"));
        }

        @Test
        void theGoodSuiteKillsEverythingButTheEquivalentMutants() {
            assertThat(good.coveredLines()).isEqualTo(good.lines());
            assertThat(good.survivors()).containsExactlyInAnyOrder(
                    // weightGrams <= 1000 → < 1000, y la condición cambiada por false: la rama de abajo da extraKg = 0
                    // para cualquier peso de 1 a 1000. Dos equivalentes que dicen algo: la rama entera sobra
                    "costCents:34 changed conditional boundary",
                    "costCents:34 removed conditional - replaced comparison check with false",
                    "zoneDistance:52 changed conditional boundary"); // from >= to → >: con from == to, las dos dan 0
            var stats = good.stats().getMutationStatistics();
            assertThat(stats.getTotalDetectedMutations()).isEqualTo(stats.getTotalMutations() - 3);
            assertThat(good.score()).isGreaterThan(weak.score() * 2);
        }

        @Test
        void pitOnlyRunsTheTestsThatCoverEachMutant() {
            long mutants = good.stats().getMutationStatistics().getTotalMutations();
            long testsRun = good.stats().getMutationStatistics().getNumberOfTestsRun();
            assertThat(testsRun).isLessThan(mutants * 7); // 7 pruebas × cada mutante sería lo ingenuo
        }
    }

    @Test
    void theEquivalentMutantReallyBehavesTheSame() {
        // La prueba más directa de que zoneDistance con > en lugar de >= no cambia nada: comparar las dos versiones
        for (int from = -5; from <= 5; from++) {
            for (int to = -5; to <= 5; to++) {
                int mutated = from > to ? from - to : to - from;
                assertThat(ShippingRules.zoneDistance(from, to)).isEqualTo(mutated);
            }
        }
    }
}
