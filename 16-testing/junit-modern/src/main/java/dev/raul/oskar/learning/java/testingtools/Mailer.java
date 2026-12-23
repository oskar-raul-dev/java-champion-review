package dev.raul.oskar.learning.java.testingtools;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Un envío de correos en segundo plano: {@code send} vuelve enseguida y el correo "sale" después. Una prueba con
 * {@code Thread.sleep(500)} es lenta cuando sobra y <em>flaky</em> cuando falta; Awaitility sondea hasta que la
 * condición se cumple o vence el plazo.
 */
public final class Mailer implements AutoCloseable {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final List<String> outbox = new CopyOnWriteArrayList<>();
    private final long delayMillis;

    public Mailer(long delayMillis) {
        this.delayMillis = delayMillis;
    }

    public void send(String to, String subject) {
        executor.execute(() -> {
            try {
                TimeUnit.MILLISECONDS.sleep(delayMillis); // la red, simulada
                outbox.add(to + ": " + subject);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    public List<String> sent() {
        return List.copyOf(outbox);
    }

    @Override
    public void close() {
        executor.shutdownNow();
    }
}
