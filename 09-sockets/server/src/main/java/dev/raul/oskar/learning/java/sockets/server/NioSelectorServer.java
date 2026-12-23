package dev.raul.oskar.learning.java.sockets.server;

import dev.raul.oskar.learning.java.sockets.protocol.FrameDecoder;
import dev.raul.oskar.learning.java.sockets.protocol.Frames;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Modelo 4, NIO no bloqueante con {@link Selector} [1.4], patrón <b>Reactor</b>: un solo hilo espera eventos de todas
 * las conexiones ({@code select}, que por debajo es {@code epoll} en Linux y {@code kqueue} en macOS) y reacciona a
 * cada uno sin bloquearse. Cada conexión guarda su estado: un {@link FrameDecoder} para lo que llegó a medias y una
 * cola de lo que falta escribir. Si el socket no acepta todo lo escrito, se pide interés en {@code OP_WRITE} hasta
 * vaciar la cola. Un solo hilo atiende miles de conexiones; a cambio, nada puede bloquear dentro del bucle.
 */
final class NioSelectorServer implements EchoServer {

    /** El estado de una conexión. */
    private static final class Connection {
        final FrameDecoder decoder = new FrameDecoder();
        final Deque<ByteBuffer> outbox = new ArrayDeque<>();
    }

    private final AtomicLong served = new AtomicLong();
    private Selector selector;
    private ServerSocketChannel server;
    private Thread reactor;

    @Override
    public int start() throws IOException {
        selector = Selector.open();
        server = ServerSocketChannel.open();
        server.bind(new InetSocketAddress(0), 1_024);
        server.configureBlocking(false);
        server.register(selector, SelectionKey.OP_ACCEPT);
        reactor = new Thread(this::loop, "nio-reactor");
        reactor.start();
        return server.socket().getLocalPort();
    }

    private void loop() {
        ByteBuffer readBuffer = ByteBuffer.allocateDirect(16 * 1024); // uno solo, compartido: el hilo es uno
        try {
            while (server.isOpen()) {
                selector.select();
                Iterator<SelectionKey> keys = selector.selectedKeys().iterator();
                while (keys.hasNext()) {
                    SelectionKey key = keys.next();
                    keys.remove();
                    try {
                        if (key.isAcceptable()) {
                            accept();
                        } else {
                            if (key.isReadable()) {
                                read(key, readBuffer);
                            }
                            if (key.isValid() && key.isWritable()) {
                                write(key);
                            }
                        }
                    } catch (IOException e) {
                        close(key);
                    }
                }
            }
        } catch (IOException | java.nio.channels.ClosedSelectorException e) {
            // servidor cerrado
        }
    }

    private void accept() throws IOException {
        SocketChannel client = server.accept();
        if (client == null) {
            return;
        }
        served.incrementAndGet();
        client.configureBlocking(false);
        client.setOption(java.net.StandardSocketOptions.TCP_NODELAY, true);
        client.register(selector, SelectionKey.OP_READ, new Connection());
    }

    private void read(SelectionKey key, ByteBuffer buffer) throws IOException {
        SocketChannel channel = (SocketChannel) key.channel();
        Connection conn = (Connection) key.attachment();
        buffer.clear();
        int n = channel.read(buffer);
        if (n < 0) {
            close(key); // el cliente cerró
            return;
        }
        buffer.flip();
        for (String message : conn.decoder.feed(buffer)) {
            conn.outbox.add(ByteBuffer.wrap(Frames.encode(message)));
        }
        write(key);
    }

    private void write(SelectionKey key) throws IOException {
        SocketChannel channel = (SocketChannel) key.channel();
        Connection conn = (Connection) key.attachment();
        while (!conn.outbox.isEmpty()) {
            ByteBuffer next = conn.outbox.peek();
            channel.write(next);
            if (next.hasRemaining()) {
                key.interestOps(SelectionKey.OP_READ | SelectionKey.OP_WRITE); // el socket está lleno: avisar
                return;
            }
            conn.outbox.poll();
        }
        key.interestOps(SelectionKey.OP_READ); // nada pendiente: dejar de pedir OP_WRITE (si no, gira en vacío)
    }

    private static void close(SelectionKey key) {
        key.cancel();
        try {
            key.channel().close();
        } catch (IOException ignored) {
            // ya estaba cerrado
        }
    }

    @Override
    public long connectionsServed() {
        return served.get();
    }

    @Override
    public void close() throws IOException {
        server.close();
        selector.wakeup();
        selector.close();
        try {
            reactor.join(5_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
