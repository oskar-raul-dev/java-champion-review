package dev.raul.oskar.learning.java.swing;

import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.time.Duration;
import java.util.Arrays;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

/** Recorrido de la lección {@code swing}. Con {@code --show} abre el visor de tareas; sin él, no abre ninguna ventana. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--show")) {
            SwingUtilities.invokeAndWait(Main::show); // main no es el hilo de eventos: ni la primera línea va aquí
            return;
        }
        if (System.getProperty("java.awt.headless") == null) {
            System.setProperty("java.awt.headless", "true");
        }
        System.out.println("Aspectos: " + Arrays.stream(UIManager.getInstalledLookAndFeels())
                .map(UIManager.LookAndFeelInfo::getName).toList());
        SwingUtilities.invokeAndWait(() -> {
            TaskViewerSwing viewer = new TaskViewerSwing(TaskSource.sample(0, Duration.ZERO));
            viewer.model().addAll(TaskSource.tasks(1_000));
            viewer.filter().setText("tazas");
            System.out.println("Filas en el modelo: " + viewer.model().getRowCount() + "; en la vista: "
                    + viewer.table().getRowCount());
            System.out.println("La fila 0 de la vista es la " + viewer.table().convertRowIndexToModel(0) + " del modelo");
        });
    }

    private static void show() {
        JFrame frame = new JFrame("Tareas · Swing");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE); // por defecto solo se oculta
        frame.add(new TaskViewerSwing(TaskSource.sample(200, Duration.ofMillis(20))).panel());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
