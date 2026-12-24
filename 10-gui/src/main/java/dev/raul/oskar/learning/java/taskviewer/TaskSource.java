package dev.raul.oskar.learning.java.taskviewer;

import dev.raul.oskar.learning.java.taskviewer.ShopTask.Status;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** De dónde salen las tareas. Tarda, como una base de datos o una API: por eso no se llama desde el hilo de la interfaz. */
@FunctionalInterface
public interface TaskSource {

    /** Avisa de cada tarea según llega. Se cancela interrumpiendo el hilo. */
    void load(Listener listener) throws InterruptedException;

    @FunctionalInterface
    interface Listener {
        void loaded(ShopTask task, int done, int total);
    }

    /** Tareas inventadas con semilla fija, con una pausa entre una y otra. */
    static TaskSource sample(int count, Duration pause) {
        return listener -> {
            List<ShopTask> tasks = tasks(count);
            for (int i = 0; i < count; i++) {
                Thread.sleep(pause);
                listener.loaded(tasks.get(i), i + 1, count);
            }
        };
    }

    static List<ShopTask> tasks(int count) {
        List<String> verbs = List.of("Preparar", "Empacar", "Enviar", "Revisar", "Reponer");
        List<String> things = List.of("café de Chiapas", "tazas", "pedido urgente", "devolución", "filtros");
        Random random = new Random(42);
        List<ShopTask> tasks = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            tasks.add(new ShopTask(i, verbs.get(random.nextInt(verbs.size())) + " " + things.get(random.nextInt(things.size())),
                    Status.values()[random.nextInt(Status.values().length)], 5 + random.nextInt(56)));
        }
        return tasks;
    }
}
