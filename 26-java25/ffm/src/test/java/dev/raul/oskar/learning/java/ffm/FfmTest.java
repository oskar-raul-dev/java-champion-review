package dev.raul.oskar.learning.java.ffm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class FfmTest {

    @Nested
    class Memory {

        @Test
        void segmentsLiveAsLongAsTheirArena() {
            assertThat(OffHeap.sum(1, 2, 3, 4)).isEqualTo(10);
            MemorySegment escaped;
            try (Arena arena = Arena.ofConfined()) {
                escaped = arena.allocate(ValueLayout.JAVA_LONG);
                escaped.set(ValueLayout.JAVA_LONG, 0, 42L);
            }
            assertThatThrownBy(() -> escaped.get(ValueLayout.JAVA_LONG, 0))
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("Already closed"); // nada de use-after-free
        }

        @Test
        void accessIsBoundsChecked() {
            try (Arena arena = Arena.ofConfined()) {
                MemorySegment four = arena.allocate(ValueLayout.JAVA_INT, 4);
                assertThat(four.byteSize()).isEqualTo(16);
                assertThatThrownBy(() -> four.getAtIndex(ValueLayout.JAVA_INT, 4)).isInstanceOf(IndexOutOfBoundsException.class);
            }
        }

        @Test
        void aConfinedArenaBelongsToItsThread() throws Exception {
            try (Arena arena = Arena.ofConfined()) {
                MemorySegment segment = arena.allocate(ValueLayout.JAVA_INT);
                CompletableFuture<Integer> other = CompletableFuture.supplyAsync(() -> segment.get(ValueLayout.JAVA_INT, 0));
                assertThatThrownBy(other::get).isInstanceOf(ExecutionException.class).cause().isInstanceOf(WrongThreadException.class);
            }
            try (Arena shared = Arena.ofShared()) { // compartida: cualquier hilo puede usarla
                MemorySegment segment = shared.allocate(ValueLayout.JAVA_INT);
                assertThat(CompletableFuture.supplyAsync(() -> segment.get(ValueLayout.JAVA_INT, 0)).get()).isZero();
            }
        }

        @Test
        void layoutsDescribeStructs() {
            assertThat(OffHeap.POINT.byteSize()).isEqualTo(8);
            assertThat(OffHeap.POINT.byteOffset(java.lang.foreign.MemoryLayout.PathElement.groupElement("y"))).isEqualTo(4);
            assertThat(OffHeap.point(3, 4)).isEqualTo("(3, 4)");
        }
    }

    @Nested
    class NativeCalls {

        @Test
        void aDowncallToStrlen() throws Throwable {
            assertThat(Libc.strlen("Tienda")).isEqualTo(6);
            assertThat(Libc.strlen("café")).isEqualTo(5); // bytes en UTF-8, no caracteres: é son dos
        }

        @Test
        void qsortCallsBackIntoJava() throws Throwable {
            assertThat(Libc.qsort(5, 3, 9, 1, 7)).containsExactly(1, 3, 5, 7, 9);
        }

        @Test
        void restrictedMethodsWarnUnlessNativeAccessIsEnabled() throws Exception {
            String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
            String cp = Path.of("target/classes").toAbsolutePath().toString();
            String warned = run(java, "-cp", cp, Main.class.getName());
            assertThat(warned).contains("WARNING: A restricted method in java.lang.foreign.Linker has been called")
                    .contains("strlen(\"Tienda\") = 6");
            String quiet = run(java, "--enable-native-access=ALL-UNNAMED", "-cp", cp, Main.class.getName());
            assertThat(quiet).doesNotContain("restricted method").contains("qsort: [1, 3, 5, 7, 9]");
        }

        private String run(String... command) throws Exception {
            Process p = new ProcessBuilder(command).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(p.waitFor(60, TimeUnit.SECONDS)).isTrue();
            return out;
        }
    }
}
