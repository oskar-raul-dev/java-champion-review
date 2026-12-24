package dev.raul.oskar.learning.java.networking;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.DatagramChannel;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

/** Consulta de existencias por UDP: un datagrama va y otro vuelve, sin conexión y sin garantía de que lleguen. */
public final class StockBeacon implements AutoCloseable {

    private static final int MAX_BYTES = 512;

    private final DatagramChannel channel;
    private final Map<String, Integer> stock;

    public StockBeacon(Map<String, Integer> stock) throws IOException {
        this.stock = Map.copyOf(stock);
        channel = DatagramChannel.open().bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0));
        Thread.ofVirtual().name("stock-beacon").start(this::serve);
    }

    private void serve() {
        ByteBuffer buffer = ByteBuffer.allocate(MAX_BYTES); // lo que no cabe se pierde, sin aviso
        try {
            while (true) {
                buffer.clear();
                SocketAddress client = channel.receive(buffer); // un solo canal atiende a todos los clientes
                String sku = StandardCharsets.UTF_8.decode(buffer.flip()).toString();
                Integer units = stock.get(sku);
                if (units != null) { // si no lo conoce, calla: en UDP el silencio es una respuesta normal
                    channel.send(StandardCharsets.UTF_8.encode(sku + "=" + units), client);
                }
            }
        } catch (ClosedChannelException e) {
            // close(): fin normal
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public InetSocketAddress address() throws IOException {
        return (InetSocketAddress) channel.getLocalAddress();
    }

    /** Pregunta y espera. Sin respuesta no se sabe qué pasó: se reintenta, y por eso la consulta es idempotente. */
    public static Optional<String> ask(InetSocketAddress server, String sku, int attempts, Duration timeout)
            throws IOException {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(server); // no manda nada: solo descarta datagramas de otros remitentes
            socket.setSoTimeout((int) timeout.toMillis());
            byte[] question = sku.getBytes(StandardCharsets.UTF_8);
            DatagramPacket answer = new DatagramPacket(new byte[MAX_BYTES], MAX_BYTES);
            for (int i = 0; i < attempts; i++) {
                socket.send(new DatagramPacket(question, question.length));
                try {
                    socket.receive(answer);
                    return Optional.of(new String(answer.getData(), 0, answer.getLength(), StandardCharsets.UTF_8));
                } catch (SocketTimeoutException e) {
                    // se perdió la pregunta o la respuesta: otra vez
                }
            }
            return Optional.empty();
        }
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }
}
