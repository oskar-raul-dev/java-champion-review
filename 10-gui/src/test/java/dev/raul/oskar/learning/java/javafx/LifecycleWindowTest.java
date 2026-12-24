package dev.raul.oskar.learning.java.javafx;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Va aparte porque {@code launch} solo se puede llamar una vez por JVM, y Surefire da una JVM a cada clase. */
@Tag("window")
class LifecycleWindowTest {

    private static final List<String> LOG = new CopyOnWriteArrayList<>();

    /** {@code launch} la crea por reflexión: tiene que ser pública y con constructor sin argumentos. */
    public static final class Recorder extends Application {

        @Override
        public void init() {
            LOG.add("init en " + Thread.currentThread().getName());
        }

        @Override
        public void start(Stage stage) {
            LOG.add("start en " + Thread.currentThread().getName());
            Platform.exit();
        }

        @Override
        public void stop() {
            LOG.add("stop en " + Thread.currentThread().getName());
        }
    }

    @Test
    void initRunsInTheLauncherAndTheRestInTheFxThread() {
        Application.launch(Recorder.class); // vuelve cuando la aplicación termina
        assertThat(LOG).containsExactly("init en JavaFX-Launcher", "start en JavaFX Application Thread",
                "stop en JavaFX Application Thread");
        assertThatThrownBy(() -> Application.launch(Recorder.class))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("more than once");
    }
}
