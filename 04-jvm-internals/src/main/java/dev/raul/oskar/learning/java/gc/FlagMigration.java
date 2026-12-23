package dev.raul.oskar.learning.java.gc;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Lab de migración de flags: los flags típicos de un {@code JAVA_OPTS} de Java 8 contra una JDK más nueva. Un flag
 * puede pasar sin decir nada, pasar con un aviso (deprecado, ignorado o traducido a {@code -Xlog}) o impedir que la
 * JVM arranque ("Unrecognized VM option"). Lo último es lo que tumba un despliegue al subir de versión.
 */
public final class FlagMigration {

    public enum Verdict { ACCEPTED, WARNS, FAILS }

    /** Flags de una configuración de Java 8 que se ven en producción. */
    public static final List<String> JAVA8_FLAGS = List.of(
            "-XX:+UseConcMarkSweepGC",
            "-XX:+UseParNewGC",
            "-XX:MaxPermSize=256m",
            "-XX:+PrintGCDetails",
            "-XX:+PrintGCDateStamps",
            "-Xloggc:gc.log",
            "-XX:+UnlockCommercialFeatures",
            "-XX:+AggressiveOpts",
            "-XX:+UseG1GC");

    private FlagMigration() {
    }

    /** Arranca la JDK con el flag y clasifica lo que pasó. */
    public static Verdict check(Path javaHome, String flag) {
        return classify(ChildJvm.version(javaHome, List.of(flag)));
    }

    /** Todos los flags contra una JDK, en orden. */
    public static Map<String, Verdict> checkAll(Path javaHome, List<String> flags) {
        Map<String, Verdict> verdicts = new LinkedHashMap<>();
        for (String flag : flags) {
            verdicts.put(flag, check(javaHome, flag));
        }
        return verdicts;
    }

    /**
     * Si la JVM no arrancó, falla. Si arrancó pero dijo algo de más ("warning", "deprecated", "ignoring"), avisa.
     * {@code -Xloggc:gc.log} se traduce en 9+ a {@code -Xlog:gc:gc.log} con un aviso, y crea el archivo en el
     * directorio de trabajo: por eso las pruebas lo corren con un archivo temporal.
     */
    public static Verdict classify(ChildJvm.Result result) {
        if (result.exitCode() != 0) {
            return Verdict.FAILS;
        }
        String out = result.output().toLowerCase(Locale.ROOT);
        if (out.contains("warning") || out.contains("deprecated") || out.contains("ignoring")) {
            return Verdict.WARNS;
        }
        return Verdict.ACCEPTED;
    }
}
