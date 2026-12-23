package dev.raul.oskar.learning.java.sockets.server;

/**
 * Arranca un servidor de eco del modelo pedido. Sin argumentos arranca y cierra cada modelo (un recorrido); con
 * {@code <MODELO> --serve} se queda escuchando hasta Ctrl+C, para probarlo con el módulo {@code client}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length >= 2 && args[1].equals("--serve")) {
            EchoServer server = EchoServer.Model.valueOf(args[0]).create();
            System.out.println("Eco " + args[0] + " en el puerto " + server.start() + " (Ctrl+C para salir)");
            Thread.currentThread().join();
        }
        for (EchoServer.Model model : EchoServer.Model.values()) {
            try (EchoServer server = model.create()) {
                System.out.printf("%-22s escucha en el puerto %d%n", model, server.start());
            }
        }
    }
}
