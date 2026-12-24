package dev.raul.oskar.learning.java.platform;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Correr un programa externo sin las trampas de siempre: tuberías llenas, esperas sin fin e hijos huérfanos. */
public final class Commands {

    public record Result(int exitCode, String output, boolean timedOut) {
    }

    private Commands() {
    }

    /** Cada argumento va aparte y sin shell: un nombre con espacios o {@code ; rm -rf} es solo un texto. */
    public static Result run(Duration timeout, List<String> command) throws IOException, InterruptedException {
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start(); // un solo stream que leer
        process.getOutputStream().close(); // si espera la entrada, que lea el fin y no se quede colgado
        // Se lee mientras corre: la tubería guarda unos 64 KB, y al llenarse el hijo se detiene
        CompletableFuture<String> output = CompletableFuture.supplyAsync(() -> readAll(process));
        boolean finished = process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS);
        if (!finished) {
            killTree(process.toHandle());
            process.waitFor();
        }
        return new Result(process.exitValue(), output.join(), !finished);
    }

    /** {@code destroy} solo termina al hijo; los nietos seguirían vivos y con la tubería abierta. */
    public static void killTree(ProcessHandle process) {
        List<ProcessHandle> descendants = process.descendants().toList(); // antes: al morir el padre se pierde el vínculo
        process.destroyForcibly();
        descendants.forEach(ProcessHandle::destroyForcibly);
    }

    private static String readAll(Process process) {
        try {
            return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
