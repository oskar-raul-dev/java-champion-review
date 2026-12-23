package dev.raul.oskar.learning.java.junit;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * La {@code TimingRule} de JUnit 4 como extensión de Jupiter. La diferencia de fondo: una regla guardaba estado en
 * sus campos (una instancia por clase de prueba); una extensión guarda el estado de cada prueba en el
 * {@link ExtensionContext.Store}, con un espacio de nombres propio, así que puede ser sin estado y compartida.
 */
public final class TimingExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {

    public static final List<String> TIMINGS = new CopyOnWriteArrayList<>();
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(TimingExtension.class);

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        context.getStore(NAMESPACE).put("start", System.nanoTime());
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        long start = context.getStore(NAMESPACE).remove("start", long.class);
        TIMINGS.add(context.getRequiredTestMethod().getName() + " " + (System.nanoTime() - start) / 1_000 + "µs");
    }
}
