package dev.raul.oskar.learning.java.sockets.protocol;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ProtocolTest {

    @Test
    void aFrameIsTheLengthThenTheUtf8Bytes() {
        assertThat(Frames.encode("café")).containsExactly(0, 0, 0, 5, 'c', 'a', 'f', 0xC3 - 256, 0xA9 - 256);
    }

    @Test
    void blockingFramesRoundTripAndDetectACleanClose() throws IOException {
        var bytes = new ByteArrayOutputStream();
        var out = new DataOutputStream(bytes);
        Frames.write(out, "hola");
        Frames.write(out, "");
        Frames.write(out, "pedido ORD-00000001 👋");
        var in = new DataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
        assertThat(Frames.read(in)).isEqualTo("hola");
        assertThat(Frames.read(in)).isEmpty();
        assertThat(Frames.read(in)).isEqualTo("pedido ORD-00000001 👋");
        assertThat(Frames.read(in)).isNull(); // cierre limpio entre mensajes
    }

    @Test
    void aCloseInTheMiddleOfAFrameIsAnError() {
        byte[] frame = Frames.encode("mensaje largo");
        var in = new DataInputStream(new ByteArrayInputStream(frame, 0, 8));
        assertThatThrownBy(() -> Frames.read(in)).isInstanceOf(EOFException.class);
    }

    @Test
    void absurdLengthsAreRejectedBeforeAllocating() {
        var in = new DataInputStream(new ByteArrayInputStream(new byte[] {0x7f, -1, -1, -1})); // 2 GB
        assertThatThrownBy(() -> Frames.read(in)).isInstanceOf(IOException.class).hasMessageContaining("inválida");
        assertThatIllegalArgumentException().isThrownBy(
                () -> Frames.write(new DataOutputStream(new ByteArrayOutputStream()), "x".repeat(Frames.MAX_FRAME_BYTES + 1)));
    }

    @Test
    void theDecoderHandlesPartialAndCoalescedReads() throws IOException {
        var decoder = new FrameDecoder();
        byte[] a = Frames.encode("primero");
        byte[] b = Frames.encode("segundo");
        assertThat(decoder.feed(ByteBuffer.wrap(a, 0, 2))).isEmpty();             // ni la longitud completa
        assertThat(decoder.feed(ByteBuffer.wrap(a, 2, 5))).isEmpty();             // longitud y parte del texto
        byte[] rest = new byte[a.length - 7 + b.length];
        System.arraycopy(a, 7, rest, 0, a.length - 7);
        System.arraycopy(b, 0, rest, a.length - 7, b.length);
        assertThat(decoder.feed(ByteBuffer.wrap(rest))).containsExactly("primero", "segundo"); // dos en un read
    }

    @Test
    void anyWayOfSlicingTheStreamGivesTheSameMessages() throws IOException {
        var stream = new ByteArrayOutputStream();
        List<String> sent = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            String msg = "msg-" + i + "-" + "ñ".repeat(i % 50);
            sent.add(msg);
            stream.writeBytes(Frames.encode(msg));
        }
        byte[] all = stream.toByteArray();
        var random = new Random(7);
        var decoder = new FrameDecoder();
        List<String> received = new ArrayList<>();
        for (int pos = 0; pos < all.length; ) {
            int chunk = Math.min(1 + random.nextInt(300), all.length - pos); // pedazos al azar, como en la red
            received.addAll(decoder.feed(ByteBuffer.wrap(all, pos, chunk)));
            pos += chunk;
        }
        assertThat(received).isEqualTo(sent);
    }
}
