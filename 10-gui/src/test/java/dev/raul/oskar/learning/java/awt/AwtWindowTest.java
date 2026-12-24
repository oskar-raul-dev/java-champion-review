package dev.raul.oskar.learning.java.awt;

import static org.assertj.core.api.Assertions.assertThat;

import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Abre ventanas de verdad: {@code ./mvnw -f 10-gui/pom.xml test -Pwindows}. */
@Tag("window")
class AwtWindowTest {

    private static <T> T onEventThread(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        EventQueue.invokeAndWait(task);
        return task.get();
    }

    @Test
    void theViewerLoadsInTheBackgroundAndFilters() throws Exception {
        TaskViewerAwt viewer = onEventThread(() -> {
            TaskViewerAwt created = new TaskViewerAwt(TaskSource.sample(20, Duration.ofMillis(5)));
            created.show();
            created.loadButton().dispatchEvent(
                    new ActionEvent(created.loadButton(), ActionEvent.ACTION_PERFORMED, "Cargar"));
            assertThat(created.loadButton().isEnabled()).isFalse();
            return created;
        });
        try {
            long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
            while (!onEventThread(() -> viewer.loadButton().isEnabled()) && System.nanoTime() < deadline) {
                Thread.sleep(20);
            }
            assertThat(onEventThread(() -> viewer.list().getItemCount())).isEqualTo(20);
            onEventThread(() -> {
                viewer.filter().setText("tazas");
                return null;
            });
            long expected = TaskSource.tasks(20).stream().filter(task -> task.matches("tazas")).count();
            Thread.sleep(200); // el TextEvent llega desde el componente nativo
            assertThat(onEventThread(() -> viewer.list().getItemCount())).isEqualTo((int) expected);
        } finally {
            onEventThread(() -> {
                viewer.frame().dispose();
                return null;
            });
        }
    }

    @Test
    void activeRenderingDrawsWhenTheAppWants() throws Exception {
        ActiveCanvas active = onEventThread(() -> new ActiveCanvas(200, 100));
        Canvas canvas = active.component();
        Frame frame = onEventThread(() -> {
            Frame created = new Frame("Render activo");
            created.add(canvas);
            created.pack();
            created.setVisible(true);
            return created;
        });
        try {
            AtomicInteger frames = new AtomicInteger();
            for (int i = 0; i < 30; i++) {
                int x = i * 5;
                active.render(g -> {
                    g.setColor(Color.RED);
                    g.fillOval(x, 40, 20, 20);
                    frames.incrementAndGet();
                });
            }
            assertThat(frames).hasValueGreaterThanOrEqualTo(30); // más si se perdió algún buffer
        } finally {
            onEventThread(() -> {
                frame.dispose();
                return null;
            });
        }
    }
}
