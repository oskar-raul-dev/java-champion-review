package dev.raul.oskar.learning.java.logging.jul;

import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Recorrido del módulo {@code jul}: un logger con formato de una línea y {@code System.Logger} enrutado a JUL. */
public final class Main {

    private static final Logger LOG = Logger.getLogger("tienda.pedidos");

    private Main() {
    }

    public static void main(String[] args) {
        LOG.setUseParentHandlers(false);
        ConsoleHandler console = new ConsoleHandler();
        console.setFormatter(new JulLab.OneLine());
        LOG.addHandler(console);
        LOG.info("pedido 42 confirmado");
        LOG.log(Level.FINE, "esto no sale: FINE está por debajo de INFO");
        System.getLogger("tienda.pedidos").log(System.Logger.Level.WARNING, "System.Logger [9] también llega a JUL");
    }
}
