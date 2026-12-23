package dev.raul.oskar.learning.java.codequality;

import static org.assertj.core.api.Assertions.assertThat;

import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.ConfigurationLoader;
import com.puppycrawl.tools.checkstyle.PropertiesExpander;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.AuditListener;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.tools.ToolProvider;
import javax.xml.parsers.DocumentBuilderFactory;
import net.sourceforge.pmd.PMDConfiguration;
import net.sourceforge.pmd.PmdAnalysis;
import net.sourceforge.pmd.cpd.CPDConfiguration;
import net.sourceforge.pmd.cpd.CpdAnalysis;
import net.sourceforge.pmd.cpd.Match;
import net.sourceforge.pmd.lang.LanguageRegistry;
import net.sourceforge.pmd.reporting.RuleViolation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Las cuatro herramientas sobre el mismo archivo con olores ({@code src/test/resources/codequality/Smelly.java}), cada
 * una corrida como librería o como proceso: Checkstyle ve texto y tokens, PMD un AST con tipos, Error Prone el AST de
 * javac al compilar y SpotBugs el bytecode. La regla común es {@code new BigDecimal(double)}.
 */
class CodequalityTest {

    private static final Path SAMPLES = Path.of("src/test/resources/codequality");
    private static final Path SMELLY = SAMPLES.resolve("Smelly.java");
    private static final String CLASSPATH = System.getProperty("java.class.path");

