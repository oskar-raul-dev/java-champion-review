package dev.raul.oskar.learning.java.jit;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * El JIT mirado desde afuera: cada prueba corre un modo de {@link JitLab} en una JVM hija con banderas de diagnóstico
 * y lee lo que la JVM imprimió. Las líneas de {@code PrintCompilation} son: milisegundos, id de compilación, marcas
 * ({@code %} = OSR), nivel (1–3 C1, 4 C2), método y tamaño en bytes de bytecode.
 */
class JitTest {

    static String run(String mode, String... flags) throws Exception {
        List<String> cmd = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString()));
        cmd.addAll(List.of(flags));
        cmd.addAll(List.of("-cp", Path.of("target/classes").toAbsolutePath().toString(), JitLab.class.getName(), mode));
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(p.waitFor(120, TimeUnit.SECONDS)).isTrue();
        return out;
    }

    static List<String> lines(String output, String method) {
        return output.lines().filter(l -> l.contains("JitLab::" + method + " ")).toList();
    }

    @Nested
    class TieredCompilation {

        @Test
        void aHotMethodGoesFromC1ToC2() throws Exception {
            List<String> square = lines(run("hot", "-XX:+PrintCompilation"), "square");
            assertThat(square).anyMatch(l -> l.matches(".*\\s3\\s+dev.*square.*"))   // C1 con perfilado
                    .anyMatch(l -> l.matches(".*\\s4\\s+dev.*square.*"))             // C2
                    .anyMatch(l -> l.contains("made not entrant"));                 // la versión C1 se retira
        }

        @Test
        void stoppingAtLevel1LeavesOnlyC1AndXintCompilesNothing() throws Exception {
            assertThat(lines(run("hot", "-XX:TieredStopAtLevel=1", "-XX:+PrintCompilation"), "square"))
                    .isNotEmpty().allMatch(l -> l.matches(".*\\s1\\s+dev.*"));      // C1 sin perfilado, nunca C2
            assertThat(run("hot", "-Xint", "-XX:+PrintCompilation")).doesNotContain("JitLab::"); // solo el intérprete
        }

        @Test
        void aLongLoopIsCompiledInTheMiddleWithOsr() throws Exception {
            assertThat(lines(run("osr", "-XX:+PrintCompilation"), "osr"))
                    .anyMatch(l -> l.contains(" % ") && l.contains("JitLab::osr @ ")); // % y el bytecode donde entra
        }

        @Test
        void aFailedBetLeadsToDeoptimization() throws Exception {
            List<String> deopt = lines(run("deopt", "-XX:+PrintCompilation"), "deopt");
            // C2 compiló el bucle suponiendo solo Circle; al llegar Square, esa versión se tira
            assertThat(deopt).anyMatch(l -> l.matches(".*%\\s+4\\s+dev.*JitLab::deopt @.*made not entrant.*"));
        }
    }

    @Nested
    class Optimizations {

        @Test
        void smallHotMethodsAreInlined() throws Exception {
            String out = run("hot", "-XX:+UnlockDiagnosticVMOptions", "-XX:+PrintInlining");
            assertThat(out).contains("JitLab::square (4 bytes)   inline (hot)");
            String tooBig = run("hot", "-XX:+UnlockDiagnosticVMOptions", "-XX:+PrintInlining", "-XX:FreqInlineSize=2",
                    "-XX:MaxInlineSize=2");
            assertThat(tooBig).doesNotContain("JitLab::square (4 bytes)   inline (hot)")  // con los límites bajos, no
                    .containsPattern("JitLab::square \\(4 bytes\\)\\s+(failed to inline: )?(hot method )?too big"); // 21 y 25 lo dicen distinto
        }

        @Test
        void intrinsicsReplaceTheJavaCode() throws Exception {
            String out = run("intrinsic", "-XX:+UnlockDiagnosticVMOptions", "-XX:+PrintInlining");
            assertThat(out).contains("java.lang.Integer::bitCount (53 bytes)   (intrinsic)"); // los 53 bytes no se usan
        }

        @Test
        void escapeAnalysisRemovesTemporaryObjects() throws Exception {
            assertThat(run("ea")).contains("bytes por iteración: 0");                         // el Point no existe
            assertThat(run("ea", "-XX:-DoEscapeAnalysis")).containsPattern("bytes por iteración: [1-9]\\d+"); // 32
        }
    }
}
