# 01 · `livecoding` — Entrevista de código en vivo

<!-- toc -->
## Índice

- [01 · `livecoding` — Entrevista de código en vivo](#01--livecoding--entrevista-de-código-en-vivo)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. El protocolo de 35 minutos](#1-el-protocolo-de-35-minutos)
    - [2. Pruebas sin JUnit](#2-pruebas-sin-junit)
    - [3. El kit de Java para una plataforma](#3-el-kit-de-java-para-una-plataforma)
    - [4. Una sola pasada y las trampas de siempre](#4-una-sola-pasada-y-las-trampas-de-siempre)
    - [5. Top-k con un heap](#5-top-k-con-un-heap)
    - [6. Ventana deslizante y ring buffer](#6-ventana-deslizante-y-ring-buffer)
    - [7. "¿Y si no cabe en memoria?"](#7-y-si-no-cabe-en-memoria)
    - [8. Recursión profunda](#8-recursión-profunda)
    - [9. Las repreguntas](#9-las-repreguntas)
    - [10. Revisión de código en vivo](#10-revisión-de-código-en-vivo)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `25-interview` · **Paquete:** `dev.raul.oskar.learning.java.livecoding` · **Lección:** 74 de 79
**Enlaces:** [temario](../../Temario.md#25--livecoding--entrevista-de-código-en-vivo) · [ejercicios](../../../25-interview/src/main/java/dev/raul/oskar/learning/java/livecoding/Exercises.md) · [código](../../../25-interview/src/main/java/dev/raul/oskar/learning/java/livecoding/) · [pruebas](../../../25-interview/src/test/java/dev/raul/oskar/learning/java/livecoding/LivecodingTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se resuelve un reto en vivo de 35 a 45 minutos sin perder la mitad del tiempo: el protocolo (aclarar, casos
borde, solución ingenua, mejorar, probar en voz alta), un helper de pruebas que se escribe en un minuto, el kit de
Java que conviene tener en la cabeza, los problemas tipo con sus trampas, y las tres repreguntas que llegan siempre.

[↑ Volver al índice](#índice)

## Teoría

### 1. El protocolo de 35 minutos

| Minutos | Qué | Qué se evalúa |
|---|---|---|
| 0–5 | **Aclarar**: entrada, salida, tamaños, qué pasa con vacío, nulos, Unicode, empates | Que no te lances a escribir lo que no te pidieron |
| 5–8 | **Casos borde primero**, escritos como `check` antes del código | Que pienses en lo que rompe |
| 8–18 | **Solución ingenua** que funcione, diciendo su complejidad | Que entregues algo |
| 18–28 | **Mejorar**: la estructura de datos que cambia la complejidad | Que conozcas las herramientas |
| 28–35 | **Probar en voz alta** y responder la repregunta | Comunicación y criterio |

Hablar mientras se escribe no es opcional: el entrevistador evalúa el razonamiento, y un silencio de 10 minutos con
la solución perfecta al final puntúa peor que una ingenua bien explicada y mejorada a la vista.

### 2. Pruebas sin JUnit

Las plataformas (HackerRank, CoderPad, un editor compartido) no suelen traer JUnit. `Check` es lo que se escribe en
el primer minuto: `check(nombre, obtenido, esperado)` con `Objects.deepEquals` (compara arreglos por contenido),
`checkThrows` para las excepciones y un resumen con los fallos (`checkCountsPassesAndDescribesFailures`). `Main` corre
los problemas de la lección con él e imprime `✓ 8 casos en verde`. Los casos se escriben **antes** del código: así se
ve que pensaste en el vacío, los negativos y los empates.

### 3. El kit de Java para una plataforma

- **Entrada**: `BufferedReader` + `StringTokenizer` (`FastInput`). `Scanner` usa regex por token y es varias veces
  más lento con un millón de números.
- **Estructuras**: `ArrayDeque` como pila y cola (nunca `Stack`, que está sincronizada y hereda de `Vector`);
  `PriorityQueue` como heap; `TreeMap` para orden y rangos (`floorKey`, `subMap`); `HashMap.merge` para contar;
  `List.reversed()` [21].
- **Números**: `Math.addExact` cuando la suma puede desbordar; `Math.floorMod` cuando el divisor puede ser negativo;
  `long` por defecto para sumas.
- **Pila profunda**: `new Thread(null, runnable, "deep", 1 << 26)` (apartado 8).

### 4. Una sola pasada y las trampas de siempre

`TextMetrics.of` calcula palabras, distintas, la más larga y los largos mínimo, máximo y promedio en una pasada. Las
trampas que evalúa el entrevistador (`textMetricsHandleUnicodeCaseAndEmptyInput`):

- **El mínimo inicializado en 0**: con `min = 0`, ninguna palabra es más corta y el resultado sale 0. Se inicializa
  con `Integer.MAX_VALUE` o con el primer elemento. Lo mismo en `maxSumOfWindow` con todos los números negativos.
- **Unicode**: una palabra son letras `\p{L}`, no `[a-zA-Z]`; el largo se cuenta en code points, no en `char`; el emoji
  no es palabra (lección `strings`).
- **Mayúsculas**: `toLowerCase(Locale.ROOT)` para que "Café" y "CAFÉ" sean la misma palabra.
- **Vacío**: sin palabras no hay promedio; se devuelve 0 o vacío, decidido y dicho, no un `NaN` por dividir entre cero.

### 5. Top-k con un heap

Ordenar todo para quedarse con k es O(n log n). Un heap **de mínimos** de tamaño k es O(n log k): en la cima queda el
peor de los k mejores, y sale cuando llega uno mejor (`TopK.mostFrequent`). El comparador decide los empates. Aquí
gana la palabra alfabéticamente menor, y por eso el orden del heap es "más frecuente y, en empate, la menor"
(`topKUsesAHeapAndBreaksTiesAlphabetically`). Para un stream infinito con claves que no caben en memoria, un Count-Min
Sketch más un heap da un top-k aproximado (ejercicio 9).

### 6. Ventana deslizante y ring buffer

En lugar de recalcular cada ventana (O(n·k)), se suma lo que entra y se resta lo que sale (O(n),
`SlidingWindow.maxSumOfWindow`). En cadenas, la ventana guarda dónde se vio cada carácter por última vez y salta tras
la repetición (`longestWithoutRepeats`, por code point). El **ring buffer** (`SlidingWindow.MovingAverage`) es la
misma idea con memoria fija: un arreglo circular y la suma corriente. Un millón de valores no lo hacen crecer
(`aRingBufferKeepsOnlyTheLastN`), que es exactamente lo que falla en un "mapa para estadísticas" de un stream infinito
(lección `memory`).

### 7. "¿Y si no cabe en memoria?"

- **Streaming**: leer línea por línea con `BufferedReader` (`BigFile.salesBySku`). La memoria es proporcional a las
  claves, no al archivo. Las líneas mal formadas se cuentan aparte, en lugar de tumbar el proceso en la línea 80
  millones.
- **Particionar por hash**: si ni las claves caben, se reparten en P particiones (archivos o máquinas) con
  `Math.floorMod(key.hashCode(), P)`. La misma clave siempre cae en la misma partición, cada una se suma sola y las
  parciales se juntan sin choques (`BigFile.salesBySkuPartitioned`). Es map-reduce a mano.
- **La trampa de `Math.abs`**: `"polygenelubricants".hashCode()` es `Integer.MIN_VALUE`, y `Math.abs` de ese valor
  sigue siendo negativo. `floorMod` no tiene el problema (`partitionsAreStableAndNeverNegative`).

### 8. Recursión profunda

Un DFS recursivo sobre un millón de nodos lanza `StackOverflowError` con la pila por defecto. Dos salidas
(`deepRecursionNeedsABigStackOrAnExplicitOne`):

- Un hilo con pila grande: `new Thread(null, r, "deep", 1L << 28)` (`DeepRecursion.depthOnBigStack`). Es el truco de
  las plataformas de competencia; el tamaño es una sugerencia que la JVM puede ajustar.
- Un bucle con una pila explícita en el heap (`DeepRecursion.depthIterative`), que crece hasta donde haya memoria.
  Es la respuesta de producción.

### 9. Las repreguntas

Casi todo reto termina con una de estas tres:

| Repregunta | Qué responder |
|---|---|
| "Exponlo como servicio" | Endpoint, formato, códigos de error, límites (tamaño, tiempo), concurrencia (estado compartido), cómo se prueba (ejercicio 25) |
| "¿Y si no cabe en memoria?" | Streaming; si no alcanza, particionar por hash; estructuras aproximadas (Count-Min, HyperLogLog, t-digest) |
| "¿Cómo lo paralelizas?" | Particionar sin estado compartido (una tarea por partición) y juntar; cuándo un parallel stream ayuda y cuándo no (lección `functional`) |

### 10. Revisión de código en vivo

Revisar un PR (escrito por una persona o por una IA) es cada vez más común en entrevistas senior. Qué buscar
primero, en orden de lo que rompe producción:

1. **Dinero**: `double`, redondeo, monedas mezcladas (lección `basics`).
2. **Concurrencia**: estado compartido sin protección, check-then-act (lección `concurrencyproblems`).
3. **Transacciones y efectos**: publicar antes del commit, cobrar dos veces (lección `persistence`).
4. **Nulos, fechas y zonas horarias**: `new Date()`, el día calculado en la zona del servidor.
5. **Recursos y memoria**: streams sin cerrar, colecciones que crecen sin límite.
6. **Pruebas que no prueban nada**: sin aserciones o con `assertTrue(true)`.

Se dicen en ese orden, con el impacto de cada uno, y se propone el arreglo del más grave primero (ejercicios 20 y
21).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 25-interview/pom.xml exec:java -Dlesson=livecoding            # el recorrido con Check
./mvnw -f 25-interview/pom.xml test -Dtest='LivecodingTest'              # las pruebas de la lección
./mvnw -f 25-interview/pom.xml test -Dtest='**/livecoding/**/*Test'      # la lección y tus ejercicios de practice/
java Reto.java                                                           # un simulacro de un solo archivo (source launcher)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Check.java` y `Main.java`: cómo se prueba sin JUnit.
2. `TextMetrics.java`: las trampas de una pasada.
3. `TopK.java` y `SlidingWindow.java`: heap y ventanas.
4. `BigFile.java`: streaming y map-reduce.
5. `FastInput.java` y `DeepRecursion.java`: el kit de plataforma.
6. `LivecodingTest.java`; luego un simulacro con reloj.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Check.java` | Pruebas sin JUnit | `check`, `checkThrows`, `summary` | `LivecodingTest.Tooling` |
| `FastInput.java` | Entrada rápida | `next`, `nextInt`, `nextLong` | `LivecodingTest.Tooling` |
| `TextMetrics.java` | Métricas de texto Unicode en una pasada | `Metrics`, `of` | `LivecodingTest.Problems` |
| `TopK.java` | Top-k con heap de mínimos | `mostFrequent` | `LivecodingTest.Problems` |
| `SlidingWindow.java` | Ventanas O(n) y ring buffer | `maxSumOfWindow`, `longestWithoutRepeats`, `MovingAverage` | `LivecodingTest.Problems` |
| `BigFile.java` | Streaming y map-reduce por hash | `salesBySku`, `salesBySkuPartitioned`, `partitionOf` | `LivecodingTest.Problems` |
| `DeepRecursion.java` | Pila grande frente a pila explícita | `depthOnBigStack`, `depthIterative` | `LivecodingTest.Problems` |
| `Main.java` | Recorrido con `Check` | `main` | `LivecodingTest.Tooling`, `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`PriorityQueue`][pq], [`ArrayDeque`][deque] y [`StringTokenizer`][tokenizer] (docs.oracle.com, Java SE 21).
- [JEP 330: Launch Single-File Source-Code Programs][jep330] (openjdk.org): cómo correr un simulacro con
  `java Reto.java`.

**Libros**

- Gayle Laakmann McDowell, *Cracking the Coding Interview* (6.ª ed.): el protocolo y los problemas clásicos.
- Steven Skiena, *The Algorithm Design Manual* (3.ª ed.): el catálogo de problemas y qué estructura usar.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas (`LivecodingTest`); 25 ejercicios cronometrados (todos 🎤) y su ⚡ (cinco
  simulacros); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[pq]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/PriorityQueue.html
[deque]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ArrayDeque.html
[tokenizer]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/StringTokenizer.html
[jep330]: https://openjdk.org/jeps/330
