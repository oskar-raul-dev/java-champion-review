# 05 · `codegen` — Generadores de código

<!-- toc -->
## Índice

- [05 · `codegen` — Generadores de código](#05--codegen--generadores-de-código)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Fuente o bytecode, al compilar o en runtime](#1-fuente-o-bytecode-al-compilar-o-en-runtime)
    - [2. Generar texto](#2-generar-texto)
    - [3. Los datos de fuera no son código](#3-los-datos-de-fuera-no-son-código)
    - [4. Compilar en memoria](#4-compilar-en-memoria)
    - [5. JShell como evaluador](#5-jshell-como-evaluador)
    - [6. Bytecode sin fuente: ByteBuddy](#6-bytecode-sin-fuente-bytebuddy)
    - [7. Plugins de javac](#7-plugins-de-javac)
    - [8. Generar desde un esquema](#8-generar-desde-un-esquema)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `05-metaprogramming` · **Paquete:** `dev.raul.oskar.learning.java.codegen` (módulo `core`) · **Lección:** 36 de 79
**Enlaces:** [temario](../../Temario.md#05--codegen--generadores-de-código) · [ejercicios](../../../05-metaprogramming/core/src/main/java/dev/raul/oskar/learning/java/codegen/Exercises.md) · [código](../../../05-metaprogramming/core/src/main/java/dev/raul/oskar/learning/java/codegen/) · [pruebas](../../../05-metaprogramming/core/src/test/java/dev/raul/oskar/learning/java/codegen/CodegenTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Las otras formas de generar código, además de los procesadores de anotaciones: escribir fuentes (text blocks, JavaPoet,
FreeMarker y Velocity), compilarlos en memoria, evaluar con JShell, emitir bytecode con ByteBuddy y engancharse a javac con un
plugin. Y cuándo conviene cada una.

[↑ Volver al índice](#índice)

## Teoría

### 1. Fuente o bytecode, al compilar o en runtime

| | Emite | Cuándo suele correr | Ejemplos |
|---|---|---|---|
| Texto o JavaPoet | `.java` | En el build | Dagger, OpenAPI Generator, xjc, jOOQ |
| `JavaCompiler` | `.java` → `.class` en memoria | En runtime | JSP, motores de reglas |
| ByteBuddy, ASM, ClassFile API | `.class` | En runtime | Mockito, Hibernate, las lambdas del JDK |

Un fuente se lee, se depura y lo revisa javac. El bytecode no necesita compilador en producción y puede hacer cosas que Java no
expresa, a cambio de ser más difícil de leer.

### 2. Generar texto

Las cuatro formas de `SourceGenerators` parten del mismo `RecordSpec` y dan el mismo record
(`everyGeneratorCompilesToTheSameRecord`):

- **Text block** (`textBlock`): sin dependencias. Basta mientras no haya condiciones ni imports que calcular.
- **JavaPoet** (`javaPoet`): un modelo de Java. Calcula los imports, la sangría y el escape de los literales
  (`javaPoetEscapesLiterals`). En sus formatos, `$T` es un tipo, `$S` un `String` escapado, `$N` un nombre y `$L` un literal
  tal cual. El original de Square ya no se mantiene; el curso usa el fork de Palantir, que admite records.
- **Plantillas** (`freeMarker`, `velocity`): el texto manda y la lógica es poca. Sirven también para HTML, correos o SQL.

La diferencia que duele entre los dos motores es la variable que falta: FreeMarker lanza un error, y Velocity por defecto deja
`${name}` escrito en la salida (`aMissingVariableIsAnErrorInFreeMarkerAndSilentInVelocity`). Con
`runtime.strict_mode.enable`, Velocity también falla.

→ [JavaPoet][javapoet] · [FreeMarker][freemarker] · [Velocity][velocity]

### 3. Los datos de fuera no son código

Si un nombre de campo viene de un esquema o de un usuario y se pega en un fuente, puede traer código, igual que en una inyección
SQL. `RecordSpec` valida al construirse: identificadores con `SourceVersion.isIdentifier` **y** `isKeyword` (el primero acepta
`class`), y tipos de una lista cerrada (`namesFromOutsideAreValidatedBeforeTheyBecomeCode`).

### 4. Compilar en memoria

`RuntimeCompiler` usa `javax.tools`: un `JavaFileObject` que lee de un `String`, un `JavaFileManager` que guarda los `.class` en
un mapa y un `ClassLoader` que los define.

- Los errores llegan como `Diagnostic`, con línea y mensaje (`errorsComeWithTheirLine`).
- Cada compilación usa un classloader nuevo, así que el mismo fuente da **clases distintas**
  (`eachCompilationIsADifferentClass`). Permite recargar, y es también la forma clásica de llenar el metaspace.
- `getSystemJavaCompiler()` devuelve `null` si la imagen no trae `jdk.compiler` (por ejemplo, una hecha con `jlink`).

→ [`JavaCompiler`][javacompiler]

### 5. JShell como evaluador

`jdk.jshell` evalúa fragmentos sin clase ni `main` (`jshellEvaluatesSnippets`). Un fragmento con error queda `REJECTED` y no
lanza nada: hay que mirar su `status()`. Por defecto evalúa en otra JVM; `executionEngine("local")` lo hace en la misma, más
rápido y **sin aislamiento**. Ninguno de los dos es un sandbox para código ajeno.

→ [`jdk.jshell`][jshell]

### 6. Bytecode sin fuente: ByteBuddy

`BytecodeRules.fixed` implementa una interfaz y `recording` crea una **subclase** que anota cada llamada y sigue con el método
original (`@SuperCall`). Es lo que `java.lang.reflect.Proxy` no puede hacer, porque solo admite interfaces
(`aSubclassCanInterceptAClassNotOnlyAnInterface`). Sus límites son los de la herencia: una clase `final` no se puede extender
(`aFinalClassCannotBeSubclassed`) y un método `final` se queda sin interceptar **en silencio**. Por eso los métodos `final` de
una entidad de Hibernate o de un bean de Spring dan sorpresas.

Cada `make()` genera otra clase (`byteBuddyImplementsAnInterface`): en producción se guardan en un caché.

Un nivel más abajo está ASM (lección `bytecode`). ➡️ La **ClassFile API** del JDK es final desde [24]: está en `apis25`
(`26-java25`), porque el núcleo compila con Java 21.

→ [ByteBuddy][bytebuddy] · [JEP 484][jep484]

### 7. Plugins de javac

Un procesador ve declaraciones; un plugin (`com.sun.source.util.Plugin`) ve también el **cuerpo** de los métodos con sus tipos.
`MoneyPlugin` se engancha con un `TaskListener` después de `ANALYZE` y rechaza `new BigDecimal(0.1)`, pero no
`new BigDecimal("0.1")` (`aJavacPluginSeesInsideTheMethods`). Se activa con `-Xplugin:Money` y se registra como servicio en el
`-processorpath`. Error Prone funciona así, aunque además usa APIs internas de javac, y por eso necesita `--add-exports`
(lección `codequality`).

→ [`com.sun.source.util.Plugin`][plugin]

### 8. Generar desde un esquema

Cuando el contrato manda, el código sale de él: OpenAPI Generator (cliente y servidor HTTP), xjc (clases desde un XSD; JAXB salió
del JDK en [11] y ahora es una dependencia), jOOQ (desde la base, lección `dataaccess`) y protobuf. Reglas que valen para
todos:

- Lo generado va a `target/`, no se edita a mano, y la versión del generador se fija.
- Un cambio incompatible en el contrato debe romper la **compilación**, no la producción.
- Si un record o un genérico resuelve el problema, no hace falta generar nada.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 05-metaprogramming/pom.xml -pl core compile exec:java -Dlesson=codegen   # un record y una regla generados
./mvnw -f 05-metaprogramming/pom.xml -pl core test -Dtest='CodegenTest'            # las pruebas de la lección
```

Velocity usa SLF4J, y en este módulo no hay proveedor: el aviso "No SLF4J providers were found" en las pruebas es esperado
(lección `logging`).

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `RecordSpec.java`: la entrada común y su validación.
2. `SourceGenerators.java`, con `record.ftl` y `record.vm` al lado.
3. `RuntimeCompiler.java`.
4. `BytecodeRules.java` y `MoneyPlugin.java`.
5. `CodegenTest.java`: `Sources`, `Compiling` y `Bytecode`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `RecordSpec.java` | Qué generar, con nombres validados | `Field`, `qualifiedName` | `namesFromOutsideAreValidatedBeforeTheyBecomeCode` |
| `SourceGenerators.java` | Text block, JavaPoet, FreeMarker y Velocity | `textBlock`, `javaPoet`, `freeMarker`, `velocity` | `CodegenTest.Sources` |
| `RuntimeCompiler.java` | Compilar y cargar en memoria | `compile` | `CodegenTest.Compiling` |
| `PriceRule.java`, `BytecodeRules.java` | Clases con ByteBuddy | `fixed`, `recording`, `Recorder` | `CodegenTest.Bytecode` |
| `MoneyPlugin.java` | Un plugin de javac | `init` | `aJavacPluginSeesInsideTheMethods` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`JavaCompiler`][javacompiler] (docs.oracle.com, Java SE 21): trae el ejemplo de compilar desde un `String`.
- [`jdk.jshell`][jshell] y [`com.sun.source.util.Plugin`][plugin] (docs.oracle.com, Java SE 21).
- [JEP 484: Class-File API][jep484] (openjdk.org): por qué el JDK trae su propia librería de bytecode.
- [JavaPoet de Palantir][javapoet] (GitHub), [ByteBuddy][bytebuddy] (bytebuddy.net), [manual de FreeMarker][freemarker] y
  [guía de Velocity][velocity] (apache.org).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 14 pruebas (`CodegenTest`); JavaPoet, ByteBuddy, FreeMarker y Velocity fijados en `core`; 25 ejercicios
  (6 🎤) y su ⚡ (DTOs y mappers desde un esquema JSON, como fuentes y como bytecode); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[javapoet]: https://github.com/palantir/javapoet
[freemarker]: https://freemarker.apache.org/docs/index.html
[velocity]: https://velocity.apache.org/engine/2.4.1/user-guide.html
[javacompiler]: https://docs.oracle.com/en/java/javase/21/docs/api/java.compiler/javax/tools/JavaCompiler.html
[jshell]: https://docs.oracle.com/en/java/javase/21/docs/api/jdk.jshell/jdk/jshell/package-summary.html
[bytebuddy]: https://bytebuddy.net/#/tutorial
[jep484]: https://openjdk.org/jeps/484
[plugin]: https://docs.oracle.com/en/java/javase/21/docs/api/jdk.compiler/com/sun/source/util/Plugin.html
