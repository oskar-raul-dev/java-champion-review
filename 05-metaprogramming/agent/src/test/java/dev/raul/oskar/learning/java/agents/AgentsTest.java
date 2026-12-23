package dev.raul.oskar.learning.java.agents;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.tools.attach.VirtualMachine;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.jar.Attributes;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Los agentes viven en JVMs hijas: cada prueba arma un JAR de agente que solo tiene su {@code MANIFEST.MF} (las clases
 * del agente ya están en el classpath) y lanza {@code ShopApp} con él, o se lo carga en caliente con la Attach API.
 */
class AgentsTest {

    static final String APP = "dev.raul.oskar.learning.java.agents.demo.ShopApp";

    /** Un JAR de agente con solo el manifiesto. */
    static Path agentJar(Path dir, Map<String, String> attributes) throws IOException {
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        attributes.forEach((k, v) -> manifest.getMainAttributes().putValue(k, v));
        Path jar = dir.resolve("agente-" + System.nanoTime() + ".jar");
        try (OutputStream out = Files.newOutputStream(jar); JarOutputStream ignored = new JarOutputStream(out, manifest)) {
            ignored.flush();
        }
        return jar;
    }

    static Path standardAgent(Path dir) throws IOException {
        return agentJar(dir, Map.of("Premain-Class", CountingAgent.class.getName(), "Agent-Class", CountingAgent.class.getName(),
                "Can-Retransform-Classes", "true", "Can-Redefine-Classes", "true"));
    }

    static List<String> command(String... args) {
        List<String> cmd = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path")));
        cmd.addAll(List.of(args));
        return cmd;
    }

    static String run(String... args) throws Exception {
        Process p = new ProcessBuilder(command(args)).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(p.waitFor(60, TimeUnit.SECONDS)).isTrue();
        return out;
    }

    @Nested
    class AtStartup {

        @Test
        void premainRunsBeforeMainAndInstrumentsTheApp(@TempDir Path tmp) throws Exception {
            String out = run("-javaagent:" + standardAgent(tmp) + "=dev.raul.oskar.learning.java.agents.demo", APP, "run");
            assertThat(out.indexOf("[agente] premain")).isLessThan(out.indexOf("main: total"));
            assertThat(out).contains("main: total 32500")                              // la app hace lo mismo…
                    .contains("[agente] llamadas: {Shop.price=3, Shop.total=1, ShopApp.main=1}"); // …y el agente la contó
        }

        @Test
        void withoutTheAgentNothingIsCounted() throws Exception {
            assertThat(run(APP, "run")).contains("main: total 32500").doesNotContain("[agente]");
        }

        @Test
        void instrumentationMeasuresObjectSizes(@TempDir Path tmp) throws Exception {
            String out = run("-javaagent:" + standardAgent(tmp) + "=nada.que.instrumentar", APP, "size");
            assertThat(out).contains("tamaño de Object: 16")       // cabecera de 12 bytes + relleno a 16
                    .contains("tamaño de long[10]: 96")             // 16 de cabecera + 80 de datos
                    .contains("tamaño de Shop: 16");                 // sin campos
        }

        @Test
        void redefinitionChangesMethodBodiesButNotTheShape(@TempDir Path tmp) throws Exception {
            String shop = "package dev.raul.oskar.learning.java.agents.demo; public final class Shop {"
                    + " public long price(String sku) { return 1; } public long total(String... s) { return 0; }"
                    + " public String version() { return \"%s\"; } %s }";
            Path v2 = compileShop(tmp.resolve("v2"), shop.formatted("v2", ""));
            Path v3 = compileShop(tmp.resolve("v3"), shop.formatted("v3", "public void extra() {}"));
            String out = run("-javaagent:" + standardAgent(tmp) + "=nada", APP, "redefine", v2.toString(), v3.toString());
            assertThat(out).contains("antes: v1").contains("después: v2 (el mismo objeto)")
                    .contains("no se puede: class redefinition failed: attempted to add a method");
        }

