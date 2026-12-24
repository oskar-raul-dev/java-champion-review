package dev.raul.oskar.learning.java.swing;

import static org.assertj.core.api.Assertions.assertThat;

import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.awt.event.ActionEvent;
import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Abre ventanas de verdad: {@code ./mvnw -f 10-gui/pom.xml test -Pwindows}. */
@Tag("window")
class SwingWindowTest {

    private static <T> T onEdt(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    @Test
    void theWindowStaysAliveWhileItLoads() throws Exception {
        TaskViewerSwing viewer = onEdt(() -> new TaskViewerSwing(TaskSource.sample(100, Duration.ofMillis(10))));
        JFrame frame = onEdt(() -> {
            JFrame created = new JFrame("Tareas · Swing");
            created.add(viewer.panel());
            created.pack();
            created.setVisible(true);
            viewer.loadAction().actionPerformed(new ActionEvent(viewer.panel(), ActionEvent.ACTION_PERFORMED, "load"));
            return created;
        });
        try {
            long worst = 0;
            while (!onEdt(() -> viewer.loadAction().isEnabled())) { // cada vuelta mide cuánto tarda el EDT en contestar
                long start = System.nanoTime();
                onEdt(() -> null);
                worst = Math.max(worst, System.nanoTime() - start);
                Thread.sleep(10);
            }
            assertThat(Duration.ofNanos(worst)).isLessThan(Duration.ofMillis(700)); // la carga entera tarda más de 1 s
            assertThat(onEdt(() -> viewer.table().getRowCount())).isEqualTo(100);
            assertThat(onEdt(() -> viewer.status().getText())).isEqualTo("100 tareas");
            assertThat(onEdt(() -> viewer.table().getTableHeader().isShowing())).isTrue();
        } finally {
            onEdt(() -> {
                frame.dispose();
                return null;
            });
        }
    }
}
