package dev.raul.oskar.learning.java.victims;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/**
 * Cada víctima corre en una JVM aparte y se diagnostica con las mismas herramientas que el tutorial
 * {@code 05-clidebug}: {@code jcmd} (Thread.print, GC.class_histogram) y los mensajes de la propia JVM. Si una receta
 * del tutorial deja de funcionar, falla aquí.
 */
@Timeout(120)
class VictimsTest {

    private static final Path JAVA_BIN = Path.of(System.getProperty("java.home"), "bin");

    @Nested
    class Hangs {

        @Test
        void aThreadDumpNamesTheDeadlock() throws Exception {
            try (Running victim = Running.start(List.of(), "Deadlock")) {
                String dump = jcmd(victim.pid(), "Thread.print");
                assertThat(dump).contains("Found one Java-level deadlock")
                        .contains("\"transfer-A-to-B\"").contains("\"transfer-B-to-A\"");
            }
        }

        @Test
        void contentionIsManyBlockedThreadsOnOneMonitor() throws Exception {
            try (Running victim = Running.start(List.of(), "Contention")) {
                Thread.sleep(300);
                String dump = jcmd(victim.pid(), "Thread.print");
                long blocked = dump.lines().filter(l -> l.contains("java.lang.Thread.State: BLOCKED (on object monitor)")).count();
                assertThat(blocked).isGreaterThan(30); // de 50; uno tiene el lock y duerme
                assertThat(dump).doesNotContain("Found one Java-level deadlock");
            }
        }

        @Test
        void theHotThreadIsTheOneWhoseCpuTimeGrows() throws Exception {
            try (Running victim = Running.start(List.of(), "CpuHog")) {
                double first = cpuMillis(jcmd(victim.pid(), "Thread.print"), "price-recalc");
                double idleFirst = cpuMillis(jcmd(victim.pid(), "Thread.print"), "idle-0");
                Thread.sleep(1000);
                String second = jcmd(victim.pid(), "Thread.print");
                assertThat(cpuMillis(second, "price-recalc") - first).isGreaterThan(500); // ~1,000 ms en 1 s
                assertThat(cpuMillis(second, "idle-0") - idleFirst).isLessThan(50);
            }
        }
    }

    @Nested
    class Memory {

        @Test
        void aHeapLeakLeavesADumpWhenTheJvmDies(@TempDir Path dir) throws Exception {
            Path dump = dir.resolve("heap.hprof");
            Finished result = Finished.run(List.of("-Xmx32m", "-XX:+HeapDumpOnOutOfMemoryError",
                    "-XX:HeapDumpPath=" + dump, "-XX:+ExitOnOutOfMemoryError"), "HeapLeak", "0");
            assertThat(result.exitCode()).isEqualTo(3); // ExitOnOutOfMemoryError sale con 3
            assertThat(result.output()).contains("Terminating due to java.lang.OutOfMemoryError: Java heap space");
            assertThat(dump).exists();
            assertThat(Files.size(dump)).isGreaterThan(10L * 1024 * 1024);
        }

        @Test
        void twoHistogramsShowWhatGrows() throws Exception {
            try (Running victim = Running.start(List.of(), "HeapLeak", "2000")) {
                Thread.sleep(500);
                long first = instances(jcmd(victim.pid(), "GC.class_histogram"), "HeapLeak$Session");
                Thread.sleep(2500);
                long second = instances(jcmd(victim.pid(), "GC.class_histogram"), "HeapLeak$Session");
                assertThat(second).isGreaterThan(first); // tras un GC completo: no es basura, es fuga
            }
        }

        @Test
        void eachAreaHasItsOwnOutOfMemoryError() {
            assertThat(Finished.run(List.of("-XX:MaxMetaspaceSize=32m", "-XX:+ExitOnOutOfMemoryError"), "MetaspaceLeak")
                    .output()).contains("OutOfMemoryError: Metaspace");
            assertThat(Finished.run(List.of("-XX:MaxDirectMemorySize=16m"), "DirectLeak").output())
                    .contains("OutOfMemoryError: Cannot reserve").contains("direct buffer memory");
        }
    }

    @Nested
    class Resources {

