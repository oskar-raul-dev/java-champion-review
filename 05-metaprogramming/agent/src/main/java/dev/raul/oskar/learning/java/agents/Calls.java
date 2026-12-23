package dev.raul.oskar.learning.java.agents;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/** A dónde llaman los métodos instrumentados: cuenta entradas por método y las imprime al terminar la JVM. */
public final class Calls {

    private static final Map<String, Integer> HITS = new ConcurrentHashMap<>();

    private Calls() {
    }

    public static void hit(String method) {
        HITS.merge(method, 1, Integer::sum);
    }

    static void printOnExit() {
        Runtime.getRuntime().addShutdownHook(new Thread(() ->
                System.out.println("[agente] llamadas: " + new TreeMap<>(HITS)), "agente-reporte"));
    }
}
