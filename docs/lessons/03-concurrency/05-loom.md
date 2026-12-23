# 05 · `loom` — Hilos virtuales

<!-- toc -->
## Índice

- [05 · `loom` — Hilos virtuales](#05--loom--hilos-virtuales)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué es un hilo virtual](#1-qué-es-un-hilo-virtual)
    - [2. Montar y desmontar](#2-montar-y-desmontar)
    - [3. Lo que cambia: hilos baratos](#3-lo-que-cambia-hilos-baratos)
    - [4. Pinning en Java 21](#4-pinning-en-java-21)
    - [5. El límite lo pone un semáforo](#5-el-límite-lo-pone-un-semáforo)
    - [6. `ThreadLocal` con cientos de miles de hilos](#6-threadlocal-con-cientos-de-miles-de-hilos)
    - [7. Observabilidad](#7-observabilidad)
    - [8. Cuándo no sirven](#8-cuándo-no-sirven)
    - [9. En frameworks y lo que viene](#9-en-frameworks-y-lo-que-viene)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `03-concurrency` · **Paquete:** `dev.raul.oskar.learning.java.loom` · **Lección:** 24 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#03--loom--hilos-virtuales) · [ejercicios](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/loom/Exercises.md) · [código](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/loom/) · [pruebas](../../../03-concurrency/src/test/java/dev/raul/oskar/learning/java/loom/LoomTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué cambian los hilos virtuales de Java 21 y qué no: por qué diez mil tareas que esperan cuestan lo mismo que una, qué
es el pinning y cómo se mide, por qué el límite de concurrencia ya no lo pone el pool sino un semáforo, y cuándo un
hilo virtual no ayuda en nada.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué es un hilo virtual

Hasta Java 21, cada `java.lang.Thread` era un **hilo del sistema operativo** (hilo de plataforma): ~1 MB de pila
reservada, creación y cambio de contexto caros, y unos pocos miles por proceso. Un servidor con un hilo por petición
se quedaba sin hilos mucho antes que sin CPU.

Un **hilo virtual** (JEP 444, final en 21) es un `Thread` que **no** es un hilo del sistema. La JVM lo ejecuta montado
sobre un hilo de plataforma, su **carrier**, tomado de un `ForkJoinPool` propio (distinto del `commonPool`) con tantos
hilos como núcleos. Su `toString` lo dice: `VirtualThread[#42,pedido-42]/runnable@ForkJoinPool-1-worker-1`
(`VirtualThreads.describe`). Se crean con `Thread.ofVirtual()`, `Thread.startVirtualThread` o
`Executors.newVirtualThreadPerTaskExecutor()`; son siempre daemon y **no se reusan**: no hay pool, un hilo por tarea.

→ [JEP 444: Virtual Threads][jep444] · [Guía de hilos virtuales (Java SE 21)][vt-guide]

### 2. Montar y desmontar

Cuando un hilo virtual bloquea en algo que la JVM conoce (E/S de red, `Thread.sleep`, `BlockingQueue.take`,
`ReentrantLock`, `Future.get`), se **desmonta**: su pila se copia al heap como un objeto `StackChunk` (una
*continuation*) y el carrier queda libre para otro hilo virtual. Cuando la operación termina, el hilo se vuelve a
montar, quizá en otro carrier, y sigue donde estaba. El código no cambia: el mismo código bloqueante de siempre, que
ahora no retiene un hilo del sistema mientras espera.

### 3. Lo que cambia: hilos baratos

Diez mil tareas que duermen 100 ms, con un hilo virtual por tarea, tardan **139 ms** en total en la máquina donde se
escribió la lección (`VirtualThreads.manySleepingTasks`); con un pool de 200 hilos de plataforma, como los de Tomcat,
serían 50 rondas, unos 5 s. `LoomTest.Basics` lo verifica con márgenes amplios. La consecuencia práctica: el estilo
"un hilo por petición" vuelve a escalar para trabajo de **E/S**, sin programación reactiva ni callbacks.

### 4. Pinning en Java 21

En Java 21, un hilo virtual que bloquea **dentro de un `synchronized`** (o en una llamada nativa) **no puede
desmontarse**: queda *fijado* (*pinned*) a su carrier y lo retiene. Si todos los carriers quedan fijados, los demás
hilos virtuales esperan aunque haya trabajo listo, y el paralelismo cae al número de núcleos.

Medido en `Pinning`: 200 tareas que duermen 20 ms dentro de un `synchronized` (cada una sobre su propio objeto, sin
contención) tardan **598 ms**; las mismas dentro de un `ReentrantLock`, **24 ms**. `LoomTest.PinningInJava21` lo
prueba. Para verlo en 21: `-Djdk.tracePinnedThreads=full` imprime la pila del hilo fijado, y JFR graba el evento
`jdk.VirtualThreadPinned`. Por eso, en 21, la recomendación es `ReentrantLock` donde un bloque sincronizado hace E/S.
Un `synchronized` corto, sin esperas dentro, no es problema.

Java 24 (JEP 491) permitió desmontar dentro de `synchronized`; ➡️ se mide en `26-java25` · `concurrency25`.

→ [JEP 491: Synchronize Virtual Threads without Pinning][jep491]

### 5. El límite lo pone un semáforo

Con un pool de 20 hilos de plataforma, nunca había más de 20 llamadas a la pasarela de pago a la vez: el pool era el
límite, sin que nadie lo decidiera. Con un hilo virtual por tarea **ese límite desaparece**: mil pedidos son mil
llamadas simultáneas (`ConcurrencyLimit.unlimited` mide 1,000 en vuelo). Si la pasarela acepta 20, hay que decirlo
explícitamente con un **`Semaphore(20)`** alrededor de la llamada (`ConcurrencyLimit.limited`: nunca pasa de 10 con
`Semaphore(10)`).

Lo mismo con los recursos de verdad: el **pool de conexiones** de la base (10 en Hikari por defecto) es el cuello de
botella real; 5,000 hilos virtuales esperando 10 conexiones no van más rápido que 10 hilos. Y con varias réplicas del
servicio, el semáforo local no basta (lección `concurrencyproblems`).

### 6. `ThreadLocal` con cientos de miles de hilos

Los `ThreadLocal` funcionan igual en hilos virtuales, pero cada hilo tiene su copia, y los hilos virtuales no se
reusan: un caché en `ThreadLocal` (el típico `SimpleDateFormat` por hilo) deja de ser un caché y se vuelve un objeto
por tarea; con 200,000 hilos, cientos de MB. La alternativa pensada para hilos virtuales son los **Scoped Values**
(final en 25), ➡️ en `concurrency25`.

### 7. Observabilidad

- `ThreadMXBean` solo cuenta **hilos de plataforma**: con 2,000 hilos virtuales vivos, `getThreadCount()` casi no se
  mueve (`VirtualThreads.mxBeanCountWhileVirtualThreadsAreAlive`).
- `jcmd <pid> Thread.print` (y `jstack`) **no** lista los hilos virtuales; para verlos hace falta
  `jcmd <pid> Thread.dump_to_file -format=json archivo.json`, que los agrupa por contenedor.
- JFR tiene eventos propios: `jdk.VirtualThreadStart`, `jdk.VirtualThreadEnd`, `jdk.VirtualThreadPinned`,
  `jdk.VirtualThreadSubmitFailed`.

### 8. Cuándo no sirven

- **Trabajo de CPU**: un hilo virtual corre en un carrier, y hay tantos carriers como núcleos. Mil hilos virtuales
  calculando no van más rápido que un pool del tamaño de los núcleos (ejercicio 5).
- **Trabajo que espera un recurso limitado**: si todo pasa por 10 conexiones, el límite son las conexiones.
- **Código que hace pinning** en 21 (E/S dentro de `synchronized`) o que depende de `ThreadLocal` como caché.

La respuesta de entrevista corta: hilos virtuales para el **fan-out de E/S**, un pool fijo del tamaño de los núcleos
para **CPU**, y semáforos para los **límites** externos.

### 9. En frameworks y lo que viene

En Spring Boot 3.2+, `spring.threads.virtual.enabled=true` hace que Tomcat atienda cada petición en un hilo virtual
(en lugar de su pool de 200) y que `@Async` y los schedulers usen hilos virtuales. Lo que llegó después de 21, en
`26-java25` · `concurrency25`: el arreglo del pinning (24), Scoped Values (25) y Structured Concurrency (preview de 21
a 25), que agrupa subtareas con cancelación y propagación de errores.

→ [JEP 453: Structured Concurrency (Preview)][jep453] · [JEP 446: Scoped Values (Preview)][jep446]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 03-concurrency/pom.xml exec:java -Dlesson=loom        # el recorrido de Main, con las mediciones
./mvnw -f 03-concurrency/pom.xml test -Dtest='LoomTest'          # las pruebas de la lección
./mvnw -f 03-concurrency/pom.xml test -Dtest='**/loom/**/*Test'  # la lección y tus ejercicios de practice/
```

Para ver el pinning (en una JVM aparte, porque `exec:java` corre dentro de la de Maven):

```bash
MAVEN_OPTS='-Djdk.tracePinnedThreads=full' ./mvnw -q -f 03-concurrency/pom.xml exec:java -Dlesson=loom
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `VirtualThreads.java`: `describe` con el carrier, las 10,000 tareas y el `ThreadMXBean` que no los cuenta.
2. `Pinning.java`: `synchronized` frente a `ReentrantLock` con un `sleep` dentro.
3. `ConcurrencyLimit.java`: la pasarela simulada sin límite y con semáforo.
4. `LoomTest.java`: las tres clases `@Nested`.
5. `Main.java`: el recorrido con las mediciones impresas.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `VirtualThreads.java` | Crear hilos virtuales, su carrier, miles de tareas que esperan, `ThreadMXBean` | `describe`, `isVirtual`, `manySleepingTasks`, `manySleepingTasksOnPlatformPool`, `mxBeanCountWhileVirtualThreadsAreAlive` | `LoomTest.Basics` |
| `Pinning.java` | Pinning con `synchronized` en 21 frente a `ReentrantLock` | `sleepInsideSynchronized`, `sleepInsideReentrantLock` | `LoomTest.PinningInJava21` |
| `ConcurrencyLimit.java` | El límite de concurrencia con un semáforo | `FakeGateway`, `unlimited`, `limited` | `LoomTest.Limits` |
| `Main.java` | Recorrido con mediciones | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JEP 444: Virtual Threads][jep444] (openjdk.org): la motivación, el pinning y las recomendaciones (no hacer pools de
  hilos virtuales, usar semáforos).
- [Guía de hilos virtuales][vt-guide] (docs.oracle.com, Java SE 21): cómo crearlos, depurarlos y adoptarlos.
- [`Thread`][thread] y [`Executors`][executors] (docs.oracle.com, Java SE 21): `ofVirtual`,
  `newVirtualThreadPerTaskExecutor`.
- [JEP 491][jep491], [JEP 453][jep453] y [JEP 446][jep446] (openjdk.org): lo que vino después, para el radar.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 7 pruebas (`LoomTest`, estables en tres corridas); 25 ejercicios (6 🎯, 6 🎤) y su ⚡; 0
  resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep444]: https://openjdk.org/jeps/444
[jep491]: https://openjdk.org/jeps/491
[jep453]: https://openjdk.org/jeps/453
[jep446]: https://openjdk.org/jeps/446
[vt-guide]: https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html
[thread]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Thread.html
[executors]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Executors.html
