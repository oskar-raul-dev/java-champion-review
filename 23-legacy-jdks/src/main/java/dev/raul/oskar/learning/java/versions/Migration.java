package dev.raul.oskar.learning.java.versions;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Corre los {@link Probes} en cada JDK: compila con su {@code javac} y ejecuta con su {@code java}, y clasifica el
 * resultado. Es la "prueba de humo en cada LTS" de una migración: saber en qué salto rompe cada cosa.
 */
public final class Migration {

    /** Qué pasó con un programa en una JDK. */
    public enum Outcome { OK, WARNS, COMPILE_ERROR, RUNTIME_ERROR }

    public record Result(Outcome outcome, String output) {
    }

    private Migration() {
    }

    public static Result run(Jdks.Jdk jdk, String className, String source) {
        try {
            Path dir = Files.createTempDirectory("probe-" + jdk.feature());
            Path file = Files.writeString(dir.resolve(className + ".java"), source);
            Path out = Files.createDirectories(dir.resolve("out"));
            String compile = exec(List.of(jdk.bin("javac").toString(), "-nowarn", "-encoding", "UTF-8", "-d", out.toString(),
                    file.toString()));
            if (!Files.exists(out.resolve(className + ".class"))) {
                return new Result(Outcome.COMPILE_ERROR, compile);
            }
            String run = exec(List.of(jdk.bin("java").toString(), "-cp", out.toString(), className));
            if (run.contains("Exception in thread")) {
                return new Result(Outcome.RUNTIME_ERROR, run);
            }
            String lower = run.toLowerCase(Locale.ROOT);
            return new Result(lower.contains("warning") ? Outcome.WARNS : Outcome.OK, run);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** La matriz programa × JDK para las JDK instaladas. */
    public static Map<String, Map<Integer, Outcome>> matrix(List<Jdks.Jdk> jdks) {
        Map<String, Map<Integer, Outcome>> matrix = new LinkedHashMap<>();
        Probes.SOURCES.forEach((name, source) -> {
            Map<Integer, Outcome> row = new LinkedHashMap<>();
            for (Jdks.Jdk jdk : jdks) {
                row.put(jdk.feature(), run(jdk, name, source).outcome());
            }
            matrix.put(name, row);
        });
        return matrix;
    }

    /** {@code jdeps --jdk-internals}: qué APIs internas del JDK usan unos {@code .class} (lo que rompe al migrar). */
    public static String jdkInternals(Jdks.Jdk jdeps, Path classes) {
        return exec(List.of(jdeps.bin("jdeps").toString(), "--jdk-internals", classes.toString()));
    }

    /** {@code jdeprscan}: uso de APIs deprecadas para remoción, frente a la API de una versión. */
    public static String deprecatedForRemoval(Jdks.Jdk tool, Path classes, int release) {
        return exec(List.of(tool.bin("jdeprscan").toString(), "--for-removal", "--release", Integer.toString(release),
                "--class-path", classes.toString(), "ThreadStop"));
    }

    static String exec(List<String> command) {
        try {
            Process p = new ProcessBuilder(new ArrayList<>(command)).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!p.waitFor(60, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                throw new IllegalStateException("no terminó: " + command);
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