    /** La línea (desde 1) del archivo con olores que contiene un texto. */
    static int lineOf(String text) throws Exception {
        List<String> lines = Files.readAllLines(SMELLY);
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains(text)) {
                return i + 1;
            }
        }
        throw new AssertionError("no está: " + text);
    }

    static int literalLine() throws Exception {
        return lineOf("new BigDecimal(0.16)");
    }

    static int commentLine() throws Exception {
        return lineOf("// Nunca escribas new BigDecimal(0.1)");
    }

    static int variableLine() throws Exception {
        return lineOf("new BigDecimal(amount)");
    }

    /** Un hallazgo: la regla y la línea. */
    record Finding(String rule, int line) {
    }

    static List<Finding> checkstyle(Path file) throws Exception {
        Checker checker = new Checker();
        checker.setModuleClassLoader(Checker.class.getClassLoader());
        checker.configure(ConfigurationLoader.loadConfiguration("config/checkstyle.xml",
                new PropertiesExpander(System.getProperties())));
        List<Finding> findings = new ArrayList<>();
        checker.addListener(new AuditListener() {
            @Override
            public void addError(AuditEvent event) {
                String id = event.getModuleId() != null ? event.getModuleId()
                        : event.getSourceName().replaceAll(".*\\.(\\w+)Check$", "$1");
                findings.add(new Finding(id, event.getLine()));
            }

            @Override
            public void auditStarted(AuditEvent event) {
            }

            @Override
            public void auditFinished(AuditEvent event) {
            }

            @Override
            public void fileStarted(AuditEvent event) {
            }

            @Override
            public void fileFinished(AuditEvent event) {
            }

            @Override
            public void addException(AuditEvent event, Throwable throwable) {
                throw new AssertionError(throwable);
            }
        });
        checker.process(List.of(file.toFile()));
        checker.destroy();
        return findings;
    }

    static List<Finding> pmd(Path file) {
        PMDConfiguration config = new PMDConfiguration();
        config.addRuleSet("config/pmd-ruleset.xml");
        config.addInputPath(file);
        // Para resolver tipos: el classpath y el jrt-fs.jar de la JDK (sin él, PMD avisa que adivina la versión)
        config.prependAuxClasspath(CLASSPATH);
        config.prependAuxClasspath(Path.of(System.getProperty("java.home"), "lib", "jrt-fs.jar").toString());
        config.setIgnoreIncrementalAnalysis(true); // sin caché: el aviso de "usa análisis incremental" sobra aquí
        try (PmdAnalysis pmd = PmdAnalysis.create(config)) {
            return pmd.performAnalysisAndCollectReport().getViolations().stream()
                    .map((RuleViolation v) -> new Finding(v.getRule().getName(), v.getBeginLine()))
                    .toList();
        }
    }

    /** javac en otro proceso, con Error Prone (y NullAway) como plugin: todo como aviso para ver todos los hallazgos. */
    static List<Finding> errorProne(Path file, Path out) throws Exception {
        List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "javac").toString()));
        for (String pkg : List.of("api", "file", "main", "model", "parser", "processing", "tree", "util")) {
            command.add("-J--add-exports=jdk.compiler/com.sun.tools.javac." + pkg + "=ALL-UNNAMED");
        }
        command.add("-J--add-opens=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED");
        command.add("-J--add-opens=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED");
        command.addAll(List.of("-XDcompilePolicy=simple", "--should-stop=ifError=FLOW", "-XDaddTypeAnnotationsToSymbol=true",
                "-processorpath", CLASSPATH, "-cp", CLASSPATH, "-d", out.toString(),
                "-Xplugin:ErrorProne -XepAllErrorsAsWarnings -Xep:NullAway:WARN -XepOpt:NullAway:OnlyNullMarked=true",
                file.toString()));
        Process javac = new ProcessBuilder(command).redirectErrorStream(true).start();
        String output = new String(javac.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(javac.waitFor(120, TimeUnit.SECONDS)).isTrue();
        Matcher m = Pattern.compile(":(\\d+): warning: \\[(\\w+)\\]").matcher(output);
        List<Finding> findings = new ArrayList<>();
        while (m.find()) {
            findings.add(new Finding(m.group(2), Integer.parseInt(m.group(1))));
        }
        return findings;
    }

    /** Compila con javac (sin plugins) y pasa SpotBugs por el bytecode, en otra JVM; lee su reporte XML. */
    static List<Finding> spotbugs(Path file, Path work) throws Exception {
        Path classes = Files.createDirectories(work.resolve("classes"));
        int status = ToolProvider.getSystemJavaCompiler().run(null, null, null,
                "-g", "-nowarn", "-proc:none", "-cp", CLASSPATH, "-d", classes.toString(), file.toString());
        assertThat(status).isZero();
        Path xml = work.resolve("spotbugs.xml");
        Process spotbugs = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", CLASSPATH, "edu.umd.cs.findbugs.FindBugs2", "-effort:max", "-low",
                "-xml:withMessages=" + xml, classes.toString())
                .redirectErrorStream(true).start();
        spotbugs.getInputStream().readAllBytes();
        assertThat(spotbugs.waitFor(120, TimeUnit.SECONDS)).isTrue();
        // Cada BugInstance trae la clase, el método y, como hijo directo, el SourceLine del lugar exacto del bug
        Document report = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.toFile());
        NodeList bugs = report.getElementsByTagName("BugInstance");
        List<Finding> findings = new ArrayList<>();
        for (int i = 0; i < bugs.getLength(); i++) {
            Element bug = (Element) bugs.item(i);
            int line = -1;
            for (Node child = bug.getFirstChild(); child != null; child = child.getNextSibling()) {
                if (child instanceof Element e && e.getTagName().equals("SourceLine") && e.hasAttribute("start")) {
                    line = Integer.parseInt(e.getAttribute("start"));
                    break;
                }
            }
            findings.add(new Finding(bug.getAttribute("type"), line));
        }
        return findings;
    }

    static Set<Integer> linesOf(List<Finding> findings, String rule) {
        return findings.stream().filter(f -> f.rule().equals(rule)).map(Finding::line).collect(Collectors.toCollection(TreeSet::new));
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    class OneSmellFourTools {

        List<Finding> checkstyle;
        List<Finding> pmd;
        List<Finding> errorProne;
        List<Finding> spotbugs;

        @BeforeAll
        void analyze(@TempDir Path tmp) throws Exception {
            checkstyle = checkstyle(SMELLY);
            pmd = pmd(SMELLY);
            errorProne = errorProne(SMELLY, Files.createDirectories(tmp.resolve("ep")));
            spotbugs = spotbugs(SMELLY, Files.createDirectories(tmp.resolve("sb")));
        }

        @Test
        void checkstyleMatchesTextSoItAlsoFlagsTheComment() throws Exception {
            assertThat(linesOf(checkstyle, "BigDecimalDouble")).containsExactly(commentLine(), literalLine());
        }

        @Test
        void pmdResolvesTypesSoItAlsoFlagsTheVariable() throws Exception {
            assertThat(linesOf(pmd, "AvoidDecimalLiteralsInBigDecimalConstructor"))
                    .containsExactly(literalLine(), variableLine());
        }

        @Test
        void errorProneFlagsTheLiteralWhileCompiling() throws Exception {
            assertThat(linesOf(errorProne, "BigDecimalLiteralDouble")).containsExactly(literalLine());
        }

        @Test
        void spotbugsFindsItInTheBytecode() throws Exception {
            assertThat(linesOf(spotbugs, "DMI_BIGDECIMAL_CONSTRUCTED_FROM_DOUBLE")).containsExactly(literalLine());
        }

        @Test
        void eachToolSeesItsOwnKindOfProblem() throws Exception {
            assertThat(checkstyle).extracting(Finding::rule)
                    .contains("TypeName", "AvoidStarImport", "NeedBraces");                // estilo
            assertThat(pmd).extracting(Finding::rule)
                    .contains("UnusedPrivateField", "CompareObjectsWithEquals", "SimplifyBooleanReturns",
                            "NoPrintStackTrace");                                           // prácticas, y la regla XPath propia
            assertThat(errorProne).extracting(Finding::rule).contains("ReferenceEquality"); // Integer == Integer
            assertThat(spotbugs).extracting(Finding::rule)
                    .contains("NP_NULL_ON_SOME_PATH", "RC_REF_COMPARISON");                 // bugs de flujo, en bytecode
            assertThat(linesOf(spotbugs, "NP_NULL_ON_SOME_PATH")).containsExactly(lineOf("return text.length();"));
        }
    }

    @Test
    void nullAwayRejectsAnUncheckedNullable(@TempDir Path tmp) throws Exception {
        List<Finding> findings = errorProne(SAMPLES.resolve("Lookup.java"), tmp);
        int line = Files.readAllLines(SAMPLES.resolve("Lookup.java")).indexOf("        return find(key).length();") + 1;
        assertThat(findings).containsExactly(new Finding("NullAway", line)); // usa el @Nullable sin revisarlo
    }

    @Test
    void cpdFindsTheCopyAndPaste() throws Exception {
        CPDConfiguration config = new CPDConfiguration();
        config.setMinimumTileSize(60);
        config.setOnlyRecognizeLanguage(LanguageRegistry.CPD.getLanguageById("java"));
        config.setInputPathList(List.of(SAMPLES.resolve("DuplicateA.java"), SAMPLES.resolve("DuplicateB.java")));
        List<Match> matches = new ArrayList<>();
        try (CpdAnalysis cpd = CpdAnalysis.create(config)) {
            cpd.performAnalysis(report -> matches.addAll(report.getMatches()));
        }
        assertThat(matches).hasSize(1);
        assertThat(matches.get(0).getTokenCount()).isGreaterThanOrEqualTo(60);
        assertThat(matches.get(0).getMarkCount()).isEqualTo(2);
    }

    @Test
    void theLessonCodeIsClean() throws Exception {
        Path prices = Path.of("src/main/java/dev/raul/oskar/learning/java/codequality/Prices.java");
        assertThat(checkstyle(prices)).isEmpty();
        assertThat(pmd(prices)).isEmpty();
        assertThat(new File("config/checkstyle.xml")).exists();
    }
}
