package dev.raul.oskar.learning.java.swing;

import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.RepaintManager;
import javax.swing.SwingUtilities;

/** Avisa cuando alguien toca un componente fuera del hilo de eventos. Todo repintado pasa por aquí, así que nada se escapa. */
public final class EdtGuard extends RepaintManager {

    private final Consumer<IllegalStateException> alarm;

    public EdtGuard(Consumer<IllegalStateException> alarm) {
        this.alarm = alarm;
    }

    @Override
    public void addDirtyRegion(JComponent component, int x, int y, int width, int height) {
        check(component);
        super.addDirtyRegion(component, x, y, width, height);
    }

    @Override
    public synchronized void addInvalidComponent(JComponent component) {
        check(component);
        super.addInvalidComponent(component);
    }

    private void check(JComponent component) {
        if (!SwingUtilities.isEventDispatchThread()) {
            alarm.accept(new IllegalStateException(component.getClass().getSimpleName() + " tocado desde "
                    + Thread.currentThread().getName())); // con la traza de quién fue
        }
    }
}
