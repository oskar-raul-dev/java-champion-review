package dev.raul.oskar.learning.java.livecoding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Pruebas sin JUnit, como en HackerRank o CoderPad: un {@code check(nombre, obtenido, esperado)} que cuenta y muestra
 * los fallos. Se escribe en un minuto al empezar la entrevista y deja probar en voz alta caso por caso.
 */
public final class Check {

    private int passed;
    private final List<String> failures = new ArrayList<>();

    public void check(String name, Object actual, Object expected) {
        if (Objects.deepEquals(actual, expected)) {
            passed++;
        } else {
            failures.add(name + ": esperaba <" + expected + "> y obtuve <" + actual + ">");
        }
    }

    public void checkThrows(String name, Class<? extends Throwable> expected, Runnable code) {
        try {
            code.run();
            failures.add(name + ": esperaba " + expected.getSimpleName() + " y no lanzó nada");
        } catch (Throwable t) {
            if (expected.isInstance(t)) {
                passed++;
            } else {
                failures.add(name + ": esperaba " + expected.getSimpleName() + " y lanzó " + t);
            }
        }
    }

    public int passed() {
        return passed;
    }

    public List<String> failures() {
        return List.copyOf(failures);
    }

    public String summary() {
        return failures.isEmpty()
                ? "✓ " + passed + " casos en verde"
                : "✗ " + failures.size() + " fallos de " + (passed + failures.size()) + ":\n  " + String.join("\n  ", failures);
    }
}
