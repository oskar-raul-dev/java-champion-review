package dev.raul.oskar.learning.java.livecoding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LivecodingTest {

    @Nested
    class Tooling {

        @Test
        void checkCountsPassesAndDescribesFailures() {
            Check c = new Check();
            c.check("suma", 1 + 1, 2);
            c.check("arreglos", new int[] {1, 2}, new int[] {1, 2}); // deepEquals: compara contenido
            c.check("resta", 3 - 1, 1);
            c.checkThrows("división", ArithmeticException.class, () -> System.out.println(1 / (c.passed() - 2)));
            assertThat(c.passed()).isEqualTo(3);
            assertThat(c.failures()).containsExactly("resta: esperaba <1> y obtuve <2>");
            assertThat(c.summary()).startsWith("✗ 1 fallos de 4");
        }

        @Test
        void theWalkthroughPassesItsOwnChecks() {
            var out = new java.io.ByteArrayOutputStream();
            var original = System.out;
            System.setOut(new java.io.PrintStream(out, true, StandardCharsets.UTF_8));
            try {
                Main.main(new String[0]);
            } finally {
                System.setOut(original);
            }
            assertThat(out.toString(StandardCharsets.UTF_8)).startsWith("✓");
        }

        @Test
        void fastInputReadsTokensAcrossLines() {
            var in = new FastInput(new ByteArrayInputStream("3\n10 20\n  30\n".getBytes(StandardCharsets.UTF_8)));
            int n = in.nextInt();
            long sum = 0;
            for (int i = 0; i < n; i++) {
                sum += in.nextLong();
            }
            assertThat(sum).isEqualTo(60);
            assertThat(in.next()).isNull(); // fin de la entrada
        }
    }

    @Nested
    class Problems {

        @Test
        void textMetricsHandleUnicodeCaseAndEmptyInput() {
            var m = TextMetrics.of("Café, CAFÉ y café con O'Neill 👋🏽");
            assertThat(m.words()).isEqualTo(6);       // el emoji no es palabra
            assertThat(m.distinct()).isEqualTo(4);    // café, y, con, o'neill
            assertThat(m.longest()).isEqualTo("o'neill");
            assertThat(m.minLength()).isEqualTo(1);   // "y": con min = 0 al empezar, saldría 0
            assertThat(m.maxLength()).isEqualTo(7);
            assertThat(TextMetrics.of("   ").averageLength()).isZero(); // sin dividir entre cero
        }

        @Test
        void topKUsesAHeapAndBreaksTiesAlphabetically() {
            List<String> words = List.of("té", "café", "taza", "café", "taza", "agua", "té");
            assertThat(TopK.mostFrequent(words, 2)).containsExactly("café", "taza"); // tres empatados en 2: café < taza < té
            assertThat(TopK.mostFrequent(words, 10)).containsExactly("café", "taza", "té", "agua");
            assertThat(TopK.mostFrequent(words, 0)).isEmpty();
        }

        @Test
        void slidingWindowsAreLinear() {
            assertThat(SlidingWindow.maxSumOfWindow(new int[] {1, -2, 3, 10, -4, 7}, 3)).isEqualTo(13);
            assertThat(SlidingWindow.maxSumOfWindow(new int[] {-5, -1, -3}, 1)).isEqualTo(-1); // no 0: todos negativos
            assertThatIllegalArgumentException().isThrownBy(() -> SlidingWindow.maxSumOfWindow(new int[] {1}, 2));
            assertThat(SlidingWindow.longestWithoutRepeats("pwwkew")).isEqualTo(3);
            assertThat(SlidingWindow.longestWithoutRepeats("😀😁😀")).isEqualTo(2); // por code point
            assertThat(SlidingWindow.longestWithoutRepeats("")).isZero();
        }

        @Test
        void aRingBufferKeepsOnlyTheLastN() {
            var avg = new SlidingWindow.MovingAverage(3);
            assertThat(avg.add(10)).isEqualTo(10.0);
            assertThat(avg.add(20)).isEqualTo(15.0);
            assertThat(avg.add(30)).isEqualTo(20.0);
            assertThat(avg.add(40)).isEqualTo(30.0); // salió el 10
            for (int i = 0; i < 1_000_000; i++) {
                avg.add(5);
            }
            assertThat(avg.add(5)).isEqualTo(5.0); // memoria fija con un stream de un millón
        }

        @Test
        void aBigFileIsReadInStreamingAndBadLinesAreCounted(@TempDir Path dir) throws IOException {
            Path csv = dir.resolve("ventas.csv");
            List<String> lines = new ArrayList<>();
            IntStream.range(0, 100_000).forEach(i -> lines.add("ORD-" + i + ",CAF-000" + (i % 3) + ",100"));
            lines.add("roto");
            lines.add("ORD-x,CAF-0000,no-es-número");
            Files.write(csv, lines);
            Map<String, Long> totals = BigFile.salesBySku(csv);
            assertThat(totals).containsEntry("CAF-0000", 3_333_400L).containsEntry("<inválidas>", 2L);
            assertThat(BigFile.salesBySkuPartitioned(lines, 7)).isEqualTo(totals); // map-reduce da lo mismo
        }

        @Test
        void partitionsAreStableAndNeverNegative() {
            assertThat(BigFile.partitionOf("polygenelubricants", 8)).isBetween(0, 7); // hashCode == Integer.MIN_VALUE
            assertThat("polygenelubricants".hashCode()).isEqualTo(Integer.MIN_VALUE);
            assertThat(Math.abs(Integer.MIN_VALUE) % 8).isZero(); // abs sigue negativo; aquí da 0 por suerte
            assertThat(Math.abs("polygenelubricants".hashCode())).isNegative(); // el error clásico de usar abs
        }

        @Test
        void deepRecursionNeedsABigStackOrAnExplicitOne() throws InterruptedException {
            assertThatThrownBy(() -> DeepRecursion.depthOnBigStack(5_000_000, 256 * 1024))
                    .isInstanceOf(StackOverflowError.class);
            assertThat(DeepRecursion.depthOnBigStack(1_000_000, 1L << 28)).isEqualTo(1_000_000);
            assertThat(DeepRecursion.depthIterative(5_000_000)).isEqualTo(5_000_000);
        }
    }
}
