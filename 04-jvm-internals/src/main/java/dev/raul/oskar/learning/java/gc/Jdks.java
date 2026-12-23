package dev.raul.oskar.learning.java.gc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Las JDKs instaladas con SDKMAN (decisión 20: corren nativas, sin contenedores). Cada una trae un archivo
 * {@code release} con su versión; de ahí se saca la versión mayor (8, 11, 17, 21, 25).
 */
public final class Jdks {

    /** Una JDK instalada: su versión mayor y su directorio (lo que iría en {@code JAVA_HOME}). */
    public record Jdk(int feature, Path home) {

        public Path java() {
            return home.resolve("bin").resolve("java");
        }
    }

    static final Path SDKMAN = Path.of(System.getProperty("user.home"), ".sdkman", "candidates", "java");
    private static final Pattern VERSION = Pattern.compile("JAVA_VERSION=\"(?:1\\.)?(\\d+)");

    private Jdks() {
    }

    /** La JDK que corre esta JVM. */
    public static Jdk current() {
        return new Jdk(Runtime.version().feature(), Path.of(System.getProperty("java.home")));
    }

    /** Todas las JDKs de SDKMAN, ordenadas por versión (vacía si SDKMAN no está). */
    public static List<Jdk> installed() {
        if (!Files.isDirectory(SDKMAN)) {
            return List.of();
        }
        try (Stream<Path> dirs = Files.list(SDKMAN)) {
            return dirs.filter(d -> !Files.isSymbolicLink(d)) // "current" y los alias apuntan a otra
                    .map(Jdks::read)
                    .flatMap(Optional::stream)
                    .sorted(Comparator.comparingInt(Jdk::feature).thenComparing(j -> j.home().toString()))
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    /** Una JDK de la versión mayor pedida, si está instalada. */
    public static Optional<Jdk> find(int feature) {
        if (feature == current().feature()) {
            return Optional.of(current());
        }
        return installed().stream().filter(j -> j.feature() == feature).findFirst();
    }

    static Optional<Jdk> read(Path home) {
        Path release = home.resolve("release");
        if (!Files.isRegularFile(release) || !Files.isExecutable(home.resolve("bin").resolve("java"))) {
            return Optional.empty();
        }
        try {
            Matcher m = VERSION.matcher(Files.readString(release));
            return m.find() ? Optional.of(new Jdk(Integer.parseInt(m.group(1)), home)) : Optional.empty();
        } catch (IOException e) {
            return Optional.empty();
        }
    }
}
