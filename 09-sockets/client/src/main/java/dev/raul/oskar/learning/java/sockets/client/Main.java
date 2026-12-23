package dev.raul.oskar.learning.java.sockets.client;

import java.time.Duration;

/** Cliente del eco: {@code <host> <puerto> <mensaje>}; sin argumentos explica cómo usarlo. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.out.println("Uso: <host> <puerto> <mensaje> (arranca antes el servidor con el módulo server y --serve)");
            return;
        }
        try (var client = new EchoClient(args[0], Integer.parseInt(args[1]), Duration.ofSeconds(2), Duration.ofSeconds(5))) {
            System.out.println("Eco: " + client.echo(args[2]));
        }
    }
}
