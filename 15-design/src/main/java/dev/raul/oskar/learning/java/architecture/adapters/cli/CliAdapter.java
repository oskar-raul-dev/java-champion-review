package dev.raul.oskar.learning.java.architecture.adapters.cli;

import dev.raul.oskar.learning.java.architecture.application.PlaceOrder;
import java.util.LinkedHashMap;
import java.util.Map;

/** Adaptador de entrada de línea de comandos: {@code ana CAF-0001=2 TAZ-0001=1}. El mismo caso de uso que el HTTP. */
public final class CliAdapter {

    private final PlaceOrder placeOrder;

    public CliAdapter(PlaceOrder placeOrder) {
        this.placeOrder = placeOrder;
    }

    public String run(String... args) {
        if (args.length < 2) {
            return "uso: <cliente> <SKU=cantidad>...";
        }
        Map<String, Integer> quantities = new LinkedHashMap<>();
        for (int i = 1; i < args.length; i++) {
            String[] kv = args[i].split("=");
            quantities.put(kv[0], Integer.parseInt(kv[1]));
        }
        try {
            return "pedido " + placeOrder.place(args[0], quantities) + " confirmado";
        } catch (IllegalArgumentException | IllegalStateException e) {
            return "error: " + e.getMessage();
        }
    }
}
