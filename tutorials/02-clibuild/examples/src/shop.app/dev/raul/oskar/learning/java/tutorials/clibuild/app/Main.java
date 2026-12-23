package dev.raul.oskar.learning.java.tutorials.clibuild.app;

import dev.raul.oskar.learning.java.tutorials.clibuild.domain.Cart;
import java.util.logging.Logger;

/** Imprime el total de un carrito. Lo que se construye, empaqueta y distribuye en el tutorial. */
public final class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    public static void main(String[] args) {
        long total = new Cart().add("CAF-0001", 2, 12_000).add("TAZ-0001", 1, 8_500).totalCents();
        LOG.fine("calculado");
        System.out.println("Total: " + total + " centavos (Java " + Runtime.version().feature() + ")");
    }
}
