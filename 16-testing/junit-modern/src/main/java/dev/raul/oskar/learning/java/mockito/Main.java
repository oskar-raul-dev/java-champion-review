package dev.raul.oskar.learning.java.mockito;

import java.util.ArrayList;
import java.util.List;

/** Recorrido de la lección {@code mockito}: los dobles a mano y un proxy que anota llamadas. Mockito, en las pruebas. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        var notifier = new Doubles.SpyNotifier();
        var checkout = new Checkout(new Doubles.FakeStock().with("CAF-0001", 5), new Doubles.StubPayments("CH-7"), notifier);
        System.out.println(checkout.place("ana", List.of(new Checkout.Line("CAF-0001", 2, 10_000))));
        System.out.println("El spy anotó: " + notifier.sent);

        List<Recorder.Call> calls = new ArrayList<>();
        Checkout.Stock recorded = Recorder.recording(Checkout.Stock.class, calls);
        recorded.available("TAZ-0001");
        System.out.println("El proxy interceptó: " + calls);
    }
}