        private Path compileShop(Path dir, String source) throws IOException {
            Path src = Files.createDirectories(dir.resolve("src")).resolve("Shop.java");
            Files.writeString(src, source);
            Path out = Files.createDirectories(dir.resolve("out"));
            assertThat(javax.tools.ToolProvider.getSystemJavaCompiler().run(null, null, null, "-d", out.toString(),
                    src.toString())).isZero();
            return out.resolve("dev/raul/oskar/learning/java/agents/demo/Shop.class");
        }

        @Test
        void aManifestWithoutPremainClassIsRejected(@TempDir Path tmp) throws Exception {
            Path noPremain = agentJar(tmp, Map.of("Agent-Class", CountingAgent.class.getName()));
            assertThat(run("-javaagent:" + noPremain, APP, "run")).contains("Failed to find Premain-Class manifest attribute");
        }
    }

    @Nested
    class InARunningJvm {

        private Process startWaiting(String... jvmFlags) throws IOException {
            List<String> args = new ArrayList<>(List.of(jvmFlags));
            args.addAll(List.of(APP, "wait"));
            return new ProcessBuilder(command(args.toArray(String[]::new))).redirectErrorStream(true).start();
        }

        /** Lee la salida del proceso hasta encontrar {@code until}; devuelve lo leído. */
        private String readUntil(BufferedReader out, String until, long millis) throws IOException {
            StringBuilder seen = new StringBuilder();
            long deadline = System.currentTimeMillis() + millis;
            String line;
            while (System.currentTimeMillis() < deadline && (line = out.readLine()) != null) {
                seen.append(line).append('\n');
                if (line.contains(until)) {
                    break;
                }
            }
            return seen.toString();
        }

        @Test
        void theAttachApiLoadsAnAgentAndRetransformsLoadedClasses(@TempDir Path tmp) throws Exception {
            Process app = startWaiting();
            try (BufferedReader out = new BufferedReader(new InputStreamReader(app.getInputStream(), StandardCharsets.UTF_8))) {
                readUntil(out, "listo", 10_000);
                VirtualMachine vm = VirtualMachine.attach(String.valueOf(app.pid()));
                try {
                    vm.loadAgent(standardAgent(tmp).toString(), "dev.raul.oskar.learning.java.agents.demo");
                } finally {
                    vm.detach();
                }
                String after = readUntil(out, "retransformadas", 10_000);
                assertThat(after).contains("A Java agent has been loaded dynamically")   // JEP 451 [21]
                        .contains("[agente] agentmain")
                        .contains("[agente] retransformadas: 2");                         // Shop y ShopApp, ya cargadas
                readUntil(out, "versión", 5_000); // dos vueltas más del bucle, ya con Shop instrumentada
                readUntil(out, "versión", 5_000);
                app.toHandle().destroy(); // SIGTERM sin cerrar la salida (Process.destroy la cierra): corren los ganchos
                String rest = readUntil(out, "[agente] llamadas", 10_000);
                assertThat(rest).containsPattern("\\[agente\\] llamadas: \\{.*Shop.total=\\d+");
            } finally {
                app.destroy();
                app.waitFor(10, TimeUnit.SECONDS);
            }
        }

        @Test
        void enableDynamicAgentLoadingSilencesTheWarning(@TempDir Path tmp) throws Exception {
            Process app = startWaiting("-XX:+EnableDynamicAgentLoading");
            try (BufferedReader out = new BufferedReader(new InputStreamReader(app.getInputStream(), StandardCharsets.UTF_8))) {
                readUntil(out, "listo", 10_000);
                VirtualMachine vm = VirtualMachine.attach(String.valueOf(app.pid()));
                try {
                    vm.loadAgent(standardAgent(tmp).toString(), "dev.raul.oskar.learning.java.agents.demo");
                } finally {
                    vm.detach();
                }
                assertThat(readUntil(out, "retransformadas", 10_000)).doesNotContain("loaded dynamically")
                        .contains("[agente] agentmain");
            } finally {
                app.destroy();
                app.waitFor(10, TimeUnit.SECONDS);
            }
        }
    }
}
