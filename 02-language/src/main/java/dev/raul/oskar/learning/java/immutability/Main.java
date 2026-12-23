package dev.raul.oskar.learning.java.immutability;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Recorrido de la lección {@code immutability}: el pedido falso y el verdadero frente al mismo ataque. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        List<String> skus = new ArrayList<>(List.of("CAF-0001"));
        Date when = new Date(0);
        FakeImmutable fake = new FakeImmutable("ana", skus, when);
        Order real = new Order("ana", skus, Instant.EPOCH);
        skus.add("TAZ-0001");
        when.setTime(86_400_000);
        System.out.println("Falso tras cambiar la lista y la fecha de afuera: " + fake.skus() + ", " + fake.placedAt().toInstant());
        System.out.println("Verdadero:                                       " + real.skus() + ", " + real.placedAt());
        var bus = new ThisEscape.Bus();
        new ThisEscape(bus, "ana");
        ThisEscape.createAndRegister(bus, "beto");
        System.out.println("Fuga de this: " + bus.log());
    }
}
