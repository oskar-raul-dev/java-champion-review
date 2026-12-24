package dev.raul.oskar.learning.java.swing;

import dev.raul.oskar.learning.java.taskviewer.ShopTask;
import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/** La carga en segundo plano. Cada método corre en un hilo concreto: esa es toda la gracia de {@link SwingWorker}. */
public final class LoadWorker extends SwingWorker<Integer, ShopTask> {

    private final TaskSource source;
    private final Consumer<List<ShopTask>> onTasks;
    private final Consumer<String> onEnd;

    public LoadWorker(TaskSource source, Consumer<List<ShopTask>> onTasks, Consumer<String> onEnd) {
        this.source = source;
        this.onTasks = onTasks;
        this.onEnd = onEnd;
    }

    /** Fuera del EDT: puede tardar, pero no tocar componentes. */
    @Override
    protected Integer doInBackground() throws InterruptedException {
        int[] count = new int[1];
        source.load((task, done, total) -> {
            publish(task);
            setProgress(done * 100 / total);
            count[0]++;
        });
        return count[0];
    }

    /** En el EDT, con varios {@code publish} juntos: cien avisos no son cien repintados. */
    @Override
    protected void process(List<ShopTask> tasks) {
        if (!isCancelled()) {
            onTasks.accept(tasks);
        }
    }

    /** En el EDT, al terminar. Sin llamar a {@code get}, un error de la carga desaparece sin dejar rastro. */
    @Override
    protected void done() {
        try {
            onEnd.accept(get() + " tareas");
        } catch (CancellationException e) {
            onEnd.accept("Cancelado");
        } catch (ExecutionException e) {
            onEnd.accept("Error: " + e.getCause().getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
