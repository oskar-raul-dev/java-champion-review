package dev.raul.oskar.learning.java.sockets.loadgenerator;

import dev.raul.oskar.learning.java.sockets.server.EchoServer;
import java.time.Duration;

/** La misma carga contra los seis modelos: una tabla chica (la C10K completa es el ⚡). */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        int connections = args.length > 0 ? Integer.parseInt(args[0]) : 200;
        System.out.printf("%-22s %6s %8s %8s %8s %10s%n", "modelo", "errores", "p50 µs", "p99 µs", "ms", "msg/s");
        for (EchoServer.Model model : EchoServer.Model.values()) {
            if (model == EchoServer.Model.ITERATIVE) {
                continue; // con conexiones simultáneas, el iterativo solo atiende a una: espera hasta el plazo
            }
            try (EchoServer server = model.create()) {
                int port = server.start();
                var r = LoadGenerator.run("127.0.0.1", port, connections, 20, Duration.ofSeconds(10));
                System.out.printf("%-22s %6d %8d %8d %8d %10.0f%n", model, r.errors(), r.p50Micros(), r.p99Micros(),
                        r.elapsed().toMillis(), r.throughputPerSecond());
            }
        }
    }
}
