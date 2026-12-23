package dev.raul.oskar.learning.java.sockets.protocol;

import java.nio.ByteBuffer;
import java.util.HexFormat;

/** Recorrido del módulo {@code protocol}: una trama en bytes y su decodificación en pedazos. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        byte[] frame = Frames.encode("café");
        System.out.println("Trama de \"café\": " + HexFormat.ofDelimiter(" ").formatHex(frame) + " (4 de longitud + 5 UTF-8)");
        FrameDecoder decoder = new FrameDecoder();
        System.out.println("Llegan 3 bytes: " + decoder.feed(ByteBuffer.wrap(frame, 0, 3)));
        System.out.println("Llega el resto: " + decoder.feed(ByteBuffer.wrap(frame, 3, frame.length - 3)));
    }
}
