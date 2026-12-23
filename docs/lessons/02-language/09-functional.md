# 09 · `functional` — Lambdas y Streams

<!-- toc -->
## Índice

- [09 · `functional` — Lambdas y Streams](#09--functional--lambdas-y-streams)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Interfaces funcionales y method references](#1-interfaces-funcionales-y-method-references)
    - [2. Lambdas por dentro](#2-lambdas-por-dentro)
    - [3. Captura y "efectivamente final"](#3-captura-y-efectivamente-final)
    - [4. `Optional` sin abusos](#4-optional-sin-abusos)
    - [5. Cómo fluye un stream](#5-cómo-fluye-un-stream)
    - [6. `Spliterator` y características](#6-spliterator-y-características)
    - [7. Colectores](#7-colectores)
    - [8. De 9 a 16: lo que se agregó](#8-de-9-a-16-lo-que-se-agregó)
    - [9. Parallel streams y el common pool](#9-parallel-streams-y-el-common-pool)
    - [10. Gatherers: el radar](#10-gatherers-el-radar)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.functional` · **Lección:** 16 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#02--functional--lambdas-y-streams) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/functional/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/functional/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/functional/FunctionalTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué es una lambda en bytecode (no es una clase anónima), cómo fluye un stream elemento por elemento y cuándo corta,
qué colector usar para cada consulta, y por qué un parallel stream puede frenar a toda la JVM.

[↑ Volver al índice](#índice)

## Teoría

### 1. Interfaces funcionales y method references

Una **interfaz funcional** tiene un solo método abstracto; `@FunctionalInterface` hace que el compilador lo verifique.
`java.util.function` trae las 43 estándar (EJ-44): `Function`, `Predicate`, `Supplier`, `Consumer`,
`UnaryOperator`, `BinaryOperator`, sus versiones `Bi…` y las especializaciones primitivas (`ToLongFunction`,
`IntPredicate`) que evitan el boxing.

Las cuatro formas de **method reference** (`Lambdas.fourMethodReferences`):

| Forma | Ejemplo | Equivale a |
|---|---|---|
| Estática | `Integer::parseInt` | `s -> Integer.parseInt(s)` |
| Ligada a una instancia | `prefix::concat` | `s -> prefix.concat(s)` |
| No ligada | `String::toUpperCase` | `s -> s.toUpperCase()` |
| Constructor | `StringBuilder::new` | `s -> new StringBuilder(s)` |

### 2. Lambdas por dentro

Una lambda **no** es una clase anónima con otra sintaxis. javac compila su cuerpo a un **método privado sintético**
(`lambda$main$0`) en la misma clase, y en el lugar de la lambda deja un **`invokedynamic`**. La primera vez que se
ejecuta, la JVM llama a su bootstrap, `LambdaMetafactory.metafactory`, que genera en memoria una clase que implementa
la interfaz y delega en ese método. Desde Java 15 esa clase es una **clase oculta** (JEP 371): no se puede encontrar
por nombre, y `getClass().getName()` da algo como `Lambdas$$Lambda/0x…`.

Consecuencias: no hay un `.class` por lambda en el JAR (sí lo había con las anónimas), el costo de generación se paga
una vez, y una lambda que **no captura nada** se evalúa siempre a la **misma instancia** en HotSpot
(`Lambdas.nonCapturing`), mientras que una que captura crea una nueva cada vez. Lo primero es un detalle de
implementación, no una garantía. Las method references no generan método `lambda$…`: apuntan directo al método.

→ [*Translation of Lambda Expressions*][goetz-translation] (Brian Goetz) · [`LambdaMetafactory`][lmf] ·
[JEP 371: Hidden Classes][jep371]

### 3. Captura y "efectivamente final"

Una lambda solo puede leer variables locales **efectivamente finales** (que nunca se reasignan): el valor se
**copia** en la instancia de la lambda al crearla. Por eso no se puede "sumar a una local" desde un `forEach`. El
truco del arreglo de un elemento (`Lambdas.countWithCapturedArray`) o un `AtomicInteger` compila, pero es un efecto
secundario: en un stream, la forma correcta es una reducción (`count`, `sum`, `collect`). Los campos de la clase sí
se pueden modificar, porque se captura `this`, no el campo.

### 4. `Optional` sin abusos

`Optional<T>` es para **tipos de retorno** que pueden no tener valor (EJ-55): obliga al llamador a pensar en el caso
vacío. Los métodos que se fueron agregando:

| Versión | Métodos |
|---|---|
| 8 | `map`, `flatMap`, `filter`, `orElse`, `orElseGet`, `orElseThrow(Supplier)`, `ifPresent` |
| 9 | `or`, `ifPresentOrElse`, `stream` |
| 10 | `orElseThrow()` (el `get()` con nombre honesto) |
| 11 | `isEmpty` |

Los malos usos: `Optional` como campo, parámetro o elemento de colección; `opt.get()` sin comprobar;
`Optional<List<T>>` (una lista vacía ya dice "nada"); `isPresent()` seguido de `get()`. Y la trampa:
**`orElse(x)` evalúa `x` siempre**, aunque haya valor. Si `x` es caro o tiene efectos (crear y guardar un carrito),
`orElseGet(() -> x)` (`Optionals.orElseEvaluatesEagerly`).

→ [`Optional` (Java SE 21)][optional] · [Stuart Marks sobre `Optional`][marks-optional]

### 5. Cómo fluye un stream

Un stream es una **tubería perezosa**: las operaciones intermedias (`filter`, `map`) solo la describen, y nada se
ejecuta hasta la operación terminal (`StreamMechanics.withoutTerminalOperation`). Luego:

- **En vertical**: cada elemento atraviesa toda la tubería antes de que entre el siguiente; no se filtra todo y luego
  se mapea todo.
- **Cortocircuito**: `findFirst`, `anyMatch` y `limit` paran en cuanto tienen la respuesta. En
  `traceFindFirst`, `ELE-3` nunca se ve.
- **Operaciones con estado** (`sorted`, `distinct`) son una barrera: `sorted` necesita todos los elementos antes de
  emitir el primero (`traceSorted`). Sobre un stream infinito, nunca termina (ejercicio 18).
- Un stream **se consume una sola vez**: el segundo uso lanza `IllegalStateException: stream has already been
  operated upon or closed`.

→ [Paquete `java.util.stream` (Java SE 21)][stream-pkg]: la sección "Stream operations and pipelines"

### 6. `Spliterator` y características

La fuente de un stream es un `Spliterator`: sabe recorrer, **partirse** (`trySplit`, para el paralelismo) y declara
**características** que habilitan optimizaciones. `List.of` es `SIZED` y `ORDERED`; un `HashSet` es `SIZED` y
`DISTINCT` pero no `ORDERED`; un `TreeSet` además es `SORTED` (`StreamMechanics.characteristics`). Ejemplo concreto:
con una fuente `SIZED` y sin operaciones que cambien el tamaño, `count()` devuelve el tamaño **sin recorrer** los
elementos, así que un `peek` no se ejecuta nunca (`peekCallsDuringCount`). Por eso usar `peek` para efectos es frágil.

→ [`Spliterator` (Java SE 21)][spliterator]

### 7. Colectores

| Necesidad | Colector |
|---|---|
| Agrupar y sumar | `groupingBy(clave, TreeMap::new, summingLong(…))` |
| Contar por grupo | `groupingBy(clave, counting())` |
| Mínimo, máximo, promedio a la vez | `summarizingLong(…)` |
| Dos resultados en una pasada | `teeing(c1, c2, combinar)` [12] |
| Índice por llave | `toMap(k, v)`; con llaves repetidas lanza `IllegalStateException: Duplicate key`, salvo que pases una función de mezcla |
| Lista inmutable | `Stream.toList()` [16] o `toUnmodifiableList()` [10] |

`Collectors.toList()` no promete mutabilidad ni inmutabilidad (hoy da un `ArrayList`); `Stream.toList()` sí promete
una lista inmutable. `ShopStreams` los usa con los pedidos de la tienda.

→ [`Collectors` (Java SE 21)][collectors]

### 8. De 9 a 16: lo que se agregó

- `takeWhile` y `dropWhile` [9]: cortan en el **primer** elemento que no cumple; no son un `filter` (en una lista
  desordenada dan resultados sorprendentes).
- `Stream.iterate(semilla, condición, siguiente)` [9]: el `for` de tres partes como stream.
- `Stream.ofNullable` [9], `Collectors.filtering` y `flatMapping` [9].
- `Collectors.teeing` [12].
- `Stream.toList()` y `mapMulti` [16]: este último emite cero o más salidas por elemento a un `Consumer`, sin crear
  un stream por elemento como `flatMap`.

### 9. Parallel streams y el common pool

`.parallel()` reparte el trabajo en el **`ForkJoinPool.commonPool()`**, con paralelismo `núcleos − 1`, más el hilo
que llama (`ParallelStreams.threadsUsed`). Ese pool es **uno solo para toda la JVM**: lo usan también
`CompletableFuture.supplyAsync` sin executor y otros parallel streams. De ahí los problemas (EJ-48):

- **Tareas bloqueantes** (E/S, una consulta, un `sleep`) en un parallel stream ocupan los pocos hilos del pool común
  y frenan todo lo demás (ejercicio 12). Para E/S: `CompletableFuture` con un pool propio dimensionado para esperar, o
  hilos virtuales (lección `loom`).
- **Fuentes que no se parten bien** (`LinkedList`, `Stream.iterate`) o tareas pequeñas: el costo de coordinar supera
  la ganancia.
- **Efectos secundarios** sin sincronizar pierden actualizaciones (`unsafeSum` frente a `safeSum`, EJ-46).
- Un truco conocido, no garantizado por la documentación: un parallel stream lanzado **desde una tarea** de otro
  `ForkJoinPool` corre en ese pool (`threadsInCustomPool`), lo que permite aislarlo.

→ [*When to use parallel streams*][lea-parallel] (Doug Lea y otros) · [`ForkJoinPool`][forkjoin]

### 10. Gatherers: el radar

Hasta Java 23 no había forma de escribir **operaciones intermedias** propias (ventanas, deduplicación por llave,
límite de ritmo): solo terminales, con `Collector`. Java 24 agregó **Gatherers** (JEP 485), con `Stream.gather` y
`Gatherers.windowFixed`, `windowSliding`, `fold`, `scan` y `mapConcurrent`. En Java 21, la alternativa es envolver el
`Spliterator`; es lo que pide el ⚡ de esta lección, con la versión con `Gatherer` como segunda parte. ➡️ La API se ve
en [`26-java25` · `apis25`](../../Temario.md#26-java25).

→ [JEP 485: Stream Gatherers][jep485]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=functional        # el recorrido de Main
./mvnw -f 02-language/pom.xml test -Dtest='FunctionalTest'          # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/functional/**/*Test'  # la lección y tus ejercicios de practice/
```

Para ver el `invokedynamic` y los métodos `lambda$…`:

```bash
./mvnw -q -f 02-language/pom.xml compile
javap -c -p -cp 02-language/target/classes dev.raul.oskar.learning.java.functional.Lambdas | grep -E 'lambda\$|invokedynamic'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Lambdas.java`: las method references, la clase oculta y la captura; míralo en `javap`.
2. `Optionals.java`: `map`/`filter`/`orElse`, `or`, `stream` y la trampa de `orElse`.
3. `StreamMechanics.java`: los registros de `traceFindFirst` y `traceSorted`, y el `count` que no recorre.
4. `ShopStreams.java`: los colectores y las operaciones de 9 a 16.
5. `ParallelStreams.java`: el common pool, el pool propio y la suma insegura.
6. `FunctionalTest.java`: una clase `@Nested` por tema.
7. `Main.java`: el recorrido corto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Lambdas.java` | Method references, clases ocultas, captura | `fourMethodReferences`, `nonCapturing`, `capturing`, `countWithCapturedArray` | `FunctionalTest.LambdaInternals` |
| `Optionals.java` | `Optional` bien usado y la trampa de `orElse` | `findByEmail`, `phoneOrDefault`, `fromCacheOrDatabase`, `found`, `orElseEvaluatesEagerly` | `FunctionalTest.OptionalUsage` |
| `StreamMechanics.java` | Pereza, recorrido vertical, barreras, características | `traceFindFirst`, `withoutTerminalOperation`, `traceSorted`, `characteristics`, `peekCallsDuringCount` | `FunctionalTest.Laziness` |
| `ShopStreams.java` | Colectores y operaciones de 9 a 16 con los pedidos | `totalByCategory`, `ordersPerCustomer`, `cheapestAndMostExpensive`, `lastOrderByCustomer`, `takeAndDropWhile`, `powersOfThreeBelow`, `skusOfLines`, `immutableList` | `FunctionalTest.Collecting` |
| `ParallelStreams.java` | Common pool, pool propio, efectos secundarios | `threadsUsed`, `commonPoolParallelism`, `threadsInCustomPool`, `unsafeSum`, `safeSum` | `FunctionalTest.Parallel` |
| `Main.java` | Recorrido corto | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Paquete `java.util.stream`][stream-pkg] (docs.oracle.com, Java SE 21): pereza, no interferencia, operaciones sin
  estado, reducción y paralelismo, en el texto del paquete.
- [`Optional`][optional], [`Spliterator`][spliterator], [`Collectors`][collectors], [`LambdaMetafactory`][lmf] y
  [`ForkJoinPool`][forkjoin] (docs.oracle.com, Java SE 21).
- [JEP 371: Hidden Classes][jep371] y [JEP 485: Stream Gatherers][jep485] (openjdk.org).

**Lecturas**

- [*Translation of Lambda Expressions*][goetz-translation] (Brian Goetz): el documento de diseño de cómo javac traduce
  las lambdas a `invokedynamic`.
- [*When to use parallel streams*][lea-parallel] (Doug Lea, Brian Goetz y otros): el modelo N×Q y cuándo compensa.
- [Stuart Marks sobre `Optional`][marks-optional] (vJUG): los usos buenos y malos, del autor de buena parte de la API.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 24 pruebas (`FunctionalTest`); 25 ejercicios (6 🎯, 6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios; la segunda parte del ⚡ (con `Gatherer`) espera a `26-java25`.

[↑ Volver al índice](#índice)

[stream-pkg]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/package-summary.html
[optional]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Optional.html
[spliterator]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Spliterator.html
[collectors]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/Collectors.html
[lmf]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/invoke/LambdaMetafactory.html
[forkjoin]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ForkJoinPool.html
[jep371]: https://openjdk.org/jeps/371
[jep485]: https://openjdk.org/jeps/485
[goetz-translation]: https://cr.openjdk.org/~briangoetz/lambda/lambda-translation.html
[lea-parallel]: https://gee.cs.oswego.edu/dl/html/StreamParallelGuidance.html
[marks-optional]: https://stuartmarks.wordpress.com/2016/09/27/vjug24-session-on-optional/
