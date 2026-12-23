package dev.raul.oskar.learning.java.junit.legacy;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.rules.TestWatcher;
import org.junit.runner.Description;

/**
 * Una regla de JUnit 4 propia: anota cuánto tardó cada prueba. {@link TestWatcher} es una regla de la librería con
 * ganchos antes y después; las reglas propias más generales implementan {@code TestRule} y envuelven el
 * {@code Statement}.
 */
public class TimingRule extends TestWatcher {

    public static final List<String> TIMINGS = new CopyOnWriteArrayList<>();
    private long start;

    @Override
    protected void starting(Description description) {
        start = System.nanoTime();
    }

    @Override
    protected void finished(Description description) {
        TIMINGS.add(description.getMethodName() + " " + (System.nanoTime() - start) / 1_000 + "µs");
    }
}
