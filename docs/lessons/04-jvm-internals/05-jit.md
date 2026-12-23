# 05 · `jit` — JIT y optimizaciones en caliente

<!-- toc -->
## Índice

- [05 · `jit` — JIT y optimizaciones en caliente](#05--jit--jit-y-optimizaciones-en-caliente)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Intérprete, C1, C2 y los niveles](#1-intérprete-c1-c2-y-los-niveles)
    - [2. OSR y desoptimización](#2-osr-y-desoptimización)
    - [3. Inlining e intrínsecos](#3-inlining-e-intrínsecos)
    - [4. Escape analysis](#4-escape-analysis)
    - [5. Medir bien: JMH](#5-medir-bien-jmh)
    - [6. Graal y native image](#6-graal-y-native-image)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `04-jvm-internals` · **Paquete:** `dev.raul.oskar.learning.java.jit` · **Lección:** 31 de 79
**Enlaces:** [temario](../../Temario.md#04--jit--jit-y-optimizaciones-en-caliente) · [ejercicios](../../../04-jvm-internals/src/main/java/dev/raul/oskar/learning/java/jit/Exercises.md) · [código](../../../04-jvm-internals/src/main/java/dev/raul/oskar/learning/java/jit/) · [pruebas](../../../04-jvm-internals/src/test/java/dev/raul/oskar/learning/java/jit/JitTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué optimiza la JVM mientras corre, visto con sus propios logs: la compilación escalonada de C1 a C2, la compilación
OSR a mitad de un bucle, la desoptimización cuando falla una apuesta, el inlining y sus límites, los intrínsecos y el
*escape analysis* que hace desaparecer objetos (medido en bytes asignados). Cada prueba corre una carga de `JitLab` en
una JVM hija con banderas de diagnóstico y lee lo que la JVM decidió.

[↑ Volver al índice](#índice)

## Teoría

### 1. Intérprete, C1, C2 y los niveles

Un método empieza en el **intérprete** (nivel 0). Cuando se calienta, lo compila **C1** (rápido de compilar, código
correcto) con perfilado (nivel 3). Con el perfil reunido, lo compila **C2** (lento de compilar, código optimizado,
nivel 4), y la versión de C1 se retira ("made not entrant"). Es la **compilación escalonada**
(`aHotMethodGoesFromC1ToC2`). Con `-XX:TieredStopAtLevel=1` solo hay C1 sin perfilado; con `-Xint`, solo el
intérprete (`stoppingAtLevel1LeavesOnlyC1AndXintCompilesNothing`).

Una línea de `-XX:+PrintCompilation` dice: `19   9   4   ...JitLab::square (4 bytes)` = milisegundos, id de
compilación, nivel, método y tamaño de su bytecode. Las marcas son `%` (OSR), `s` (synchronized), `!` (tiene
manejadores de excepciones) y `n` (nativo).

### 2. OSR y desoptimización

- **OSR** (*On-Stack Replacement*): un método que se llama una sola vez pero tiene un bucle largo nunca acumularía
  invocaciones. La JVM compila el bucle y **salta al código compilado a mitad de la ejecución**, en el bytecode
  indicado: `% 3 ...JitLab::osr @ 4` (`aLongLoopIsCompiledInTheMiddleWithOsr`).
- **Desoptimización**: C2 optimiza de forma **especulativa** con el perfil. Si `areaOf` solo vio `Circle`, inlinea
  `Circle.area` con una comprobación barata. Cuando llega un `Square`, la apuesta falla: el código compilado se
  **tira** ("made not entrant"), se vuelve al intérprete y se recompila con el perfil nuevo
  (`aFailedBetLeadsToDeoptimization`). Por eso Java puede optimizar más que un compilador estático, y por eso un
  programa puede ponerse lento cuando cambia su mezcla de tipos.

### 3. Inlining e intrínsecos

- **Inlining**: copiar el cuerpo de un método chico en el llamador. Es la optimización madre, porque habilita las
  demás. `square` (4 bytes) se inlinea en el bucle: "inline (hot)". Con `-XX:FreqInlineSize=2` ya no cabe: "too big"
  en JDK 21 y "failed to inline: too big" en 25 (`smallHotMethodsAreInlined`). Los sitios de llamada **mono** y
  **bimórficos** se inlinean con comprobación de tipo; los **megamórficos** (tres tipos o más) quedan como llamada
  virtual (ejercicio 8).
- **Intrínsecos**: métodos del JDK que el JIT reemplaza por instrucciones del procesador. `Integer.bitCount` tiene 53
  bytes de Java que C2 no usa: lo cambia por `POPCNT` ("(intrinsic)", `intrinsicsReplaceTheJavaCode`). C1 en cambio
  dice "callee is too large": en ese nivel se usa el Java.

### 4. Escape analysis

Si un objeto **no escapa** del método (no se guarda en un campo, no se devuelve ni se pasa a código que no se
inlinea), C2 puede no crearlo en el heap y guardar sus campos en registros (*scalar replacement*). `distance(i)` crea
un `Point` temporal en cada llamada: con escape analysis se asignan **0 bytes por iteración**; con
`-XX:-DoEscapeAnalysis`, **32** (`escapeAnalysisRemovesTemporaryObjects`, medido con
`ThreadMXBean.getCurrentThreadAllocatedBytes`). Por eso los records, las lambdas y los iteradores temporales suelen
ser gratis en código caliente.

### 5. Medir bien: JMH

Un microbenchmark hecho a mano con `System.nanoTime()` miente de tres maneras: el JIT **elimina el código muerto** (un
resultado que nadie usa no se calcula), **pliega constantes**, y se mide el intérprete por **no calentar**. JMH lo
resuelve con *forks*, iteraciones de calentamiento, `Blackhole` para consumir resultados, `@State` y perfiladores como
`-prof gc` (asignaciones por operación) o `-prof perfasm`. Los ejercicios 12, 14, 19 y el ⚡ lo usan; la versión se
fija al resolverlos.

→ [JMH][jmh]

### 6. Graal y native image

Graal es un JIT escrito en Java, con *partial escape analysis*, que también se usa como compilador AOT en **GraalVM
Native Image**. Esa imagen arranca al instante, pero pierde las optimizaciones especulativas guiadas por perfil
(ejercicios 18 y 22). La caché AOT de Leyden, en JDK 25, ataca el mismo problema del arranque desde la JVM normal
(`jvm25`).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 04-jvm-internals/pom.xml test -Dtest='JitTest'                     # siete JVMs hijas, unos segundos
java -XX:+PrintCompilation -cp 04-jvm-internals/target/classes dev.raul.oskar.learning.java.jit.JitLab deopt
java -XX:+UnlockDiagnosticVMOptions -XX:+PrintInlining -cp 04-jvm-internals/target/classes dev.raul.oskar.learning.java.jit.JitLab intrinsic
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `JitLab.java`: los cinco modos.
2. Córrelos a mano con las banderas de arriba.
3. `JitTest.java`: `TieredCompilation` y `Optimizations`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `JitLab.java` | Cargas para mirar al JIT | `hot`, `osr`, `deopt`, `escapeAnalysis`, `intrinsic` | `JitTest` |
| `JitTest.java` | JVMs hijas con banderas de diagnóstico | `run`, `lines` | — |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial y artículos**

- [`java`: opciones de la JVM][java-tool] (docs.oracle.com, Java SE 21).
- [JMH][jmh] (github.com/openjdk/jmh).
- [Aleksey Shipilёv, *JVM Anatomy Quarks*][quarks] (shipilev.net): escape analysis, inlining y más, en piezas cortas.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 7 pruebas (`JitTest`, con JVMs hijas, en JDK 21 y 25); 25 ejercicios (6 🎤) y su ⚡ (laboratorio JMH de la
  JIT); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[java-tool]: https://docs.oracle.com/en/java/javase/21/docs/specs/man/java.html
[jmh]: https://github.com/openjdk/jmh
[quarks]: https://shipilev.net/jvm/anatomy-quarks/
