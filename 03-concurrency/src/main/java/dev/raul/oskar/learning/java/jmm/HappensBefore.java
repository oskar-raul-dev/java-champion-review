package dev.raul.oskar.learning.java.jmm;

/**
 * Reglas de happens-before que dan visibilidad sin {@code volatile} ni locks: lo escrito antes de
 * {@code Thread.start()} lo ve el hilo nuevo, y lo que escribe un hilo lo ve quien hizo {@code join()}.
 */
public final class HappensBefore {

    private HappensBefore() {
    }

    private static final class Box {
        int value; // sin volatile a propósito: la visibilidad la dan start y join
    }

    /** El hilo lee lo que se escribió antes de {@code start()}, y el llamador lee lo que el hilo escribió antes de {@code join()}. */
    public static int startAndJoin(int input) throws InterruptedException {
        Box box = new Box();
        box.value = input;              // (1) antes de start
        Thread worker = new Thread(() -> box.value = box.value * 2); // (2) ve (1)
        worker.start();
        worker.join();
        return box.value;               // (3) ve (2) gracias a join
    }

    /** Un hilo que espera una bandera {@code volatile}: la escritura de la bandera publica todo lo escrito antes. */
    public static String volatilePublishes() throws InterruptedException {
        Mailbox mailbox = new Mailbox();
        Thread reader = new Thread(mailbox::awaitMessage);
        reader.start();
        mailbox.send("pedido ORD-00000042 listo");
        reader.join(2_000);
        return mailbox.received;
    }

    private static final class Mailbox {
        private String message;              // sin volatile: lo publica la escritura de ready
        private volatile boolean ready;
        private volatile String received;

        void send(String text) {
            message = text;                  // (1)
            ready = true;                    // (2) escritura volatile: (1) queda visible para quien lea ready == true
        }

        void awaitMessage() {
            while (!ready) {
                Thread.onSpinWait();
            }
            received = message;              // ve (1)
        }
    }
}
