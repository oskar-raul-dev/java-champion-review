package dev.raul.oskar.learning.java.immutability;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fuga de {@code this} en el constructor: el objeto se registra en un bus <em>antes</em> de terminar de construirse,
 * y el bus lo usa enseguida. Quien lo recibe ve un campo {@code final} todavía en {@code null}, aunque "los campos
 * final nunca cambian". La garantía del JMM para campos {@code final} vale solo si {@code this} no escapa antes de
 * que termine el constructor.
 */
public final class ThisEscape {

    /** Un bus que avisa a cada suscriptor en cuanto se registra (como un listener que recibe el estado inicial). */
    public static final class Bus {
        private final List<Consumer<String>> seen = new ArrayList<>();
        final List<String> log = new ArrayList<>();

        void register(ThisEscape screen) {
            seen.add(e -> { });
            log.add("registrada pantalla de " + screen.customer); // lee un campo final... que aún no se asignó
        }

        public List<String> log() {
            return List.copyOf(log);
        }
    }

    private final String customer;

    /** El error: {@code register(this)} antes de asignar los campos. */
    public ThisEscape(Bus bus, String customer) {
        bus.register(this);
        this.customer = customer;
    }

    /** El arreglo: construir primero y registrar desde una fábrica, cuando el objeto ya está completo. */
    public static ThisEscape createAndRegister(Bus bus, String customer) {
        ThisEscape screen = new ThisEscape(customer);
        bus.register(screen);
        return screen;
    }

    private ThisEscape(String customer) {
        this.customer = customer;
    }

    public String customer() {
        return customer;
    }
}
