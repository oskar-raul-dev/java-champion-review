package dev.raul.oskar.learning.java.bytecode;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** A dónde llaman los métodos transformados por {@link Generated#countCalls}: cuenta las entradas a cada método. */
public final class Counter {

    public static final Map<String, Integer> HITS = new ConcurrentHashMap<>();

    private Counter() {
    }

    public static void hit(String method) {
        HITS.merge(method, 1, Integer::sum);
    }
}
