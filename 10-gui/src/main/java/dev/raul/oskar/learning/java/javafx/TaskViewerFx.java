package dev.raul.oskar.learning.java.javafx;

import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.io.IOException;
import java.time.Duration;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * La aplicación. Se arranca desde {@link Main} y no directamente: si la clase principal extiende {@link Application} y JavaFX está
 * en el classpath, Java se niega con "JavaFX runtime components are missing".
 */
public final class TaskViewerFx extends Application {

    /** Aquí ya estamos en el hilo de JavaFX; {@code init}, en cambio, corre en el del launcher. */
    @Override
    public void start(Stage stage) throws IOException {
        stage.setTitle("Tareas · JavaFX");
        stage.setScene(scene(TaskSource.sample(200, Duration.ofMillis(20))));
        stage.show();
    }

    static Scene scene(TaskSource source) throws IOException {
        FXMLLoader loader = new FXMLLoader(TaskViewerFx.class.getResource("taskviewer.fxml"));
        loader.setControllerFactory(type -> new TaskViewerController(source)); // el punto donde entra un contenedor de DI
        Parent root = loader.load();
        Scene scene = new Scene(root, 640, 420);
        scene.getStylesheets().add(TaskViewerFx.class.getResource("taskviewer.css").toExternalForm());
        return scene;
    }
}
