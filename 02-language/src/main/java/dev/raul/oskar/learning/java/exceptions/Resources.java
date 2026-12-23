package dev.raul.oskar.learning.java.exceptions;

import java.util.List;

/**
 * try-with-resources [7] frente a try-finally: el orden de cierre (inverso al de apertura), las excepciones
 * suprimidas, y cómo el try-finally clásico pierde la excepción original (EJ-9).
 */
public final class Resources {

    private Resources() {
    }

    /** Abre dos recursos; el trabajo y los cierres pueden fallar. Se cierran en orden inverso: primero {@code b}. */
    public static void twoResources(List<String> log, boolean failWork, boolean failClose) {
        try (TrackedResource a = new TrackedResource("a", log, failClose);
                TrackedResource b = new TrackedResource("b", log, failClose)) {
            a.work(failWork);
            b.work(false);
        }
    }

    /**
     * El equivalente "a mano" con try-finally: si el trabajo y el cierre fallan, la excepción del cierre
     * <b>reemplaza</b> a la del trabajo, que era la que importaba.
     */
    public static void tryFinally(List<String> log, boolean failWork, boolean failClose) {
        TrackedResource a = new TrackedResource("a", log, failClose);
        try {
            a.work(failWork);
        } finally {
            a.close();
        }
    }

    /** Desde Java 9, un recurso ya declarado y efectivamente final entra al {@code try} sin redeclararlo. */
    public static void effectivelyFinal(List<String> log) {
        TrackedResource resource = new TrackedResource("r", log, false);
        try (resource) {
            resource.work(false);
        }
    }

    /** Si el constructor del segundo recurso falla, el primero se cierra igual; el segundo nunca se abrió. */
    public static void secondConstructorFails(List<String> log) {
        try (TrackedResource a = new TrackedResource("a", log, false);
                TrackedResource b = failingOpen(log)) {
            a.work(false); // nunca llega: el try falla al abrir b
            b.work(false);
        }
    }

    private static TrackedResource failingOpen(List<String> log) {
        log.add("open b falla");
        throw new IllegalStateException("no se pudo abrir b");
    }
}
