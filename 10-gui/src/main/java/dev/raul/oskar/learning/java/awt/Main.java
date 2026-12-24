package dev.raul.oskar.learning.java.awt;

import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;

/** Recorrido de la lección {@code awt}. Con {@code --show} abre el visor de tareas; sin él, no abre ninguna ventana. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--show")) {
            EventQueue.invokeAndWait(() -> new TaskViewerAwt(TaskSource.sample(50, Duration.ofMillis(60))).show());
            return; // la JVM sigue viva mientras haya una ventana
        }
        if (System.getProperty("java.awt.headless") == null) {
            System.setProperty("java.awt.headless", "true");
        }
        System.out.println("Sin pantalla: " + GraphicsEnvironment.isHeadless());

        Container container = new Container();
        container.setLayout(new ColumnsLayout(100, 10));
        for (int i = 0; i < 5; i++) {
            Component child = new Container();
            child.setPreferredSize(new Dimension(100, 40));
            container.add(child);
        }
        for (int width : new int[] {600, 340, 120}) {
            container.setSize(width, 400);
            container.doLayout();
            System.out.println(width + " px → " + Arrays.stream(container.getComponents())
                    .map(c -> c.getX() + "," + c.getY()).toList());
        }

        EventQueue.invokeAndWait(() -> System.out.println("Hilo de eventos: " + Thread.currentThread().getName()));
        PageFormat format = new PageFormat();
        format.setPaper(new Paper());
        System.out.println("Líneas por página: " + Receipt.linesPerPage(format) + " de "
                + new Receipt(Collections.nCopies(100, "Café 120.00")).lines().size());
    }
}
