package dev.raul.oskar.learning.java.io;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

@Timeout(60)
class IoTest {

    @Nested
    class BytesAndCharacters {

        @Test
        void theWrongCharsetProducesMojibake() throws IOException {
            byte[] utf8 = "café ñandú".getBytes(StandardCharsets.UTF_8);
            assertThat(Encodings.decode(utf8, StandardCharsets.UTF_8)).isEqualTo("café ñandú");
            assertThat(Encodings.decode(utf8, StandardCharsets.ISO_8859_1)).isEqualTo("cafÃ© Ã±andÃº");
        }

        @Test
        void utf8IsTheDefaultSinceJava18() {
            assertThat(Encodings.platformDefault()).isEqualTo(StandardCharsets.UTF_8);
        }

        @Test
        void invalidBytesAreReplacedSilentlyUnlessYouAskForErrors() throws IOException {
            byte[] broken = {'c', 'a', 'f', (byte) 0xC3}; // la é cortada a la mitad
            assertThat(Encodings.decode(broken, StandardCharsets.UTF_8)).isEqualTo("caf\uFFFD");
            assertThatThrownBy(() -> Encodings.decodeStrict(broken)).isInstanceOf(CharacterCodingException.class);
        }
    }

    @Nested
    class NioBuffers {

        @Test
        void flipAndCompactMovePositionAndLimit() {
            Buffers.State[] s = Buffers.lifecycle();
            assertThat(s[0]).isEqualTo(new Buffers.State(0, 8, 8));  // vacío, para escribir
            assertThat(s[1]).isEqualTo(new Buffers.State(3, 8, 8));  // 3 escritos
            assertThat(s[2]).isEqualTo(new Buffers.State(0, 3, 8));  // flip: leer de 0 a 3
            assertThat(s[3]).isEqualTo(new Buffers.State(2, 3, 8));  // 2 leídos
            assertThat(s[4]).isEqualTo(new Buffers.State(1, 8, 8));  // compact: el que falta, al principio
        }

        @Test
        void forgettingFlipReadsGarbageOrNothing() {
            ByteBuffer b = ByteBuffer.allocate(2);
            b.put((byte) 7).put((byte) 8);
            assertThatThrownBy(b::get).isInstanceOf(BufferUnderflowException.class); // posición = límite
        }

        @Test
        void transferToCopiesAFile(@TempDir Path dir) throws IOException {
            Path from = dir.resolve("catalogo.csv");
            Files.write(from, new byte[3_000_000]);
            Path to = dir.resolve("copia.csv");
            assertThat(Buffers.copy(from, to)).isEqualTo(3_000_000);
            assertThat(Files.mismatch(from, to)).isEqualTo(-1L); // [12]: -1 = idénticos
        }

        @Test
        void aMappedFileCountsLinesWithoutLoadingItIntoTheHeap(@TempDir Path dir) throws IOException {
            Path log = dir.resolve("access.log");
            Files.write(log, IntStream.range(0, 50_000).mapToObj(i -> "GET /pedidos/" + i).toList());
            assertThat(Buffers.countLinesMapped(log)).isEqualTo(50_000);
        }
    }

    @Nested
    class Nio2 {

        @Test
        void pathsAreJustNames() {
            Path base = Path.of("/var/log/tienda");
            assertThat(base.resolve("2026/12/app.log")).isEqualTo(Path.of("/var/log/tienda/2026/12/app.log"));
            assertThat(base.relativize(Path.of("/var/log/tienda/2026/app.log"))).isEqualTo(Path.of("2026/app.log"));
            assertThat(Path.of("/var/log/../tmp/./x").normalize()).isEqualTo(Path.of("/var/tmp/x"));
        }

        @Test
        void walkFindsFilesAndMustBeClosed(@TempDir Path dir) throws IOException {
            Files.createDirectories(dir.resolve("2026/12"));
            Files.writeString(dir.resolve("2026/12/app.log"), "ERROR a\nINFO b\nERROR c\n");
            Files.writeString(dir.resolve("2026/12/app.txt"), "no");
            Files.writeString(dir.resolve("root.log"), "INFO");
            assertThat(Paths2.logFiles(dir)).extracting(p -> dir.relativize(p).toString())
                    .containsExactly("2026/12/app.log", "root.log");
            assertThat(Paths2.countErrors(dir.resolve("2026/12/app.log"))).isEqualTo(2);
            assertThatThrownBy(() -> Paths2.countErrors(dir.resolve("no-existe.log"))).isInstanceOf(UncheckedIOException.class);
        }

        @Test
        void anAtomicMoveNeverShowsAHalfWrittenFile(@TempDir Path dir) throws IOException {
            Path target = dir.resolve("precios.json");
            Files.writeString(target, "{\"version\":1}");
            Paths2.writeAtomically(target, "{\"version\":2}");
            assertThat(Files.readString(target)).isEqualTo("{\"version\":2}");
            try (var files = Files.list(dir)) {
                assertThat(files.map(p -> p.getFileName().toString()).collect(Collectors.toList()))
                        .containsExactly("precios.json"); // el temporal no quedó
            }
        }

        @Test
        void readStringWriteStringAndMismatch(@TempDir Path dir) throws IOException {
            Path a = Files.writeString(dir.resolve("a.txt"), "pedido ORD-1");
            Path b = Files.writeString(dir.resolve("b.txt"), "pedido ORD-2");
            assertThat(Files.readString(a)).isEqualTo("pedido ORD-1");
            assertThat(Files.mismatch(a, b)).isEqualTo(11L); // el primer byte distinto
            assertThat(Files.size(a)).isEqualTo(12);
        }
    }

    @Nested
    class NewerApis {

        @Test
        void transferToReadAllBytesAndReadNBytes() throws IOException {
            byte[] data = "PK\u0003\u0004 y el resto".getBytes(StandardCharsets.ISO_8859_1);
            assertThat(StreamsApi.copyAll(new ByteArrayInputStream(data))).isEqualTo(data);
            assertThat(StreamsApi.header(new ByteArrayInputStream(data), 4)).containsExactly('P', 'K', 3, 4);
            assertThat(new ByteArrayInputStream(data).readAllBytes()).hasSize(data.length);
        }

        @Test
        void anAsynchronousFileRead(@TempDir Path dir) throws Exception {
            Path file = Files.writeString(dir.resolve("pedido.txt"), "ORD-00000001 café");
            assertThat(StreamsApi.readAsync(file)).isEqualTo("ORD-00000001 café");
        }

        @Test
        void aWatchServiceSeesANewFile(@TempDir Path dir) throws Exception {
            List<String> seen = Watching.firstCreated(dir, () -> {
                try {
                    Files.writeString(dir.resolve("nuevo.log"), "hola");
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }, Duration.ofSeconds(20)); // en macOS el JDK sondea: puede tardar unos segundos
            assertThat(seen).contains("nuevo.log");
        }
    }
}
