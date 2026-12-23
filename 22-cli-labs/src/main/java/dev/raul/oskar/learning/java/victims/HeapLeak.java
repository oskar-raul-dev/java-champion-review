package dev.raul.oskar.learning.java.victims;

import java.util.HashMap;
import java.util.Map;

/**
 * Víctima "fuga lenta": cada petición guarda una {@link Session} en un mapa estático que nadie limpia. Con
 * {@code -Xmx64m} termina en {@code OutOfMemoryError: Java heap space}; con
 * {@code -XX:+HeapDumpOnOutOfMemoryError} deja un {@code .hprof} donde {@code Session} domina. Dos
 * {@code jcmd <pid> GC.class_histogram} espaciados muestran cómo crece la cuenta de {@code Session}.
 *
 * <p>Argumento opcional: peticiones por segundo (por defecto 200; 0 = sin pausa, llega al OOM en segundos).
 */
public final class HeapLeak {

    /** Lo que se fuga: una sesión con 10 KB de "carrito". */
    static final class Session {
        final String id;
        final byte[] cart = new byte[10 * 1024];

        Session(String id) {
            this.id = id;
        }
    }

    static final Map<String, Session> SESSIONS = new HashMap<>();

    private HeapLeak() {
    }

    public static void main(String[] args) throws InterruptedException {
        int perSecond = args.length > 0 ? Integer.parseInt(args[0]) : 200;
        Victim.ready("heapleak");
        for (long request = 0; ; request++) {
            String id = "S-" + request;
            SESSIONS.put(id, new Session(id)); // y nunca un remove al cerrar sesión
            if (perSecond > 0 && request % perSecond == 0) {
                System.out.println("sesiones: " + SESSIONS.size());
                Thread.sleep(1000);
            }
        }
    }
}
