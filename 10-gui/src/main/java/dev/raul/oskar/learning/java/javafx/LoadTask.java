package dev.raul.oskar.learning.java.javafx;

import dev.raul.oskar.learning.java.taskviewer.ShopTask;
import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.concurrent.Task;

/** El equivalente de {@code SwingWorker}: su progreso, mensaje y estado son propiedades que se enlazan a la vista. */
public final class LoadTask extends Task<Integer> {

    private final TaskSource source;
    private final Consumer<ShopTask> onTask;

    public LoadTask(TaskSource source, Consumer<ShopTask> onTask) {
        this.source = source;
        this.onTask = onTask;
    }

    /** Fuera del hilo de JavaFX. Los métodos {@code update…} se pueden llamar desde aquí; tocar un nodo, no. */
    @Override
    protected Integer call() throws InterruptedException {
        updateMessage("Cargando…");
        int[] count = new int[1];
        source.load((task, done, total) -> {
            Platform.runLater(() -> onTask.accept(task));
            updateProgress(done, total); // junta los avisos seguidos en uno solo
            count[0]++;
        });
        updateMessage(count[0] + " tareas");
        return count[0];
    }

    @Override
    protected void cancelled() {
        updateMessage("Cancelado");
    }

    @Override
    protected void failed() {
        updateMessage("Error: " + getException().getMessage()); // sin esto, el fallo solo queda en la propiedad exception
    }
}
