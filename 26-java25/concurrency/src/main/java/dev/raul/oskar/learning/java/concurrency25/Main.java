package dev.raul.oskar.learning.java.concurrency25;

import java.time.Duration;

/** Recorrido de la lección {@code concurrency25} (JDK 25, con preview). */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println(RequestContext.handle("REQ-1", "ana", () -> RequestContext.logLine("cotizando")));
        System.out.println("Fuera del bloque: " + RequestContext.currentRequestOrThrow());
        var ok = new StructuredCheckout.FakeService(Duration.ofMillis(50), false);
        System.out.println("Checkout estructurado: " + StructuredCheckout.quote(ok, ok, ok));
        System.out.println("200 tareas con sleep dentro de synchronized: "
                + PinningGone.sleepInsideSynchronized(200, Duration.ofMillis(20)).toMillis() + " ms (en 21 eran ~600 ms)");
    }
}
