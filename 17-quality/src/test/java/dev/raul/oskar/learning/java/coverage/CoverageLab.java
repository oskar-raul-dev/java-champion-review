package dev.raul.oskar.learning.java.coverage;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import org.jacoco.core.analysis.Analyzer;
import org.jacoco.core.analysis.CoverageBuilder;
import org.jacoco.core.analysis.IClassCoverage;
import org.jacoco.core.data.ExecutionDataStore;
import org.jacoco.core.data.SessionInfoStore;
import org.jacoco.core.instr.Instrumenter;
import org.jacoco.core.runtime.LoggerRuntime;
import org.jacoco.core.runtime.RuntimeData;

/**
 * Lo que hace el agente de JaCoCo, a mano y en memoria (como el ejemplo {@code CoreTutorial} de JaCoCo): instrumentar
 * los bytes de una clase, cargarla en un classloader propio, ejecutarla y analizar qué sondas se encendieron.
 */
final class CoverageLab implements AutoCloseable {

    private final LoggerRuntime runtime = new LoggerRuntime();
    private final RuntimeData data = new RuntimeData();
    private final Map<String, byte[]> instrumented = new HashMap<>();
    private final ClassLoader loader;

    CoverageLab(Class<?>... targets) throws Exception {
        runtime.startup(data);
        Instrumenter instrumenter = new Instrumenter(runtime);
        for (Class<?> target : targets) {
            instrumented.put(target.getName(), instrumenter.instrument(original(target), target.getName()));
        }
        loader = new ClassLoader(CoverageLab.class.getClassLoader()) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                byte[] bytes = instrumented.get(name);
                if (bytes == null) {
                    return super.loadClass(name, resolve);
                }
                synchronized (getClassLoadingLock(name)) {
                    Class<?> loaded = findLoadedClass(name);
                    return loaded != null ? loaded : defineClass(name, bytes, 0, bytes.length);
                }
            }
        };
    }

    /** La versión instrumentada de la clase, cargada aparte de la original. */
    Class<?> load(Class<?> target) throws ClassNotFoundException {
        return loader.loadClass(target.getName());
    }

    byte[] instrumentedBytes(Class<?> target) {
        return instrumented.get(target.getName());
    }

    /** Recoge las sondas y las cruza con los bytes originales: el mismo cálculo que hace {@code jacoco:report}. */
    IClassCoverage analyze(Class<?> target) throws IOException {
        ExecutionDataStore executionData = new ExecutionDataStore();
        data.collect(executionData, new SessionInfoStore(), false);
        CoverageBuilder builder = new CoverageBuilder();
        new Analyzer(executionData, builder).analyzeClass(original(target), target.getName());
        return builder.getClasses().iterator().next();
    }

    ExecutionDataStore collect() {
        ExecutionDataStore store = new ExecutionDataStore();
        data.collect(store, new SessionInfoStore(), false);
        return store;
    }

    static byte[] original(Class<?> type) throws IOException {
        String resource = "/" + type.getName().replace('.', '/') + ".class";
        try (InputStream in = type.getResourceAsStream(resource)) {
            return in.readAllBytes();
        }
    }

    @Override
    public void close() {
        runtime.shutdown();
    }
}
