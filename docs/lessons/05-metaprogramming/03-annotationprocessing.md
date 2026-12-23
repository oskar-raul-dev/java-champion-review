# 03 · `annotationprocessing` — Procesadores de anotaciones

<!-- toc -->
## Índice

- [03 · `annotationprocessing` — Procesadores de anotaciones](#03--annotationprocessing--procesadores-de-anotaciones)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un programa que corre dentro de javac](#1-un-programa-que-corre-dentro-de-javac)
    - [2. El modelo: elementos y tipos](#2-el-modelo-elementos-y-tipos)
    - [3. Rondas](#3-rondas)
    - [4. Errores que ayudan](#4-errores-que-ayudan)
    - [5. Registro: cómo lo encuentra javac](#5-registro-cómo-lo-encuentra-javac)
    - [6. Builds incrementales](#6-builds-incrementales)
    - [7. Probar y depurar](#7-probar-y-depurar)
    - [8. Quién los usa](#8-quién-los-usa)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `05-metaprogramming` · **Paquetes:** `dev.raul.oskar.learning.java.annotationprocessing.processor` (módulo `processor`) y `….annotationprocessing.usage` (módulo `processor-usage`) · **Lección:** 34 de 79
**Enlaces:** [temario](../../Temario.md#05--annotationprocessing--procesadores-de-anotaciones) · [ejercicios](../../../05-metaprogramming/processor/src/main/java/dev/raul/oskar/learning/java/annotationprocessing/processor/Exercises.md) · [procesadores](../../../05-metaprogramming/processor/src/main/java/dev/raul/oskar/learning/java/annotationprocessing/processor/) · [uso](../../../05-metaprogramming/processor-usage/src/main/java/dev/raul/oskar/learning/java/annotationprocessing/usage/) · [pruebas](../../../05-metaprogramming/processor/src/test/java/dev/raul/oskar/learning/java/annotationprocessing/processor/ProcessorTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo generar código mientras javac compila. Con dos procesadores: uno escribe un builder por cada record, y otro escribe los
archivos de `META-INF/services` como AutoService. Verás el modelo del compilador, las rondas, cómo dar errores propios en su
línea, cómo se registra un procesador y cómo se prueba sin tocar el disco.

[↑ Volver al índice](#índice)

## Teoría

### 1. Un programa que corre dentro de javac

Un procesador extiende `AbstractProcessor`. javac le pasa los elementos anotados y él puede hacer dos cosas: **crear
archivos nuevos** (`Filer`) y **reportar diagnósticos** (`Messager`). No puede cambiar una clase que ya existe: crear un tipo
que ya está en la compilación, o el mismo dos veces, lanza `FilerException` (`theFilerOnlyCreatesNewTypes`). Por eso el
builder es una clase aparte, y por eso Lombok, que cambia la clase anotada, usa APIs internas de javac (lección `mapping`).

El código puede usar lo que todavía no existe: `Order` compila aunque alguien llame a `new OrderBuilder()`, porque javac
espera a que terminen los procesadores antes de quejarse (`withoutTheProcessorTheBuilderDoesNotExist`).

→ [`javax.annotation.processing`][processing]

### 2. El modelo: elementos y tipos

No hay reflexión: las clases aún no están compiladas. El modelo es `javax.lang.model`:

| Reflexión | Modelo del compilador |
|---|---|
| `Class` | `TypeElement` (la declaración) y `TypeMirror` (un uso del tipo) |
| `Method`, `Field`, `RecordComponent` | `ExecutableElement`, `VariableElement`, `RecordComponentElement` |
| `isAssignableFrom` | `Types.isSubtype`, `Types.isAssignable` |

- Los `TypeMirror` se comparan con `Types.isSameType`, no con `equals`. `BuilderProcessor.isErasure` borra los genéricos con
  `erasure` para reconocer un `List<...>` o un `Optional<...>` y darles un valor vacío
  (`optionalAndListComponentsStartEmpty`).
- **La trampa del `Class`**: `getAnnotation(Provides.class).value()` lanza `MirroredTypeException`, porque no hay `Class` que
  cargar (`aClassValueCannotBeReadAsAClass`). Se lee del `AnnotationMirror`, como en `ServiceProcessor.collect`, o se atrapa
  la excepción y se usa su `getTypeMirror()`.

→ [`javax.lang.model`][model]

### 3. Rondas

Lo que genera un procesador puede llevar anotaciones, así que pasa por otra **ronda**. Con un record hay tres: `[Cart]`,
`[CartBuilder]` y una última vacía con `processingOver()` (`generatedSourcesGoThroughAnotherRound`; se ve también con
`javac -XprintRounds`).

- `BuilderProcessor` escribe en cuanto ve cada record: un archivo depende de un elemento.
- `ServiceProcessor` **acumula** y escribe al final, porque un archivo depende de muchos elementos
  (`oneSortedFilePerServiceWithBinaryNames`).
- En la última ronda se pueden crear recursos, pero no conviene crear fuentes: se compilan, pero ningún procesador los ve, y
  javac avisa (`aSourceCreatedInTheLastRoundIsNotProcessed`).

### 4. Errores que ayudan

`Messager.printMessage(ERROR, mensaje, elemento)` hace fallar la compilación y señala la línea del elemento
(`aClassIsRejectedOnItsOwnLine`); con el `AnnotationMirror`, señala la anotación. Conviene reportar **todos** los problemas en
una pasada (`everyProblemIsReportedInOneCompilation`). Una excepción sin atrapar tumba a javac sin decir qué archivo la causó
(`anExceptionInAProcessorBreaksTheCompiler`).

Es la ventaja frente a la reflexión: el error sale al compilar, no al arrancar la aplicación.

### 5. Registro: cómo lo encuentra javac

`META-INF/services/javax.annotation.processing.Processor` lista las clases, y javac las busca en el `-processorpath` (en
Maven, `annotationProcessorPaths`; en Gradle, la configuración `annotationProcessor`). También se puede nombrar con
`-processor`. Tres detalles:

- **Hasta JDK 22**, sin `-processorpath`, javac busca procesadores en el classpath y los corre. JDK 21 ya avisa. **Desde JDK
  23** no lo hace, salvo que se pida con `-proc:full` o se declare la ruta. Medido: la misma orden deja `CartBuilder.class`
  con JDK 21 y solo `Cart.class` con JDK 25. Por eso `processor-usage` los declara.
- El módulo que **define** los procesadores compila con `proc=none`. Si no, javac lee su propio archivo de servicios en
  `target/classes` y falla con "Bad service configuration file", porque las clases aún no existen.
- Sin `@SupportedSourceVersion` ni `getSupportedSourceVersion`, se supone Java 6 y javac avisa en cada compilación.

Las opciones llegan con `-Aclave=valor` (`optionsArriveWithDashA`).

→ [`javac`: procesamiento de anotaciones][javac] · [JDK 23: notas de la versión][jdk23]

### 6. Builds incrementales

Gradle recompila solo lo necesario si el procesador declara su tipo en
`META-INF/gradle/incremental.annotation.processors`: **isolating** (cada salida depende de un elemento, como los builders) o
**aggregating** (una salida depende de varios, como los servicios). Los *originating elements* que se pasan a
`createSourceFile` dicen de qué fuente sale cada archivo. Sin esa declaración, Gradle hace una compilación completa
(`bothProcessorsAreRegisteredForJavacAndForGradle` comprueba que las dos listas coinciden).

→ [Gradle: procesamiento incremental][gradle]

### 7. Probar y depurar

`MemoryCompilation` compila textos en memoria con la API de `javax.tools`, y devuelve diagnósticos y archivos generados. Las
pruebas revisan el mensaje y la línea de cada error, y **cargan y usan** la clase generada. Como el procesador corre en la JVM
de la prueba, basta un breakpoint normal para depurarlo. La librería compile-testing de Google hace lo mismo.

### 8. Quién los usa

| Librería | Qué genera |
|---|---|
| AutoValue, Immutables | Clases de valor (anteriores a los records) |
| MapStruct | Mappers sin reflexión (lección `mapping`) |
| Dagger, Micronaut | El grafo de inyección, resuelto al compilar |
| AutoService | `META-INF/services` (lo que hace `ServiceProcessor`) |
| Metamodelo de JPA de Hibernate | Las clases `Order_` para consultas tipadas |

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 05-metaprogramming/pom.xml -pl processor compile exec:java              # el builder generado y un error propio
./mvnw -f 05-metaprogramming/pom.xml -pl processor-usage -am test                  # todas las pruebas de la lección
java -cp 05-metaprogramming/processor-usage/target/classes dev.raul.oskar.learning.java.annotationprocessing.usage.Main
```

El `Main` de `processor-usage` se corre con `java` porque ese módulo depende del otro: `exec:java` con `-pl` no lo encontraría
sin instalarlo antes.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Order.java` y `Discount.java` (módulo `processor-usage`): cómo se usa.
2. `target/generated-sources/annotations`: lo que se generó.
3. `BuilderProcessor.java`: `process`, `isValid` y `source`.
4. `ServiceProcessor.java`: acumular entre rondas y leer un `Class`.
5. `ProcessorTest.java`, por grupos, con `MemoryCompilation.java` a la vista.
6. Los dos `pom.xml`: `proc=none` en uno y `annotationProcessorPaths` en el otro.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `GenerateBuilder.java`, `Provides.java` | Las anotaciones, de retención `SOURCE` | — | `UsageTest` (`theAnnotationLeavesNoTraceInTheClassFile`) |
| `BuilderProcessor.java` | Un procesador *isolating* que genera fuentes | `process`, `isValid`, `SUFFIX_OPTION` | `ProcessorTest.Builders`, `ProcessorTest.Errors` |
| `ServiceProcessor.java` | Un procesador *aggregating* que genera recursos | `collect`, `write` | `ProcessorTest.Services` |
| `MemoryCompilation.java` | Compilar en memoria con procesadores | `compile`, `text`, `errors`, `load` | `ProcessorTest` |
| `Order.java`, `Discount.java` | El código que usa lo generado | `Order.Line`, `Discount.total` | `UsageTest` |
| `Main.java` (uno por módulo) | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`javax.annotation.processing`][processing] (docs.oracle.com, Java SE 21): `Processor` explica el contrato y las rondas.
- [`javax.lang.model`][model] (docs.oracle.com, Java SE 21).
- [`javac`][javac] (docs.oracle.com, Java SE 21): `-processorpath`, `-proc`, `-A`, `-XprintRounds`.
- [JDK 23: notas de la versión][jdk23] (oracle.com): el cambio de `-proc`.
- [Gradle: procesamiento incremental de anotaciones][gradle] (docs.gradle.org).

**Lecturas**

- [AutoService][autoservice] y [compile-testing][compiletesting] (Google, GitHub): las versiones de producción de
  `ServiceProcessor` y `MemoryCompilation`.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 18 pruebas (14 de `ProcessorTest` y 4 de `UsageTest`); 25 ejercicios (6 🎤) y su ⚡ (builders y mappers con
  errores propios); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[processing]: https://docs.oracle.com/en/java/javase/21/docs/api/java.compiler/javax/annotation/processing/package-summary.html
[model]: https://docs.oracle.com/en/java/javase/21/docs/api/java.compiler/javax/lang/model/package-summary.html
[javac]: https://docs.oracle.com/en/java/javase/21/docs/specs/man/javac.html
[jdk23]: https://www.oracle.com/java/technologies/javase/23-relnote-issues.html
[gradle]: https://docs.gradle.org/current/userguide/java_plugin.html#sec:incremental_annotation_processing
[autoservice]: https://github.com/google/auto/tree/main/service
[compiletesting]: https://github.com/google/compile-testing
