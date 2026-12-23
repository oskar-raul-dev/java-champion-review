# 01 · `jmm` — Java Memory Model

<!-- toc -->
## Índice

- [01 · `jmm` — Java Memory Model](#01--jmm--java-memory-model)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Los tres problemas](#1-los-tres-problemas)
    - [2. Por qué se reordena](#2-por-qué-se-reordena)
    - [3. Happens-before](#3-happens-before)
    - [4. `volatile`: qué da y qué no](#4-volatile-qué-da-y-qué-no)
    - [5. El contador compartido, arreglado tres veces](#5-el-contador-compartido-arreglado-tres-veces)
    - [6. Campos `final` y publicación segura](#6-campos-final-y-publicación-segura)
    - [7. Inicialización perezosa: DCL, holder y enum](#7-inicialización-perezosa-dcl-holder-y-enum)
    - [8. `VarHandle` y los modos de acceso](#8-varhandle-y-los-modos-de-acceso)
    - [9. Cómo se prueba la concurrencia](#9-cómo-se-prueba-la-concurrencia)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `03-concurrency` · **Paquete:** `dev.raul.oskar.learning.java.jmm` · **Lección:** 20 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#03--jmm--java-memory-model) · [ejercicios](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/jmm/Exercises.md) · [código](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/jmm/) · [pruebas](../../../03-concurrency/src/test/java/dev/raul/oskar/learning/java/jmm/JmmTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué garantiza el Java Memory Model y qué no: por qué un contador `volatile` sigue perdiendo cuentas, qué es
happens-before, cómo se publica un objeto entre hilos sin que se vea a medias, y cómo se prueba código concurrente
sin engañarse con pruebas que pasan por suerte.

[↑ Volver al índice](#índice)

## Teoría

### 1. Los tres problemas

| Problema | Qué pasa | Ejemplo | Lo resuelve |
|---|---|---|---|
| **Atomicidad** | Una operación de varios pasos se intercala con otra | `count++` es leer, sumar, escribir: dos hilos leen 5 y los dos escriben 6 | `synchronized`, locks, atomics (CAS) |
| **Visibilidad** | Un hilo no ve lo que escribió otro | Una bandera `stop` que el worker nunca ve cambiar | `volatile`, `synchronized`, cualquier happens-before |
| **Ordenación** | Las escrituras se observan en otro orden | Otro hilo ve la referencia a un objeto antes que sus campos | `volatile`, `final`, `synchronized` |

Cada primitiva resuelve un subconjunto: `volatile` resuelve visibilidad y ordenación, **no** atomicidad. Esa es toda la
pregunta del contador.

### 2. Por qué se reordena

Ni el compilador (javac casi no, la JIT mucho) ni la CPU ejecutan el programa en el orden en que está escrito: lo
reordenan mientras **el resultado sea el mismo para ese hilo**. Ejemplos reales:

- La JIT saca la lectura de una variable no `volatile` fuera de un bucle (`while (!stop) {}` se vuelve
  `if (!stop) while (true) {}`): el worker nunca para (ejercicio 14).
- La CPU guarda escrituras en un *store buffer* antes de que lleguen a la caché compartida: en el ejemplo de Dekker,
  los dos hilos pueden leer el valor viejo del otro, un resultado "imposible" con un orden secuencial (ejercicio 15).

Un programa con **carreras de datos** (dos hilos acceden a la misma variable, al menos uno escribe, sin
happens-before entre ellos) no tiene garantías de orden ni de visibilidad. Uno sin carreras se comporta como si fuera
secuencialmente consistente (la garantía *DRF-SC*).

→ [JLS §17: Threads and Locks][jls17]

### 3. Happens-before

El JMM no habla de cachés ni de CPUs: define una relación, **happens-before** (HB). Si la escritura A *happens-before*
la lectura B, B ve lo que escribió A (y todo lo anterior a A). Las reglas:

| Regla | Crea HB entre… |
|---|---|
| Orden del programa | Cada acción de un hilo y la siguiente del mismo hilo |
| Monitor | Soltar un lock y tomar **ese mismo** lock después |
| `volatile` | Escribir una variable `volatile` y leerla después |
| `Thread.start` | Lo hecho antes de `start()` y todo lo del hilo nuevo |
| `Thread.join` | Todo lo del hilo y el regreso de `join()` |
| Campos `final` | El fin del constructor y quien lea los campos `final` del objeto (si `this` no escapó) |
| Transitividad | Si A HB B y B HB C, entonces A HB C |

Las clases de `java.util.concurrent` documentan las suyas ("Memory Consistency Properties"): poner algo en un
`ConcurrentHashMap` o una `BlockingQueue` *happens-before* sacarlo. `HappensBefore.startAndJoin` muestra que un campo
sin `volatile` es visible gracias a `start` y `join`; `volatilePublishes`, que la escritura de una bandera `volatile`
publica también un campo normal escrito antes. HB no es "pasó antes en el tiempo": es una garantía de visibilidad.

→ [JSR-133 FAQ][jsr133] (Jeremy Manson y Brian Goetz) · [*Memory Consistency Properties*][juc] (paquete
`java.util.concurrent`)

### 4. `volatile`: qué da y qué no

- **Da visibilidad**: cada lectura ve la última escritura de cualquier hilo.
- **Da orden**: lo escrito antes de una escritura `volatile` no se reordena después de ella, y lo leído después de una
  lectura `volatile` no se adelanta. Por eso sirve para **publicar**.
- **Hace atómicas** las lecturas y escrituras de `long` y `double`, que sin `volatile` pueden partirse en dos mitades
  de 32 bits (*word tearing*, JLS §17.7; no se ve en JVM de 64 bits, pero la especificación lo permite).
- **No da atomicidad** a operaciones compuestas: `count++`, "si no existe, crear", "leer y luego escribir".

Usos correctos: banderas de parada, publicar un objeto inmutable, el campo del double-checked locking.

### 5. El contador compartido, arreglado tres veces

`Counters` tiene el contador de la pregunta de entrevista en cinco versiones, y `JmmTest.Atomicity` lo martillea con
8 hilos × 100,000 incrementos:

- `PlainCounter` y `VolatileCounter` **pierden sumas** (las pruebas repiten hasta verlo, con tope).
- `SynchronizedCounter`: exclusión mutua y HB por el monitor. Simple; con mucha contención, los hilos se encolan.
- `AtomicCounter`: `AtomicLong.incrementAndGet`, un **CAS** (*compare-and-swap*) en bucle: lee, calcula y solo
  escribe si nadie cambió el valor en medio; si no, reintenta. Sin bloqueo.
- `AdderCounter`: `LongAdder` reparte los incrementos en **celdas** (una por hilo en contención, en líneas de caché
  distintas) y suma las celdas al leer. Escala mucho mejor con muchos hilos; a cambio, `sum()` no es una foto
  atómica si hay escrituras en curso. Para contadores y métricas, es la respuesta a "¿por qué `LongAdder` es más
  rápido?".

→ [`LongAdder` (Java SE 21)][longadder]

### 6. Campos `final` y publicación segura

**Publicar** un objeto es hacerlo visible a otros hilos. Publicarlo mal (en un campo normal, sin HB) permite que otro
hilo vea la referencia **antes** que los valores de sus campos. Las cuatro formas seguras:

1. Inicializarlo en un **inicializador estático** (la JVM inicializa clases con HB).
2. Guardar la referencia en un campo **`volatile`** o un `AtomicReference`.
3. Guardarla en un campo **`final`** de un objeto bien construido.
4. Guardarla en un campo protegido por un **lock**.

Los campos `final` tienen una garantía extra (JLS §17.5): quien vea la referencia ve los `final` ya inicializados,
aunque la publicación sea insegura… **siempre que `this` no escape del constructor**. `SafePublication.Listener` se
registra en el constructor antes de asignar su `final String name`, y el registro lo ve `null`
(`thisEscapingFromTheConstructorIsSeenHalfBuilt`). Los objetos inmutables (records con campos inmutables) son
seguros de compartir por esto.

→ [*Safe Publication and Safe Initialization in Java*][shipilev-publication] (Aleksey Shipilëv)

### 7. Inicialización perezosa: DCL, holder y enum

El **double-checked locking** (comprobar sin lock, tomar el lock, comprobar otra vez, crear) estuvo roto hasta Java 5:
la escritura de la referencia podía reordenarse antes que las de los campos del objeto, y otro hilo veía un objeto a
medio construir. Con el campo **`volatile`** (JSR-133, Java 5) es correcto (`SafePublication.LazyConfig`, que además
lee el `volatile` una sola vez en el camino rápido).

Alternativas más simples (EJ-83): el **holder idiom** (una clase anidada con un `static final`, que la JVM inicializa
la primera vez que se usa, una sola vez y con HB: `SafePublication.Catalog`) y, para singletons, un **enum**.

→ [*The "Double-Checked Locking is Broken" Declaration*][dcl] (Bill Pugh y otros)

### 8. `VarHandle` y los modos de acceso

El JMM no cambió desde Java 5 (JSR-133). Java 9 agregó **`VarHandle`**: acceso a un campo o elemento de arreglo con el
modo de memoria que elijas y operaciones atómicas (`compareAndSet`, `getAndAdd`) sin un objeto `AtomicLong` por campo.
Es lo que usan por dentro las clases de `java.util.concurrent`. Los modos, de más débil a más fuerte:

| Modo | Garantiza |
|---|---|
| Plain (`get`/`set`) | Nada entre hilos |
| Opaque | Progreso: la lectura no se saca del bucle; sin orden respecto a otras variables |
| Acquire/Release | Orden de publicación: lo escrito antes de un `setRelease` lo ve quien lee con `getAcquire` |
| Volatile | Lo anterior más orden total entre todos los accesos volatile |

`VarHandles` incrementa con un bucle CAS explícito y con `getAndAdd`, y publica con `setRelease`/`getAcquire`.

→ [`VarHandle` (Java SE 21)][varhandle] · [*Using JDK 9 Memory Order Modes*][lea-modes] (Doug Lea)

### 9. Cómo se prueba la concurrencia

Una prueba concurrente que "pasa" no demuestra nada si los hilos nunca se solaparon. Las reglas que sigue
`ConcurrencyHarness` (y que usan también `locks` y las siguientes lecciones):

- **Pistoletazo de salida**: todos los hilos esperan en un `CountDownLatch` y arrancan a la vez; sin eso, el primero
  termina antes de que arranque el segundo.
- **N hilos × M operaciones** y comparar contra `N·M` exacto.
- **Repetir** cientos de veces lo que depende de un entrelazado, y **plazo en todo** (`@Timeout`, `done.await` con
  tiempo): un deadlock debe fallar, no colgar la build. Los hilos son *daemon* para no impedir que la JVM termine.
- **Las excepciones de los hilos** se recogen y se relanzan; si no, se pierden en la consola.
- Cambiar el entrelazado: `-Xint` (sin JIT), `taskset`/`--cpus` (menos núcleos).
- Vigilar deadlocks con `ThreadMXBean.findDeadlockedThreads` (`ConcurrencyHarness.deadlockedThreads`).
- Para **reordenamientos** reales no basta: hace falta **jcstress**, que corre millones de veces pequeños escenarios
  y cuenta los resultados posibles. Es el ⚡ compartido con `locks`.

→ [jcstress][jcstress] (OpenJDK) · [*Close Encounters of The Java Memory Model Kind*][shipilev-close] (Aleksey
Shipilëv)

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 03-concurrency/pom.xml exec:java -Dlesson=jmm          # el recorrido de Main (los cinco contadores)
./mvnw -f 03-concurrency/pom.xml test -Dtest='JmmTest'            # las pruebas de la lección
./mvnw -f 03-concurrency/pom.xml test -Dtest='**/jmm/**/*Test'    # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Counters.java`: las cinco versiones del contador; corre `Main` y mira cuánto pierde cada una.
2. `ConcurrencyHarness.java`: el pistoletazo, el plazo y el vigilante de deadlocks.
3. `HappensBefore.java`: `start`/`join` y la bandera `volatile` que publica.
4. `SafePublication.java`: el DCL con `volatile`, el holder y la fuga de `this`.
5. `VarHandles.java`: CAS a mano y los modos acquire/release.
6. `JmmTest.java`: una clase `@Nested` por problema.
7. `Main.java`: el recorrido corto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Counters.java` | El contador compartido en cinco versiones | `PlainCounter`, `VolatileCounter`, `SynchronizedCounter`, `AtomicCounter`, `AdderCounter` | `JmmTest.Atomicity` |
| `ConcurrencyHarness.java` | Pistoletazo de salida, plazo, excepciones de hilos, deadlocks | `runConcurrently`, `deadlockedThreads` | `JmmTest.Harness` |
| `HappensBefore.java` | Visibilidad por `start`/`join` y por una escritura `volatile` | `startAndJoin`, `volatilePublishes` | `JmmTest.Visibility` |
| `SafePublication.java` | DCL correcto, holder idiom, fuga de `this` | `LazyConfig`, `Catalog`, `EventRegistry`, `Listener` | `JmmTest.Publication` |
| `VarHandles.java` | CAS, `getAndAdd` y release/acquire con `VarHandle` | `incrementWithCas`, `incrementWithGetAndAdd`, `publish`, `readAcquire` | `JmmTest.Atomicity`, `JmmTest.Visibility` |
| `Main.java` | Recorrido corto | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JLS §17: Threads and Locks][jls17]: la definición formal de happens-before, `final` (§17.5) y *word tearing*
  (§17.7).
- [Paquete `java.util.concurrent`][juc] (docs.oracle.com, Java SE 21): la sección *Memory Consistency Properties*.
- [`VarHandle`][varhandle] y [`LongAdder`][longadder] (docs.oracle.com, Java SE 21).
- [jcstress][jcstress] (github.com/openjdk): el arnés de pruebas de concurrencia de OpenJDK, con muestras.

**Lecturas**

- [JSR-133 FAQ][jsr133] (Jeremy Manson y Brian Goetz): la explicación clásica, corta y clara.
- [*Java Memory Model Pragmatics*][shipilev-pragmatics] y [*Close Encounters of The Java Memory Model
  Kind*][shipilev-close] (Aleksey Shipilëv): el JMM de verdad, con jcstress.
- [*Safe Publication and Safe Initialization in Java*][shipilev-publication] (Aleksey Shipilëv).
- [*Using JDK 9 Memory Order Modes*][lea-modes] (Doug Lea): los modos de `VarHandle` explicados por su autor.
- [*The "Double-Checked Locking is Broken" Declaration*][dcl] (Bill Pugh y otros): por qué estaba roto antes de 5.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 13 pruebas (`JmmTest`); 25 ejercicios (6 🎯, 6 🎤); el ⚡ es compartido con `locks` y su
  enunciado está allí; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios; jcstress se fija en `docs/Versions.md` al resolver el ⚡.

[↑ Volver al índice](#índice)

[jls17]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html
[juc]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/package-summary.html
[varhandle]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/invoke/VarHandle.html
[longadder]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/atomic/LongAdder.html
[jsr133]: https://www.cs.umd.edu/~pugh/java/memoryModel/jsr-133-faq.html
[dcl]: https://www.cs.umd.edu/~pugh/java/memoryModel/DoubleCheckedLocking.html
[shipilev-pragmatics]: https://shipilev.net/blog/2014/jmm-pragmatics/
[shipilev-close]: https://shipilev.net/blog/2016/close-encounters-of-jmm-kind/
[shipilev-publication]: https://shipilev.net/blog/2014/safe-public-construction/
[lea-modes]: https://gee.cs.oswego.edu/dl/html/j9mm.html
[jcstress]: https://github.com/openjdk/jcstress
