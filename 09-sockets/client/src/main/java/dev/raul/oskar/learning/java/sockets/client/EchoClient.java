package dev.raul.oskar.learning.java.sockets.client;

import dev.raul.oskar.learning.java.sockets.protocol.Frames;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.time.Duration;

/**
 * Cliente bloqueante del eco, con los dos plazos distintos: el de conexión ({@code connect(address, timeout)}; sin él,
 * un host que no responde tarda lo que diga el sistema operativo, a veces minutos) y el de lectura
 * ({@code SO_TIMEOUT}: cuánto esperar cada respuesta).
 */
public final class EchoClient implements AutoCloseable {

    private final Socket socket;
    private final DataInputStream in;
    private final DataOutputStream out;

    public EchoClient(String host, int port, Duration connectTimeout, Duration readTimeout) throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), (int) connectTimeout.toMillis());
        socket.setSoTimeout((int) readTimeout.toMillis());
        socket.setTcpNoDelay(true);
        in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
    }

    /** Manda un mensaje y espera su eco. {@link SocketTimeoutException} si no llega a tiempo. */
    public String echo(String message) throws IOException {
        Frames.write(out, message);
        String reply = Frames.read(in);
        if (reply == null) {
            throw new IOException("el servidor cerró la conexión");
        }
        return reply;
    }

    /**
     * Cierre parcial: "ya no voy a escribir" ({@code FIN}), pero sigo leyendo. El servidor ve el fin del flujo y
     * cierra su lado; así se termina una conversación sin perder lo que todavía estaba en camino.
     */
    public void finishWriting() throws IOException {
        socket.shutdownOutput();
    }

    public boolean serverClosed() throws IOException {
        return Frames.read(in) == null;
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
