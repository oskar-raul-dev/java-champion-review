package dev.raul.oskar.learning.java.gc;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * Corre una JVM hija con los flags pedidos. Todo lo que cambia el GC (el recolector, el heap, el log) se decide al
 * arrancar, así que cada experimento necesita su propia JVM; además, un {@code OutOfMemoryError} o un flag inválido
 * no tumban la JVM de las pruebas.
 */
public final class ChildJvm {

    /** Lo que dejó la JVM hija: código de salida, salida estándar y de error juntas, y lo que tardó. */
    public record Result(int exitCode, String output, Duration elapsed) {

        public List<String> lines() {
            return output.lines().toList();
        }
    }

    private static final Duration TIMEOUT = Duration.ofMinutes(2);

    private ChildJvm() {
    }

    /** Corre {@code mainClass} (del classpath de esta JVM) con la JDK y los flags dados. */
    public static Result run(Path javaHome, List<String> jvmArgs, String mainClass, String... args) {
        List<String> command = new ArrayList<>();
        command.add(javaHome.resolve("bin").resolve("java").toString());
        command.addAll(jvmArgs);
        command.add("-cp");
        command.add(ownClasses().toString());
        command.add(mainClass);
        command.addAll(List.of(args));
        return exec(command);
    }

    /** {@code java <flags> -version}: lo mínimo para saber si una JDK acepta un flag. */
    public static Result version(Path javaHome, List<String> flags) {
        List<String> command = new ArrayList<>();
        command.add(javaHome.resolve("bin").resolve("java").toString());
        command.addAll(flags);
        command.add("-version");
        return exec(command);
    }

    private static Result exec(List<String> command) {
        long start = System.nanoTime();
        Path workDir = null;
        try {
            // Un directorio de trabajo propio: flags como -Xloggc:gc.log escriben ahí y no en el repo
            workDir = Files.createTempDirectory("child-jvm");
            Process process = new ProcessBuilder(command).directory(workDir.toFile()).redirectErrorStream(true).start();
            // Leer antes de esperar: si la salida llena el búfer del pipe, la hija se bloquea
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!process.waitFor(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)) {
                process.destroyForcibly();
                throw new IllegalStateException("La JVM hija no terminó en " + TIMEOUT + ": " + command);
            }
            return new Result(process.exitValue(), output, Duration.ofNanos(System.nanoTime() - start));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } finally {
            deleteQuietly(workDir);
        }
    }

    /**
     * El directorio de clases de esta sección ({@code target/classes}). No sirve {@code java.class.path}: con
     * {@code exec:java} es el classpath de Maven, no el del proyecto.
     */
    static Path ownClasses() {
        try {
            return Path.of(ChildJvm.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void deleteQuietly(Path dir) {
        if (dir == null) {
            return;
        }
        try (Stream<Path> paths = Files.walk(dir)) {
            paths.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        } catch (IOException e) {
            // un temporal que no se pudo borrar no es un error de la prueba
        }
    }
}
