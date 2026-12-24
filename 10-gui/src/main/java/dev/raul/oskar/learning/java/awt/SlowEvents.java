package dev.raul.oskar.learning.java.awt;

import java.awt.AWTEvent;
import java.awt.EventQueue;
import java.awt.Toolkit;
import java.time.Duration;
import java.util.function.BiConsumer;

/**
 * Una cola de eventos que avisa de los que tardan. Todo pasa por un solo hilo: mientras un listener trabaja, la ventana no
 * se pinta ni responde.
 */
public final class SlowEvents extends EventQueue implements AutoCloseable {

    private final Duration limit;
    private final BiConsumer<AWTEvent, Duration> alarm;

    private SlowEvents(Duration limit, BiConsumer<AWTEvent, Duration> alarm) {
        this.limit = limit;
        this.alarm = alarm;
    }

    /** Se pone encima de la cola del sistema; al cerrar, vuelve la anterior. */
    public static SlowEvents install(Duration limit, BiConsumer<AWTEvent, Duration> alarm) {
        SlowEvents queue = new SlowEvents(limit, alarm);
        Toolkit.getDefaultToolkit().getSystemEventQueue().push(queue);
        return queue;
    }

    @Override
    protected void dispatchEvent(AWTEvent event) {
        long start = System.nanoTime();
        super.dispatchEvent(event);
        Duration elapsed = Duration.ofNanos(System.nanoTime() - start);
        if (elapsed.compareTo(limit) > 0) {
            alarm.accept(event, elapsed);
        }
    }

    @Override
    public void close() {
        pop();
    }
}
