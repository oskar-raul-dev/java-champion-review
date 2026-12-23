# 05 · `ffm` — Memoria fuera del heap y código nativo

<!-- toc -->
## Índice

- [05 · `ffm` — Memoria fuera del heap y código nativo](#05--ffm--memoria-fuera-del-heap-y-código-nativo)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. De `Unsafe` a la FFM API](#1-de-unsafe-a-la-ffm-api)
    - [2. Arenas y segmentos](#2-arenas-y-segmentos)
    - [3. Layouts: structs de C en Java](#3-layouts-structs-de-c-en-java)
    - [4. Llamar a C: downcalls](#4-llamar-a-c-downcalls)
    - [5. Que C llame a Java: upcalls](#5-que-c-llame-a-java-upcalls)
    - [6. Métodos restringidos, `jextract` y la Vector API](#6-métodos-restringidos-jextract-y-la-vector-api)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `26-java25` · **Paquete:** `dev.raul.oskar.learning.java.ffm` (módulo `ffm`, JDK 25) · **Lección:** 79 de 79
**Enlaces:** [temario](../../Temario.md#26--ffm--memoria-fuera-del-heap-y-código-nativo) · [ejercicios](../../../26-java25/ffm/src/main/java/dev/raul/oskar/learning/java/ffm/Exercises.md) · [código](../../../26-java25/ffm/src/main/java/dev/raul/oskar/learning/java/ffm/) · [pruebas](../../../26-java25/ffm/src/test/java/dev/raul/oskar/learning/java/ffm/FfmTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se sale del heap y se llama código nativo sin JNI, con la Foreign Function & Memory API, final desde Java 22:
arenas y segmentos con límites y dueño, *layouts* que describen structs de C, *downcalls* a `strlen` y `qsort` de libc
y un *upcall* para que `qsort` llame a un comparador de Java. También los métodos restringidos y su aviso, y lo que
queda (`jextract`, la Vector API).

[↑ Volver al índice](#índice)

## Teoría

### 1. De `Unsafe` a la FFM API

Por años, la memoria fuera del heap se manejaba con `sun.misc.Unsafe` (direcciones sueltas, sin límites, un error
corrompe la JVM) y el código nativo, con JNI (C de pegamento, encabezados con `javac -h`, una librería por plataforma).
La **FFM API** [22] (JEP 454) reemplaza las dos cosas con una API segura y en Java puro. `Unsafe` ya avisa en runtime
(lección `jvm25`).

### 2. Arenas y segmentos

- Un **`Arena`** decide cuánto vive la memoria y la libera **toda junta** al cerrarse, sin esperar al GC. `ofConfined`
  pertenece a un hilo; `ofShared`, a cualquiera; `ofAuto`, al GC; `global`, nunca se libera.
- Un **`MemorySegment`** es un trozo de memoria con **límites** y **dueño**. Leer fuera de sus límites lanza
  `IndexOutOfBoundsException` (`accessIsBoundsChecked`), usarlo después de cerrar la arena lanza `IllegalStateException:
  Already closed`, sin uso tras liberar (`segmentsLiveAsLongAsTheirArena`), y usar uno confinado desde otro hilo lanza
  `WrongThreadException` (`aConfinedArenaBelongsToItsThread`).

`OffHeap.sum` guarda enteros fuera del heap y los suma: la memoria se libera al salir del `try`.

### 3. Layouts: structs de C en Java

Un **`MemoryLayout`** describe la forma de la memoria. `OffHeap.POINT` es `struct point { int x; int y; }`: 8 bytes,
con `y` en el byte 4. Sus `VarHandle` leen y escriben por **nombre de campo** (`layoutsDescribeStructs`). Hay también
secuencias (arreglos), uniones y relleno (ejercicios 4, 7 y 19).

### 4. Llamar a C: downcalls

El **`Linker`** busca un símbolo en las librerías por defecto (`defaultLookup().find("strlen")`), se describe su firma
con un **`FunctionDescriptor`** (`size_t strlen(const char *)` = devuelve `JAVA_LONG`, recibe `ADDRESS`) y se obtiene un
**`MethodHandle`**. `allocateFrom("Tienda")` copia el texto a memoria nativa en UTF-8 con su `'\0'`. `strlen` cuenta
**bytes**: "café" da 5 (`aDowncallToStrlen`).

### 5. Que C llame a Java: upcalls

`qsort` recibe un puntero a función para comparar. `upcallStub` convierte un método de Java (`Libc.compareInts`) en ese
puntero, y C lo llama por cada par. El comparador recibe direcciones y las reinterpreta como enteros de 4 bytes
(`qsortCallsBackIntoJava`). El stub vive lo que su arena.

→ [JEP 454: Foreign Function & Memory API][jep454]

### 6. Métodos restringidos, `jextract` y la Vector API

- `downcallHandle`, `upcallStub` y `reinterpret` son **restringidos**: con ellos se puede romper la JVM. javac avisa al
  compilar (`-Xlint:restricted`, que `Libc` suprime a propósito) y la JVM al correr, "A restricted method in
  java.lang.foreign.Linker has been called", salvo con `--enable-native-access=ALL-UNNAMED`
  (`restrictedMethodsWarnUnlessNativeAccessIsEnabled`, JEP 472). Las pruebas del módulo corren con esa bandera.
- **`jextract`** genera los bindings (descriptores y handles) a partir de un encabezado `.h` (ejercicio 11).
- La **Vector API** [inc 16–25] sigue en incubadora: operaciones SIMD desde Java (ejercicio 15).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw -f 26-java25/pom.xml -pl ffm test -Dtest='FfmTest'
java --enable-native-access=ALL-UNNAMED -cp 26-java25/ffm/target/classes dev.raul.oskar.learning.java.ffm.Main   # con la JDK 25
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `OffHeap.java`: arenas, segmentos y el struct `point`.
2. `Libc.java`: `strlen` y `qsort`.
3. `FfmTest.java`: `Memory` y `NativeCalls`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `OffHeap.java` | Arenas, segmentos y un layout de struct | `sum`, `point`, `POINT`, `X`, `Y` | `FfmTest.Memory` |
| `Libc.java` | Downcalls y un upcall a libc | `strlen`, `qsort`, `compareInts` | `FfmTest.NativeCalls` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JEP 454][jep454] y [JEP 472: preparar la restricción de JNI][jep472] (openjdk.org).
- [`java.lang.foreign`][foreign] (docs.oracle.com, Java SE 25).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 7 pruebas (`FfmTest`, con JDK 25); 25 ejercicios (6 🎤) y su ⚡ (binding a sqlite3 o zlib); 0 resueltos
  en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep454]: https://openjdk.org/jeps/454
[jep472]: https://openjdk.org/jeps/472
[foreign]: https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/foreign/package-summary.html
