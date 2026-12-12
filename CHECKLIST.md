# Checklist del curso

Bitácora de avance: qué está creado y qué falta, sección por sección y lección por lección. Se actualiza cada vez
que se termina algo. El orden de lo que falta está en [Fase B](#fase-b); las decisiones, en
[`docs/Decisions.md`](docs/Decisions.md).

**Leyenda:** ✅ listo · 🟡 en progreso · ⬜️ pendiente · ➖ no aplica

**Estados:** `PENDIENTE` · `EN CREACIÓN` · `LISTO`

**Salto rápido:** [Infraestructura](#infraestructura-del-repo) · [Estructura (fase A)](#estructura-fase-a) ·
[Fase B](#fase-b) · [Secciones](#secciones) · [Lecciones](#lecciones) · [Bitácora](#bitácora)

## Infraestructura del repo

| Pieza | Listo | Estado | Notas |
|---|---|---|---|
| Repositorio git | ✅ | `LISTO` | Rama `main`, usuario local `Oskar Raúl Dev`; commits `5880ee9` y `d016c39`; sin remoto ni tags |
| `.gitignore` del ecosistema Java/JVM | ✅ | `LISTO` | Maven, Gradle, Ant, Kotlin, Groovy, Scala, IDEs, dumps de la JVM; `!core/` para el módulo de `05-metaprogramming` |
| `.sdkmanrc` (JDK 21 Zulu, base del curso) | ✅ | `LISTO` | `sdk env` en la raíz; `26-java25/.sdkmanrc` con JDK 25 |
| Maven 3.10.0 por Maven Wrapper 3.3.4 (raíz, `06-packaging`, `09-sockets`) | ✅ | `LISTO` | `./mvnw verify` en verde |
| `pom.xml` agregador sin herencia | ✅ | `LISTO` | 22 proyectos Maven en `<modules>`; `26-java25` entra con el profile `java25` (JDK 25) |
| Gradle Wrapper 9.9.0 (`19-gradle/mirror`, `groovy`, `extensions`) | ✅ | `LISTO` | `./gradlew build` en verde |
| `20-ant/build.xml` base | ✅ | `LISTO` | Solo el target `info`; Ant no está instalado: `sdk install ant` |
| Proyecto de IntelliJ (`.idea/`) | ✅ | `LISTO` | Maven (raíz + `26-java25`) + 3 Gradle enlazados + Ant; SDK `zulu-21`; los módulos de `26-java25` necesitan JDK 25 |
| Workspace de VS Code | ✅ | `LISTO` | `java-champion-review.code-workspace` (ignorado por git: configuración personal) |
| Run configurations compartidas (`.run/`) | ⬜️ | `PENDIENTE` | Se agregan con cada lección que necesite flags |
| `README.md` (índice general) | ✅ | `LISTO` | Documentos, requisitos, cómo se usa, índice de secciones, versiones, estructura, convenciones y cómo agregar una lección; crece con cada fase |
| `CHECKLIST.md` | ✅ | `LISTO` | Este archivo: infraestructura, fases A y B, secciones, lecciones y bitácora |
| `CLAUDE.md` | ✅ | `LISTO` | Guía para Claude Code con la estructura del de Kotlin: documentos y qué es dueño de qué, reglas de sincronía, idioma, versiones, comandos, arquitectura, ejercicios, agregar una lección, trampas y git |
| `docs/Temario.md` | 🟡 | `EN CREACIÓN` | Las 79 entradas con pregunta, número, fase, estado y ⚡; mapa por sección y trazabilidad. Falta cerrar B0 ([detalle](#b0-en-detalle)) |
| `docs/Decisions.md` | ✅ | `LISTO` | Decisiones del curso con su fecha; las pendientes, con su propuesta |
| `docs/Versions.md` | ✅ | `LISTO` | Versiones de la base y de las JDK; qué se fija en cada fase y cómo actualizar |
| `docs/Rutas.md` | ✅ | `LISTO` | 10 rutas de estudio por objetivo; se actualiza al nacer cada lección (sus marcas **(Bn)**) |
| `docs/LegacyJdks.md` | ✅ | `LISTO` | Qué trajo cada LTS de 6 a 25, las JDK instaladas y cómo correrlas |
| `docs/EffectiveJava.md` | ✅ | `LISTO` | Los 90 ítems mapeados a lecciones |
| `docs/lessons/` (guías de estudio) | 🟡 | `EN CREACIÓN` | Índice, reglas y plantilla; las guías nacen con cada lección (la primera, `strings` en B2); `scripts/check-guide-links.sh` |
| `tutorials/README.md` | ✅ | `LISTO` | Índice de los 6 tutoriales numerados, convenciones y `check.sh`; los tutoriales nacen en B1 y B5 |

## Estructura (fase A)

✅ **Cerrada el 12 de diciembre de 2026.**

| Paso | Listo | Notas |
|---|---|---|
| A1 · Monorepo | ✅ | 26 secciones y `tutorials/`, proyectos Maven y Gradle con paquetes base, wrappers, `.gitignore`, IntelliJ, VS Code (`d016c39`) |
| A2 · Base Java 21 | ✅ | `release 21` en Maven, toolchain 21 en Gradle, `.sdkmanrc`; Java 22–25 como radar |
| A3 · Radar `26-java25` | ✅ | `release 25` con preview, `.sdkmanrc` propio, profile `java25` en el agregador; `ffm` se mudó de `04-jvm-internals` |
| A4 · Pruebas de humo | ✅ | `Main.java` + `MainTest.java` en los 83 paquetes con `Main` (73 lecciones con código; los multi-módulo reparten una lección en varios módulos); builds en verde con JDK 21, JDK 25 y Gradle, sin warnings de `-Xlint:all` |
| A5 · Documentos al formato de Kotlin | ✅ | `docs/` con Decisions, Versions, Rutas, LegacyJdks y `lessons/`; Temario con entradas al estilo de Kotlin y trazabilidad; tutoriales numerados; este checklist con plan por fases |

## Fase B

👉 **Sigue: B0** (cerrar el temario: decisiones 9 a 14 de [`docs/Decisions.md`](docs/Decisions.md#pendientes),
[detalle](#b0-en-detalle)) y después **B1**. El orden es la propuesta de la decisión 9 (pendiente de confirmar): primero lo que hace falta para
todo lo demás (jshell, pruebas y una lección piloto que valide el formato) y luego las secciones en bloques que
respetan sus dependencias. El contenido de cada lección está en [`docs/Temario.md`](docs/Temario.md) (su
trazabilidad dice ⚡ y fase de cada una) y las rutas que se abren con cada fase, en [`docs/Rutas.md`](docs/Rutas.md).

| Fase | Qué entrega | Lecciones | Depende de | Versiones a fijar antes de empezar | Estado |
|---|---|---|---|---|---|
| **B0 · Temario cerrado** | Decisiones 9 a 14 resueltas, 🎯 marcados, las 17 ⚡ que faltan, revisión con el usuario | — | A | — | 🟡 |
| B1 · Tutoriales de inicio | `tutorials/01-jshell`, `02-clibuild`, `03-decompile` con README, ejercicios y `check.sh` | 3 | B0 | Decompiladores (Vineflower o CFR) | ⬜️ |
| B2 · Pruebas y lección piloto | `01-unit-testing` y `02 · strings` (con el autoboxing de `basics`): código, pruebas, ejercicios, ⚡ y la primera guía; valida el formato | 2 | B0 | JMH ⚠️ | ⬜️ |
| B3 · Lenguaje | El resto de `02-language` | 11 | B2 | — | ⬜️ |
| B4 · Concurrencia | `03-concurrency` | 7 | B3 | jcstress | ⬜️ |
| B5 · JVM y diagnóstico | `04-jvm-internals`, tutoriales `04-clidiagnostics`, `05-clidebug`, `06-climisc` y las apps víctima de `22-cli-labs` | 8 | B3 | JOL, ASM; herramientas externas (decisión 12) | ⬜️ |
| B6 · Metaprogramación, JAR y módulos | `05-metaprogramming`, `06-packaging`, `07-modules` | 8 | B5 | ByteBuddy, Lombok, MapStruct, JavaPoet, plugins de empaquetado | ⬜️ |
| B7 · APIs del JDK, sockets y GUI | `08-jdk-apis`, `09-sockets`, `10-gui` | 10 | B4 | OpenJFX | ⬜️ |
| B8 · Web, datos, logging y librerías | `11-web`, `12-data`, `13-logging`, `14-libraries` | 6 | B6 | Servlet API, Tomcat, Jetty, drivers JDBC, Hibernate, JDBI, MyBatis, jOOQ, SLF4J, Logback, Log4j 2, Commons, Lucene, Tika; PostgreSQL y MySQL en Docker | ⬜️ |
| B9 · Diseño, testing y calidad | `15-design`, `16-testing`, `17-quality` | 10 | B3 | JUnit 4, Mockito, PIT, JaCoCo, ArchUnit, Checkstyle, PMD, SpotBugs, Error Prone, NullAway, Spotless | ⬜️ |
| B10 · Build y documentación | `18-maven`, `19-gradle`, `20-ant`, `21-docs` | 6 | B9 | Maven Plugin API, Ant, Ivy | ⬜️ |
| B11 · Legacy, CI y entrevista | `23-legacy-jdks`, `24-ci`, `25-interview` | 3 | B10 | Toolchains de Maven, imágenes de Jenkins | ⬜️ |
| B12 · Radar y cierre | `26-java25` y el 🐉 (intérprete de bytecode) | 5 + 🐉 | B5, B11 | — | ⬜️ |

**Total:** 79 entradas (6 tutoriales y 73 lecciones) y el 🐉. Las versiones se fijan en
[`docs/Versions.md`](docs/Versions.md) al empezar cada fase, sin subir nada que ya esté fijado. Son del orden de
2,000 a 3,000 ejercicios a 25–40 por lección: por eso va por fases.

### Riesgos

- **Volumen.** 79 entradas con 25 a 40 ejercicios cada una; si el formato no se valida en B2, el retrabajo se
  multiplica. Por eso B2 es una sola lección piloto antes de escribir el resto de `02-language`.
- **JDK viejas en los labs.** `22-cli-labs` y `23-legacy-jdks` dependen de las JDK 8, 11 y 17 de SDKMAN; si un build
  instalado no trae un GC o una herramienta (`jhsdb`, JFR en 8), el lab cambia ([`docs/LegacyJdks.md`](docs/LegacyJdks.md#pendiente)).
- **Preview en `26-java25`.** Lo que hoy es preview en 25 puede cambiar o desaparecer en 26; esa sección se revisa
  contra la JDK al llegar a B12.
- **IntelliJ y `26-java25`.** Sus módulos necesitan JDK 25 como SDK, elegido a mano; un reimport puede perderlo.

### Cuándo una lección está lista (B1 en adelante)

- [ ] **Código**: `Main.java` solo como recorrido corto y la lógica en clases aparte que se pueden probar.
- [ ] **Pruebas** en verde (`<Lección>Test`), con `./mvnw -f <sección>/pom.xml verify` y sin warnings de `-Xlint:all`.
- [ ] **`Exercises.md`** con 25 a 40 ejercicios graduados (orientativo: ~30 % 🟢, ~35 % 🟡, ~25 % 🟠, ~10 % 🔴), los 🎤
      marcados, los ítems `EJ-NN` de Effective Java y su **⚡** con un criterio verificable; sin soluciones (los
      stubs de `practice/` lanzan `UnsupportedOperationException("ejercicio NN")`).
- [ ] **Guía de estudio** en `docs/lessons/<sección>/NN-<lección>.md` (teoría, mapa del código, fuentes en inglés o
      español), con `scripts/check-guide-links.sh` sin enlaces rotos; los tutoriales, en cambio, con su `check.sh` en verde.
- [ ] **Documentos al día en el mismo cambio:** la entrada y la trazabilidad del temario, la tabla del README, esta
      fila del checklist y su bitácora, las marcas **(Bn)** de `docs/Rutas.md` y, si hay versiones nuevas,
      `docs/Versions.md`.
- [ ] **Commit** por tanda; tag al cerrar cada fase.

### B0 en detalle

Cerrar el temario antes de escribir contenido, como el B0 del curso de Kotlin. Cada paso resuelve una decisión
pendiente de [`docs/Decisions.md`](docs/Decisions.md#pendientes); al resolverla, pasa a la tabla de decisiones con su
fecha y se actualizan el temario, este plan y [`docs/Rutas.md`](docs/Rutas.md).

| Paso | Qué decide | Decisión | Estado |
|---|---|---|---|
| 1 | Orden de construcción: confirmar el plan B1–B12 (sobre todo de B6 a B11) | 9 | ⬜️ |
| 2 | Marcar los 🎯 a partir de las preguntas tipo entrevista; con ellos nace la ruta corta | 10 | ⬜️ |
| 3 | Alcance de Spring: fuera como framework, dentro sus tripas | 11 | ⬜️ |
| 4 | Herramientas externas (MAT, JMC, VisualVM, `jextract`, async-profiler, decompilador) y cuándo instalarlas | 12 | ⬜️ |
| 5 | Las 17 ⚡ que faltan: definirlas ya o al empezar su fase | 13 | ⬜️ |
| 6 | ¿Un caso de estudio común (un `docs/Casos.md`, como Banco y Mercado en Kotlin)? | 14 | ⬜️ |
| 7 | Revisión del temario completo con el usuario y cierre de B0 (tag `phase-b0`) | — | ⬜️ |

## Secciones

| Sección | Estructura | Build base | Código | Pruebas | Ejercicios | Tutorial / docs | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| [`tutorials`](#tutorials) | ✅ | ➖ | ➖ | ➖ | ⬜️ | ⬜️ | B1, B5 | `PENDIENTE` |
| [`01-unit-testing`](#01-unit-testing) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B2 | `PENDIENTE` |
| [`02-language`](#02-language) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B2, B3 | `PENDIENTE` |
| [`03-concurrency`](#03-concurrency) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B4 | `PENDIENTE` |
| [`04-jvm-internals`](#04-jvm-internals) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B5 | `PENDIENTE` |
| [`05-metaprogramming`](#05-metaprogramming) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B6 | `PENDIENTE` |
| [`06-packaging`](#06-packaging) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B6 | `PENDIENTE` |
| [`07-modules`](#07-modules) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B6 | `PENDIENTE` |
| [`08-jdk-apis`](#08-jdk-apis) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B7 | `PENDIENTE` |
| [`09-sockets`](#09-sockets) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B7 | `PENDIENTE` |
| [`10-gui`](#10-gui) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B7 | `PENDIENTE` |
| [`11-web`](#11-web) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B8 | `PENDIENTE` |
| [`12-data`](#12-data) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B8 | `PENDIENTE` |
| [`13-logging`](#13-logging) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B8 | `PENDIENTE` |
| [`14-libraries`](#14-libraries) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B8 | `PENDIENTE` |
| [`15-design`](#15-design) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B9 | `PENDIENTE` |
| [`16-testing`](#16-testing) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B9 | `PENDIENTE` |
| [`17-quality`](#17-quality) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B9 | `PENDIENTE` |
| [`18-maven`](#18-maven) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B10 | `PENDIENTE` |
| [`19-gradle`](#19-gradle) | ✅ | ✅ Gradle ×3 | ⬜️ | ⬜️ | ⬜️ | ➖ | B10 | `PENDIENTE` |
| [`20-ant`](#20-ant) | ✅ | ✅ Ant | ⬜️ | ➖ | ⬜️ | ⬜️ | B10 | `PENDIENTE` |
| [`21-docs`](#21-docs) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B10 | `PENDIENTE` |
| [`22-cli-labs`](#22-cli-labs) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ➖ | ➖ | B5 | `PENDIENTE` |
| [`23-legacy-jdks`](#23-legacy-jdks) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B11 | `PENDIENTE` |
| [`24-ci`](#24-ci) | ✅ | ⬜️ Docker | ➖ | ➖ | ⬜️ | ➖ | B11 | `PENDIENTE` |
| [`25-interview`](#25-interview) | ✅ | ✅ Maven | ⬜️ | ⬜️ | ⬜️ | ➖ | B11 | `PENDIENTE` |
| [`26-java25`](#26-java25) | ✅ | ✅ Maven 25 | ⬜️ | ⬜️ | ⬜️ | ➖ | B12 | `PENDIENTE` |

## Lecciones

Ninguna lección tiene contenido todavía: todas siguen ⬜️ hasta su fase. Columnas: **Código** (demo + lógica),
**Pruebas**, **Ejercicios** (`Exercises.md`, de 25 a 40), **⚡** (miniproyecto Saiyajin), **Guía** (`docs/lessons/`)
y **Fase** (en qué fase nace o se completa). En `tutorials/` las columnas son los ejemplos y el `check.sh` del
tutorial. El número **#** es el global del temario. Cuando una lección avanza, las celdas llevan el conteo, como en
Kotlin: `✅ 12` pruebas, `✅ 40` ejercicios, `✅ enunciado` en el ⚡.

### tutorials

Tutoriales de herramientas del JDK.

| # | Tutorial | Ejemplos | `check.sh` | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 1 | `01-jshell` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ➖ (su README) | B1 | `PENDIENTE` |
| 2 | `02-clibuild` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ➖ (su README) | B1 | `PENDIENTE` |
| 3 | `03-decompile` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ➖ (su README) | B1 | `PENDIENTE` |
| 4 | `04-clidiagnostics` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ➖ (su README) | B5 | `PENDIENTE` |
| 5 | `05-clidebug` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ➖ (su README) | B5 | `PENDIENTE` |
| 6 | `06-climisc` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ➖ (su README) | B5 | `PENDIENTE` |

### 01-unit-testing

Pruebas unitarias desde el día uno.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 7 | `unittesting` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B2 | `PENDIENTE` |

### 02-language

Lenguaje de 8 a 25.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 8 | `basics` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |
| 9 | `strings` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B2 | `PENDIENTE` |
| 10 | `oop` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |
| 11 | `immutability` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |
| 12 | `patterns` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |
| 13 | `generics` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |
| 14 | `exceptions` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |
| 15 | `collections` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |
| 16 | `functional` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |
| 17 | `datetime` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |
| 18 | `io` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |
| 19 | `serialization` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B3 | `PENDIENTE` |

### 03-concurrency

Concurrencia.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 20 | `jmm` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B4 | `PENDIENTE` |
| 21 | `locks` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B4 | `PENDIENTE` |
| 22 | `concurrentcollections` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B4 | `PENDIENTE` |
| 23 | `executors` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B4 | `PENDIENTE` |
| 24 | `loom` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B4 | `PENDIENTE` |
| 25 | `concurrencyproblems` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B4 | `PENDIENTE` |
| 26 | `resilience` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B4 | `PENDIENTE` |

### 04-jvm-internals

La JVM por dentro.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 27 | `classloading` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B5 | `PENDIENTE` |
| 28 | `bytecode` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B5 | `PENDIENTE` |
| 29 | `memory` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B5 | `PENDIENTE` |
| 30 | `gc` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B5 | `PENDIENTE` |
| 31 | `jit` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B5 | `PENDIENTE` |

### 05-metaprogramming

Metaprogramación.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 32 | `reflection` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B6 | `PENDIENTE` |
| 33 | `annotations` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B6 | `PENDIENTE` |
| 34 | `annotationprocessing` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B6 | `PENDIENTE` |
| 35 | `mapping` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B6 | `PENDIENTE` |
| 36 | `codegen` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B6 | `PENDIENTE` |
| 37 | `agents` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B6 | `PENDIENTE` |

### 06-packaging

Empaquetado: el JAR por dentro.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 38 | `jar` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B6 | `PENDIENTE` |

### 07-modules

Módulos (JPMS).

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 39 | `modules` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B6 | `PENDIENTE` |

### 08-jdk-apis

Paqueterías especiales del JDK.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 40 | `imaging` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B7 | `PENDIENTE` |
| 41 | `sound` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B7 | `PENDIENTE` |
| 42 | `networking` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B7 | `PENDIENTE` |
| 43 | `security` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B7 | `PENDIENTE` |
| 44 | `xmltext` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B7 | `PENDIENTE` |
| 45 | `platform` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B7 | `PENDIENTE` |

### 09-sockets

Sockets: cliente-servidor frente a I/O asíncrono.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 46 | `sockets` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B7 | `PENDIENTE` |

### 10-gui

GUI de escritorio.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 47 | `awt` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B7 | `PENDIENTE` |
| 48 | `swing` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B7 | `PENDIENTE` |
| 49 | `javafx` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B7 | `PENDIENTE` |

### 11-web

Web desde las tripas.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 50 | `httpraw` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B8 | `PENDIENTE` |
| 51 | `servlets` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B8 | `PENDIENTE` |

### 12-data

Persistencia.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 52 | `persistence` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B8 | `PENDIENTE` |
| 53 | `dataaccess` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B8 | `PENDIENTE` |

### 13-logging

Logging.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 54 | `logging` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B8 | `PENDIENTE` |

### 14-libraries

Apache y librerías casi core.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 55 | `apache` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B8 | `PENDIENTE` |

### 15-design

Diseño: SOLID, patrones y arquitectura en core Java.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 56 | `solid` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B9 | `PENDIENTE` |
| 57 | `gof` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B9 | `PENDIENTE` |
| 58 | `peaa` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B9 | `PENDIENTE` |
| 59 | `architecture` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B9 | `PENDIENTE` |

### 16-testing

Testing a fondo.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 60 | `junit` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B9 | `PENDIENTE` |
| 61 | `mockito` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B9 | `PENDIENTE` |
| 62 | `testingtools` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B9 | `PENDIENTE` |
| 63 | `pitest` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B9 | `PENDIENTE` |

### 17-quality

Calidad de código.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 64 | `coverage` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B9 | `PENDIENTE` |
| 65 | `codequality` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B9 | `PENDIENTE` |

### 18-maven

Maven.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 66 | `maven` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B10 | `PENDIENTE` |
| 67 | `mavenadvanced` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B10 | `PENDIENTE` |

### 19-gradle

Gradle.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 68 | `gradle` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B10 | `PENDIENTE` |
| 69 | `gradleadvanced` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B10 | `PENDIENTE` |

### 20-ant

Apache Ant.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 70 | `ant` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B10 | `PENDIENTE` |

### 21-docs

Documentación.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 71 | `javadoc` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B10 | `PENDIENTE` |

### 22-cli-labs

Labs de CLI.

Sin lecciones propias: material práctico de los tutoriales `04` a `06` y del lab de `gc` (fase B5).

| Pieza | Listo | Fase | Estado |
|---|---|---|---|
| Apps víctima | ⬜️ | B5 | `PENDIENTE` |
| Scripts por JDK (`gc/`, `cli/`, `debug/`, `jar/`) | ⬜️ | B5 | `PENDIENTE` |

### 23-legacy-jdks

Versiones y migraciones.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 72 | `versions` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B11 | `PENDIENTE` |

### 24-ci

Integración continua.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 73 | `jenkins` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B11 | `PENDIENTE` |

### 25-interview

Remate de entrevista.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 74 | `livecoding` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B11 | `PENDIENTE` |

### 26-java25

Radar de Java 22 a 25.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 75 | `language25` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B12 | `PENDIENTE` |
| 76 | `apis25` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B12 | `PENDIENTE` |
| 77 | `concurrency25` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B12 | `PENDIENTE` |
| 78 | `jvm25` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B12 | `PENDIENTE` |
| 79 | `ffm` | ⬜️ | ⬜️ | ⬜️ | ⬜️ | ⬜️ | B12 | `PENDIENTE` |

### 🐉 Jefe final

| Proyecto | Fase | Estado |
|---|---|---|
| Intérprete de bytecode: leer `.class` y ejecutar un subconjunto de instrucciones (`04` + `tutorials/03-decompile`) | B12 | `PENDIENTE` |

## Bitácora

- **2026-11-10** · Estructura del monorepo (`d016c39`): 26 secciones, proyectos Maven y Gradle vacíos con paquetes
  base (`.gitkeep`), wrappers, `.gitignore`, IntelliJ, VS Code, `README.md` inicial y este checklist. Temario y track
  de Effective Java movidos a `docs/`.
- **2026-11-10** · Corrección: la base del curso es **Java 21 LTS** (`release 21` en Maven, toolchain 21 en Gradle,
  `.sdkmanrc`, IntelliJ y VS Code); Java 22–25 queda como radar.
- **2026-11-10** · Nueva sección `26-java25` (radar de Java 22–25, `release 25` con preview, `.sdkmanrc` propio,
  profile `java25` en el agregador). `ffm` se mudó de `04-jvm-internals`; las lecciones del núcleo remiten allí con ➡️.
- **2026-11-10** · `Main.java` + `MainTest.java` (smoke test) en los 83 paquetes con `Main` en lugar de `.gitkeep`.
  Builds verificados: agregador con JDK 21 (42 proyectos, 75 pruebas, bytecode 65), agregador con JDK 25 (suma
  `26-java25`: 80 pruebas, bytecode 69 en el radar) y los 3 proyectos Gradle (bytecode 65). Todo en verde y sin
  warnings de `-Xlint:all`.
- **2026-12-12** · Documentos alineados con `kotlin-for-java-devs` (fase A, paso A5; decisiones 15 a 20):
  `docs/Decisions.md` (las decisiones 1 a 12 salen del temario, más la 13 de las ⚡ que faltan y la 14 del caso de
  estudio), `docs/Versions.md`, `docs/Rutas.md` (10 rutas), `docs/LegacyJdks.md` (con la matriz de LTS que estaba
  en el temario) y `docs/lessons/` (índice, reglas y plantilla). Temario: entradas `### SS · lección — Título` con
  pregunta, número, fase, estado y ⚡; secciones con anclas cortas; mapa general por sección; la tabla de Saiyajin
  pasa a ser la trazabilidad (62 con ⚡, 17 por definir) y el 🐉 tiene su propia sección. Tutoriales numerados
  (`tutorials/01-jshell/` … `06-climisc/`) con `tutorials/README.md`. Este checklist suma la fase A, el plan de fases
  B0–B12, riesgos, la definición de "lista" y las columnas Guía y Fase. Inconsistencias corregidas: "sin commits
  todavía" (ya había dos), "nada existe todavía en código" (la estructura y los builds ya existían), el árbol del
  temario con `Temario.md` y `EffectiveJava.md` en la raíz, los nombres `cli-build.md` y demás frente a `clibuild`,
  "un solo Maven Wrapper" (hay tres), "Maven Wrapper 3.10.0" (es Maven 3.10.0 por wrapper 3.3.4), el enlace del README
  al workspace de VS Code (ignorado por git), los "83 paquetes de lección" (son 83 paquetes con `Main` para 73
  lecciones con código) y los separadores `---` repetidos.
- **2026-12-12** · Segunda pasada de homologación con `kotlin-for-java-devs`. README: secciones Lecciones,
  Ejercicios (semáforo y convención de `practice/`), Ruta prioritaria, JDK viejas y radar, y Trampas encontradas al
  armarlo. Checklist: "B0 en detalle" con las decisiones 9 a 14 y la tabla del 🐉. Temario: columna Ejercicios en la
  trazabilidad. `CLAUDE.md` con la estructura del de Kotlin (documentos y qué es dueño de qué, versiones, agregar una
  lección, git). Índice de guías con los tutoriales primero. Inconsistencias corregidas: "26 secciones" en el total
  del mapa del temario (son 27: `tutorials` y las 26 numeradas); la columna "Hoy" de las rutas 3 a 8 en
  `docs/Rutas.md`, que no contaba el bloque común (B2–B3) ni todas sus fases; el bloque común sin marcas **(Bn)**; y
  las medidas de las rutas, que suponían 40 ejercicios fijos (aquí son de 25 a 40).
