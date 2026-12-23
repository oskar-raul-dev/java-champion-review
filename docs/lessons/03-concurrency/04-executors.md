# 04 · `executors` — Pools y `CompletableFuture`

<!-- toc -->
## Índice

- [04 · `executors` — Pools y `CompletableFuture`](#04--executors--pools-y-completablefuture)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Cómo crece un `ThreadPoolExecutor`](#1-cómo-crece-un-threadpoolexecutor)
    - [2. Las fábricas de `Executors` y sus trampas](#2-las-fábricas-de-executors-y-sus-trampas)
    - [3. Rechazo y contrapresión](#3-rechazo-y-contrapresión)
    - [4. Ciclo de vida y apagado](#4-ciclo-de-vida-y-apagado)
    - [5. Dónde se pierden las excepciones](#5-dónde-se-pierden-las-excepciones)
    - [6. Inanición por subtareas en el mismo pool](#6-inanición-por-subtareas-en-el-mismo-pool)
    - [7. `ForkJoinPool` y work stealing](#7-forkjoinpool-y-work-stealing)
    - [8. `CompletableFuture`](#8-completablefuture)
    - [9. Dimensionar pools](#9-dimensionar-pools)
    - [10. Flow API y contrapresión](#10-flow-api-y-contrapresión)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `03-concurrency` · **Paquete:** `dev.raul.oskar.learning.java.executors` · **Lección:** 23 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#03--executors--pools-y-completablefuture) · [ejercicios](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/executors/Exercises.md) · [código](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/executors/) · [pruebas](../../../03-concurrency/src/test/java/dev/raul/oskar/learning/java/executors/ExecutorsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo funciona de verdad un `ThreadPoolExecutor` (el orden en que crece sorprende a casi todos), dónde se pierden las
excepciones de las tareas, por qué un pool puede quedarse parado sin un deadlock, cómo encadenar trabajo asíncrono
con `CompletableFuture` y cómo dimensionar un pool con números.

[↑ Volver al índice](#índice)

## Teoría

### 1. Cómo crece un `ThreadPoolExecutor`

Un `ThreadPoolExecutor` tiene `corePoolSize`, `maximumPoolSize`, una cola (`BlockingQueue`) y una política de rechazo.
Al recibir una tarea:

1. Si hay menos de `core` hilos, **crea un hilo** (aunque haya otros libres).
2. Si no, **la encola**.
3. Si la cola está llena y hay menos de `max` hilos, **crea un hilo** más.
4. Si no, **la rechaza**.

Lo contraintuitivo es el paso 2: el pool **no** crece hasta `max` mientras haya lugar en la cola. Con core 2, max 4 y
cola de 2, la tercera y cuarta tarea esperan en la cola con 2 hilos; recién la quinta crea el tercer hilo
(`PoolGrowth.trace`, que `ExecutorsTest.Growth` verifica paso a paso). Y con una **cola sin límite**, el paso 3 nunca
llega: el pool se queda en `core` para siempre y la cola crece hasta agotar la memoria.

Los hilos por encima de `core` mueren tras `keepAliveTime` sin trabajo (`allowCoreThreadTimeOut` aplica lo mismo a
los de `core`).

→ [`ThreadPoolExecutor` (Java SE 21)][tpe]

### 2. Las fábricas de `Executors` y sus trampas

| Fábrica | Por dentro | La trampa |
|---|---|---|
| `newFixedThreadPool(n)` | core = max = n, `LinkedBlockingQueue` **sin límite** | Con carga sostenida, la cola crece sin freno: `OutOfMemoryError` |
| `newCachedThreadPool()` | core 0, max `Integer.MAX_VALUE`, `SynchronousQueue` | Un hilo por tarea pendiente: miles de hilos y `unable to create native thread` |
| `newSingleThreadExecutor()` | Un hilo, cola sin límite | La misma cola sin límite |
| `newScheduledThreadPool(n)` | Cola de prioridad por tiempo | Una excepción mata la tarea periódica (apartado 5) |

Por eso la respuesta a "¿por qué no `newFixedThreadPool`?" es: porque esconde una cola sin límite. En producción, un
`ThreadPoolExecutor` explícito con cola acotada, política de rechazo y `ThreadFactory` con nombres.

### 3. Rechazo y contrapresión

Las cuatro políticas: `AbortPolicy` (lanza `RejectedExecutionException`, la de defecto), `CallerRunsPolicy` (la
ejecuta el hilo que la envió), `DiscardPolicy` (la tira en silencio) y `DiscardOldestPolicy` (tira la más vieja de la
cola). `CallerRunsPolicy` es **contrapresión** gratis: mientras el productor ejecuta la tarea rechazada, no envía más,
y el sistema se frena en lugar de perder trabajo (`PoolGrowth.callerRunsThreads`).

### 4. Ciclo de vida y apagado

- `shutdown()`: no acepta más tareas; las encoladas y las que corren terminan.
- `awaitTermination(plazo)`: espera a que termine todo, hasta el plazo.
- `shutdownNow()`: **interrumpe** las que corren y devuelve las que no empezaron (`Pools.shutdownGracefully`). La
  interrupción es cooperativa: una tarea que ignora `InterruptedException` sigue corriendo.
- Desde Java 19, `ExecutorService` es **`AutoCloseable`**: `close()` hace `shutdown` y espera
  (`Pools.squaresWithTryWithResources`).
- Un pool con hilos no daemon que nadie apaga impide que la JVM termine.

### 5. Dónde se pierden las excepciones

- **`execute(Runnable)`**: la excepción sube al `UncaughtExceptionHandler` del hilo (por defecto, se imprime en
  `stderr`) y el hilo muere (el pool crea otro).
- **`submit(...)`**: la excepción se guarda **dentro del `Future`**; solo aparece en `get()`, envuelta en
  `ExecutionException`. Si nadie llama a `get()`, se pierde sin dejar rastro (`Pools.submitHidesTheException`).
- **Tareas periódicas** (`scheduleAtFixedRate`): una excepción **cancela todas las ejecuciones futuras** sin avisar
  a nadie; el `ScheduledFuture` queda `isDone()` (`Pools.periodicRunsBeforeSilentDeath`). Protege el cuerpo con un
  `try`/`catch`.
- **`CompletableFuture`**: igual que `submit`, la excepción espera a que alguien llame a `join` o agregue
  `exceptionally`/`handle` (apartado 8).

### 6. Inanición por subtareas en el mismo pool

Una tarea que envía subtareas **al mismo pool** y espera sus resultados puede dejar el pool parado: si todos los hilos
están esperando a sus hijas, no queda ningún hilo para ejecutarlas. Con un pool de un hilo pasa con una sola tarea
(`Pools.starvesWithSubtasksInTheSamePool`). Parece un deadlock, pero **no hay locks en ciclo**: `findDeadlockedThreads`
no devuelve nada, y en un thread dump todos los hilos están en `WAITING` dentro de `FutureTask.get`. Los arreglos:
pools separados por nivel, o `ForkJoinPool`, donde el hilo que espera un `join` ejecuta o roba otras tareas en lugar
de bloquearse.

### 7. `ForkJoinPool` y work stealing

`ForkJoinPool` tiene una **cola doble por hilo**: cada hilo saca de la cabeza de la suya lo que él mismo generó (LIFO,
caché caliente) y, cuando se queda sin trabajo, **roba** de la cola de otro por el otro extremo (FIFO, las tareas más
grandes). Con `RecursiveTask` se divide el problema hasta un umbral (`fork`) y se combinan los resultados (`join`). Es
el pool del `commonPool()` que usan los parallel streams y `CompletableFuture` sin executor. El ⚡ de esta lección es un
pool propio con work stealing.

→ [`RecursiveTask` (Java SE 21)][recursivetask]

### 8. `CompletableFuture`

- **Executor**: `supplyAsync(tarea)` sin executor corre en el `commonPool` (`Futures.defaultExecutorThread`), el mismo
  de los parallel streams, con `núcleos − 1` hilos: inadecuado para E/S. Para E/S, siempre un executor propio.
- **En qué hilo corre cada etapa**: `thenApply` corre en el hilo que completó la etapa anterior (o en el que llama si
  ya estaba completa); `thenApplyAsync`, en el executor que le pases (`Futures.stageThreads`). Una etapa síncrona que
  bloquea puede bloquear un hilo que no esperabas.
- **Fan-out**: un `supplyAsync` por consulta y `allOf(...).join()` para esperar; tarda lo que la más lenta, no la suma
  (`Futures.pricesInParallel`: 10 consultas de 200 ms en bastante menos de 2 s).
- **Plazos** [9]: `completeOnTimeout(valor, plazo)` completa con un valor por defecto; `orTimeout(plazo)` falla con
  `TimeoutException`. Ninguno de los dos **interrumpe** la tarea que sigue corriendo.
- **Errores**: `exceptionally` (recuperar), `handle` (resultado o error), `whenComplete` (efecto sin cambiar el
  resultado). Una etapa fallida sin nadie que mire deja la excepción guardada para siempre
  (`failureIsSilentUntilSomeoneLooks`). `join()` lanza `CompletionException` con la causa.

→ [`CompletableFuture` (Java SE 21)][cf]

### 9. Dimensionar pools

- **Ley de Little**: elementos en el sistema = tasa de llegada × tiempo en el sistema. 200 pagos por segundo que
  tardan 50 ms son 10 en vuelo a la vez (`Sizing.littlesLaw`).
- **Trabajo de CPU**: tantos hilos como núcleos (a veces +1). Más hilos solo agregan cambios de contexto.
- **Trabajo de E/S**: `núcleos × (1 + espera / cálculo)`: con 80 ms de espera y 20 de cálculo, 5 veces los núcleos
  (`Sizing.ioBoundPoolSize`). **Con tope en lo que aguanta el destino**: si la base acepta 30 conexiones, 40 hilos solo
  forman cola en el pool de conexiones.
- **Contenedores**: `availableProcessors()` respeta el límite de CPU del contenedor; con 2 CPU, el `commonPool` queda
  en 1 hilo. Se puede forzar con `-XX:ActiveProcessorCount`.
- **Pools de conexiones**: HikariCP trae 10 por defecto, y su guía explica por qué un pool chico suele rendir más que
  uno grande.

→ [*About Pool Sizing*][hikari] (HikariCP) · [Ley de Little][little] (Wikipedia)

### 10. Flow API y contrapresión

`java.util.concurrent.Flow` [9] define las cuatro interfaces de *Reactive Streams* (`Publisher`, `Subscriber`,
`Subscription`, `Processor`). La idea central es la **demanda**: el suscriptor pide `request(n)` elementos y el
publicador no le manda más, así un consumidor lento no se ahoga. `SubmissionPublisher` es la implementación del JDK.
Las librerías reactivas (Reactor, RxJava) implementan estas mismas interfaces.

→ [`Flow` (Java SE 21)][flow]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 03-concurrency/pom.xml exec:java -Dlesson=executors        # el recorrido de Main
./mvnw -f 03-concurrency/pom.xml test -Dtest='ExecutorsTest'          # las pruebas de la lección
./mvnw -f 03-concurrency/pom.xml test -Dtest='**/executors/**/*Test'  # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `PoolGrowth.java`: corre `Main` y mira la tabla de pasos de `trace`; luego la cola sin límite y `CallerRunsPolicy`.
2. `Pools.java`: nombres de hilo, try con recursos, `submit` que esconde, inanición, la tarea periódica que muere y el
   apagado ordenado.
3. `Futures.java`: en qué hilo corre cada etapa, el fan-out y los plazos.
4. `Sizing.java`: las dos fórmulas.
5. `ExecutorsTest.java`: una clase `@Nested` por tema.
6. `Main.java`: el recorrido corto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `PoolGrowth.java` | El orden de crecimiento de `ThreadPoolExecutor` y la contrapresión | `trace`, `Step`, `callerRunsThreads` | `ExecutorsTest.Growth` |
| `Pools.java` | `ThreadFactory`, `AutoCloseable`, `submit`, inanición, tareas periódicas, apagado | `namedThreadFactory`, `squaresWithTryWithResources`, `submitHidesTheException`, `starvesWithSubtasksInTheSamePool`, `periodicRunsBeforeSilentDeath`, `shutdownGracefully` | `ExecutorsTest.Lifecycle` |
| `Futures.java` | `CompletableFuture`: executor, hilos de las etapas, fan-out, plazos, errores | `defaultExecutorThread`, `stageThreads`, `pricesInParallel`, `chargeWithFallback`, `chargeOrFail`, `failureIsSilentUntilSomeoneLooks` | `ExecutorsTest.Completable` |
| `Sizing.java` | Ley de Little y tamaño de pools de E/S | `littlesLaw`, `ioBoundPoolSize`, `availableCores` | `ExecutorsTest.PoolSizing` |
| `Main.java` | Recorrido corto | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`ThreadPoolExecutor`][tpe] (docs.oracle.com, Java SE 21): la sección "Queuing" explica el orden de crecimiento con
  las tres estrategias de cola.
- [`ExecutorService`][es] (con el ejemplo de apagado en dos fases), [`ScheduledExecutorService`][ses],
  [`CompletableFuture`][cf], [`RecursiveTask`][recursivetask] y [`Flow`][flow] (docs.oracle.com, Java SE 21).

**Lecturas**

- [*About Pool Sizing*][hikari] (HikariCP): por qué un pool de conexiones pequeño rinde más.
- [Ley de Little][little] (Wikipedia): la fórmula y sus supuestos.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 16 pruebas (`ExecutorsTest`); 25 ejercicios (6 🎯, 6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[tpe]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html
[es]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ExecutorService.html
[ses]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ScheduledExecutorService.html
[cf]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html
[recursivetask]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/RecursiveTask.html
[flow]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Flow.html
[hikari]: https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing
[little]: https://en.wikipedia.org/wiki/Little%27s_law
