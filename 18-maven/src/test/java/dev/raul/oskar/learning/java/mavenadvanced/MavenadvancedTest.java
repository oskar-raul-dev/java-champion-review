package dev.raul.oskar.learning.java.mavenadvanced;

import static org.assertj.core.api.Assertions.assertThat;

import dev.raul.oskar.learning.java.maven.MavenRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarFile;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

/**
 * El plugin y la extensión de {@code 18-maven/extensions}, instalados en un repositorio temporal y usados desde un
 * proyecto consumidor, todo con el Maven del wrapper en procesos hijos.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MavenadvancedTest {

    private Path work;
    private MavenRunner maven;
    private Path extensions;

    @BeforeAll
    void installPluginAndExtension(@TempDir Path dir) throws Exception {
        work = dir;
        maven = new MavenRunner(work);
        extensions = Path.of("extensions").toAbsolutePath();
        MavenRunner.Result install = maven.run(extensions, "install", "-q", "-DskipTests");
        assertThat(install.ok()).as(install.output()).isTrue();
    }

    private Path localRepo(String artifact) {
        return work.resolve("repo-local/dev/raul/oskar/learning/java").resolve(artifact).resolve("0.1.0-SNAPSHOT");
    }

    @Nested
    class ThePlugin {

        @Test
        void itCarriesADescriptorGeneratedFromTheAnnotations() throws IOException {
            Path jar;
            try (Stream<Path> files = Files.list(localRepo("stamp-maven-plugin"))) {
                jar = files.filter(p -> p.toString().endsWith(".jar")).findFirst().orElseThrow();
            }
            try (JarFile plugin = new JarFile(jar.toFile())) {
                String descriptor = new String(plugin.getInputStream(plugin.getEntry("META-INF/maven/plugin.xml")).readAllBytes());
                assertThat(descriptor).contains("<goalPrefix>stamp</goalPrefix>", "<goal>stamp</goal>",
                        "<phase>generate-sources</phase>", "<name>packageName</name>", "<required>true</required>",
                        "${stamp.package}"); // todo salió de @Mojo y @Parameter
            }
        }

        @Test
        void aConsumerCompilesCodeThePluginGenerated() throws Exception {
            Path app = Consumer.write(work.resolve("consumidor"), "tienda.info", "");
            MavenRunner.Result build = maven.run(app, "package");
            assertThat(build.ok()).as(build.output()).isTrue();
            assertThat(build.output()).contains("--- stamp:0.1.0-SNAPSHOT:stamp (default) @ tienda-app ---")
                    .contains("BuildInfo generada en");
            String generated = Files.readString(app.resolve("target/generated-sources/stamp/tienda/info/BuildInfo.java"));
            assertThat(generated).contains("NAME = \"tienda-app\"", "VERSION = \"2.5.0\"");
            assertThat(app.resolve("target/classes/tienda/info/BuildInfo.class")).exists(); // compilada como cualquier fuente
        }

        @Test
        void aBadParameterIsAFailureNotAnError() throws Exception {
            Path app = Consumer.write(work.resolve("consumidor-mal"), "Tienda.Info", "");
            MavenRunner.Result build = maven.run(app, "generate-sources");
            assertThat(build.ok()).isFalse();
            assertThat(build.output()).contains("BUILD FAILURE").contains("stamp.package no es un paquete válido: Tienda.Info");
        }
    }

    @Nested
    class TheCoreExtension {

        @Test
        void itRunsAroundTheWholeSession() throws Exception {
            Path app = Consumer.write(work.resolve("consumidor-guard"), "tienda.info", "");
            MavenRunner.Result build = maven.run(app, "validate");
            assertThat(build.ok()).as(build.output()).isTrue();
            assertThat(build.output()).contains("[guard] 1 proyecto(s) en el reactor").contains("[guard] fin de la sesión: sin errores");
            assertThat(build.output().indexOf("[guard] 1 proyecto")).isLessThan(build.output().indexOf("Building tienda-app"));
        }

        @Test
        void itStopsTheBuildBeforeAnythingRuns() throws Exception {
            String snapshot = "<dependency><groupId>dev.raul.oskar.learning.java</groupId><artifactId>guard-extension</artifactId>"
                    + "<version>0.1.0-SNAPSHOT</version></dependency>";
            Path app = Consumer.write(work.resolve("consumidor-snapshot"), "tienda.info", snapshot);
            MavenRunner.Result relaxed = maven.run(app, "validate");
            assertThat(relaxed.ok()).isTrue();
            MavenRunner.Result strict = maven.run(app, "validate", "-Dguard.releases=true");
            assertThat(strict.ok()).isFalse();
            assertThat(strict.output()).contains("[guard] tienda-app depende de dev.raul.oskar.learning.java:guard-extension:0.1.0-SNAPSHOT")
                    .doesNotContain("Building tienda-app"); // ni un mojo corrió
        }
    }
}
