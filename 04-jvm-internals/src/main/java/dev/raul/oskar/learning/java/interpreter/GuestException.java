package dev.raul.oskar.learning.java.interpreter;

import java.util.List;

/** Una excepción que ningún método invitado atrapó. La original es la causa. */
public final class GuestException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final transient List<String> guestTrace;

    /** @param guestTrace los métodos invitados, del que lanzó hacia afuera: {@code paquete.Clase.metodo} */
    public GuestException(Throwable cause, List<String> guestTrace) {
        super(cause);
        this.guestTrace = List.copyOf(guestTrace);
    }

    public List<String> guestTrace() {
        return guestTrace;
    }
}
