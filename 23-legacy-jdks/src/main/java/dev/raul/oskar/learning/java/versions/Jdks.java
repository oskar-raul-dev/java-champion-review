package dev.raul.oskar.learning.java.versions;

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
 * Las JDK instaladas con SDKMAN (decisión 20: nativas, sin contenedores), una por versión mayor. Es la misma idea que
 * {@code Jdks} de la lección {@code gc}; cada sección es un proyecto aparte y trae su copia.
 */
public final class Jdks {

    /** Una JDK: su versión mayor y su {@code JAVA_HOME}. */
    public record Jdk(int feature, Path home) {

        public Path bin(String tool) {
            return home.resolve("bin").resolve(tool);
        }
    }

    static final Path SDKMAN = Path.of(System.getProperty("user.home"), ".sdkman", "candidates", "java");
    private static final Pattern VERSION = Pattern.compile("JAVA_VERSION=\"(?:1\\.)?(\\d+)");

    /** Las LTS que el curso tiene instaladas. */
    public static final List<Integer> LTS = List.of(8, 11, 17, 21, 25);

    private Jdks() {
    }

    public static Optional<Jdk> find(int feature) {
        if (!Files.isDirectory(SDKMAN)) {
            return Optional.empty();
        }
        try (Stream<Path> dirs = Files.list(SDKMAN)) {
            return dirs.filter(d -> !Files.isSymbolicLink(d))
                    .map(Jdks::read)
                    .flatMap(Optional::stream)
                    .filter(j -> j.feature() == feature)
                    .min(Comparator.comparing(j -> j.home().toString()));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private static Optional<Jdk> read(Path home) {
        Path release = home.resolve("release");
        if (!Files.isRegularFile(release) || !Files.isExecutable(home.resolve("bin").resolve("javac"))) {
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
