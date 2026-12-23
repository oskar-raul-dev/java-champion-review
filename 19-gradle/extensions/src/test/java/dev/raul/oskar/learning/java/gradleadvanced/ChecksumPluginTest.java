package dev.raul.oskar.learning.java.gradleadvanced;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pruebas funcionales con TestKit: cada una arma un proyecto de verdad en un directorio temporal, le aplica el plugin
 * (con el classpath que prepara {@code java-gradle-plugin}) y corre Gradle con {@link GradleRunner}.
 */
class ChecksumPluginTest {

    @TempDir
    Path project;

    @BeforeEach
    void writeProject() throws IOException {
        Files.writeString(project.resolve("settings.gradle.kts"), "rootProject.name = \"tienda\"\n");
        Files.writeString(project.resolve("build.gradle.kts"), """
                plugins {
                    base
                    id("dev.raul.oskar.checksums")
                }
                checksums {
                    sources.from(fileTree("datos"))
                }
                """);
        Path data = Files.createDirectories(project.resolve("datos"));
        Files.writeString(data.resolve("precios.csv"), "CAF-0001,120.00\n");
        Files.writeString(data.resolve("stock.csv"), "CAF-0001,5\n");
    }

    private BuildResult gradle(String... args) {
        return GradleRunner.create().withProjectDir(project.toFile()).withPluginClasspath().withArguments(args).build();
    }

    @Test
    void itWritesOneChecksumPerFile() throws IOException {
        BuildResult result = gradle("checksums");
        assertThat(result.task(":checksums").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
        assertThat(result.getOutput()).contains("checksums: 2 procesados, 0 borrados (completo)");
        assertThat(Files.readString(project.resolve("build/checksums/precios.csv.sha256")).strip()).hasSize(64); // SHA-256 en hex
    }

    @Test
    void aSecondRunIsUpToDate() {
        gradle("checksums");
        assertThat(gradle("checksums").task(":checksums").getOutcome()).isEqualTo(TaskOutcome.UP_TO_DATE);
    }

    @Test
    void onlyTheChangedFileIsProcessedAgain() throws IOException {
        gradle("checksums");
        Files.writeString(project.resolve("datos/stock.csv"), "CAF-0001,4\n");
        Files.delete(project.resolve("datos/precios.csv"));
        BuildResult result = gradle("checksums");
        assertThat(result.getOutput()).contains("checksums: 1 procesados, 1 borrados (incremental)");
        assertThat(project.resolve("build/checksums/precios.csv.sha256")).doesNotExist();
    }

    @Test
    void theBuildCacheRestoresTheOutputAfterAClean() {
        gradle("checksums", "--build-cache");
        gradle("clean");
        BuildResult result = gradle("checksums", "--build-cache");
        assertThat(result.task(":checksums").getOutcome()).isEqualTo(TaskOutcome.FROM_CACHE); // no se ejecutó: vino de la caché
    }

    @Test
    void theExtensionIsReadLazily() throws IOException {
        Files.writeString(project.resolve("build.gradle.kts"),
                Files.readString(project.resolve("build.gradle.kts")) + "checksums { algorithm = \"MD5\" }\n");
        gradle("checksums");
        assertThat(project.resolve("build/checksums/stock.csv.md5")).exists(); // configurado después de aplicar el plugin
    }

    @Test
    void theTaskIsNotConfiguredUnlessSomethingNeedsIt() {
        assertThat(gradle("help", "--info").getOutput()).doesNotContain("[checksums] configurando la tarea");
        assertThat(gradle("checksums", "--info").getOutput()).contains("[checksums] configurando la tarea");
    }

    @Test
    void assembleDependsOnTheTaskWhenBaseIsApplied() {
        assertThat(gradle("assemble").task(":checksums")).isNotNull();
    }

    @Test
    void itWorksWithTheConfigurationCache() {
        gradle("checksums", "--configuration-cache");
        BuildResult second = gradle("checksums", "--configuration-cache");
        assertThat(second.getOutput()).contains("Reusing configuration cache.");
    }
}