        @Test
        void aDescriptorLeakEndsInTooManyOpenFiles() {
            String command = "ulimit -n 128 && exec " + JAVA_BIN.resolve("java") + " -cp " + classes()
                    + " " + Main.class.getPackageName() + ".FdLeak";
            Finished result = Finished.exec(List.of("bash", "-c", command));
            assertThat(result.exitCode()).isEqualTo(1);
            assertThat(result.output()).contains("Too many open files");
        }

        @Test
        void synchronizedPinsVirtualThreadsInJava21() {
            Finished result = Finished.run(List.of("-Djdk.tracePinnedThreads=short"), "PinnedVirtualThreads");
            if (Runtime.version().feature() >= 24) { // JEP 491: ya no hay pinning que reportar
                assertThat(result.output()).doesNotContain("reason:MONITOR").contains("100 tareas de 20 ms");
                return;
            }
            assertThat(result.output()).contains("reason:MONITOR").contains("<== monitors:1");
        }

        @Test
        void theBuggyCheckoutReallyIsBuggy() {
            assertThat(Finished.run(List.of(), "BuggyCheckout").output())
                    .contains("Total: 44500 centavos (esperado: 39100)"); // el error que se busca con jdb
            assertThat(BuggyCheckout.discount(24_000, 10)).isZero();
        }
    }

    // --- herramientas -------------------------------------------------------------------------------------------

    private static final Pattern CPU = Pattern.compile("cpu=([\\d.]+)ms");

    /** El {@code cpu=} de la cabecera de un hilo en un thread dump de 21. */
    static double cpuMillis(String dump, String thread) {
        String header = dump.lines().filter(l -> l.startsWith("\"" + thread + "\"")).findFirst().orElseThrow();
        Matcher m = CPU.matcher(header);
        assertThat(m.find()).as(header).isTrue();
        return Double.parseDouble(m.group(1));
    }

    /** La columna de instancias de una clase en {@code GC.class_histogram} (0 si no aparece). */
    static long instances(String histogram, String simpleName) {
        return histogram.lines()
                .filter(l -> l.trim().endsWith("." + simpleName) || l.contains("." + simpleName + " "))
                .map(l -> l.trim().split("\\s+"))
                .mapToLong(cols -> Long.parseLong(cols[1]))
                .findFirst()
                .orElse(0);
    }

    static String jcmd(long pid, String command) {
        Finished result = Finished.exec(List.of(JAVA_BIN.resolve("jcmd").toString(), Long.toString(pid), command));
        assertThat(result.exitCode()).as(result.output()).isZero();
        return result.output();
    }

    static String classes() {
        try {
            return Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    static List<String> javaCommand(List<String> flags, String victim, String... args) {
        List<String> command = new ArrayList<>();
        command.add(JAVA_BIN.resolve("java").toString());
        command.addAll(flags);
        command.addAll(List.of("-cp", classes(), Main.class.getPackageName() + "." + victim));
        command.addAll(List.of(args));
        return command;
    }

    /** Una víctima que corre hasta que la cierran; {@code start} espera la línea "listo" con el PID. */
    record Running(Process process, long pid) implements AutoCloseable {

        static Running start(List<String> flags, String victim, String... args) throws IOException {
            Process process = new ProcessBuilder(javaCommand(flags, victim, args)).redirectErrorStream(true).start();
            BufferedReader out = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            String line = out.readLine();
            assertThat(line).as("la víctima no arrancó").isNotNull().contains("listo");
            Thread drain = new Thread(() -> out.lines().forEach(l -> { }), "drain-" + victim); // que no se llene el pipe
            drain.setDaemon(true);
            drain.start();
            return new Running(process, process.pid());
        }

        @Override
        public void close() {
            process.destroyForcibly();
            try {
                process.waitFor(10, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // un close() que lanza InterruptedException hace avisar a -Xlint:try
            }
        }
    }

    /** Una víctima (o un comando) que termina sola. */
    record Finished(int exitCode, String output) {

        static Finished run(List<String> flags, String victim, String... args) {
            return exec(javaCommand(flags, victim, args));
        }

        static Finished exec(List<String> command) {
            try {
                Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
                String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                assertThat(process.waitFor(90, TimeUnit.SECONDS)).isTrue();
                return new Finished(process.exitValue(), output);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
        }
    }
}
