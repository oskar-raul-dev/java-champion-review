# 03 · `concurrency25` — Concurrencia después de 21

<!-- toc -->
## Índice

- [03 · `concurrency25` — Concurrencia después de 21](#03--concurrency25--concurrencia-después-de-21)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Scoped Values [25]](#1-scoped-values-25)
    - [2. Structured Concurrency [pv 25]](#2-structured-concurrency-pv-25)
    - [3. Joiners](#3-joiners)
    - [4. Herencia del contexto](#4-herencia-del-contexto)
    - [5. Sin pinning en `synchronized` [24]](#5-sin-pinning-en-synchronized-24)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `26-java25` (módulo `concurrency`, JDK 25 con `--enable-preview`) · **Paquete:**
`dev.raul.oskar.learning.java.concurrency25` · **Lección:** 77 de 79
**Enlaces:** [temario](../../Temario.md#26--concurrency25--concurrencia-después-de-21) · [ejercicios](../../../26-java25/concurrency/src/main/java/dev/raul/oskar/learning/java/concurrency25/Exercises.md) · [código](../../../26-java25/concurrency/src/main/java/dev/raul/oskar/learning/java/concurrency25/) · [pruebas](../../../26-java25/concurrency/src/test/java/dev/raul/oskar/learning/java/concurrency25/Concurrency25Test.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Lo que llegó después de 21 para el código concurrente con hilos virtuales: **Scoped Values** (final en 25), el
reemplazo de `ThreadLocal`; **Structured Concurrency** (preview en 25), subtareas que viven y mueren con un bloque; y
el fin del pinning en `synchronized` (24). Viene de las lecciones `loom` y `executors`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Scoped Values [25]

Un `ScopedValue` se **liga** durante la ejecución de un bloque y deja de existir al salir (JEP 506):

```java
static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

ScopedValue.where(REQUEST_ID, "REQ-1").where(CUSTOMER, "ana").call(() -> handle());
// dentro de handle(), a cualquier profundidad: REQUEST_ID.get()
```

Frente a `ThreadLocal`:

| | `ThreadLocal` | `ScopedValue` |
|---|---|---|
| Vida | Hasta `remove()`, que se olvida | El bloque que lo ligó |
| Mutable | Sí (`set` en cualquier momento) | No; se re-liga en un bloque interno |
| En un pool | Contagia la petición siguiente si falta `remove()` | Imposible |
| Con 100,000 hilos virtuales | Una copia por hilo | Compartido, barato |
| A las subtareas | Solo `InheritableThreadLocal`, copiando | Heredado sin copiar (apartado 4) |

`RequestContext` lo muestra. Fuera del bloque, `get()` lanza `NoSuchElementException`
(`aValueExistsOnlyInsideTheBlockThatBindsIt`). Re-ligar vale solo en el bloque interno (`rebindingIsLocalToTheInnerBlock`:
"interna/externa"). Mil peticiones concurrentes en hilos virtuales no se ven entre sí
(`concurrentRequestsDoNotSeeEachOther`). Es lo que necesita un MDC de logging en un mundo de hilos virtuales.

→ [JEP 506: Scoped Values][jep506]

### 2. Structured Concurrency [pv 25]

Las subtareas de una operación viven **dentro de un bloque** (JEP 505, quinta preview en 25):

```java
try (var scope = StructuredTaskScope.open()) {
    Subtask<Long> price = scope.fork(() -> prices.call(...));
    Subtask<Long> units = scope.fork(() -> stock.call(...));
    scope.join();                       // espera; si una falló, cancela las demás y lanza
    return new Quote(price.get(), units.get(), ...);
}                                       // al salir, no queda ningún hilo huérfano
```

`StructuredCheckout.quote` consulta tres servicios en paralelo: tarda lo que la más lenta, no la suma
(`theThreeCallsRunInParallel`). Lo importante pasa cuando algo falla. Una subtarea que falla a los 50 ms **cancela**
(interrumpe) a las hermanas de 2 s, y el llamador recibe `FailedException` en menos de un segundo
(`oneFailureCancelsTheSiblings`). Con `CompletableFuture` el error también llega, pero las hermanas siguen trabajando
para nada hasta terminar (`completableFuturesLetTheSiblingsRunToTheEnd`). Es la diferencia entre "concurrencia
estructurada" y "lanzar tareas y esperar que alguien las limpie".

La API cambió en cada preview (21 a 25) y puede volver a cambiar antes de ser final.

→ [JEP 505: Structured Concurrency (Fifth Preview)][jep505]

### 3. Joiners

Un `Joiner` decide cuándo termina el `join()` y qué devuelve:

| Joiner | Termina cuando | Devuelve |
|---|---|---|
| Por defecto (`open()`) | Todas bien, o la primera falla | `null`; los resultados, en cada `Subtask` |
| `allSuccessfulOrThrow()` | Todas bien, o la primera falla | Un `Stream` de las subtareas |
| `anySuccessfulResultOrThrow()` | La primera que sale bien | Su resultado; cancela el resto |
| `awaitAll()` | Todas terminan, bien o mal | `null`; cada una se revisa |
| `allUntil(predicado)` | El predicado se cumple | Las subtareas |

`StructuredCheckout.fastestReplica` es *hedging* con `anySuccessfulResultOrThrow()`: gana la réplica sana más rápida
y la lenta se cancela (`theFastestHealthyReplicaWins`). Un `Joiner` propio implementa, por ejemplo, un quórum
(ejercicio 8).

### 4. Herencia del contexto

Las subtareas creadas con `fork` **heredan** los scoped values del hilo que abrió el scope, sin copiarlos:
`requestIdsSeenBySubtasks` liga `REQ-42` y las tres subtareas lo ven (`subtasksInheritTheBindings`). Un
`ExecutorService` normal no lo hereda (ejercicio 20): structured concurrency y scoped values se diseñaron juntos.

### 5. Sin pinning en `synchronized` [24]

En 21, un hilo virtual que se bloqueaba dentro de un `synchronized` fijaba su carrier (lección `loom`). JEP 491 (24)
lo arregló: el monitor ya no depende del hilo de plataforma. La misma carga que en `loom` (200 tareas que duermen 20
ms dentro de un `synchronized`) tarda en 25 poco más que una sola tarea (`synchronizedNoLongerPinsVirtualThreads`).
Por eso las pruebas de pinning del núcleo (`LoomTest`, `VictimsTest`) comprueban lo contrario cuando corren con JDK
25.

→ [JEP 491: Synchronize Virtual Threads without Pinning][jep491]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
export JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem                                     # o: sdk env en 26-java25/
./mvnw -f 26-java25/pom.xml -pl concurrency verify                                          # compila y prueba con preview
MAVEN_OPTS=--enable-preview ./mvnw -q -f 26-java25/pom.xml -pl concurrency exec:java -Dlesson=concurrency25   # el recorrido
```

`exec:java` corre dentro de la JVM de Maven, por eso necesita `--enable-preview` en `MAVEN_OPTS`.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `RequestContext.java`: ligar, leer, re-ligar.
2. `StructuredCheckout.java`: fan-out, cancelación, hedging, herencia.
3. `PinningGone.java`, comparado con `Pinning` de la lección `loom`.
4. `Concurrency25Test.java`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `RequestContext.java` | Scoped values: ligar, leer, re-ligar, fuera del bloque | `REQUEST_ID`, `handle`, `logLine`, `nested` | `Concurrency25Test.ScopedValues` |
| `StructuredCheckout.java` | Fan-out estructurado, cancelación, hedging, herencia; comparación con `CompletableFuture` | `quote`, `quoteWithFutures`, `fastestReplica`, `requestIdsSeenBySubtasks` | `Concurrency25Test.StructuredConcurrency`, `ScopedValues` |
| `PinningGone.java` | `synchronized` sin pinning en 24+ | `sleepInsideSynchronized` | `Concurrency25Test.Pinning` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JEP 506: Scoped Values][jep506], [JEP 505: Structured Concurrency (Fifth Preview)][jep505] y
  [JEP 491][jep491] (openjdk.org).
- [`StructuredTaskScope`][sts] (docs.oracle.com, Java SE 25): la API en preview, con sus joiners.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 9 pruebas (`Concurrency25Test`, con JDK 25, estables en tres corridas); 25 ejercicios (6 🎤) y
  su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep506]: https://openjdk.org/jeps/506
[jep505]: https://openjdk.org/jeps/505
[jep491]: https://openjdk.org/jeps/491
[sts]: https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/StructuredTaskScope.html
