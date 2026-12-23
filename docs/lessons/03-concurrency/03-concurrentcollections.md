# 03 · `concurrentcollections` — Colecciones concurrentes

<!-- toc -->
## Índice

- [03 · `concurrentcollections` — Colecciones concurrentes](#03--concurrentcollections--colecciones-concurrentes)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Tres generaciones](#1-tres-generaciones)
    - [2. Check-then-act no es atómico](#2-check-then-act-no-es-atómico)
    - [3. Las operaciones compuestas atómicas](#3-las-operaciones-compuestas-atómicas)
    - [4. La función de `compute` bloquea el bin](#4-la-función-de-compute-bloquea-el-bin)
    - [5. Iterar mientras otro escribe](#5-iterar-mientras-otro-escribe)
    - [6. `ConcurrentHashMap` por dentro y sin `null`](#6-concurrenthashmap-por-dentro-y-sin-null)
    - [7. El catálogo](#7-el-catálogo)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `03-concurrency` · **Paquete:** `dev.raul.oskar.learning.java.concurrentcollections` · **Lección:** 22 de 79
**Enlaces:** [temario](../../Temario.md#03--concurrentcollections--colecciones-concurrentes) · [ejercicios](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/concurrentcollections/Exercises.md) · [código](../../../03-concurrency/src/main/java/dev/raul/oskar/learning/java/concurrentcollections/) · [pruebas](../../../03-concurrency/src/test/java/dev/raul/oskar/learning/java/concurrentcollections/ConcurrentCollectionsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué colecciones se pueden compartir entre hilos, por qué una colección concurrente no hace atómica una secuencia de
operaciones, qué operaciones compuestas sí lo son, las dos reglas de la función de `computeIfAbsent`, qué pasa al
iterar mientras otro hilo escribe, y para qué sirve cada cola del catálogo de `java.util.concurrent`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Tres generaciones

| Generación | Ejemplos | Cómo protege | Problema |
|---|---|---|---|
| Java 1.0 | `Vector`, `Hashtable` | Cada método `synchronized` | Un lock global; secuencias no atómicas |
| Java 1.2 | `Collections.synchronizedMap/List` | Envoltorio con un lock por colección | Lo mismo, y hay que sincronizar a mano para iterar |
| Java 5+ | `ConcurrentHashMap`, `CopyOnWriteArrayList`, colas | Locks finos, CAS, copia en escritura | Hay que usar sus operaciones compuestas |

Un `HashMap` compartido sin protección pierde entradas. En Java 7 y anteriores, además, podía quedar en un ciclo
infinito al redimensionar (ejercicio 1).

### 2. Check-then-act no es atómico

Un mapa concurrente hace atómica **cada operación**, no la secuencia. `WordCounts.incrementBroken` hace `get`, suma
en Java y hace `put`. Dos hilos leen 5 y los dos escriben 6. Con 8 hilos y 16,000 incrementos sobre un
`ConcurrentHashMap`, `Main` cuenta unos 2,400
(`getThenPutLosesUpdatesEvenOnAConcurrentMap`). Es el mismo check-then-act de `concurrencyproblems`, ahora con un
mapa "seguro". Pasa igual con `if (!map.containsKey(k)) map.put(k, v)` y con
`if (map.size() < 100) map.put(…)`.

### 3. Las operaciones compuestas atómicas

`ConcurrentHashMap` ofrece la secuencia completa como una sola operación, con el bin bloqueado
(`mergeComputeAndLongAdderCountEverything`):

| Operación | Para qué |
|---|---|
| `putIfAbsent(k, v)` | Registrar solo si no estaba |
| `computeIfAbsent(k, f)` | Crear el valor una vez (cachés, listas por clave) |
| `merge(k, v, f)` | Combinar con lo que había (contar, sumar) |
| `compute(k, f)` | Ver el valor actual (o `null`) y decidir el nuevo |
| `computeIfAbsent(k, LongAdder::new).increment()` | Contadores muy disputados: `LongAdder` reparte la contención |

### 4. La función de `compute` bloquea el bin

La función de `computeIfAbsent`, `compute` y `merge` corre **con el bin bloqueado**. De ahí salen dos reglas:

1. **Nada lento adentro** (E/S, llamadas remotas): bloquea a todos los hilos cuyas claves caen en ese bin.
2. **Nunca modificar el mismo mapa** desde la función. Un memo recursivo (Fibonacci con caché,
   `ComputeTraps.fibonacciMemo`) hace justo eso. `ConcurrentHashMap` lanza `IllegalStateException("Recursive
   update")` y `HashMap`, `ConcurrentModificationException` (las dos desde 9; en 8, la recursión podía **colgarse**)
   (`recursiveComputeIfAbsentFailsFast`). El arreglo es calcular afuera y guardar después
   (`ComputeTraps.fibonacciSafe`).

### 5. Iterar mientras otro escribe

- `Collections.synchronizedList` sincroniza cada método, pero iterar son muchas llamadas. Sin
  `synchronized (lista) { for … }` alrededor, el iterador *fail-fast* lanza `ConcurrentModificationException`
  (`aSynchronizedListFailsFastUnlessYouLockIt`). Con el bloque no lanza, pero el escritor espera toda la iteración.
- `CopyOnWriteArrayList` itera sobre una **foto**: lo que se agregue durante la iteración no aparece en ella, y
  nunca lanza (`copyOnWriteIteratesASnapshot`). Cada escritura copia el arreglo entero, así que sirve cuando se lee
  mucho y se escribe poco (listas de listeners).
- Los iteradores de `ConcurrentHashMap` son **débilmente consistentes**: no lanzan, ven cada elemento que estuvo
  durante toda la iteración, y pueden ver o no los que se agregaron a la mitad.

### 6. `ConcurrentHashMap` por dentro y sin `null`

- En **7**, el mapa estaba partido en 16 **segmentos**, cada uno con su lock. En **8+**, un bin vacío se llena con
  **CAS**; uno ocupado se bloquea con `synchronized` sobre su primer nodo; los bins con muchas colisiones se vuelven
  árboles; y el redimensionado lo hacen entre todos los hilos que escriben. Dos claves en bins distintos no se
  bloquean.
- `size()` devuelve un `int` aproximado bajo concurrencia; `mappingCount()` [8] devuelve un `long`
  (`mappingCountIsTheLongVersionOfSize`).
- **Sin `null`** (`aConcurrentHashMapRejectsNulls`): en un mapa concurrente, un `get` que devuelve `null` tiene que
  significar "no está". En un `HashMap` podría significar "está, con `null`", y averiguarlo con `containsKey` sería
  otro check-then-act.

### 7. El catálogo

| Estructura | Para qué en la Tienda | En la lección |
|---|---|---|
| `ArrayBlockingQueue(n)` | Cola acotada de pedidos: contrapresión (`offer` dice que no, `put` espera) | `Queues.offerToBoundedQueue` |
| `LinkedBlockingQueue` | Igual, con nodos; sin capacidad es **sin límite** (y esconde el problema hasta el OOM) | ejercicio 11 |
| `SynchronousQueue` | Capacidad cero: entrega en mano (la del `newCachedThreadPool`) | `Queues.handoffWithoutConsumer` |
| `PriorityBlockingQueue` | Pedidos urgentes antes | `Queues.drainByPriority` |
| `DelayQueue` | Reintentos programados de pagos | `Queues.Retry` |
| `LinkedTransferQueue` | Entregar en mano si hay consumidor, encolar si no | ejercicio 19 |
| `ConcurrentLinkedQueue`/`Deque` | Colas sin locks y sin bloqueo | ejercicio 23 |
| `ConcurrentSkipListMap`/`Set` | Mapa ordenado y concurrente: pedidos por hora, rangos | `Queues.ordersByTime` |
| `CopyOnWriteArrayList` | Listeners | `Iteration.snapshotSize` |

→ [Resumen de `java.util.concurrent`][juc]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 03-concurrency/pom.xml exec:java -Dlesson=concurrentcollections            # el conteo roto y el correcto
./mvnw -f 03-concurrency/pom.xml test -Dtest='ConcurrentCollectionsTest'              # las pruebas de la lección
./mvnw -f 03-concurrency/pom.xml test -Dtest='**/concurrentcollections/**/*Test'      # con tus ejercicios
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `WordCounts.java`: el mismo conteo de cuatro formas.
2. `ComputeTraps.java`: la recursión que falla y su arreglo.
3. `Iteration.java`: iterar con escritores.
4. `Queues.java`: el catálogo.
5. `ConcurrentCollectionsTest.java`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `WordCounts.java` | Check-then-act frente a `merge`, `compute` y `LongAdder` | `incrementBroken`, `incrementMerge`, `incrementCompute`, `incrementAdder` | `ConcurrentCollectionsTest.CheckThenActIsNotAtomic` |
| `ComputeTraps.java` | Recursión dentro de `computeIfAbsent` | `fibonacciMemo`, `fibonacciSafe` | `ConcurrentCollectionsTest.ComputeRules` |
| `Iteration.java` | `synchronizedList` al iterar, foto de `CopyOnWriteArrayList`, sin `null` | `iterateWhileWriting`, `snapshotSize`, `putNull` | `ConcurrentCollectionsTest.IteratingWhileWriting`, `ComputeRules` |
| `Queues.java` | Colas acotadas, de entrega, de prioridad, de retraso; skip list | `offerToBoundedQueue`, `handoffWithoutConsumer`, `Job`, `Retry`, `ordersByTime` | `ConcurrentCollectionsTest.TheCatalog` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Resumen de `java.util.concurrent`][juc] (docs.oracle.com, Java SE 21): garantías de cada colección.
- [`ConcurrentHashMap`][chm] (docs.oracle.com, Java SE 21): las operaciones atómicas y la advertencia sobre la función
  de `compute`.

**Libros**

- Brian Goetz y otros, *Java Concurrency in Practice* (2006), cap. 5: colecciones concurrentes y productor-consumidor.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 13 pruebas (`ConcurrentCollectionsTest`, estables en tres corridas); 25 ejercicios (6 🎤) y su
  ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[juc]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/package-summary.html
[chm]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html
