package dev.raul.oskar.learning.java.networking;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Locale;

/**
 * Un servidor WebSocket mínimo (RFC 6455): el JDK trae el cliente, no el servidor. Atiende una conexión y devuelve cada
 * texto en mayúsculas. Solo entiende mensajes de texto de hasta 125 bytes y el cierre.
 */
public final class EchoWebSocket implements AutoCloseable {

    private static final String MAGIC = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"; // constante del RFC
    private static final int TEXT = 0x81; // último fragmento + texto
    private static final int CLOSE = 0x88;

    private final ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());

    public EchoWebSocket() throws IOException {
        Thread.ofVirtual().name("echo-websocket").start(this::serve);
    }

    public URI uri() {
        return URI.create("ws://" + server.getInetAddress().getHostAddress() + ":" + server.getLocalPort() + "/");
    }

    private void serve() {
        try (Socket socket = server.accept()) {
            handshake(socket);
            DataInputStream input = new DataInputStream(socket.getInputStream());
            OutputStream output = socket.getOutputStream();
            while (true) {
                int type = input.readUnsignedByte();
                byte[] payload = readPayload(input);
                if (type == CLOSE) {
                    writeFrame(output, CLOSE, payload); // se responde con el mismo código y ahí acaba
                    return;
                }
                String text = new String(payload, StandardCharsets.UTF_8);
                writeFrame(output, TEXT, text.toUpperCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException | GeneralSecurityException e) {
            // el cliente se fue o cerraron el servidor
        }
    }

    /** Empieza como HTTP: el cliente pide {@code Upgrade} y el 101 demuestra que el servidor lo entendió. */
    private static void handshake(Socket socket) throws IOException, GeneralSecurityException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
        String key = "";
        for (String line = reader.readLine(); line != null && !line.isEmpty(); line = reader.readLine()) {
            if (line.regionMatches(true, 0, "Sec-WebSocket-Key:", 0, 18)) {
                key = line.substring(18).strip();
            }
        }
        byte[] accept = MessageDigest.getInstance("SHA-1").digest((key + MAGIC).getBytes(StandardCharsets.US_ASCII));
        String response = "HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
                + "Sec-WebSocket-Accept: " + Base64.getEncoder().encodeToString(accept) + "\r\n\r\n";
        socket.getOutputStream().write(response.getBytes(StandardCharsets.US_ASCII));
    }

    /** Lo que manda el cliente va enmascarado con cuatro bytes: así un proxy viejo no lo confunde con HTTP. */
    private static byte[] readPayload(DataInputStream input) throws IOException {
        int length = input.readUnsignedByte() & 0x7F;
        if (length > 125) {
            throw new IOException("Mensaje demasiado largo para este ejemplo");
        }
        byte[] mask = input.readNBytes(4);
        byte[] payload = input.readNBytes(length);
        for (int i = 0; i < payload.length; i++) {
            payload[i] ^= mask[i % 4];
        }
        return payload;
    }

    private static void writeFrame(OutputStream output, int type, byte[] payload) throws IOException {
        byte[] frame = new byte[payload.length + 2];
        frame[0] = (byte) type;
        frame[1] = (byte) payload.length;
        System.arraycopy(payload, 0, frame, 2, payload.length);
        output.write(frame);
    }

    @Override
    public void close() throws IOException {
        server.close();
    }
}
