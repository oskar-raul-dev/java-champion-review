package dev.raul.oskar.learning.java.victims;

/**
 * Lo común a las apps víctima: anunciar el PID al arrancar, para que un script o una prueba sepa a qué proceso
 * apuntar {@code jcmd}, {@code jstack} o {@code lsof}, y dormir para siempre sin gastar CPU.
 */
final class Victim {

    private Victim() {
    }

    /** Imprime {@code <nombre> pid=<pid> listo} y vacía la salida. */
    static void ready(String name) {
        System.out.println(name + " pid=" + ProcessHandle.current().pid() + " listo");
        System.out.flush();
    }

    /** Mantiene vivo el proceso hasta que lo maten (Ctrl+C, {@code kill}, o la prueba). */
    static void parkForever() throws InterruptedException {
        Thread.currentThread().join();
    }
}
