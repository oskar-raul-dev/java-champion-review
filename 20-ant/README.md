# Apache Ant: el build de antes de Maven

<!-- toc -->
## Índice

- [Apache Ant: el build de antes de Maven](#apache-ant-el-build-de-antes-de-maven)
  - [1. Por qué todavía Ant](#1-por-qué-todavía-ant)
  - [2. Proyecto, targets y `depends`](#2-proyecto-targets-y-depends)
  - [3. Propiedades inmutables](#3-propiedades-inmutables)
  - [4. Paths, filesets y selectores](#4-paths-filesets-y-selectores)
  - [5. Compilar, empaquetar y correr](#5-compilar-empaquetar-y-correr)
  - [6. Condiciones y `macrodef`](#6-condiciones-y-macrodef)
  - [7. Ivy y `maven-antrun-plugin`](#7-ivy-y-maven-antrun-plugin)
  - [8. Migrar a Maven y Gradle](#8-migrar-a-maven-y-gradle)
  - [Chuleta](#chuleta)
  - [Trampas](#trampas)
<!-- /toc -->

Un build de Ant de punta a punta, para leer los builds viejos que todavía aparecen en migraciones (proyectos de Java 6
a 8) y en el `maven-antrun-plugin`. `build.xml` compila, empaqueta y corre un recibo de la tienda, y muestra
propiedades, filesets, condiciones y `macrodef`. Los ejercicios de [`Exercises.md`](Exercises.md) son tareas de
mantenimiento del propio monorepo.

> **Versión:** Ant **1.10.18** (instalado con SDKMAN: `sdk install ant 1.10.18`), con la JDK 21. Este directorio está
> **fuera** del agregador de Maven; [`check.sh`](check.sh) corre cada comando del texto. La guía de la lección está en
> [`docs/lessons/20-ant/01-ant.md`](../docs/lessons/20-ant/01-ant.md).

```bash
sdk install ant 1.10.18          # una vez
cd 20-ant
ant -p                           # los targets con descripción
```

[↑ Volver al índice](#índice)

## 1. Por qué todavía Ant

Ant (2000) fue el primer build de Java que no era `make`: un XML con **tareas** (`javac`, `jar`, `copy`) agrupadas en
**targets**. No tiene convenciones (dónde van las fuentes, cómo se llaman los artefactos) ni gestión de dependencias
(eso lo agregó **Ivy**). Cada proyecto escribe su build, y cada build es distinto. Maven (2004) puso convenciones y
dependencias declarativas; Gradle (2012), un DSL con lo mejor de los dos. Ant sigue vivo (1.10.18 es de septiembre de
2026) porque hay builds viejos que migrar y porque `maven-antrun-plugin` lo usa para lo que Maven no hace.

[↑ Volver al índice](#índice)

## 2. Proyecto, targets y `depends`

```xml
<project name="tienda-ant" default="dist" basedir=".">
    <target name="init">…</target>
    <target name="compile" depends="init" description="Compila con release 21">…</target>
    <target name="dist" depends="compile" description="Empaqueta un JAR ejecutable con su checksum">…</target>
</project>
```

- `ant` sin argumentos corre el target `default` (`dist`). `ant clean dist` corre varios en orden.
- `depends` arma un grafo: `dist` → `compile` → `init`. Cada target corre **una sola vez** por invocación, aunque
  varios dependan de él.
- Solo los targets con `description` aparecen en `ant -p`; los demás son "internos" por convención.

[↑ Volver al índice](#índice)

## 3. Propiedades inmutables

```text
$ ant -q info
     [echo] Versión: 1.0 (la segunda asignación, 9.9, se ignoró)
$ ant -q -Dversion=2.0 info
     [echo] Versión: 2.0 (la segunda asignación, 9.9, se ignoró)
```

Una propiedad se fija **una vez**: la primera asignación gana y las siguientes se ignoran **sin error**. Por eso una
propiedad de la línea de comandos (`-D`) le gana a la del archivo, y los builds viejos ponen los valores por defecto
**al final**, para que cualquier `<property file="local.properties"/>` previo los pise. Es lo contrario de una
variable, y la fuente de muchos "¿por qué no toma mi valor?". `location=` (en lugar de `value=`) resuelve la ruta
relativa al `basedir`.

[↑ Volver al índice](#índice)

## 4. Paths, filesets y selectores

```xml
<fileset id="all.poms" dir="${repo.dir}" includes="**/pom.xml" excludes="**/target/**,26-java25/**"/>
<resourcecount property="poms.count" refid="all.poms"/>
```

```text
$ ant -q poms
     [echo] pom.xml en el repo (sin 26-java25): 42
```

- Un **fileset** es un conjunto de archivos con patrones `includes`/`excludes` (`**` es cualquier profundidad) y
  **selectores** (`<contains>`, `<date>`, `<size>`, `<filename regex=…>`).
- Un **path** con `id` (`run.classpath`) es un classpath reutilizable; un **dirset**, un conjunto de directorios.
- `refid` reusa por nombre lo que se definió una vez.

[↑ Volver al índice](#índice)

## 5. Compilar, empaquetar y correr

```text
$ ant clean run
compile:
    [javac] Compiling 1 source file to …/20-ant/build/classes
dist:
      [jar] Building jar: …/20-ant/build/dist/tienda-1.0.jar
run:
     [java] Recibo de la tienda, versión 1.0: total 24000 centavos
```

- `javac` con `release="21"` y `includeantruntime="false"`. Sin esto último, el classpath de Ant se cuela en la
  compilación y Ant avisa.
- `jar` con un `manifest`: `Main-Class` e `Implementation-Version`, que el recibo lee de su paquete.
- `checksum` escribe `tienda-1.0.jar.sha256`, que sirve para verificar una copia o comparar builds.
- `java` con `fork="true"` corre en otra JVM (sin `fork`, dentro de la de Ant).

[↑ Volver al índice](#índice)

## 6. Condiciones y `macrodef`

```xml
<target name="check-jdk">
    <condition property="jdk21"><equals arg1="${ant.java.version}" arg2="21"/></condition>
</target>
<target name="jdk-info" depends="check-jdk" if="jdk21">…</target>

<macrodef name="banner">
    <attribute name="text"/>
    <sequential><echo message="==== @{text} ===="/></sequential>
</macrodef>
```

- `if`/`unless` en un target dependen de que la propiedad **exista**, no de su valor (en 1.9+ también aceptan
  `true`/`false`). `condition` fija la propiedad solo si la condición se cumple.
- `macrodef` define una tarea propia con atributos (`@{text}`, con arroba). Ant no tiene funciones: `macrodef` es lo
  más cercano. `antcall` (llamar a otro target con otras propiedades) existe, pero recalcula sus dependencias y es
  lento: se prefiere `depends` o `macrodef`.

[↑ Volver al índice](#índice)

## 7. Ivy y `maven-antrun-plugin`

- **Ivy** agrega a Ant la gestión de dependencias: un `ivy.xml` las declara, `<ivy:retrieve>` las baja (de Maven
  Central) a `lib/`, y el build las pone en el classpath. Se instala como un JAR en `~/.ant/lib` (Ivy 2.6.0, julio de
  2026). El ⚡ lo usa.
- **`maven-antrun-plugin`** ejecuta tareas de Ant dentro de una fase de Maven, para lo que Maven no hace con sus
  plugins (copiar con filtros raros, llamar a un programa externo). Si un `pom.xml` tiene mucho antrun, es un build de
  Ant disfrazado.

[↑ Volver al índice](#índice)

## 8. Migrar a Maven y Gradle

| Ant | Maven | Gradle |
|---|---|---|
| `src.dir`, `build.dir` (lo que diga el build) | `src/main/java`, `target/` (convención) | `src/main/java`, `build/` |
| `<javac release="21">` | `maven.compiler.release` | `java.toolchain` / `options.release` |
| `lib/*.jar` o Ivy | `<dependencies>` | `dependencies { }` |
| `<jar>` con `manifest` | `maven-jar-plugin` | `tasks.jar { manifest { } }` |
| Targets y `depends` | Fases del ciclo de vida | Tareas y `dependsOn` |
| `macrodef` | Un plugin propio | Una tarea o un plugin propio |

La migración segura compara artefactos: construir con los dos y comparar los JAR (contenido y, si el build es
reproducible, byte a byte, ⚡).

[↑ Volver al índice](#índice)

## Chuleta

```bash
ant -p                          # targets con descripción
ant                             # el target por defecto
ant clean dist                  # varios targets, en orden
ant -Dversion=2.0 dist          # una propiedad desde la línea de comandos (gana)
ant -q run                      # silencioso (solo la salida de las tareas)
ant -v compile                  # detallado: ver por qué se saltó un target
ant -f otro.xml target          # otro archivo de build
```

[↑ Volver al índice](#índice)

## Trampas

- **La segunda asignación de una propiedad se ignora sin aviso.** Si un valor "no se toma", alguien lo fijó antes.
- **`if="prop"` mira si existe, no si es `true`.** Una propiedad con valor `false` existe.
- **`includeantruntime` olvidado.** El classpath de Ant entra a la compilación y Ant avisa.
- **`java` sin `fork`.** Corre dentro de la JVM de Ant: un `System.exit` lo termina todo.
- **Rutas con `value=` en lugar de `location=`.** Quedan relativas al directorio de trabajo, no al `basedir`.
