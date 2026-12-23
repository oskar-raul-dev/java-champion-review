package dev.raul.oskar.learning.java.sockets.server;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.sockets.protocol.Frames;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** El mismo contrato en los seis modelos; el cliente es un {@link Socket} con {@link Frames}, sin el módulo client. */
@Timeout(60)
class ServersTest {

    static String echo(Socket s, String message) throws IOException {
        Frames.write(new DataOutputStream(s.getOutputStream()), message);
        return Frames.read(new DataInputStream(s.getInputStream()));
    }

    @ParameterizedTest
    @EnumSource(EchoServer.Model.class)
    void everyModelEchoesWhatItReceives(EchoServer.Model model) throws IOException {
        try (EchoServer server = model.create(); var s = new Socket("127.0.0.1", server.start())) {
            s.setSoTimeout(5_000);
            assertThat(echo(s, "hola")).isEqualTo("hola");
            assertThat(echo(s, "pedido ORD-00000001 ñ 👋")).isEqualTo("pedido ORD-00000001 ñ 👋");
            assertThat(echo(s, "")).isEmpty();
            assertThat(server.connectionsServed()).isEqualTo(1);
        }
    }

    @ParameterizedTest
    @EnumSource(EchoServer.Model.class)
    void aFrameSentByteByByteStillArrivesWhole(EchoServer.Model model) throws Exception {
        try (EchoServer server = model.create(); var s = new Socket("127.0.0.1", server.start())) {
            s.setSoTimeout(5_000);
            s.setTcpNoDelay(true);
            OutputStream out = s.getOutputStream();
            for (byte b : Frames.encode("lecturas parciales")) {
                out.write(b);
                out.flush();
                Thread.sleep(1); // cada byte en su propio paquete
            }
            assertThat(Frames.read(new DataInputStream(s.getInputStream()))).isEqualTo("lecturas parciales");
        }
    }

    @ParameterizedTest
    @EnumSource(value = EchoServer.Model.class, names = "ITERATIVE", mode = EnumSource.Mode.EXCLUDE)
    void concurrentModelsServeManyClientsAtOnce(EchoServer.Model model) throws Exception {
        try (EchoServer server = model.create(); ExecutorService clients = Executors.newVirtualThreadPerTaskExecutor()) {
            int port = server.start();
            List<Future<String>> replies = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                String msg = "cliente-" + i;
                replies.add(clients.submit(() -> {
                    try (var s = new Socket("127.0.0.1", port)) {
                        s.setSoTimeout(10_000);
                        return echo(s, msg);
                    }
                }));
            }
            for (int i = 0; i < 50; i++) {
                assertThat(replies.get(i).get()).isEqualTo("cliente-" + i);
            }
        }
    }

    @Test
    void theIterativeServerMakesTheSecondClientWait() throws IOException {
        try (EchoServer server = EchoServer.Model.ITERATIVE.create()) {
            int port = server.start();
            var first = new Socket("127.0.0.1", port);
            first.setSoTimeout(5_000);
            assertThat(echo(first, "uno")).isEqualTo("uno");
            try (var second = new Socket("127.0.0.1", port)) { // conecta (backlog), pero nadie lo atiende
                second.setSoTimeout(300);
                assertThatThrownBy(() -> echo(second, "dos")).isInstanceOf(SocketTimeoutException.class);
                first.close();                                  // ahora sí lo atienden
                second.setSoTimeout(5_000);
                assertThat(Frames.read(new DataInputStream(second.getInputStream()))).isEqualTo("dos");
            }
        }
    }
}
