package dev.raul.oskar.learning.java.sockets.protocol;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Framing con longitud prefijada, para E/S bloqueante: cada mensaje es un {@code int} con la longitud (4 bytes, big
 * endian) seguido de los bytes UTF-8. TCP es un flujo de bytes, no de mensajes: un {@code write} de 100 bytes puede
 * llegar en dos {@code read} de 60 y 40, o dos mensajes en un solo {@code read}. El framing es lo que recupera los
 * límites. {@link DataInputStream#readFully} junta las lecturas parciales.
 */
public final class Frames {

    /** Tope de tamaño: sin él, un cliente que manda una longitud de 2 GB hace que el servidor reserve 2 GB. */
    public static final int MAX_FRAME_BYTES = 64 * 1024;

    private Frames() {
    }

    public static void write(DataOutputStream out, String message) throws IOException {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_FRAME_BYTES) {
            throw new IllegalArgumentException("mensaje de " + bytes.length + " bytes, máximo " + MAX_FRAME_BYTES);
        }
        out.writeInt(bytes.length);
        out.write(bytes);
        out.flush();
    }

    /** Lee un mensaje completo, o {@code null} si el otro lado cerró limpio entre mensajes. */
    public static String read(DataInputStream in) throws IOException {
        int length;
        try {
            length = in.readInt();
        } catch (EOFException closed) {
            return null;
        }
        if (length < 0 || length > MAX_FRAME_BYTES) {
            throw new IOException("longitud de trama inválida: " + length);
        }
        byte[] bytes = new byte[length];
        in.readFully(bytes); // EOFException si el otro lado cierra a la mitad del mensaje
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /** La trama como bytes, para NIO y para las pruebas de lecturas parciales. */
    public static byte[] encode(String message) {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        byte[] frame = new byte[4 + bytes.length];
        frame[0] = (byte) (bytes.length >>> 24);
        frame[1] = (byte) (bytes.length >>> 16);
        frame[2] = (byte) (bytes.length >>> 8);
        frame[3] = (byte) bytes.length;
        System.arraycopy(bytes, 0, frame, 4, bytes.length);
        return frame;
    }
}
