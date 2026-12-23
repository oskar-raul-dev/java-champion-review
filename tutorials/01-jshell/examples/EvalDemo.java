package dev.raul.oskar.learning.java.tutorials.jshell;

import java.util.List;
import jdk.jshell.EvalException;
import jdk.jshell.JShell;
import jdk.jshell.SnippetEvent;

/**
 * Evalúa snippets con la API de JShell (módulo {@code jdk.jshell}) e imprime, por cada uno, su valor, la excepción
 * que lanzó o su estado. Se corre sin compilar: {@code java EvalDemo.java}.
 */
public class EvalDemo {

    public static void main(String[] args) {
        List<String> snippets = args.length > 0 ? List.of(args)
                : List.of("int x = 20;", "x + 22", "String s = null;", "s.length()", "y + 1");
        try (JShell shell = JShell.create()) {
            for (String code : snippets) {
                for (SnippetEvent event : shell.eval(code)) {
                    System.out.println(code + " -> " + describe(event));
                }
            }
        }
    }

    private static String describe(SnippetEvent event) {
        if (event.exception() instanceof EvalException e) {
            // La excepción ocurrió en la JVM remota: aquí solo llega su nombre de clase.
            return "excepción " + e.getExceptionClassName();
        }
        if (event.exception() != null) {
            return "excepción " + event.exception().getClass().getSimpleName();
        }
        return event.value() != null ? "valor " + event.value() : "estado " + event.status();
    }
}
