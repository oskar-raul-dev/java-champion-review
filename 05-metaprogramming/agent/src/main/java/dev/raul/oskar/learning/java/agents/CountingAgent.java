package dev.raul.oskar.learning.java.agents;

import java.lang.instrument.Instrumentation;
import java.lang.instrument.UnmodifiableClassException;
import java.util.Arrays;

/**
 * Un agente que cuenta las llamadas a los métodos de un paquete. {@code premain} corre antes del {@code main} de la app
 * ({@code -javaagent:agente.jar=paquete}); {@code agentmain}, cuando se carga en una JVM que ya corre (Attach API), y
 * entonces <em>retransforma</em> las clases que ya estaban cargadas. El {@code MANIFEST.MF} del JAR dice cuál es la
 * clase y qué se le permite ({@code Premain-Class}, {@code Agent-Class}, {@code Can-Retransform-Classes}).
 */
public final class CountingAgent {

    /** La {@code Instrumentation} que recibió el agente, para que la app de prueba pueda usarla. */
    public static volatile Instrumentation instrumentation;

    private CountingAgent() {
    }

    public static void premain(String args, Instrumentation inst) {
        System.out.println("[agente] premain con '" + args + "', antes del main");
        install(args, inst, false);
    }

    public static void agentmain(String args, Instrumentation inst) throws UnmodifiableClassException {
        System.out.println("[agente] agentmain con '" + args + "', en una JVM que ya corre");
        install(args, inst, true);
    }

    private static void install(String args, Instrumentation inst, boolean retransformLoaded) {
        instrumentation = inst;
        String pkg = args == null || args.isBlank() ? "dev.raul.oskar.learning.java.agents.demo" : args;
        inst.addTransformer(new CountingTransformer(pkg), true);
        Calls.printOnExit();
        if (retransformLoaded) {
            Class<?>[] loaded = Arrays.stream(inst.getAllLoadedClasses())
                    .filter(c -> c.getName().startsWith(pkg) && inst.isModifiableClass(c))
                    .toArray(Class<?>[]::new);
            try {
                inst.retransformClasses(loaded); // las ya cargadas pasan otra vez por el transformador
                System.out.println("[agente] retransformadas: " + loaded.length);
            } catch (UnmodifiableClassException e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
