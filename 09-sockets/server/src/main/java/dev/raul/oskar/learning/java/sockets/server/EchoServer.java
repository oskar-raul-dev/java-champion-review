package dev.raul.oskar.learning.java.sockets.server;

import java.io.IOException;

/**
 * Un servidor de eco: recibe tramas ({@code Frames}) y devuelve cada una tal cual. El mismo contrato en los seis
 * modelos de {@link Model}, para comparar cómo escala cada uno con el generador de carga.
 */
public interface EchoServer extends AutoCloseable {

    /** Arranca en un puerto libre y lo devuelve. */
    int start() throws IOException;

    /** Conexiones atendidas hasta ahora. */
    long connectionsServed();

    @Override
    void close() throws IOException;

    /** Los seis modelos, del más simple al más escalable. */
    enum Model {
        ITERATIVE, THREAD_PER_CONNECTION, BOUNDED_POOL, NIO_SELECTOR, NIO2_ASYNC, VIRTUAL_THREADS;

        public EchoServer create() {
            return switch (this) {
                case ITERATIVE -> new IterativeServer();
                case THREAD_PER_CONNECTION -> new ThreadPerConnectionServer();
                case BOUNDED_POOL -> new BoundedPoolServer(16, 64);
                case NIO_SELECTOR -> new NioSelectorServer();
                case NIO2_ASYNC -> new AsyncServer();
                case VIRTUAL_THREADS -> new VirtualThreadServer();
            };
        }
    }
}
