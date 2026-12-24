package dev.raul.oskar.learning.java.networking;

import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Sockets de dominio Unix [16]: hablar con otro proceso de la misma máquina por un archivo, sin puerto. */
public final class LocalChannel implements AutoCloseable {

    private final Path path;
    private final ServerSocketChannel server;

    public LocalChannel(Path path) throws IOException {
        this.path = path;
        server = ServerSocketChannel.open(StandardProtocolFamily.UNIX).bind(UnixDomainSocketAddress.of(path));
    }

    /** Atiende a un cliente: le devuelve lo que mandó, precedido de un saludo. */
    public void serveOne() throws IOException {
        try (SocketChannel client = server.accept()) {
            client.write(StandardCharsets.UTF_8.encode("hola, " + readAll(client)));
        }
    }

    public static String call(Path path, String message) throws IOException {
        try (SocketChannel channel = SocketChannel.open(UnixDomainSocketAddress.of(path))) {
            channel.write(StandardCharsets.UTF_8.encode(message));
            channel.shutdownOutput(); // "ya terminé de hablar": el otro lado lee -1
            return readAll(channel);
        }
    }

    private static String readAll(SocketChannel channel) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(1024);
        while (buffer.hasRemaining() && channel.read(buffer) != -1) {
            // sigue hasta el fin o hasta llenar el buffer
        }
        return StandardCharsets.UTF_8.decode(buffer.flip()).toString();
    }

    @Override
    public void close() throws IOException {
        server.close();
        Files.deleteIfExists(path); // el archivo sobrevive al socket, y bind falla si ya existe
    }
}
