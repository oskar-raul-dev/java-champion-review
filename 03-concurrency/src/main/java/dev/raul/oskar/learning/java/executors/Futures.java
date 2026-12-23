package dev.raul.oskar.learning.java.executors;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * {@code CompletableFuture} con la pasarela de pago y el catálogo de la Tienda: en qué hilo corre cada etapa,
 * fan-out con un pool propio, plazos [9] y excepciones que se pierden.
 */
public final class Futures {

    private Futures() {
    }

    /** Un proveedor de precios lento, simulado. */
    public static long slowPrice(String sku, long delayMillis) {
        PoolGrowth.sleepQuietly(delayMillis);
        return Math.abs(sku.hashCode() % 100_000);
    }

    /** {@code supplyAsync} sin executor corre en el {@code commonPool}, el mismo de los parallel streams. */
    public static String defaultExecutorThread() {
        return CompletableFuture.supplyAsync(() -> Thread.currentThread().getName()).join();
    }

    /**
     * {@code thenApply} corre en el hilo que completó la etapa anterior (o en el que llama, si ya estaba completa);
     * {@code thenApplyAsync}, en el executor que le pases.
     */
    public static List<String> stageThreads(ExecutorService pool) {
        CompletableFuture<String> first = CompletableFuture.supplyAsync(() -> Thread.currentThread().getName(), pool);
        String sync = first.thenApply(x -> Thread.currentThread().getName()).join();
        String async = first.thenApplyAsync(x -> Thread.currentThread().getName(), pool).join();
        return List.of(first.join(), sync, async);
    }

    /** Fan-out: un precio por SKU en paralelo, con un pool propio dimensionado para E/S, y {@code allOf} para esperar. */
    public static Map<String, Long> pricesInParallel(List<String> skus, long delayMillis, ExecutorService pool) {
        Map<String, CompletableFuture<Long>> futures = new java.util.LinkedHashMap<>();
        for (String sku : skus) {
            futures.put(sku, CompletableFuture.supplyAsync(() -> slowPrice(sku, delayMillis), pool));
        }
        CompletableFuture.allOf(futures.values().toArray(CompletableFuture[]::new)).join();
        Map<String, Long> result = new java.util.LinkedHashMap<>();
        futures.forEach((sku, f) -> result.put(sku, f.join()));
        return result;
    }

    /** {@code completeOnTimeout} [9]: si la pasarela no responde a tiempo, un valor por defecto. */
    public static String chargeWithFallback(Duration gatewayDelay, Duration timeout, ExecutorService pool) {
        return CompletableFuture.supplyAsync(() -> {
                    PoolGrowth.sleepQuietly(gatewayDelay.toMillis());
                    return "aprobado";
                }, pool)
                .completeOnTimeout("pendiente de confirmar", timeout.toMillis(), TimeUnit.MILLISECONDS)
                .join();
    }

    /** {@code orTimeout} [9] falla con {@code TimeoutException}; {@code exceptionally} la convierte en respuesta. */
    public static String chargeOrFail(Duration gatewayDelay, Duration timeout, ExecutorService pool) {
        return CompletableFuture.supplyAsync(() -> {
                    PoolGrowth.sleepQuietly(gatewayDelay.toMillis());
                    return "aprobado";
                }, pool)
                .orTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS)
                .exceptionally(e -> "rechazado: " + e.getClass().getSimpleName())
                .join();
    }

    /** Una etapa que falla sin {@code join} ni {@code exceptionally}: la excepción queda guardada y nadie la ve. */
    public static boolean failureIsSilentUntilSomeoneLooks() {
        CompletableFuture<Void> f = CompletableFuture.runAsync(() -> {
            throw new IllegalStateException("se perdió");
        });
        f.handle((ok, e) -> null).join(); // solo para esperar a que termine; handle absorbe la excepción
        return f.isCompletedExceptionally();
    }
}
