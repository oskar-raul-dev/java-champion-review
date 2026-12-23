package dev.raul.oskar.learning.java.maven;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

/**
 * Maven 3.10.0 corrido en otro proceso sobre proyectos de prueba armados en el momento, con un repositorio "falso" de
 * artefactos inventados: así se ve cómo resuelve dependencias, aplica scopes, ordena el reactor y arma el POM
 * efectivo. Cada corrida tarda un par de segundos.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MavenTest {

    private static final String TREE = "org.apache.maven.plugins:maven-dependency-plugin:3.11.0:tree";
    private static final String HELP = "org.apache.maven.plugins:maven-help-plugin:3.5.1:";

    private Path work;
    private FakeRepo repo;
    private MavenRunner maven;

    @BeforeAll
    void publishTheFakeLibraries(@TempDir Path dir) throws IOException {
        work = dir;
        repo = new FakeRepo(work.resolve("falso"))
                .publish("c", "1.0").publish("c", "2.0")
                .publish("b", "1.0", "c:2.0")          // b → c 2.0
                .publish("f", "1.0", "c:1.0")          // f → c 1.0 (misma profundidad que b)
                .publish("e", "1.0", "c:1.0")
                .publish("d", "1.0", "e:1.0")          // d → e → c 1.0 (más lejos)
                .publish("h", "1.0")
                .publish("g", "1.0", "h:1.0")
                .publishBom("bom", "1.0", "c:1.0");
        maven = new MavenRunner(work);
    }

    private Path project(String name, String extra, String... deps) throws IOException {
        Path dir = Files.createDirectories(work.resolve(name));
        Files.writeString(dir.resolve("pom.xml"), Poms.pom("demo", name, "1.0", "jar", Poms.repository(repo) + extra, deps));
        return dir;
    }

    /** Las líneas del árbol de dependencias, sin el prefijo de Maven. */
    private List<String> tree(Path project) throws Exception {
        MavenRunner.Result r = maven.run(project, TREE, "-Dverbose");
        assertThat(r.ok()).as(r.output()).isTrue();
        return r.output().lines().filter(l -> l.contains("fake:")).map(l -> l.replaceAll("^\\[INFO\\][ +|\\\\-]*", "")).toList();
    }

    @Nested
    class Mediation {

        @Test
        void nearestWins() throws Exception {
            List<String> tree = tree(project("cercano", "", "b:1.0", "d:1.0"));
            assertThat(tree).contains("fake:c:jar:2.0:compile")                                   // a profundidad 2, por b
                    .anyMatch(l -> l.contains("fake:c:jar:1.0:compile - omitted for conflict with 2.0")); // a profundidad 3, por d → e
        }

        @Test
        void atTheSameDepthTheFirstDeclarationWins() throws Exception {
            assertThat(tree(project("primero-b", "", "b:1.0", "f:1.0"))).contains("fake:c:jar:2.0:compile");
            assertThat(tree(project("primero-f", "", "f:1.0", "b:1.0"))).contains("fake:c:jar:1.0:compile"); // ¡el orden decide!
        }
    }

    @Nested
    class TakingControl {

        @Test
        void dependencyManagementPinsTransitiveVersions() throws Exception {
            List<String> tree = tree(project("gestionado", Poms.dependencyManagement("c:1.0"), "b:1.0"));
            assertThat(tree).anyMatch(l -> l.startsWith("fake:c:jar:1.0:compile") && l.contains("version managed from 2.0"));
        }

        @Test
        void aBomIsADependencyManagementYouImport() throws Exception {
            String importBom = "  <dependencyManagement><dependencies><dependency><groupId>fake</groupId><artifactId>bom</artifactId>"
                    + "<version>1.0</version><type>pom</type><scope>import</scope></dependency></dependencies></dependencyManagement>\n";
            assertThat(tree(project("con-bom", importBom, "b:1.0"))).anyMatch(l -> l.startsWith("fake:c:jar:1.0:compile"));
        }

        @Test
        void anExclusionCutsATransitiveDependency() throws Exception {
            assertThat(tree(project("excluido", "", "b:1.0:compile:c"))).containsExactly("fake:b:jar:1.0:compile");
        }

        @Test
        void scopesPropagateTransitively() throws Exception {
            List<String> tree = tree(project("scopes", "", "g:1.0:provided", "b:1.0:test"));
            assertThat(tree).contains("fake:g:jar:1.0:provided", "fake:h:jar:1.0:provided", // lo que trae algo provided, también
                    "fake:b:jar:1.0:test", "fake:c:jar:2.0:test");                      // lo que trae algo de test, también
        }

        @Test
        void theEnforcerTurnsConflictsIntoAFailedBuild() throws Exception {
            String enforcer = """
                      <build><plugins><plugin>
                        <groupId>org.apache.maven.plugins</groupId><artifactId>maven-enforcer-plugin</artifactId><version>3.7.0</version>
                        <executions><execution><id>convergencia</id><goals><goal>enforce</goal></goals>
                          <configuration><rules><dependencyConvergence/></rules></configuration></execution></executions>
                      </plugin></plugins></build>
                    """;
            MavenRunner.Result r = maven.run(project("enforcer", enforcer, "b:1.0", "d:1.0"), "validate");
            assertThat(r.ok()).isFalse();
            assertThat(r.output()).contains("Dependency convergence error for fake:c").contains("fake:c:jar:2.0", "fake:c:jar:1.0");
        }
    }

    @Nested
    class PomsAndLifecycle {

        @Test
        void theEffectivePomIsInterpolatedAndInherited() throws Exception {
            Path parent = Files.createDirectories(work.resolve("herencia"));
            Files.writeString(parent.resolve("pom.xml"), """
                    <project xmlns="http://maven.apache.org/POM/4.0.0">
                      <modelVersion>4.0.0</modelVersion>
                      <groupId>demo</groupId><artifactId>padre</artifactId><version>3.1</version><packaging>pom</packaging>
                      <properties><tienda.iva>0.16</tienda.iva></properties>
                      <modules><module>hijo</module></modules>
                    </project>
                    """);
            Path child = Files.createDirectories(parent.resolve("hijo"));
            Files.writeString(child.resolve("pom.xml"), """
                    <project xmlns="http://maven.apache.org/POM/4.0.0">
                      <modelVersion>4.0.0</modelVersion>
                      <parent><groupId>demo</groupId><artifactId>padre</artifactId><version>3.1</version></parent>
                      <artifactId>hijo</artifactId>
                      <properties><etiqueta>${project.artifactId}-${project.version} con IVA ${tienda.iva}</etiqueta></properties>
                    </project>
                    """);
            MavenRunner.Result r = maven.run(child, HELP + "effective-pom");
            assertThat(r.ok()).as(r.output()).isTrue();
            assertThat(r.output()).contains("<version>3.1</version>")                      // heredada del padre
                    .contains("<etiqueta>hijo-3.1 con IVA 0.16</etiqueta>")               // interpolada
                    .contains("<artifactId>maven-compiler-plugin</artifactId>");          // los plugins del super POM
        }

        @Test
        void theReactorOrdersModulesByTheirDependencies() throws Exception {
            Path root = Files.createDirectories(work.resolve("reactor"));
            Files.writeString(root.resolve("pom.xml"), Poms.pom("demo", "raiz", "1.0", "pom",
                    "  <modules><module>web</module><module>core</module></modules>\n"));      // web declarado primero
            Path core = Files.createDirectories(root.resolve("core"));
            Files.writeString(core.resolve("pom.xml"), Poms.pom("demo", "core", "1.0", "jar", ""));
            Path web = Files.createDirectories(root.resolve("web"));
            Files.writeString(web.resolve("pom.xml"), Poms.pom("demo", "web", "1.0", "jar", "")
                    .replace("  </dependencies>", "    <dependency><groupId>demo</groupId><artifactId>core</artifactId><version>1.0</version></dependency>\n  </dependencies>"));
            MavenRunner.Result all = maven.run(root, "validate");
            assertThat(all.ok()).as(all.output()).isTrue();
            String order = all.output().substring(all.output().indexOf("Reactor Build Order:"));
            assertThat(order.indexOf("core")).isLessThan(order.indexOf("web"));            // core primero, aunque se declaró después
            MavenRunner.Result justWeb = maven.run(root, "validate", "-pl", "web", "-am"); // -am: y lo que necesita
            assertThat(justWeb.output()).contains("Building core 1.0").contains("Building web 1.0").doesNotContain("Building raiz");
        }

        @Test
        void verifyRunsEveryPhaseBeforeItWithTheGoalsOfTheJarPackaging() throws Exception {
            Path dir = project("ciclo", "  <properties><maven.compiler.release>21</maven.compiler.release></properties>\n");
            Path source = Files.createDirectories(dir.resolve("src/main/java/demo")).resolve("Tienda.java");
            Files.writeString(source, "package demo; public class Tienda {}");
            MavenRunner.Result r = maven.run(dir, "verify");
            assertThat(r.ok()).as(r.output()).isTrue();
            List<String> goals = r.output().lines().filter(l -> l.startsWith("[INFO] --- "))
                    .map(l -> l.replaceAll("^\\[INFO\\] --- ([\\w-]+):[0-9.]+:([\\w-]+) .*", "$1:$2")).toList();
            assertThat(goals).containsExactly(          // las fases de validate a verify, con lo que liga el packaging jar
                    "resources:resources", "compiler:compile", "resources:testResources", "compiler:testCompile",
                    "surefire:test", "jar:jar");
            assertThat(dir.resolve("target/ciclo-1.0.jar")).exists();
        }

        @Test
        void aProfileActivatesByProperty() throws Exception {
            String profile = "  <profiles><profile><id>prod</id><activation><property><name>entorno</name><value>prod</value></property>"
                    + "</activation></profile></profiles>\n";
            Path dir = project("perfiles", profile);
            assertThat(maven.run(dir, HELP + "active-profiles", "-Dentorno=prod").output()).contains("prod (source: demo:perfiles:1.0)");
            assertThat(maven.run(dir, HELP + "active-profiles").output()).doesNotContain("prod (source");
        }
    }
}
