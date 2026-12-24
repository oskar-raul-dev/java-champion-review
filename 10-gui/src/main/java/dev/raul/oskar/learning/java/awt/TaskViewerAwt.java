package dev.raul.oskar.learning.java.awt;

import dev.raul.oskar.learning.java.taskviewer.ShopTask;
import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.Label;
import java.awt.List;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

/** El visor de tareas con AWT: los componentes son los del sistema operativo. No hay tabla: AWT nunca tuvo una. */
public final class TaskViewerAwt {

    private final java.util.List<ShopTask> tasks = new ArrayList<>(); // solo se toca en el hilo de eventos
    private final Frame frame = new Frame("Tareas · AWT");
    private final List list = new List(15);
    private final TextField filter = new TextField(20);
    private final Button load = new Button("Cargar");
    private final Label status = new Label("Sin datos");
    private final TaskSource source;

    public TaskViewerAwt(TaskSource source) {
        this.source = source;
        Panel top = new Panel(new BorderLayout(8, 0));
        top.add(new Label("Filtro:"), BorderLayout.WEST);
        top.add(filter, BorderLayout.CENTER);
        top.add(load, BorderLayout.EAST);
        frame.setLayout(new BorderLayout(8, 8));
        frame.setBackground(Color.WHITE);
        frame.add(top, BorderLayout.NORTH);
        frame.add(list, BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);

        load.addActionListener(event -> load());
        filter.addTextListener(event -> refresh());
        frame.addWindowListener(new WindowAdapter() { // un adapter: solo el método que interesa
            @Override
            public void windowClosing(WindowEvent event) {
                frame.dispose(); // en AWT, el botón de cerrar no hace nada por sí solo
            }
        });
    }

    private void load() {
        load.setEnabled(false);
        tasks.clear();
        Thread.ofVirtual().name("carga").start(() -> {
            try {
                source.load((task, done, total) -> EventQueue.invokeLater(() -> { // de vuelta al hilo de eventos
                    tasks.add(task);
                    status.setText(done + " de " + total);
                    refresh();
                }));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                EventQueue.invokeLater(() -> load.setEnabled(true));
            }
        });
    }

    private void refresh() {
        list.removeAll();
        tasks.stream().filter(task -> task.matches(filter.getText()))
                .map(task -> task.id() + " · " + task.title() + " · " + task.status())
                .forEach(list::add);
    }

    public void show() {
        frame.pack(); // calcula el tamaño con el layout; hasta aquí todo mide 0 × 0
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    Frame frame() {
        return frame;
    }

    List list() {
        return list;
    }

    TextField filter() {
        return filter;
    }

    Button loadButton() {
        return load;
    }
}
