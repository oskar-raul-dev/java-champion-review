# Checklist del curso

Bitácora de avance: qué está creado y qué falta, sección por sección y lección por lección. Se actualiza cada vez
que se termina algo.

**Leyenda:** ✅ listo · 🟡 en progreso · ⬜️ pendiente · ➖ no aplica

**Estados:** `PENDIENTE` · `EN CREACIÓN` · `LISTO`

**Salto rápido:** [Infraestructura](#infraestructura-del-repo) · [Secciones](#secciones) · [Lecciones](#lecciones) ·
[Bitácora](#bitácora)

## Infraestructura del repo

| Pieza | Listo | Estado | Notas |
|---|---|---|---|
| Repositorio git (usuario local `Oskar Raúl Dev`) | ✅ | `LISTO` | Rama `main`, sin commits todavía |
| `.gitignore` del ecosistema Java/JVM | ✅ | `LISTO` | Maven, Gradle, Ant, Kotlin, Groovy, Scala, IDEs, dumps de la JVM |
| `.sdkmanrc` (JDK 21 Zulu, base del curso) | ✅ | `LISTO` | `sdk env` en la raíz; JDK 25 solo para el radar |
| Maven Wrapper 3.10.0 (raíz, `06-packaging`, `09-sockets`) | ✅ | `LISTO` | `./mvnw verify` en verde |
| `pom.xml` agregador sin herencia | ✅ | `LISTO` | 22 proyectos Maven; `26-java25` entra con el profile `java25` (JDK 25) |
| Gradle Wrapper 9.9.0 (`19-gradle/mirror`, `groovy`, `extensions`) | ✅ | `LISTO` | `./gradlew build` en verde |
| `20-ant/build.xml` base | ✅ | `LISTO` | Solo el target `info`; Ant no está instalado: `sdk install ant` |
| Proyecto de IntelliJ (`.idea/`) | ✅ | `LISTO` | Maven (raíz + `26-java25`) + 3 Gradle enlazados + Ant; SDK `zulu-21`; los módulos de `26-java25` necesitan JDK 25 |
| Workspace de VS Code | ✅ | `LISTO` | `java-champion-review.code-workspace` |
| `README.md` (índice general) | 🟡 | `EN CREACIÓN` | Versión inicial; crece con cada sección |
| `CHECKLIST.md` | ✅ | `LISTO` | Este archivo |
| `docs/Temario.md`, `docs/EffectiveJava.md` | ✅ | `LISTO` | Guía mientras se desarrolla el contenido |
| `CLAUDE.md` | ✅ | `LISTO` | Guía para Claude Code: reglas de idioma, JDKs, comandos, arquitectura, convenciones y trampas |
| Run configurations compartidas (`.run/`) | ⬜️ | `PENDIENTE` | Se agregan con cada lección que necesite flags |

## Secciones

| Sección | Estructura | Build base | Código | Pruebas | Ejercicios | Tutorial / docs | Estado |
|---|---|---|---|---|---|---|---|
| [`tutorials`](#tutorials) | ✅ | ➖ | ➖ | ➖ | ⬜️ | ⬜️ | `PENDIENTE` |
| [`01-unit-testing`](#01-unit-testing) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`02-language`](#02-language) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`03-concurrency`](#03-concurrency) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`04-jvm-internals`](#04-jvm-internals) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`05-metaprogramming`](#05-metaprogramming) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`06-packaging`](#06-packaging) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`07-modules`](#07-modules) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`08-jdk-apis`](#08-jdk-apis) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`09-sockets`](#09-sockets) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`10-gui`](#10-gui) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`11-web`](#11-web) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`12-data`](#12-data) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`13-logging`](#13-logging) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`14-libraries`](#14-libraries) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`15-design`](#15-design) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`16-testing`](#16-testing) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`17-quality`](#17-quality) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`18-maven`](#18-maven) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`19-gradle`](#19-gradle) | ✅ | ✅ Gradle ×3 | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`20-ant`](#20-ant) | ✅ | ✅ Ant | ⬜️ | ➖ | ⬜️ | ⬜️ | `PENDIENTE` |
| [`21-docs`](#21-docs) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`22-cli-labs`](#22-cli-labs) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ➖ | ➖ | `PENDIENTE` |
| [`23-legacy-jdks`](#23-legacy-jdks) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`24-ci`](#24-ci) | ✅ | ⬜️ Docker | ➖ | ➖ | ⬜️ | ➖ | `PENDIENTE` |
| [`25-interview`](#25-interview) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |
| [`26-java25`](#26-java25) | ✅ | ✅ Maven 25 | ⬜️ | ⬜️ | ⬜️ | ➖ | `PENDIENTE` |

## Lecciones

Columnas: **Código** (demo + lógica), **Pruebas**, **Ejercicios** (`Exercises.md`, de 25 a 40), **⚡** (miniproyecto
Saiyajin). En `tutorials/` la columna Código es el tutorial `.md`.

### tutorials

Tutoriales de herramientas del JDK.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 1 | `jshell` | ⬜️ | ➖ | ⬜️ | ⬜️ | `PENDIENTE` |
| 2 | `clibuild` | ⬜️ | ➖ | ⬜️ | ⬜️ | `PENDIENTE` |
| 3 | `decompile` | ⬜️ | ➖ | ⬜️ | ⬜️ | `PENDIENTE` |
| 4 | `clidiagnostics` | ⬜️ | ➖ | ⬜️ | ⬜️ | `PENDIENTE` |
| 5 | `clidebug` | ⬜️ | ➖ | ⬜️ | ⬜️ | `PENDIENTE` |
| 6 | `climisc` | ⬜️ | ➖ | ⬜️ | ⬜️ | `PENDIENTE` |

### 01-unit-testing

Pruebas unitarias desde el día uno.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 7 | `unittesting` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 02-language

Lenguaje de 8 a 25.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 8 | `basics` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 9 | `strings` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 10 | `oop` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 11 | `immutability` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 12 | `patterns` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 13 | `generics` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 14 | `exceptions` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 15 | `collections` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 16 | `functional` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 17 | `datetime` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 18 | `io` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 19 | `serialization` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 03-concurrency

Concurrencia.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 20 | `jmm` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 21 | `locks` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 22 | `concurrentcollections` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 23 | `executors` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 24 | `loom` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 25 | `concurrencyproblems` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 26 | `resilience` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 04-jvm-internals

La JVM por dentro.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 27 | `classloading` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 28 | `bytecode` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 29 | `memory` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 30 | `gc` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 31 | `jit` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 05-metaprogramming

Metaprogramación.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 32 | `reflection` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 33 | `annotations` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 34 | `annotationprocessing` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 35 | `mapping` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 36 | `codegen` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 37 | `agents` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 06-packaging

Empaquetado: el JAR por dentro.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 38 | `jar` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 07-modules

Módulos (JPMS).

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 39 | `modules` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 08-jdk-apis

Paqueterías especiales del JDK.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 40 | `imaging` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 41 | `sound` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 42 | `networking` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 43 | `security` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 44 | `xmltext` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 45 | `platform` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 09-sockets

Sockets: cliente-servidor frente a I/O asíncrono.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 46 | `sockets` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 10-gui

GUI de escritorio.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 47 | `awt` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 48 | `swing` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 49 | `javafx` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 11-web

Web desde las tripas.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 50 | `httpraw` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 51 | `servlets` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 12-data

Persistencia.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 52 | `persistence` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 53 | `dataaccess` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 13-logging

Logging.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 54 | `logging` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 14-libraries

Apache y librerías casi core.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 55 | `apache` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 15-design

Diseño: SOLID, patrones y arquitectura en core Java.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 56 | `solid` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 57 | `gof` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 58 | `peaa` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 59 | `architecture` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 16-testing

Testing a fondo.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 60 | `junit` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 61 | `mockito` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 62 | `testingtools` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 63 | `pitest` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 17-quality

Calidad de código.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 64 | `coverage` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 65 | `codequality` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 18-maven

Maven.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 66 | `maven` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 67 | `mavenadvanced` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 19-gradle

Gradle.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 68 | `gradle` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 69 | `gradleadvanced` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 20-ant

Apache Ant.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 70 | `ant` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 21-docs

Documentación.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 71 | `javadoc` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 22-cli-labs

Labs de CLI.

Sin lecciones propias: material práctico de los tutoriales de CLI y del lab de `gc`.

| Pieza | Listo | Estado |
|---|---|---|
| Apps víctima | ⬜️ | `PENDIENTE` |
| Scripts por JDK (`gc/`, `cli/`, `debug/`, `jar/`) | ⬜️ | `PENDIENTE` |

### 23-legacy-jdks

Versiones y migraciones.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 72 | `versions` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 24-ci

Integración continua.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 73 | `jenkins` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 25-interview

Remate de entrevista.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 74 | `livecoding` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

### 26-java25

Radar de Java 22 a 25.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Estado |
|---|---|---|---|---|---|---|
| 75 | `language25` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 76 | `apis25` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 77 | `concurrency25` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 78 | `jvm25` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |
| 79 | `ffm` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | `PENDIENTE` |

## Bitácora

| Fecha | Qué se hizo |
|---|---|
| 2026-11-10 | Estructura del monorepo: 26 secciones, proyectos Maven y Gradle vacíos con paquetes base (`.gitkeep`), wrappers, `.gitignore`, IntelliJ, VS Code, `README.md` inicial y este checklist. Temario y track de Effective Java movidos a `docs/`. |
| 2026-11-10 | Corrección: la base del curso es **Java 21 LTS** (`release 21` en Maven, toolchain 21 en Gradle, `.sdkmanrc`, IntelliJ y VS Code); Java 22–25 queda como radar. |
| 2026-11-10 | Nueva sección `26-java25` (radar de Java 22–25, `release 25` con preview, `.sdkmanrc` propio, profile `java25` en el agregador). `ffm` se mudó de `04-jvm-internals`; las lecciones del núcleo remiten allí con ➡️. |
| 2026-11-10 | `Main.java` + `MainTest.java` (smoke test) en los 83 paquetes de lección en lugar de `.gitkeep`. Builds verificados: agregador con JDK 21 (42 proyectos, 75 pruebas, bytecode 65), agregador con JDK 25 (suma `26-java25`: 80 pruebas, bytecode 69 en el radar) y los 3 proyectos Gradle (bytecode 65). Todo en verde y sin warnings de `-Xlint:all`. |
