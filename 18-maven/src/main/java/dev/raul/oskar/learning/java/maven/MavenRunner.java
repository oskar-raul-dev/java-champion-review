package dev.raul.oskar.learning.java.maven;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * Corre el Maven 3.10.0 que bajó el wrapper ({@code ~/.m2/wrapper/dists}) sobre un proyecto de prueba, en otro
 * proceso. El repositorio local es uno temporal y todo se resuelve desde el {@code ~/.m2} real usado como
 * <em>mirror</em> de solo lectura: sin red y sin ensuciar el repositorio del usuario.
 */
public final class MavenRunner {

    /** El resultado de una corrida: código de salida y salida completa. */
    public record Result(int exitCode, String output) {
        public boolean ok() {
            return exitCode == 0;
        }
    }

    private final Path mvn;
    private final Path settings;
    private final Path localRepo;

    public MavenRunner(Path work) throws IOException {
        this.mvn = findMaven();
        this.localRepo = Files.createDirectories(work.resolve("repo-local"));
        Path userRepo = Path.of(System.getProperty("user.home"), ".m2", "repository");
        this.settings = Files.writeString(work.resolve("settings.xml"), """
                <settings>
                  <mirrors>
                    <!-- todo lo que no sea el repositorio "falso" de las pruebas sale del ~/.m2 real, como si fuera remoto -->
                    <mirror>
                      <id>m2-del-usuario</id>
                      <mirrorOf>*,!falso</mirrorOf>
                      <url>%s</url>
                    </mirror>
                  </mirrors>
                </settings>
                """.formatted(userRepo.toUri()));
    }

    public Result run(Path project, String... args) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>(List.of(mvn.toString(), "-B", "-s", settings.toString(),
                "-Dmaven.repo.local=" + localRepo, "-Daether.remoteRepositoryFilter.prefixes=false"));
        command.addAll(List.of(args));
        ProcessBuilder pb = new ProcessBuilder(command).directory(project.toFile()).redirectErrorStream(true);
        pb.environment().put("JAVA_HOME", System.getProperty("java.home"));
        pb.environment().remove("MAVEN_OPTS");
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (!p.waitFor(180, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            throw new IOException("Maven no terminó");
        }
        return new Result(p.exitValue(), out);
    }

    static Path findMaven() throws IOException {
        Path dists = Path.of(System.getProperty("user.home"), ".m2", "wrapper", "dists");
        try (Stream<Path> files = Files.walk(dists)) {
            return files.filter(p -> p.endsWith(Path.of("bin", "mvn")) && p.toString().contains("apache-maven-3.10.0"))
                    .findFirst()
                    .orElseThrow(() -> new IOException("corre ./mvnw una vez para que el wrapper baje Maven 3.10.0"));
        }
    }
}
