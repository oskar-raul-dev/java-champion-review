package dev.raul.oskar.learning.java.sockets.server;

import dev.raul.oskar.learning.java.sockets.protocol.FrameDecoder;
import dev.raul.oskar.learning.java.sockets.protocol.Frames;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousChannelGroup;
import java.nio.channels.AsynchronousServerSocketChannel;
import java.nio.channels.AsynchronousSocketChannel;
import java.nio.channels.CompletionHandler;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Modelo 5, NIO.2 asíncrono [7], patrón <b>Proactor</b>: se pide "lee en este búfer y avísame" y un
 * {@link CompletionHandler} recibe el resultado cuando la operación terminó, en un hilo del
 * {@link AsynchronousChannelGroup}. A diferencia del reactor (avisa que se <em>puede</em> leer), el proactor avisa que
 * <em>ya se leyó</em>. En Linux no hay AIO de sockets real: el JDK lo emula con epoll y un pool. Regla: una sola
 * escritura pendiente por canal ({@code WritePendingException} si no), por eso cada conexión encola sus escrituras.
 */
final class AsyncServer implements EchoServer {

    private final AtomicLong served = new AtomicLong();
    private AsynchronousChannelGroup group;
    private AsynchronousServerSocketChannel server;

    @Override
    public int start() throws IOException {
        group = AsynchronousChannelGroup.withFixedThreadPool(Runtime.getRuntime().availableProcessors(),
                Executors.defaultThreadFactory());
        server = AsynchronousServerSocketChannel.open(group).bind(new InetSocketAddress(0), 1_024);
        acceptNext();
        return ((InetSocketAddress) server.getLocalAddress()).getPort();
    }

    private void acceptNext() {
        server.accept(null, new CompletionHandler<AsynchronousSocketChannel, Void>() {
            @Override
            public void completed(AsynchronousSocketChannel client, Void unused) {
                served.incrementAndGet();
                acceptNext(); // pedir el siguiente accept antes de atender este
                new Session(client).readNext();
            }

            @Override
            public void failed(Throwable e, Void unused) {
                // servidor cerrado
            }
        });
    }

    /** El estado de una conexión: su decodificador y su cola de escrituras (una pendiente a la vez). */
    private static final class Session {
        private final AsynchronousSocketChannel channel;
        private final FrameDecoder decoder = new FrameDecoder();
        private final ByteBuffer readBuffer = ByteBuffer.allocate(8 * 1024);
        private final Deque<ByteBuffer> outbox = new ArrayDeque<>();
        private boolean writing;

        Session(AsynchronousSocketChannel channel) {
            this.channel = channel;
        }

        void readNext() {
            readBuffer.clear();
            channel.read(readBuffer, 30, TimeUnit.SECONDS, null, new CompletionHandler<Integer, Void>() {
                @Override
                public void completed(Integer n, Void unused) {
                    if (n < 0) {
                        closeQuietly();
                        return;
                    }
                    readBuffer.flip();
                    try {
                        for (String message : decoder.feed(readBuffer)) {
                            enqueue(ByteBuffer.wrap(Frames.encode(message)));
                        }
                    } catch (IOException e) {
                        closeQuietly();
                        return;
                    }
                    readNext();
                }

                @Override
                public void failed(Throwable e, Void unused) {
                    closeQuietly();
                }
            });
        }

        private synchronized void enqueue(ByteBuffer frame) {
            outbox.add(frame);
            if (!writing) {
                writing = true;
                writeNext();
            }
        }

        private synchronized void writeNext() {
            ByteBuffer next = outbox.peek();
            if (next == null) {
                writing = false;
                return;
            }
            channel.write(next, null, new CompletionHandler<Integer, Void>() {
                @Override
                public void completed(Integer n, Void unused) {
                    synchronized (Session.this) {
                        if (!next.hasRemaining()) {
                            outbox.poll();
                        }
                        writeNext(); // lo que quedó de esta trama, o la siguiente
                    }
                }

                @Override
                public void failed(Throwable e, Void unused) {
                    closeQuietly();
                }
            });
        }

        private void closeQuietly() {
            try {
                channel.close();
            } catch (IOException ignored) {
                // ya cerrado
            }
        }
    }

    @Override
    public long connectionsServed() {
        return served.get();
    }

    @Override
    public void close() throws IOException {
        server.close();
        group.shutdownNow();
        try {
            group.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
