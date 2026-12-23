package dev.raul.oskar.learning.java.modules.app;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Las pruebas corren cada caso en una JVM aparte, con el classpath o con el module path, sobre las clases ya compiladas
 * de los tres módulos ({@code ../api/target/classes}, …). Así se ve la misma aplicación con y sin JPMS.
 */
class ModulesTest {

    private static final Path API = Path.of("../api/target/classes").toAbsolutePath().normalize();
    private static final Path IMPL = Path.of("../impl/target/classes").toAbsolutePath().normalize();
    private static final Path APP = Path.of("target/classes").toAbsolutePath().normalize();
    private static final String APP_MODULE = "dev.raul.oskar.learning.java.modules.app";
    private static final String MAIN = "dev.raul.oskar.learning.java.modules.app.Main";
    private static final String SEP = java.io.File.pathSeparator;

    @BeforeAll
    static void classesExist() {
        assertThat(Files.isDirectory(API) && Files.isDirectory(IMPL) && Files.isDirectory(APP))
                .as("compila los tres módulos antes (mvn verify en 07-modules)").isTrue();
    }

    static String java(String... args) throws IOException, InterruptedException {
        List<String> cmd = new ArrayList<>();
        cmd.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        cmd.addAll(List.of(args));
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(p.waitFor(60, TimeUnit.SECONDS)).isTrue();
        return out;
    }

    static String modulePath() {
        return API + SEP + IMPL + SEP + APP;
    }

    @Nested
    class OnTheModulePath {

        @Test
        void theServiceLoaderFindsTheProvidersThroughModuleInfo() throws Exception {
            String out = java("-p", modulePath(), "-m", APP_MODULE + "/" + MAIN);
            assertThat(out).contains("Comisiones sobre 1,000.00: {efectivo=0, tarjeta=2900}");
            assertThat(out).contains("¿Corre en un módulo con nombre? true");
        }

        @Test
        void reflectionCannotReachANonExportedPackage() throws Exception {
            String out = java("-p", modulePath(), "-m", APP_MODULE + "/" + MAIN);
            assertThat(out).contains("Reflexión sobre lo interno de la API: bloqueado: InaccessibleObjectException");
        }

        @Test
        void addOpensIsTheExplicitEscapeHatch() throws Exception {
            String out = java("-p", modulePath(),
                    "--add-opens", "dev.raul.oskar.learning.java.modules.api/dev.raul.oskar.learning.java.modules.api.internal=" + APP_MODULE,
                    "-m", APP_MODULE + "/" + MAIN);
            assertThat(out).contains("accedí: regla interna de redondeo");
        }

        @Test
        void aMissingModuleFailsAtStartupNotAtRuntime() throws Exception {
            String out = java("-p", IMPL + SEP + APP, "-m", APP_MODULE + "/" + MAIN); // falta la API
            assertThat(out).contains("Module dev.raul.oskar.learning.java.modules.api not found");
        }

        @Test
        void describeModuleShowsTheDeclarations() throws Exception {
            String out = java("-p", modulePath(), "--describe-module", "dev.raul.oskar.learning.java.modules.impl");
            assertThat(out).contains("requires dev.raul.oskar.learning.java.modules.api transitive")
                    .contains("provides dev.raul.oskar.learning.java.modules.api.PaymentProvider with");
        }
    }

    @Nested
    class OnTheClasspath {

        @Test
        void moduleInfoIsIgnoredSoProvidesIsNotSeen() throws Exception {
            String out = java("-cp", modulePath(), MAIN);
            assertThat(out).contains("Comisiones sobre 1,000.00: {}");   // sin META-INF/services no hay servicios
            assertThat(out).contains("¿Corre en un módulo con nombre? false");
        }

        @Test
        void andNothingIsEncapsulated() throws Exception {
            assertThat(java("-cp", modulePath(), MAIN)).contains("accedí: regla interna de redondeo");
        }
    }

    @Nested
    class TheJdkIsModularToo {

        @Test
        void deepReflectionIntoJavaBaseNeedsAddOpensSince17() throws Exception {
            Path probe = Files.createTempDirectory("probe").resolve("Probe.java");
            Files.writeString(probe, """
                    public class Probe {
                        public static void main(String[] a) throws Exception {
                            var f = String.class.getDeclaredField("value");
                            try { f.setAccessible(true); System.out.println("abierto"); }
                            catch (RuntimeException e) { System.out.println(e.getClass().getSimpleName()); }
                        }
                    }
                    """);
            assertThat(java(probe.toString())).contains("InaccessibleObjectException");
            assertThat(java("--add-opens", "java.base/java.lang=ALL-UNNAMED", probe.toString())).contains("abierto");
        }

        @Test
        void javaEeModulesAreGoneSince11() {
            assertThat(ModuleLayer.boot().findModule("java.xml.bind")).isEmpty();   // JAXB, removido en 11
            assertThat(ModuleLayer.boot().findModule("java.corba")).isEmpty();      // CORBA, removido en 11
            assertThat(ModuleLayer.boot().findModule("java.sql")).isPresent();      // lo que sigue
        }

        @Test
        void illegalAccessWasRemovedIn17() throws Exception {
            String out = java("--illegal-access=permit", "-version");
            assertThat(out).contains("Ignoring option --illegal-access");
        }
    }
}
