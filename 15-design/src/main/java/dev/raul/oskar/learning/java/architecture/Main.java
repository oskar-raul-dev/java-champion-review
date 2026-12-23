package dev.raul.oskar.learning.java.architecture;

import dev.raul.oskar.learning.java.architecture.adapters.cli.CliAdapter;
import dev.raul.oskar.learning.java.architecture.adapters.memory.InMemoryOrders;
import dev.raul.oskar.learning.java.architecture.application.PlaceOrder;
import java.util.Map;

/** El composition root: conecta adaptadores en memoria con el caso de uso y lo usa desde la CLI. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        var events = new java.util.ArrayList<Object>();
        PlaceOrder placeOrder = new PlaceOrder(new InMemoryOrders(),
                InMemoryOrders.catalog(Map.of("CAF-0001", 12_000L, "TAZ-0001", 8_500L)), events::add);
        CliAdapter cli = new CliAdapter(placeOrder);
        System.out.println(cli.run("ana", "CAF-0001=2", "TAZ-0001=1"));
        System.out.println(cli.run("ana", "NADA-0001=1"));
        System.out.println("Eventos publicados: " + events);
    }
}
