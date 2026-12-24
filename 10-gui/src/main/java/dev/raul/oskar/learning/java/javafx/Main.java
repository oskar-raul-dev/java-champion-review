package dev.raul.oskar.learning.java.javafx;

import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import javafx.application.Application;

/** Recorrido de la lección {@code javafx}. Con {@code --show} abre el visor de tareas; sin él, no abre ninguna ventana. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--show")) {
            Application.launch(TaskViewerFx.class); // no vuelve hasta que se cierra la última ventana
            return;
        }
        Module module = Application.class.getModule();
        System.out.println("JavaFX viene " + (module.isNamed() ? "del JDK: módulo " + module.getName() : "del classpath"));

        TaskViewerModel model = new TaskViewerModel();
        model.summary().addListener((property, before, now) -> System.out.println("  " + before + " → " + now));
        System.out.println("Cambia el modelo y el resumen se entera solo:");
        model.setAll(TaskSource.tasks(100));
        model.filterProperty().set("tazas");
        model.filterProperty().set("");
    }
}
