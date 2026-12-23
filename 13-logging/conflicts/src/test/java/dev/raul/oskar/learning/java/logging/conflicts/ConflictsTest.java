package dev.raul.oskar.learning.java.logging.conflicts;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.apache.commons.logging.LogFactory;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

class ConflictsTest {

    private static ListAppender<ILoggingEvent> captureRoot() {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        ListAppender<ILoggingEvent> list = new ListAppender<>();
        list.setContext(context);
        list.start();
        context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME).addAppender(list);
        return list;
    }

    @Test
    void julAndCommonsLoggingEndUpInLogback() {
        ListAppender<ILoggingEvent> list = captureRoot();
        Bridges.routeJulToSlf4j();
        java.util.logging.Logger.getLogger("ct.tomcat").warning("desde JUL");
        LogFactory.getLog("ct.libreria").warn("desde Commons Logging");
        assertThat(list.list).extracting(e -> e.getLoggerName() + ": " + e.getFormattedMessage())
                .contains("ct.tomcat: desde JUL", "ct.libreria: desde Commons Logging");
        assertThat(LogFactory.getLog("ct.x").getClass().getName()).contains("Slf4j"); // JCL 1.3+ detecta SLF4J solo
    }

    @Test
    void slf4jFindsItsProviderWithServiceLoader() {
        assertThat(LoggerFactory.getILoggerFactory()).isInstanceOf(LoggerContext.class); // Logback, encontrado por ServiceLoader
    }

    private static String run(String... jars) throws Exception {
        String classpath = String.join(File.pathSeparator, jars) + File.pathSeparator + System.getProperty("java.class.path")
                .lines().findFirst().orElseThrow().split(File.pathSeparator)[0]; // test-classes, con Hello
        Process p = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", classpath, Hello.class.getName()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(p.waitFor(30, TimeUnit.SECONDS)).isTrue();
        return out;
    }

    private static String jar(String name) {
        return Path.of("target/jars").resolve(name + "-2.0.20.jar").toString();
    }

    @Test
    void twoProvidersMakeSlf4jChooseOneAndComplain() throws Exception {
        String out = run(jar("slf4j-api"), jar("slf4j-simple"), jar("slf4j-nop"));
        assertThat(out).contains("Class path contains multiple SLF4J providers.").contains("Actual provider is of type");
    }

    @Test
    void noProviderMeansSilenceWithAWarning() throws Exception {
        String out = run(jar("slf4j-api"));
        assertThat(out).contains("No SLF4J providers were found.").contains("Defaulting to no-operation (NOP) logger")
                .doesNotContain("hola desde la JVM hija"); // el mensaje de la app se pierde
    }

    @Test
    void withExactlyOneProviderItJustWorks() throws Exception {
        assertThat(run(jar("slf4j-api"), jar("slf4j-simple"))).contains("INFO hola - hola desde la JVM hija").doesNotContain("SLF4J");
    }
}
