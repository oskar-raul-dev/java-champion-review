# Checklist del curso

Bitácora de avance: qué está creado y qué falta, sección por sección y lección por lección. Se actualiza cada vez
que se termina algo. El orden de lo que falta está en [Fase B](#fase-b); las decisiones, en
[`docs/Decisions.md`](docs/Decisions.md).

**Leyenda:** ✅ listo · 🟡 en progreso · ⬜️ pendiente · ➖ no aplica

**Estados:** `PENDIENTE` · `EN CREACIÓN` · `LISTO`

**Salto rápido:** [Infraestructura](#infraestructura-del-repo) · [Estructura (fase A)](#estructura-fase-a) ·
[Fase B](#fase-b) · [Roadmap](#roadmap-de-producción) · [Rutas y fases](#rutas-y-fases) · [Secciones](#secciones) · [Lecciones](#lecciones) · [Bitácora](#bitácora)

## Infraestructura del repo

| Pieza | Listo | Estado | Notas |
|---|---|---|---|
| Repositorio git | ✅ | `LISTO` | Rama `main`, usuario local `Oskar Raúl Dev`; un commit por tanda y tags al cerrar cada fase (`phase-bN`) y cada ruta (`ruta-N`, `rc-ruta-corta`); remoto `origin` en GitHub (público) |
| `.gitignore` del ecosistema Java/JVM | ✅ | `LISTO` | Maven, Gradle, Ant, Kotlin, Groovy, Scala, IDEs, dumps de la JVM; `!core/` para el módulo de `05-metaprogramming` |
| `.sdkmanrc` (JDK 21 Zulu, base del curso) | ✅ | `LISTO` | `sdk env` en la raíz; `26-java25/.sdkmanrc` con JDK 25 |
| Maven 3.10.0 por Maven Wrapper 3.3.4 (raíz, `06-packaging`, `09-sockets`) | ✅ | `LISTO` | `./mvnw verify` en verde |
| `pom.xml` agregador sin herencia | ✅ | `LISTO` | 22 proyectos Maven en `<modules>`; `26-java25` entra con el profile `java25` (JDK 25) |
| Gradle Wrapper 9.9.0 (`19-gradle/mirror`, `groovy`, `extensions`) | ✅ | `LISTO` | `./gradlew build` en verde |
| `20-ant/build.xml` base | ✅ | `LISTO` | Completo desde la lección `ant` (ruta 8); Ant 1.10.18 con SDKMAN |
| Proyecto de IntelliJ (`.idea/`) | ✅ | `LISTO` | Maven (raíz + `26-java25`) + 3 Gradle enlazados + Ant; SDK `zulu-21`; los módulos de `26-java25` necesitan JDK 25 |
| Workspace de VS Code | ✅ | `LISTO` | `java-champion-review.code-workspace` (ignorado por git: configuración personal) |
| Run configurations compartidas (`.run/`) | ✅ | `LISTO` | 17, por carpeta: `26-java25` con preview y JDK 25, y las lecciones con flags o argumentos (`memory`, `gc`, `jit`, `loom`, `sound`, `imaging`, GUI con `--show`, `versions`) |
| `README.md` (índice general) | ✅ | `LISTO` | Documentos, requisitos, cómo se usa, índice de secciones, versiones, estructura, convenciones y cómo agregar una lección; crece con cada fase |
| `CHECKLIST.md` | ✅ | `LISTO` | Este archivo: infraestructura, fases A y B, secciones, lecciones y bitácora |
| `CLAUDE.md` | ✅ | `LISTO` | Guía para Claude Code con la estructura del de Kotlin: documentos y qué es dueño de qué, reglas de sincronía, idioma, versiones, comandos, arquitectura, ejercicios, agregar una lección, trampas y git |
| `docs/Temario.md` | ✅ | `LISTO` | Las 79 entradas con pregunta, número, fase, estado y ⚡ (las 79 definidas), las 17 lecciones 🎯; mapa por sección y trazabilidad. Cerrado con B0 (tag `phase-b0`); crece con el estado de cada lección |
| `docs/Decisions.md` | ✅ | `LISTO` | Decisiones del curso con su fecha (1 a 23, todas resueltas) |
| `docs/Casos.md` | ✅ | `LISTO` | El caso común, la Tienda (decisión 14): convenciones (`Money`, tiempo, ids), entidades, flujo, invariantes, datos y qué usa cada lección |
| `docs/Versions.md` | ✅ | `LISTO` | Versiones de la base y de las JDK; qué se fija en cada fase y cómo actualizar |
| `docs/Rutas.md` | ✅ | `LISTO` | 11 rutas de estudio por objetivo; se actualiza al nacer cada lección (sus marcas **(Bn)**). Revisada el 2026-12-23 ([rutas y fases](#rutas-y-fases)) |
| `docs/LegacyJdks.md` | ✅ | `LISTO` | Qué trajo cada LTS de 6 a 25, las JDK instaladas y cómo correrlas |
| `docs/EffectiveJava.md` | ✅ | `LISTO` | Los 90 ítems mapeados a lecciones |
| `docs/lessons/` (guías de estudio) | ✅ | `LISTO` | Índice, reglas, plantilla y una guía por cada lección con código; `scripts/check-guide-links.sh` |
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

👉 **Sigue:** la producción terminó: las 79 entradas, el 🐉 y las once rutas. Solo queda abierta la revisión del piloto con el
usuario ([B2, paso 5](#b2-en-detalle)), que pide haber resuelto algunos ejercicios de `strings`.

| Fase | Qué entrega | Lecciones | Depende de | Versiones a fijar antes de empezar | Estado |
|---|---|---|---|---|---|
| **B0 · Temario cerrado** | Decisiones 9 a 14 resueltas, 🎯 marcados, las 17 ⚡ que faltan, `docs/Casos.md`, revisión con el usuario | — | A | — | ✅ |
| B1 · Tutoriales de inicio | `tutorials/01-jshell`, `02-clibuild`, `03-decompile` con README, ejercicios y `check.sh` | 3 | B0 | Vineflower 1.12.0 y CFR 0.152 | ✅ 2026-12-23 (tag `phase-b1`) |
| B2 · Pruebas y lección piloto | `01-unit-testing` y `02 · strings`: código, pruebas, ejercicios, ⚡ y la primera guía; valida el formato | 2 | B0 | JMH (el ⚡ de `strings`) | 🟡 las dos lecciones listas; falta la revisión del piloto (paso 5) |
| B3 · Lenguaje | El resto de `02-language` | 11 | B2 | — | ✅ 2026-12-23 (tag `phase-b3`) |
| B4 · Concurrencia | `03-concurrency` | 7 | B3 | jcstress (solo para el ⚡ de `locks`, al resolverlo) | ✅ 2026-12-23 (tag `phase-b4`) |
| B5 · JVM y diagnóstico | `04-jvm-internals`, tutoriales `04-clidiagnostics`, `05-clidebug`, `06-climisc` y las apps víctima de `22-cli-labs` | 8 | B3 | JOL, ASM; herramientas externas (decisión 12) | ✅ 2026-12-23 (tag `phase-b5`) |
| B6 · Metaprogramación, JAR y módulos | `05-metaprogramming`, `06-packaging`, `07-modules` | 8 | B5 | ByteBuddy, Lombok, MapStruct, JavaPoet, plugins de empaquetado | ✅ 2026-12-23 (tag `phase-b6`) |
| B7 · APIs del JDK, sockets y GUI | `08-jdk-apis`, `09-sockets`, `10-gui` | 10 | B4 | OpenJFX | ✅ 2026-12-23 (tag `phase-b7`) |
| B8 · Web, datos, logging y librerías | `11-web`, `12-data`, `13-logging`, `14-libraries` | 6 | B6 | Servlet API, Tomcat, Jetty, drivers JDBC, Hibernate, JDBI, MyBatis, jOOQ, SLF4J, Logback, Log4j 2, Commons, Lucene, Tika; PostgreSQL y MySQL en Docker | ✅ 2026-12-23 (tag `phase-b8`) |
| B9 · Diseño, testing y calidad | `15-design`, `16-testing`, `17-quality` | 10 | B3 | JUnit 4, Mockito, PIT, JaCoCo, ArchUnit, Checkstyle, PMD, SpotBugs, Error Prone, NullAway, Spotless | ✅ 2026-12-23 (tag `phase-b9`) |
| B10 · Build y documentación | `18-maven`, `19-gradle`, `20-ant`, `21-docs` | 6 | B9 | Maven Plugin API, Ant, Ivy | ✅ 2026-12-23 (tag `phase-b10`) |
| B11 · Legacy, CI y entrevista | `23-legacy-jdks`, `24-ci`, `25-interview` | 3 | B10 | Toolchains de Maven, imágenes de Jenkins | ✅ 2026-12-23 (tag `phase-b11`) |
| B12 · Radar y cierre | `26-java25` y el 🐉 (intérprete de bytecode) | 5 + 🐉 | B5, B11 | — | ✅ 2026-12-23 (tag `phase-b12`) |

**Total:** 79 entradas (6 tutoriales y 73 lecciones) y el 🐉. Las versiones se fijan en
[`docs/Versions.md`](docs/Versions.md) al empezar cada fase, sin subir nada que ya esté fijado. Son del orden de
2,000 a 3,000 ejercicios a 25–40 por lección: por eso va por fases.

### Roadmap de producción

Propuesta del 22 de diciembre de 2026 para pasar del temario al contenido, a confirmar en el paso 7 de B0. No cambia
el orden de la decisión 9: lo parte en **hitos con compuerta** (no se pasa al siguiente sin cumplir el anterior) y
fija una **cadencia por tanda**, para que cada commit deje el curso usable y los documentos al día.

| Hito | Al cerrar | Qué queda usable | Compuerta (criterio para seguir) | Tag |
|---|---|---|---|---|
| **H0 · Temario cerrado** | B0 | El plan completo | Revisión del temario y de este roadmap con el usuario; decisión 21 resuelta; cambios de B0 en un commit | `phase-b0` |
| **H1 · Arranque** | B1 | Rutas 1, 2 y 6: su primer paso (los tres tutoriales de inicio) | Los tres `check.sh` en verde con JDK 21; decompiladores fijados en `docs/Versions.md` | `phase-b1` |
| **H2 · Formato validado** | B2 | `unittesting` y `strings` completas, la primera guía | **Revisión del piloto con el usuario** ([B2, paso 5](#b2-en-detalle)): lo que cambie se aplica a la plantilla, a `CLAUDE.md` y a la definición de "lista" antes de escribir otra lección | `phase-b2` |
| **H3 · Primera ruta completa** | B3 | **Ruta 2** de punta a punta y el bloque común de las rutas 3 a 8 | Las 12 lecciones de `02-language` cumplen la definición de "lista"; `./mvnw verify` en verde | `phase-b3` |
| **H4 · Concurrencia y JVM** | B4, B5 | Ruta 4 hasta el paso 3; ruta 3 hasta el paso 2; los tutoriales de diagnóstico | jcstress, JOL, ASM y las herramientas externas fijadas; labs probados con las JDK 8, 11, 17 y 21 | `phase-b4`, `phase-b5` |
| **H5 · Ruta corta completa** | B6 a B9 | **Rutas 1, 5 y 7** | Las 17 lecciones 🎯 listas, con sus ejercicios 🎯 marcados (✅ desde RC, 2026-12-23; las fases B6–B9 se cierran con el resto de sus lecciones) | `phase-b6` … `phase-b9` |
| **H6 · Herramientas y entrevista** | B10, B11 | **Rutas 6, 8 y 9** | `19-gradle` y `20-ant` construyen fuera del agregador; Jenkins corre el pipeline del repo | `phase-b10`, `phase-b11` |
| **H7 · Curso completo** | B12 | **Rutas 3, 4 y 10** y el 🐉 | `26-java25` revisado contra la JDK 25 vigente; `./mvnw verify` con JDK 21 y 25 en verde | `phase-b12` |

**Cadencia.** Una **tanda** es una lección (o un tutorial) que cumple la [definición de "lista"](#cuándo-una-lección-está-lista-b1-en-adelante)
y se cierra con un commit; una fase termina con su tag. Dentro de cada lección, el orden de trabajo es:

1. Leer su entrada del temario, su fila de la trazabilidad y lo que le toca de [`docs/Casos.md`](docs/Casos.md).
2. Fijar en [`docs/Versions.md`](docs/Versions.md) y en el `pom.xml` de la sección lo que la lección necesite, si
   es la primera de su fase que lo usa.
3. Código y `<Lección>Test` en verde, sin warnings de `-Xlint:all`; `Main` como recorrido corto.
4. `Exercises.md` (25 a 40, graduados, con 🎤, `EJ-NN`, 🎯 si es prioritaria, y su ⚡).
5. Guía en `docs/lessons/` y `scripts/check-guide-links.sh`.
6. Sincronía en el mismo cambio: temario (entrada y trazabilidad), README, este checklist (celdas con conteo y
   bitácora), las marcas **(Bn)** y la columna "Hoy" de [`docs/Rutas.md`](docs/Rutas.md).
7. Commit de la tanda.

Las ⚡ compartidas (`oop` / `patterns`, `jmm` / `locks`, `reflection` / `annotations`) se escriben con la segunda
lección del par; la primera deja su celda ⚡ en `➡️ <otra>`.

**Tandas de B3**, en el orden de la ruta 2 (pasos 3 a 6), para que la ruta avance con cada una: `basics`, `oop`,
`immutability` → `patterns` (cierra el ⚡ de `oop`), `generics`, `exceptions` → `collections`, `functional` →
`datetime`, `io`, `serialization`.

### Rutas y fases

Revisión de [`docs/Rutas.md`](docs/Rutas.md) del 22 de diciembre de 2026: hay **10 rutas** (corta, lenguaje,
concurrencia, JVM, backend, build, diseño, legacy, entrevista y completa). Al 23 de diciembre de 2026 la **ruta 1 está
✅ completa** (RC) y las demás avanzan con las lecciones de RC que comparten. Con el orden B1–B12, cada ruta queda completa al cerrar esta fase (con la decisión 22, la ruta 1
se adelanta: queda completa al terminar [RC](#rc-en-detalle)):

| Fase | Rutas completas | Rutas que avanzan |
|---|---|---|
| B1 | — | 1, 2, 6 (paso 1) |
| B2 | — | 2 (paso 2), bloque común (`unittesting`, `strings`) |
| B3 | **2** (salvo su paso 7, opcional, en B12) | 1 (paso 2), bloque común completo |
| B4 | — | 1 (paso 3), 3 (paso 2), 5 (`resilience`), 9 (paso 4) |
| B5 | — | 1 (paso 4), 4 (pasos 1 a 3) |
| B6 | — | 4 (paso 4), 5 (paso 2), 6 (paso 2), 8 (paso 2) |
| B7 | — | 3 (paso 3) |
| B8 | — | 1 (paso 5), 5 (pasos 3 a 5), 8 (paso 3) |
| B9 | **1, 5, 7** | 6 (paso 5), 8 (paso 4) |
| B10 | — | 6 (pasos 3 a 5), 8 (paso 5) |
| B11 | **6, 8, 9** | — |
| B12 | **3, 4, 10** | 2 (paso 7) |

Hallazgos de la revisión:

- **Lecciones fuera de toda ruta salvo la completa:** las seis de `08-jdk-apis` (`imaging`, `sound`, `networking`,
  `security`, `xmltext`, `platform`), las tres de `10-gui`, `14 · apache`, `annotationprocessing` y `codegen` (12
  lecciones; B6 a B8). Resuelto el 2026-12-23 con la **decisión 21** ([`docs/Decisions.md`](docs/Decisions.md)): ruta 11 y paso opcional de la 5.
- **La ruta corta (la prioritaria para entrevistas) se completa hasta B9**, porque `persistence` (B8) y `solid` /
  `gof` (B9) dependen de metaprogramación y diseño. Es consecuencia de la decisión 9, no un error; sus pasos 1 a 4 ya
  sirven al cerrar B5.
- Corregido en `docs/Rutas.md`: a la ruta 4 le faltaba la marca **(B1)** de `tutorials/03-decompile`, y algunos
  pasos usaban medidas que no estaban en la tabla ("Opcional", "🟠 y ⚡", "hasta abrir el curso en jshell"); ahora
  la tabla dice que un paso puede acotar su medida.
- Corregido aquí y en `docs/Versions.md`: JMH se fija en **B2** (lo pide el ⚡ de `strings`), no en B3; y la fila
  de B2 ya no dice que `strings` lleva "el autoboxing de `basics`" (el temario lo deja en `basics`, B3).

### Riesgos

- **Volumen.** 79 entradas con 25 a 40 ejercicios cada una; si el formato no se valida en B2, el retrabajo se
  multiplica. Por eso B2 es una sola lección piloto antes de escribir el resto de `02-language`.
- **JDK viejas en los labs.** `22-cli-labs` y `23-legacy-jdks` dependen de las JDK 8, 11 y 17 de SDKMAN; si un build
  instalado no trae un GC o una herramienta (`jhsdb`, JFR en 8), el lab cambia ([`docs/LegacyJdks.md`](docs/LegacyJdks.md#pendiente)).
- **Preview en `26-java25`.** Lo que hoy es preview en 25 puede cambiar o desaparecer en 26; esa sección se revisa
  contra la JDK al llegar a B12.
- **IntelliJ y `26-java25`.** Sus módulos necesitan JDK 25 como SDK, elegido a mano; un reimport puede perderlo.
- **Deriva de la sincronía.** Cada tanda toca hasta seis documentos; si uno se queda atrás, los conteos del README,
  la trazabilidad y las rutas dejan de cuadrar. Por eso la sincronía es el paso 6 de cada tanda, no un pendiente de
  fin de fase.
- **`jpackage` y `jlink` en macOS.** El ⚡ de `clibuild` (B1) arma un instalador y un runtime de menos de 60 MB; el
  `check.sh` tiene que tolerar lo que dependa del sistema operativo.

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
| 1 | Orden de construcción: el plan B1–B12 se confirma tal cual | 9 | ✅ |
| 2 | 🎯 por lección con el alcance de la ruta corta: 17 lecciones, con su línea **🎯 Prioritaria** en el temario; ruta corta en `docs/Rutas.md` y "Ruta prioritaria" del README | 10 | ✅ |
| 3 | Alcance de Spring: fuera como framework, dentro sus tripas | 11 | ✅ |
| 4 | Herramientas externas: se instalan y fijan en la fase del tutorial o lab que las usa | 12 | ✅ |
| 5 | Las 17 ⚡ que faltan, definidas ya en el temario y la trazabilidad (ajustables en su fase) | 13 | ✅ |
| 6 | Caso común: la Tienda (pedidos, pagos, inventario), en `docs/Casos.md` | 14 | ✅ |
| 7 | Revisión con el usuario: temario y roadmap aceptados, con la ruta corta primero (decisión 22); la 21 queda pendiente porque no toca la ruta corta. Commit de B0 y tag `phase-b0` | 22 | ✅ |

### RC en detalle

**Estado: ✅ completa (2026-12-23).** Producción de la **ruta corta** antes que el resto (decisión 22): las 17
lecciones 🎯 y el tutorial `01-jshell`, en orden de dependencias. Cada fila es una tanda con la [definición de "lista"](#cuándo-una-lección-está-lista-b1-en-adelante)
completa (la lección entera, no solo sus ejercicios 🎯). `strings` va primero y es el piloto del formato: lo que se
ajuste con ella se aplica a las siguientes.

| # | Entrada | Fase | Versiones a fijar | Estado |
|---|---|---|---|---|
| 1 | `02 · strings` (piloto) | B2 | — | ✅ |
| 2 | `T · jshell` | B1 | — | ✅ |
| 3 | `02 · basics` | B3 | — | ✅ |
| 4 | `02 · oop` | B3 | — | ✅ |
| 5 | `02 · exceptions` | B3 | — | ✅ |
| 6 | `02 · collections` | B3 | — | ✅ |
| 7 | `02 · functional` | B3 | — | ✅ |
| 8 | `03 · jmm` | B4 | — | ✅ |
| 9 | `03 · locks` | B4 | — | ✅ |
| 10 | `03 · executors` | B4 | — | ✅ |
| 11 | `03 · loom` | B4 | — | ✅ |
| 12 | `03 · concurrencyproblems` | B4 | — | ✅ |
| 13 | `04 · memory` | B5 | JOL | ✅ |
| 14 | `04 · gc` | B5 | — | ✅ |
| 15 | `T · clidebug` y sus apps víctima en `22-cli-labs` | B5 | — | ✅ |
| 16 | `12 · persistence` | B8 | Driver JDBC y base de pruebas | ✅ |
| 17 | `15 · solid` | B9 | — | ✅ |
| 18 | `15 · gof` | B9 | — | ✅ |

Las herramientas que solo necesita un ⚡ (JMH, jcstress) se fijan cuando se resuelve el ⚡ en `practice/`, no
antes: el ⚡ es un enunciado.

### Producción por rutas

Después de RC, las rutas se producen de la más corta a la más larga (decisión 23). "Faltan" cuenta las entradas que
le faltan a la ruta **en el momento de empezarla**, ya descontado lo que trajeron las anteriores. Cada ruta cerrada
lleva su tag `ruta-N`; las fases B se cierran (con su tag `phase-bN`) cuando están todas sus lecciones.

| Orden | Ruta | Faltan | Entradas | Fases que cierra | Estado |
|---|---|---|---|---|---|
| 1 | [9 · Entrevista](docs/Rutas.md#9--entrevista) | 1 | `livecoding` | — | ✅ |
| 2 | [3 · Concurrencia](docs/Rutas.md#3--concurrencia-a-fondo) | 8 | `unittesting`, `immutability`, `patterns`, `generics`, `concurrentcollections`, `resilience`, `sockets`, `concurrency25` | B2, B4 | ✅ |
| 3 | [2 · Lenguaje](docs/Rutas.md#2--lenguaje-moderno) | 7 | `clibuild`, `decompile`, `datetime`, `io`, `serialization`, `language25`, `apis25` | B1, B3 | ✅ |
| 4 | [8 · Legacy](docs/Rutas.md#8--legacy-y-migraciones) | 5 | `modules`, `servlets`, `junit`, `ant`, `versions` | — | ✅ |
| 5 | [7 · Diseño](docs/Rutas.md#7--diseño-pruebas-y-calidad) | 7 | `peaa`, `architecture`, `mockito`, `testingtools`, `pitest`, `coverage`, `codequality` | B9 | ✅ |
| 6 | [5 · Backend](docs/Rutas.md#5--backend-sin-framework) | 6 | `reflection`, `annotations`, `mapping`, `httpraw`, `dataaccess`, `logging` | — | ✅ |
| 7 | [6 · Build](docs/Rutas.md#6--build-empaquetado-y-herramientas) | 7 | `jar`, `maven`, `mavenadvanced`, `gradle`, `gradleadvanced`, `javadoc`, `jenkins` | B10, B11 | ✅ |
| 8 | [4 · JVM](docs/Rutas.md#4--jvm-y-diagnóstico) | 8 | `classloading`, `bytecode`, `jit`, `clidiagnostics`, `climisc`, `agents`, `jvm25`, `ffm` | B5 | ✅ |
| 9 | [5 · Backend](docs/Rutas.md#5--backend-sin-framework), su paso opcional | 2 | `annotationprocessing`, `codegen` | B6 | ✅ |
| 10 | [11 · El JDK a fondo](docs/Rutas.md#11--el-jdk-a-fondo) | 10 | `apache`, `security`, `networking`, `xmltext`, `platform`, `imaging`, `sound`, `awt`, `swing`, `javafx` | B7, B8 | ✅ |
| 11 | [10 · Completa](docs/Rutas.md#10--completa) | 🐉 | El jefe final: intérprete de bytecode | B12 | ✅ |

Notas:

- **Ruta 9**: su paso 2 (los 🎤 de todas las lecciones) crece con el curso. La ruta cuenta como completa cuando
  existen todas las lecciones que nombra; los 🎤 se suman solos a medida que nacen las demás.
- **Empates**: la 2 va antes que la 8 (las dos con 5 entradas obligatorias) porque es la base de las demás y acorta
  la 5 (`datetime`, `io`); la 7 antes que la 5 porque trae `architecture`, que la 5 también necesita.
- **Versiones**: cada lección fija lo que usa al escribirse (como JOL, H2 e Hibernate en RC), en `docs/Versions.md`.
- La cadencia y la definición de "lista" son las de RC.

### B1 en detalle

Los tres tutoriales de inicio, en orden; cada uno es una tanda. El formato está en
[`tutorials/README.md`](tutorials/README.md).

| Paso | Qué | Estado |
|---|---|---|
| 1 | Instalar y fijar los decompiladores (Vineflower, CFR) en `docs/Versions.md` (decisión 12) | ✅ (ruta 2) |
| 2 | `01-jshell`: `README.md`, ejemplos (`…tutorials.jshell`), `Exercises.md` con su ⚡ y `check.sh` en verde | ✅ (RC 2) |
| 3 | `02-clibuild`: lo mismo; el ⚡ arma la tienda sin Maven (`jlink`, `jpackage`) | ✅ (ruta 2) |
| 4 | `03-decompile`: lo mismo; depende del paso 1 | ✅ (ruta 2) |
| 5 | Sincronía (índice de `tutorials/README.md`, temario, README, este checklist, marcas **(B1)** de las rutas 1, 2, 4 y 6), `for t in tutorials/0*/check.sh` en verde y tag `phase-b1` | ✅ |

### B2 en detalle

Las dos primeras lecciones con código y la **compuerta del formato**: lo que se aprenda aquí se aplica antes de B3.

| Paso | Qué | Estado |
|---|---|---|
| 1 | Fijar JMH en `docs/Versions.md` y en `02-language/pom.xml` | ➖ se fija al resolver el ⚡ ([RC](#rc-en-detalle)) |
| 2 | `01 · unittesting`: código, pruebas, `Exercises.md`, ⚡ (romanos con TDD) y guía `docs/lessons/01-unit-testing/01-unittesting.md` | ✅ (ruta 3) |
| 3 | `02 · strings` 🎯: código, pruebas, `Exercises.md` con sus 🎯 y 🎤, ⚡ (pool de interning con JMH) y guía `docs/lessons/02-language/02-strings.md` | ✅ (RC 1) |
| 4 | `scripts/check-guide-links.sh` sin enlaces rotos | ✅ (los 403 de ACM y O'Reilly se revisan a mano) |
| 5 | **Revisión del piloto con el usuario**: graduación real de los ejercicios, claridad de firmas y casos, largo de la guía, tiempo por ejercicio; los ajustes van a `docs/lessons/_template.md`, `CLAUDE.md` y la definición de "lista" | ⬜️ |
| 6 | Sincronía, commit y tag `phase-b2` | ⬜️ |

## Secciones

| Sección | Estructura | Build base | Código | Pruebas | Ejercicios | Tutorial / docs | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| [`tutorials`](#tutorials) | ✅ | ➖ | ➖ | ➖ | ✅ 6/6 | ✅ 6/6 | B1, B5 | `LISTO` |
| [`01-unit-testing`](#01-unit-testing) | ✅ | ✅ Maven | ✅ 1/1 | ✅ 1/1 | ✅ 1/1 | ➖ | B2 | `LISTO` |
| [`02-language`](#02-language) | ✅ | ✅ Maven | ✅ 12/12 | ✅ 12/12 | ✅ 12/12 | ➖ | B2, B3 | `LISTO` |
| [`03-concurrency`](#03-concurrency) | ✅ | ✅ Maven | ✅ 7/7 | ✅ 7/7 | ✅ 7/7 | ➖ | B4 | `LISTO` |
| [`04-jvm-internals`](#04-jvm-internals) | ✅ | ✅ Maven | ✅ 5/5 | ✅ 5/5 | ✅ 5/5 | ➖ | B5 | `LISTO` |
| [`05-metaprogramming`](#05-metaprogramming) | ✅ | ✅ Maven | ✅ 6/6 | ✅ 6/6 | ✅ 6/6 | ➖ | B6 | `LISTO` |
| [`06-packaging`](#06-packaging) | ✅ | ✅ Maven | ✅ 1/1 | ✅ 1/1 | ✅ 1/1 | ➖ | B6 | `LISTO` |
| [`07-modules`](#07-modules) | ✅ | ✅ Maven | ✅ 1/1 | ✅ 1/1 | ✅ 1/1 | ➖ | B6 | `LISTO` |
| [`08-jdk-apis`](#08-jdk-apis) | ✅ | ✅ Maven | ✅ 6/6 | ✅ 6/6 | ✅ 6/6 | ➖ | B7 | `LISTO` |
| [`09-sockets`](#09-sockets) | ✅ | ✅ Maven | ✅ 1/1 | ✅ 1/1 | ✅ 1/1 | ➖ | B7 | `LISTO` |
| [`10-gui`](#10-gui) | ✅ | ✅ Maven | ✅ 3/3 | ✅ 3/3 | ✅ 3/3 | ➖ | B7 | `LISTO` |
| [`11-web`](#11-web) | ✅ | ✅ Maven | ✅ 2/2 | ✅ 2/2 | ✅ 2/2 | ➖ | B8 | `LISTO` |
| [`12-data`](#12-data) | ✅ | ✅ Maven | ✅ 2/2 | ✅ 2/2 | ✅ 2/2 | ➖ | B8 | `LISTO` |
| [`13-logging`](#13-logging) | ✅ | ✅ Maven | ✅ 1/1 | ✅ 1/1 | ✅ 1/1 | ➖ | B8 | `LISTO` |
| [`14-libraries`](#14-libraries) | ✅ | ✅ Maven | ✅ 1/1 | ✅ 1/1 | ✅ 1/1 | ➖ | B8 | `LISTO` |
| [`15-design`](#15-design) | ✅ | ✅ Maven | ✅ 4/4 | ✅ 4/4 | ✅ 4/4 | ➖ | B9 | `LISTO` |
| [`16-testing`](#16-testing) | ✅ | ✅ Maven | ✅ 4/4 | ✅ 4/4 | ✅ 4/4 | ➖ | B9 | `LISTO` |
| [`17-quality`](#17-quality) | ✅ | ✅ Maven | ✅ 2/2 | ✅ 2/2 | ✅ 2/2 | ➖ | B9 | `LISTO` |
| [`18-maven`](#18-maven) | ✅ | ✅ Maven | ✅ 2/2 | ✅ 2/2 | ✅ 2/2 | ➖ | B10 | `LISTO` |
| [`19-gradle`](#19-gradle) | ✅ | ✅ Gradle ×3 | ✅ 2/2 | ✅ 2/2 | ✅ 2/2 | ➖ | B10 | `LISTO` |
| [`20-ant`](#20-ant) | ✅ | ✅ Ant | ✅ 1/1 | ➖ | ✅ 1/1 | ✅ tutorial y `check.sh` | B10 | `LISTO` |
| [`21-docs`](#21-docs) | ✅ | ✅ Maven | ✅ 1/1 | ✅ 1/1 | ✅ 1/1 | ➖ | B10 | `LISTO` |
| [`22-cli-labs`](#22-cli-labs) | ✅ | ✅ Maven | ✅ víctimas | ✅ 9 | ➖ | ➖ | B5 | `LISTO` |
| [`23-legacy-jdks`](#23-legacy-jdks) | ✅ | ✅ Maven | ✅ 1/1 | ✅ 1/1 | ✅ 1/1 | ➖ | B11 | `LISTO` |
| [`24-ci`](#24-ci) | ✅ | ✅ Docker | ✅ 1/1 | ✅ 1/1 | ✅ 1/1 | ➖ | B11 | `LISTO` |
| [`25-interview`](#25-interview) | ✅ | ✅ Maven | ✅ 1/1 | ✅ 1/1 | ✅ 1/1 | ➖ | B11 | `LISTO` |
| [`26-java25`](#26-java25) | ✅ | ✅ Maven 25 | ✅ 5/5 | ✅ 5/5 | ✅ 5/5 | ➖ | B12 | `LISTO` |

## Lecciones

La producción va primero por la ruta corta ([RC](#rc-en-detalle)). Columnas: **Código** (demo + lógica),
**Pruebas**, **Ejercicios** (`Exercises.md`, de 25 a 40), **⚡** (miniproyecto Saiyajin), **Guía** (`docs/lessons/`)
y **Fase** (en qué fase nace o se completa). En `tutorials/` las columnas son los ejemplos y el `check.sh` del
tutorial. El número **#** es el global del temario. Cuando una lección avanza, las celdas llevan el conteo, como en
Kotlin: `✅ 12` pruebas, `✅ 40` ejercicios, `✅ enunciado` en el ⚡.

### tutorials

Tutoriales de herramientas del JDK.

| # | Tutorial | Ejemplos | `check.sh` | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 1 | `01-jshell` | ✅ | ✅ | ✅ 25 | ✅ enunciado | ➖ (su README) | B1 | `LISTO` |
| 2 | `02-clibuild` | ✅ | ✅ | ✅ 25 | ✅ enunciado | ➖ (su README) | B1 | `LISTO` |
| 3 | `03-decompile` | ✅ | ✅ | ✅ 25 | ✅ enunciado | ➖ (su README) | B1 | `LISTO` |
| 4 | `04-clidiagnostics` | ✅ | ✅ | ✅ 25 | ✅ enunciado | ➖ (su README) | B5 | `LISTO` |
| 5 | `05-clidebug` | ✅ | ✅ | ✅ 25 | ✅ enunciado | ➖ (su README) | B5 | `LISTO` |
| 6 | `06-climisc` | ✅ | ✅ | ✅ 25 | ✅ enunciado | ➖ (su README) | B5 | `LISTO` |

### 01-unit-testing

Pruebas unitarias desde el día uno.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 7 | `unittesting` | ✅ | ✅ 26 | ✅ 25 | ✅ enunciado | ✅ | B2 | `LISTO` |

### 02-language

Lenguaje de 8 a 25.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 8 | `basics` | ✅ | ✅ 36 | ✅ 29 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 9 | `strings` | ✅ | ✅ 36 | ✅ 30 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 10 | `oop` | ✅ | ✅ 19 | ✅ 28 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 11 | `immutability` | ✅ | ✅ 11 | ✅ 25 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 12 | `patterns` | ✅ | ✅ 19 | ✅ 25 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 13 | `generics` | ✅ | ✅ 17 | ✅ 25 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 14 | `exceptions` | ✅ | ✅ 19 | ✅ 25 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 15 | `collections` | ✅ | ✅ 24 | ✅ 26 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 16 | `functional` | ✅ | ✅ 24 | ✅ 25 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 17 | `datetime` | ✅ | ✅ 20 | ✅ 25 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 18 | `io` | ✅ | ✅ 14 | ✅ 25 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 19 | `serialization` | ✅ | ✅ 13 | ✅ 25 | ✅ enunciado | ✅ | B3 | `LISTO` |

### 03-concurrency

Concurrencia.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 20 | `jmm` | ✅ | ✅ 13 | ✅ 25 | ➡️ `locks` | ✅ | B4 | `LISTO` |
| 21 | `locks` | ✅ | ✅ 19 | ✅ 25 | ✅ enunciado | ✅ | B4 | `LISTO` |
| 22 | `concurrentcollections` | ✅ | ✅ 13 | ✅ 25 | ✅ enunciado | ✅ | B4 | `LISTO` |
| 23 | `executors` | ✅ | ✅ 16 | ✅ 25 | ✅ enunciado | ✅ | B4 | `LISTO` |
| 24 | `loom` | ✅ | ✅ 7 | ✅ 25 | ✅ enunciado | ✅ | B4 | `LISTO` |
| 25 | `concurrencyproblems` | ✅ | ✅ 11 | ✅ 25 | ✅ enunciado | ✅ | B4 | `LISTO` |
| 26 | `resilience` | ✅ | ✅ 11 | ✅ 25 | ✅ enunciado | ✅ | B4 | `LISTO` |

### 04-jvm-internals

La JVM por dentro.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 27 | `classloading` | ✅ | ✅ 11 | ✅ 25 | ✅ enunciado | ✅ | B5 | `LISTO` |
| 28 | `bytecode` | ✅ | ✅ 10 | ✅ 25 | ✅ enunciado | ✅ | B5 | `LISTO` |
| 29 | `memory` | ✅ | ✅ 15 | ✅ 25 | ✅ enunciado | ✅ | B5 | `LISTO` |
| 30 | `gc` | ✅ | ✅ 19 | ✅ 25 | ✅ enunciado | ✅ | B5 | `LISTO` |
| 31 | `jit` | ✅ | ✅ 7 | ✅ 25 | ✅ enunciado | ✅ | B5 | `LISTO` |

### 05-metaprogramming

Metaprogramación.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 32 | `reflection` | ✅ | ✅ 17 | ✅ 25 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 33 | `annotations` | ✅ | ✅ 10 | ✅ 25 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 34 | `annotationprocessing` | ✅ | ✅ 18 | ✅ 25 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 35 | `mapping` | ✅ | ✅ 14 | ✅ 25 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 36 | `codegen` | ✅ | ✅ 14 | ✅ 25 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 37 | `agents` | ✅ | ✅ 7 | ✅ 25 | ✅ enunciado | ✅ | B6 | `LISTO` |

### 06-packaging

Empaquetado: el JAR por dentro.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 38 | `jar` | ✅ | ✅ 14 | ✅ 25 | ✅ enunciado | ✅ | B6 | `LISTO` |

### 07-modules

Módulos (JPMS).

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 39 | `modules` | ✅ | ✅ 10 | ✅ 25 | ✅ enunciado | ✅ | B6 | `LISTO` |

### 08-jdk-apis

Paqueterías especiales del JDK.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 40 | `imaging` | ✅ | ✅ 22 | ✅ 25 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 41 | `sound` | ✅ | ✅ 14 | ✅ 25 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 42 | `networking` | ✅ | ✅ 20 | ✅ 25 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 43 | `security` | ✅ | ✅ 22 | ✅ 25 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 44 | `xmltext` | ✅ | ✅ 23 | ✅ 25 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 45 | `platform` | ✅ | ✅ 22 | ✅ 25 | ✅ enunciado | ✅ | B7 | `LISTO` |

### 09-sockets

Sockets: cliente-servidor frente a I/O asíncrono.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 46 | `sockets` | ✅ | ✅ 33 | ✅ 25 | ✅ enunciado | ✅ | B7 | `LISTO` |

### 10-gui

GUI de escritorio.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 47 | `awt` | ✅ | ✅ 15 | ✅ 25 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 48 | `swing` | ✅ | ✅ 15 | ✅ 25 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 49 | `javafx` | ✅ | ✅ 10 | ✅ 25 | ✅ enunciado | ✅ | B7 | `LISTO` |

### 11-web

Web desde las tripas.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 50 | `httpraw` | ✅ | ✅ 9 | ✅ 25 | ✅ enunciado | ✅ | B8 | `LISTO` |
| 51 | `servlets` | ✅ | ✅ 8 | ✅ 25 | ✅ enunciado | ✅ | B8 | `LISTO` |

### 12-data

Persistencia.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 52 | `persistence` | ✅ | ✅ 24 | ✅ 25 | ✅ enunciado | ✅ | B8 | `LISTO` |
| 53 | `dataaccess` | ✅ | ✅ 18 | ✅ 25 | ✅ enunciado | ✅ | B8 | `LISTO` |

### 13-logging

Logging.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 54 | `logging` | ✅ | ✅ 22 | ✅ 25 | ✅ enunciado | ✅ | B8 | `LISTO` |

### 14-libraries

Apache y librerías casi core.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 55 | `apache` | ✅ | ✅ 30 | ✅ 25 | ✅ enunciado | ✅ | B8 | `LISTO` |

### 15-design

Diseño: SOLID, patrones y arquitectura en core Java.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 56 | `solid` | ✅ | ✅ 23 | ✅ 25 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 57 | `gof` | ✅ | ✅ 19 | ✅ 25 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 58 | `peaa` | ✅ | ✅ 9 | ✅ 25 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 59 | `architecture` | ✅ | ✅ 10 | ✅ 25 | ✅ enunciado | ✅ | B9 | `LISTO` |

### 16-testing

Testing a fondo.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 60 | `junit` | ✅ | ✅ 47 | ✅ 25 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 61 | `mockito` | ✅ | ✅ 21 | ✅ 25 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 62 | `testingtools` | ✅ | ✅ 17 | ✅ 25 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 63 | `pitest` | ✅ | ✅ 11 | ✅ 25 | ✅ enunciado | ✅ | B9 | `LISTO` |

### 17-quality

Calidad de código.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 64 | `coverage` | ✅ | ✅ 13 | ✅ 25 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 65 | `codequality` | ✅ | ✅ 8 | ✅ 25 | ✅ enunciado | ✅ | B9 | `LISTO` |

### 18-maven

Maven.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 66 | `maven` | ✅ | ✅ 11 | ✅ 25 | ✅ enunciado | ✅ | B10 | `LISTO` |
| 67 | `mavenadvanced` | ✅ | ✅ 5 | ✅ 25 | ✅ enunciado | ✅ | B10 | `LISTO` |

### 19-gradle

Gradle.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 68 | `gradle` | ✅ | ✅ `check.sh` (20) | ✅ 25 | ✅ enunciado | ✅ | B10 | `LISTO` |
| 69 | `gradleadvanced` | ✅ | ✅ 8 (TestKit) | ✅ 25 | ✅ enunciado | ✅ | B10 | `LISTO` |

### 20-ant

Apache Ant.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 70 | `ant` | ✅ | ✅ `check.sh` (15) | ✅ 25 | ✅ enunciado | ✅ | B10 | `LISTO` |

### 21-docs

Documentación.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 71 | `javadoc` | ✅ | ✅ 8 | ✅ 25 | ✅ enunciado | ✅ | B10 | `LISTO` |

### 22-cli-labs

Labs de CLI.

Sin lecciones propias: material práctico de los tutoriales `04` a `06` y del lab de `gc` (fase B5).

| Pieza | Listo | Fase | Estado |
|---|---|---|---|
| Apps víctima (9, con `VictimsTest`; las usa `tutorials/05-clidebug`) | ✅ | B5 | `LISTO` |
| Scripts por JDK (`gc/`, `cli/`, `debug/`, `jar/`), con sus resultados en `22-cli-labs/README.md` | ✅ | B5 | `LISTO` |

### 23-legacy-jdks

Versiones y migraciones.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 72 | `versions` | ✅ | ✅ 21 | ✅ 25 | ✅ enunciado | ✅ | B11 | `LISTO` |

### 24-ci

Integración continua.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 73 | `jenkins` | ✅ | ✅ `check.sh` (13) | ✅ 25 | ✅ enunciado | ✅ | B11 | `LISTO` |

### 25-interview

Remate de entrevista.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 74 | `livecoding` | ✅ | ✅ 10 | ✅ 25 | ✅ enunciado | ✅ | B11 | `LISTO` |

### 26-java25

Radar de Java 22 a 25.

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 75 | `language25` | ✅ | ✅ 14 | ✅ 25 | ✅ enunciado | ✅ | B12 | `LISTO` |
| 76 | `apis25` | ✅ | ✅ 11 | ✅ 25 | ✅ enunciado | ✅ | B12 | `LISTO` |
| 77 | `concurrency25` | ✅ | ✅ 9 | ✅ 25 | ✅ enunciado | ✅ | B12 | `LISTO` |
| 78 | `jvm25` | ✅ | ✅ 7 | ✅ 25 | ✅ enunciado | ✅ | B12 | `LISTO` |
| 79 | `ffm` | ✅ | ✅ 7 | ✅ 25 | ✅ enunciado | ✅ | B12 | `LISTO` |

### 🐉 Jefe final

| Proyecto | Fase | Estado |
|---|---|---|
| Intérprete de bytecode: leer `.class` y ejecutar un subconjunto de instrucciones (`04` + `tutorials/03-decompile`) | B12 | `LISTO`: enunciado por hitos, stubs y 58 pruebas de contrato (`-Pboss`); la solución es del usuario |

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
- **2026-12-12** · Commit `829ddcc` con el cierre de la fase A. **B0, pasos 1 a 6:** decisiones 9 a 14 resueltas con
  el usuario y pasadas a la tabla de `docs/Decisions.md` (orden de fases confirmado, Spring fuera salvo sus tripas,
  herramientas externas en su fase). 🎯 en 17 lecciones (`basics`, `strings`, `oop`, `collections`, `exceptions`,
  `functional`, `jmm`, `locks`, `executors`, `loom`, `concurrencyproblems`, `memory`, `gc`, `clidebug`,
  `persistence`, `solid`, `gof`) con su línea **🎯 Prioritaria** en el temario y la marca en la trazabilidad; ruta
  corta de `docs/Rutas.md` rehecha con ellas (suma `functional`, `concurrencyproblems`, `solid` y `gof`; llega hasta
  B9) y "Ruta prioritaria" del README. Las 17 ⚡ que faltaban, escritas en sus entradas y en la trazabilidad, varias
  sobre el caso común. Nuevo `docs/Casos.md`: la Tienda (pedidos, pagos, inventario), con `Money`, tiempo, ids,
  entidades, flujo, invariantes, datos sintéticos y qué usa cada lección. Falta el paso 7: la revisión del temario
  con el usuario y el tag `phase-b0`.
- **2026-12-22** · Revisión de las rutas y **roadmap de producción** (propuesta, a confirmar en el paso 7 de B0).
  `docs/Rutas.md` tiene 10 rutas; nueva sección [Rutas y fases](#rutas-y-fases) con la fase en que se completa cada
  una (la 2 en B3; la 1, 5 y 7 en B9; la 6, 8 y 9 en B11; la 3, 4 y 10 en B12). Hallazgo: 12 lecciones (`08-jdk-apis`,
  `10-gui`, `apache`, `annotationprocessing`, `codegen`) solo están en la ruta completa → decisión 21 pendiente en
  `docs/Decisions.md`. Nuevo [roadmap](#roadmap-de-producción): hitos H0–H7 con compuerta y tag, cadencia de una
  lección por tanda con su orden de trabajo, tandas de B3 en el orden de la ruta 2, y "B1 en detalle" y "B2 en
  detalle" (con la revisión del piloto como compuerta del formato). Dos riesgos nuevos (deriva de la sincronía,
  `jpackage` en macOS). Inconsistencias corregidas: JMH se fija en B2 y no en B3 (`docs/Versions.md`), la fila de B2
  ya no menciona "el autoboxing de `basics`", la ruta 4 sin la marca **(B1)** de `03-decompile` y las medidas de
  ruta que no estaban en la tabla de `docs/Rutas.md`.
- **2026-12-22** · **B0 cerrado** (paso 7): el usuario acepta el temario y el roadmap y decide producir **la ruta corta
  primero** (decisión 22, nueva tabla [RC en detalle](#rc-en-detalle) con sus 18 entradas en orden de dependencias).
  La decisión 21 queda pendiente: no toca la ruta corta. Commit de B0 y tag `phase-b0`.
- **2026-12-22** · **RC 1 · `strings` lista** (piloto de la ruta corta): `StringPool`, `Concatenation`,
  `ModernStringApi`, `Regexes`, `UnicodeText` y `Main`; `StringsTest` con 36 pruebas en verde, sin warnings de
  `-Xlint:all`; `Exercises.md` con 30 ejercicios (9 🟢, 12 🟡, 7 🟠, 2 🔴; 6 🎯, 7 🎤) y el ⚡ del pool de interning;
  guía `docs/lessons/02-language/02-strings.md` (11 apartados, enlaces comprobados). Medido antes de escribirlo: el
  plegado de constantes (que jshell no hace con `final` de nivel superior) y el ReDoS en JDK 21 (`(a+)+$` ya no
  explota; `(a+){1,100}$` con `find()` sí, unos 600 ms con n = 24). Sincronía: temario, trazabilidad, README (tabla,
  ruta prioritaria, 111 pruebas), índice de guías, `docs/Rutas.md` (sin la marca de `strings`; ruta 1 en 🟡).
- **2026-12-22** · **RC 2 · `tutorials/01-jshell` listo**: `README.md` en 8 apartados (snippets, comandos,
  retroalimentación, el curso desde jshell, `.jsh`, API de JShell, source launcher y shebang) con chuleta y trampas;
  ejemplos (`EvalDemo`, `Sum`, `sku` con shebang, dos `.jsh` y `course.jsh`); `Exercises.md` con 25 ejercicios (2 🎯,
  3 🎤) y el ⚡ del REPL del curso; `check.sh` con 38 comprobaciones en verde (las de 22 y 25 con la JDK 25). Medido:
  un `.jsh` no recibe la entrada estándar (`total = 0`), las dos JVM (`-R` frente a `-J`), y que `-q` y `--feedback`
  se excluyen.
- **2026-12-22** · **RC 3 · `basics` lista**: `Integers`, `Floats`, `Decimals`, `Money` (el de `docs/Casos.md`,
  con escala fija y `allocate` sin perder centavos) y `Boxing`; `BasicsTest` con 36 pruebas; `Exercises.md` con 29
  ejercicios (6 🎯, 6 🎤) y el ⚡ de la calculadora con `BigDecimal`; guía `01-basics.md` (9 apartados, 12 enlaces
  comprobados). Medido: el cast escondido de `+=` que avisa `-Xlint:lossy-conversions` (suprimido a propósito), y
  Poisson ingenuo (`NaN`) frente a logarítmico (`0.0126`) con λ = k = 1000. 147 pruebas en verde con JDK 21.
- **2026-12-22** · **RC 4 · `oop` lista**: `InitOrder`, `Nesting`, `Defaults`, `Points` y `Shop` (ids tipados,
  `Order.place`, estados con transiciones, medios de pago sellados); `OopTest` con 19 pruebas; `Exercises.md` con 28
  ejercicios (6 🎯, 6 🎤) y el ⚡ del evaluador de expresiones, escrito aquí porque `patterns` (que lo comparte) no es
  de la ruta corta: `patterns` remitirá a él; guía `03-oop.md` (10 apartados, 13 enlaces). Medido: desde javac 18 una
  clase interna que no usa la externa no tiene `this$0` (con `--release 17`, sí: JDK-8271623). 166 pruebas.
- **2026-12-22** · **RC 5 · `exceptions` lista**: `TrackedResource`, `Resources`, `FinallyTraps`, `Rethrow`,
  `ShopErrors` (jerarquía de la Tienda y traducción de `SQLException` a errores de dominio), `CheapExceptions` y
  `HelpfulNpe`; `ExceptionsTest` con 19 pruebas; `Exercises.md` con 25 ejercicios (6 🎯, 6 🎤) y el ⚡ de
  `Result` y el registro de fallos; guía `07-exceptions.md` (7 apartados, 9 enlaces). Medido: los mensajes exactos
  de los helpful NPE con y sin `-g`, y `-Xlint:try` y `-Xlint:finally` (suprimidos donde son el ejemplo). 185 pruebas.
- **2026-12-22** · **RC 6 · `collections` lista**: `HashMapInternals` (las cuentas de `HashMap` replicadas sin
  abrir sus campos, colisiones con `"Aa"`/`"BB"`), `LruCache`, `ShopQueries` (`merge`, top-k con heap, bandas con
  `TreeMap`), `Ordering` y `FailFast`; `CollectionsTest` con 24 pruebas (incluida una de 20,000 llaves en un mismo
  cubo en menos de 2 s); `Exercises.md` con 26 ejercicios (6 🎯, 6 🎤) y el ⚡ del `HashMap` con treeify; guía
  `08-collections.md` (11 apartados, 10 enlaces). Medido: el penúltimo elemento que se quita en un for-each sin CME.
  209 pruebas.
- **2026-12-22** · **RC 7 · `functional` lista** (con ella, el paso 2 de la ruta corta: las seis lecciones de
  lenguaje): `Lambdas`, `Optionals`, `StreamMechanics`, `ShopStreams` y `ParallelStreams`; `FunctionalTest` con 24
  pruebas; `Exercises.md` con 25 ejercicios (6 🎯, 6 🎤) y el ⚡ de operaciones intermedias propias, que en Java 21 se
  hace con `Spliterator` (los Gatherers llegaron en 24) y se porta a `Gatherer` en `26-java25`; guía
  `09-functional.md` (10 apartados, 11 enlaces). Medido: `count()` con fuente `SIZED` no ejecuta el `peek`, y
  `List.of(...).spliterator()` no declara `IMMUTABLE`. 233 pruebas.
- **2026-12-22** · **RC 8 · `jmm` lista**: `ConcurrencyHarness` (pistoletazo con `CountDownLatch`, plazos,
  excepciones de hilos, vigilante de deadlocks; lo reusa `locks`), `Counters` (el contador en cinco versiones),
  `HappensBefore`, `SafePublication` y `VarHandles`; `JmmTest` con 13 pruebas, estables en tres corridas seguidas
  (las de carreras repiten hasta ver la suma perdida); `Exercises.md` con 25 ejercicios (6 🎯, 6 🎤; el ⚡ de jcstress
  es compartido y su enunciado va en `locks`); guía `03-concurrency/01-jmm.md` (9 apartados, 11 enlaces). 246 pruebas.
- **2026-12-22** · **RC 9 · `locks` lista**: `StockReservations` (sin sobreventa con 64 hilos), `BoundedBuffer`,
  `ReadWriteTraps` (la subida que se interbloquea, `StampedLock` optimista), `Synchronizers`, `CasTraps` (ABA y la
  función de `updateAndGet` que se repite) y `Deadlocks` (provocado, detectado con `ThreadMXBean` y deshecho con
  `lockInterruptibly`); `LocksTest` con 19 pruebas, estables en tres corridas; `Exercises.md` con 25 ejercicios (6 🎯,
  6 🎤) y el ⚡ de jcstress que cierra `jmm` y `locks`; guía `02-locks.md` (8 apartados, 11 enlaces). 265 pruebas.
- **2026-12-22** · **RC 10 · `executors` lista**: `PoolGrowth` (el orden real de crecimiento, verificado paso a
  paso: core → cola → max → rechazo), `Pools` (`submit` que esconde, inanición por subtareas que `ThreadMXBean` no
  ve, la tarea periódica que muere, apagado ordenado), `Futures` y `Sizing`; `ExecutorsTest` con 16 pruebas, estables
  en tres corridas; `Exercises.md` con 25 ejercicios (6 🎯, 6 🎤) y el ⚡ del pool con work stealing; guía
  `04-executors.md` (10 apartados, 8 enlaces). 281 pruebas.
- **2026-12-22** · **RC 11 · `loom` lista**: `VirtualThreads`, `Pinning` y `ConcurrencyLimit`; `LoomTest` con 7
  pruebas, estables en tres corridas; `Exercises.md` con 25 ejercicios (6 🎯, 6 🎤) y el ⚡ del servidor de chat;
  guía `05-loom.md` (9 apartados, 7 enlaces). Medido en esta máquina (8 núcleos): 10,000 tareas de 100 ms en 139 ms
  con hilos virtuales; pinning con `synchronized` + `sleep` en 598 ms frente a 24 ms con `ReentrantLock`; 1,000
  llamadas simultáneas sin semáforo. 288 pruebas.
- **2026-12-22** · **RC 12 · `concurrencyproblems` lista** (con ella, el paso 3 de la ruta corta: las cinco
  lecciones de concurrencia): `CheckThenAct`, `SingleFlightCache`, `TokenBucket`, `DiningPhilosophers`, `Outbox`
  (el evento publicado antes de un commit que falla, y el relevo al menos una vez) e `IdempotentPayments` (cobro
  doble con réplicas y `tryClaim`); `ConcurrencyProblemsTest` con 11 pruebas, estables en tres corridas tras agrandar
  la ventana de carrera a 1 ms (con `onSpinWait` el duplicado no aparecía); `Exercises.md` con 25 ejercicios (6 🎯,
  6 🎤) y el ⚡ de los ascensores; guía `06-concurrencyproblems.md` (10 apartados, 10 enlaces). 299 pruebas.
- **2026-12-23** · RC 13: lección `memory` (`ObjectSizes` con JOL 0.17, `MemoryAreas`, `References`, `Leaks`, `HeapHog` en JVM hija; 15 pruebas; 25 ejercicios + ⚡ parser HPROF; guía). JOL fijada en `docs/Versions.md`.
- **2026-12-23** · RC 14: lección `gc` (`GcKind`, `GcLog` para logs de 8 y de 21, `ChildJvm`, `Jdks`, `GarbageWorkload`, `FlagMigration`; 19 pruebas con JVMs hijas, estables en tres corridas; 25 ejercicios + ⚡ Olimpiadas GC; guía).
- **2026-12-23** · RC 15: tutorial `05-clidebug` (README con 12 apartados, `check.sh` con 34 comprobaciones, 25 ejercicios + ⚡ Forense JVM) y las apps víctima de `22-cli-labs` (`BuggyCheckout`, `Deadlock`, `Contention`, `CpuHog`, `HeapLeak`, `MetaspaceLeak`, `DirectLeak`, `FdLeak`, `PinnedVirtualThreads`; `VictimsTest` con 9 pruebas, estables en tres corridas).
- **2026-12-23** · RC 16: lección `persistence` (JDBC a mano, `IsolationAnomalies`, `StockLocking`, entidades JPA, `Jpa` sin `persistence.xml`, `SqlCounter`, N+1, `TxManager`/`TxProxy` como `@Transactional` casero; 24 pruebas; 25 ejercicios + ⚡ bugs del `OrderService`; guía). H2 2.6.260 e Hibernate ORM 7.4.18.Final fijadas en `docs/Versions.md`.
- **2026-12-23** · RC 17: lección `solid` (`LegacyOrderService` con seams y pruebas de caracterización, `Pricing` sellado, `OrderPlacement`, `ShopWiring`, `Shapes`, `Warehouse`, `Demeter`; 23 pruebas; 25 ejercicios + ⚡ rescate de legado parte 1; guía).
- **2026-12-23** · RC 18: lección `gof` (`Creational`, `Structural`, `Behavioral` con la Tienda y los patrones del JDK; 19 pruebas; 25 ejercicios + ⚡ rescate de legado parte 2; guía). **Ruta corta completa: 18 de 18.**
- **2026-12-23** · Cierre de RC: `./mvnw verify` en verde con JDK 21 (408 pruebas) y con JDK 25. Con JDK 25, tres pruebas dependen ahora de la versión: `LoomTest` y `VictimsTest` comprueban que el pinning desapareció (JEP 491) y `GcTest` espera los beans de ZGC generacional (por defecto desde 23). `check.sh` de `01-jshell` (38) y `05-clidebug` (34) en verde. Siguiente paso: la revisión del piloto con el usuario.
- **2026-12-23** · Tag `rc-ruta-corta`. Decisión 23: producción por rutas de la más corta a la más larga (9, 3, 2, 8, 7, 5, 6, 4, 10), con el plan en [Producción por rutas](#producción-por-rutas). Empieza la ruta 9 con `livecoding`.
- **2026-12-23** · Ruta 9 · Entrevista completa: lección `livecoding` (`Check`, `FastInput`, `TextMetrics`, `TopK`, `SlidingWindow`, `BigFile`, `DeepRecursion`; 10 pruebas; 25 retos cronometrados + ⚡ cinco simulacros; guía). Tag `ruta-9`.
- **2026-12-23** · Ruta 3: lección `unittesting` (`Money`, `Cart`, `Discounts`, `ExerciseStub`; 26 pruebas; 25 ejercicios + ⚡ romanos con TDD; guía). B2 queda con todas sus lecciones; falta solo la revisión del piloto para cerrarla.
- **2026-12-23** · Ruta 3: lección `immutability` (`FakeImmutable`, `Order`, `Views`, `ThisEscape`, `ValueBased`; 11 pruebas; 25 ejercicios + ⚡; guía).
- **2026-12-23** · Ruta 3: lección `patterns` (`Switches`, `Payments`, `Orders`, `Expr`; 19 pruebas, con javac en memoria para lo que no compila; 25 ejercicios + ⚡ parte 2 del evaluador; guía).
- **2026-12-23** · Ruta 3: lección `generics` (`Erasure`, `Variance`, `HeapPollution`, `TypeTokens`, `Bounds`; 17 pruebas; 25 ejercicios + ⚡ contenedor tipado; guía). El bloque común de lenguaje queda completo.
- **2026-12-23** · Ruta 3: lección `concurrentcollections` (`WordCounts`, `ComputeTraps`, `Iteration`, `Queues`; 13 pruebas, estables en tres corridas; 25 ejercicios + ⚡ inventario concurrente; guía).
- **2026-12-23** · Ruta 3: lección `resilience` (`Timeouts` con un proveedor mudo, `Retry`, `CircuitBreaker`, `Bulkheads`, `StaleCache`; 11 pruebas; 25 ejercicios + ⚡ mini Resilience4j; guía). `03-concurrency` completa: B4 cerrada, tag `phase-b4`.
- **2026-12-23** · Ruta 3: lección `sockets` (cuatro módulos: `Frames`/`FrameDecoder`, los seis modelos de servidor, `EchoClient`, `LoadGenerator`; 33 pruebas, estables en tres corridas; 25 ejercicios + ⚡ chat en los seis modelos; guía).
- **2026-12-23** · Ruta 3 · Concurrencia completa: lección `concurrency25` (`RequestContext` con scoped values, `StructuredCheckout`, `PinningGone`; 9 pruebas con JDK 25; 25 ejercicios + ⚡; guía). Tag `ruta-3`.
- **2026-12-23** · Ruta 2: tutorial `02-clibuild` (README con 9 apartados, ejemplos de una tienda en dos módulos, `check.sh` con 23 comprobaciones, 25 ejercicios + ⚡ construir sin Maven).
- **2026-12-23** · Ruta 2: tutorial `03-decompile` (README con 6 apartados, `Constructs.java` con diez construcciones, `check.sh` con 20 comprobaciones, 25 ejercicios + ⚡ catálogo; Vineflower 1.12.0 y CFR 0.152 fijados). B1 completa: tag `phase-b1`.
- **2026-12-23** · Ruta 2: lección `datetime` (`TimeTypes`, `Dst`, `Formats`, `Shipping` con `Clock`, `Legacy`; 20 pruebas; 25 ejercicios + ⚡ calendario de entregas; guía).
- **2026-12-23** · Ruta 2: lección `io` (`Encodings`, `Buffers`, `Paths2`, `StreamsApi`, `Watching`; 14 pruebas; 25 ejercicios + ⚡ tail -f y grep; guía).
- **2026-12-23** · Ruta 2: lección `serialization` (`Streams` con flujos forjados, `Order`, `Ranges`, `Singletons`, `DangerousReadObject`; 13 pruebas; 25 ejercicios + ⚡ explotar y blindar; guía). `02-language` completa: B3 cerrada, tag `phase-b3`.
- **2026-12-23** · Ruta 2: lección `language25` (`Unnamed`, `FlexibleConstructors`, `PrimitivePatterns`, `ModuleImports` y tres ejemplos de línea de comandos; 14 pruebas con JDK 25; 25 ejercicios + ⚡ parte 1; guía).
- **2026-12-23** · Ruta 2 · Lenguaje completa: lección `apis25` (`GatherersDemo`, `ClassFiles`, `Stable`, `Crypto25`; 11 pruebas con JDK 25; 25 ejercicios + ⚡ parte 2; guía). Tag `ruta-2`.
- **2026-12-23** · Ruta 8: lección `modules` (`module-info` en `api`, `impl` y `app`, `PaymentProvider` por `ServiceLoader`, paquete interno; 10 pruebas en JVMs aparte; 25 ejercicios + ⚡ tienda modularizada; guía).
- **2026-12-23** · Ruta 8: lección `servlets` (`EmbeddedTomcat`, `ShopInitializer`, `ShopServlets`, `ShopFilters`; 8 pruebas sobre Tomcat 11.0.30; 25 ejercicios + ⚡ mini servlet container; guía). Tomcat fijado en `docs/Versions.md`.
- **2026-12-23** · Ruta 8: lección `junit` (JUnit 3 y 4 con Vintage, la misma suite migrada a Jupiter, `LauncherTest`, extensiones `TimingExtension`, `InventoryExtension` y `KnownBugExtension`; 47 pruebas; 25 ejercicios + ⚡; guía). JUnit 4.13.2 fijado en `docs/Versions.md`.
- **2026-12-23** · Ruta 8: lección `ant` (`20-ant/build.xml` con 8 targets, tutorial README, `check.sh` con 15 comprobaciones, 25 ejercicios + ⚡ migrar Ant + Ivy; guía). Ant 1.10.18 instalado con SDKMAN y fijado en `docs/Versions.md` y `CLAUDE.md`.
- **2026-12-23** · Ruta 8 · Legacy completa: lección `versions` (`Probes` con seis rupturas, `Migration` que los corre en las cinco LTS, `jdeps` y `jdeprscan`, `Releases`; 21 pruebas; 25 ejercicios + ⚡ migrar una app de 8 a 21; guía). Tag `ruta-8`.
- **2026-12-23** · Ruta 7: lección `peaa` (`TransactionScript`, `ProductGateway`, `ActiveProduct`, `ProductMapper` con Identity Map, `UnitOfWork`, `LazyLines`, `Money`, `Customers`; 9 pruebas sobre H2; 25 ejercicios + ⚡ mini ORM; guía). H2 agregado a `15-design` con la versión de `12-data`.
- **2026-12-23** · Ruta 7: lección `architecture` (dominio con agregado y eventos, `PlaceOrder`, adaptadores de memoria, JDBC, HTTP y CLI, `EventSourcedCart`; 10 pruebas con regla de dependencias por imports; 25 ejercicios + ⚡ hexagonal + DDD; guía). `15-design` completa.
- **2026-12-23** · Ruta 7: lección `mockito` (`Checkout`, dobles a mano en `Doubles`, `Recorder` con `Proxy`; 21 pruebas con la API, el mal uso, inline, `MockedStatic`, `MockedConstruction` y el aviso de JEP 451 en una JVM hija; 25 ejercicios + ⚡ mini Mockito; guía). Mockito 5.25.0 fijado y cargado como `-javaagent` en Surefire.
- **2026-12-23** · Ruta 7: lección `testingtools` (`Split`, `ExchangeRates`, `StockTable`, `Mailer`; 17 pruebas con jqwik, WireMock, Testcontainers sobre PostgreSQL 17, Awaitility, ArchUnit y AssertJ; 25 ejercicios + ⚡ suite completa del `OrderService`; guía). Seis librerías de prueba fijadas en `junit-modern`.
- **2026-12-23** · Ruta 7: lección `pitest` (`ShippingRules`, una suite débil con 100 % de líneas y otra buena; `PitestTest` corre PIT con la API de `pitest-entry`; 11 pruebas; tres mutantes equivalentes documentados; 25 ejercicios + ⚡; guía). PIT 1.31.1 fijado; `16-testing` completa.
- **2026-12-23** · Ruta 7: lección `coverage` (`Discounts` con ramas y bytecode generado; `CoverageLab` instrumenta y analiza con la API de JaCoCo; 13 pruebas sobre sondas en condy, contadores, filtros y el `.exec`; 25 ejercicios + ⚡; guía). JaCoCo 0.8.16 en `17-quality` con `check` del 90 % de ramas.
- **2026-12-23** · Ruta 7 · Diseño completa: lección `codequality` (`Prices` limpio y `@NullMarked`; `Smelly.java` pasado por Checkstyle, PMD, Error Prone con NullAway y SpotBugs, con la regla `new BigDecimal(double)` en las cuatro; CPD; 8 pruebas; 25 ejercicios + ⚡; guía). Las cinco herramientas en el build de `17-quality`; `.mvn/maven.config` calla el repositorio vencido de `jvnet-parent`. Fase B9 completa. Tags `ruta-7` y `phase-b9`.
- **2026-12-23** · Ruta 5: lección `reflection` (`Inspector`, `Generics` con super type token, `Handles`, `Transactions` con el `@Transactional` casero: commit al salir, rollback por tipo, autoinvocación; 17 pruebas; 25 ejercicios + ⚡ mini DI; guía).
- **2026-12-23** · Ruta 5: lección `annotations` (`Markers` con una anotación por concepto, `Validation` al estilo Jakarta; 10 pruebas, con la retención leída del bytecode y un `@Target` mal puesto compilado en memoria; 25 ejercicios + ⚡; guía).
- **2026-12-23** · Ruta 5: lección `mapping` (entidad, valor y `@Data` con Lombok; `ProductMapper` de MapStruct con su error de compilación por campo sin mapear; ModelMapper que copia centavos como pesos; Jackson `convertValue`; 14 pruebas; 25 ejercicios + ⚡; guía). Lombok, MapStruct, ModelMapper y Jackson 3 fijados.
- **2026-12-23** · Ruta 5: lección `httpraw` (`HttpParser` y `HttpResponse` a mano, `RawServer` sobre `ServerSocket` con keep-alive y executor intercambiable, `JdkServers` con `HttpServer` y `SimpleFileServer`; 9 pruebas, con 100 peticiones lentas en pool frente a hilos virtuales; 25 ejercicios + ⚡ mini servlet container; guía). `11-web` completa.
- **2026-12-23** · Ruta 5: lección `dataaccess` (`Catalog` con JDBC, JDBI, MyBatis y jOOQ, el SQL de cada uno anotado por un `DataSource` proxy; HikariCP y Flyway con dos migraciones; 18 pruebas; 25 ejercicios + ⚡; guía). `12-data` completa. Al revisar sin `-q` aparecieron avisos de compilación que `-q` escondía: arreglados en `generics` (`HeapPollution`), `victims` (`VictimsTest`), `persistence` (`SqlCounter`) y `mapping`; la regla quedó en `CLAUDE.md`.
- **2026-12-23** · Ruta 5 · Backend completa: lección `logging` (cuatro módulos: `jul`, `logback`, `log4j2` y `conflicts` con classpaths rotos en JVMs hijas; 22 pruebas; 25 ejercicios + ⚡ fachada propia; guía). SLF4J, Logback, Log4j 2 y Commons Logging fijados. Con JDK 25 y sin `-q` aparecieron los avisos de preview de `26-java25` (ahora `-Xlint:-preview`) y un `this-escape` intencional en `language25`. Tag `ruta-5`.
- **2026-12-23** · Ruta 6: lección `jar` (`ZipReader` lee el central directory sin `java.util.zip`, `Jars` escribe JARs reproducibles, `SafeUnzip`; 14 pruebas con JVMs hijas para `-jar` frente a `-cp`, duplicados y el shebang; 25 ejercicios + ⚡ inspector de JARs; guía). `06-packaging` completa.
- **2026-12-23** · Ruta 6: lección `maven` (`MavenRunner` corre el Maven del wrapper con repositorio temporal y el `~/.m2` como mirror, `FakeRepo` y `Poms`; 11 pruebas sin red; 25 ejercicios + ⚡; guía).
- **2026-12-23** · Ruta 6: lección `mavenadvanced` (`18-maven/extensions` con `stamp-maven-plugin` y `guard-extension`, en el agregador antes de `18-maven`; `Consumer`; 5 pruebas que instalan los dos en un repo temporal y los usan; 25 ejercicios + ⚡; guía). `18-maven` completa.
- **2026-12-23** · Ruta 6: lección `gradle` (`mirror` multiproyecto en DSL de Kotlin con catálogo, `api`/`implementation`, conflicto de SLF4J y `strictly`, y el espejo de `unittesting` que compara pruebas con Maven; `groovy` en DSL de Groovy; `check.sh` con 20 comprobaciones; 25 ejercicios + ⚡; guía).
- **2026-12-23** · Ruta 6: lección `gradleadvanced` (`19-gradle/extensions` con un plugin binario en Java: `ChecksumExtension`, `ChecksumTask` incremental y cacheable, `ChecksumPlugin`; 8 pruebas con TestKit; 25 ejercicios + ⚡; guía). `19-gradle` completa.
- **2026-12-23** · Ruta 6: lección `javadoc` (`Catalog` y `Price` documentados con todas las etiquetas y dos `{@snippet}`, `JavaVersionTaglet`, `CoverageDoclet`; 8 pruebas con javadoc en el mismo proceso; 25 ejercicios + ⚡; guía). Fase B10 completa (`18-maven`, `19-gradle`, `20-ant`, `21-docs`). Tag `phase-b10`.
- **2026-12-23** · Ruta 6 · Build completa: lección `jenkins` (`24-ci/jenkins` con imagen fija, plugins fijados, JCasC y Job DSL; `24-ci/Jenkinsfile` declarativo; `check.sh` con 13 comprobaciones que levantan el Jenkins, validan el Jenkinsfile y corren el pipeline sobre este repo; 25 ejercicios + ⚡; guía). Fase B11 completa. Tags `ruta-6` y `phase-b11`.
- **2026-12-23** · Ruta 4: lección `classloading` (`InitOrder` con los usos activos, `Loaders` con `ChildFirst`; 11 pruebas con plugins compilados en el momento: clases distintas con el mismo nombre, hot reload, una fuga de classloader, `ServiceLoader`, clases ocultas y AppCDS en una JVM hija; 25 ejercicios + ⚡; guía).
- **2026-12-23** · Ruta 4: lección `bytecode` (`ClassFileReader` a mano, `Samples` mirado con `javap` en el mismo proceso, `Generated` con ASM para generar, romper y transformar; 10 pruebas; 25 ejercicios + ⚡ ofuscador; guía). ASM 9.11.1 fijado.
- **2026-12-23** · Ruta 4: lección `jit` (`JitLab` con cinco cargas; 7 pruebas en JVMs hijas que leen `PrintCompilation` y `PrintInlining`: niveles, OSR, desoptimización, inlining, intrínsecos y escape analysis en bytes, en JDK 21 y 25; 25 ejercicios + ⚡; guía). `04-jvm-internals` completa.
- **2026-12-23** · Ruta 4: tutorial `04-clidiagnostics` (README con nueve secciones sobre `jcmd`, `jinfo`, `jstat`, histogramas y dumps, NMT, JFR con `jfr view`, hilos en JSON, JMX y `jhsdb`; `check.sh` con 24 comprobaciones contra `HeapLeak` y `Deadlock`; 25 ejercicios + ⚡ tablero en la terminal).
- **2026-12-23** · Ruta 4: tutorial `06-climisc` (`keytool` con SAN, `jarsigner` y un JAR alterado que no pasa, `jwebserver`, `serialver`, módulos y `jimage`, y el cementerio comparado con la JDK 8; `check.sh` con 19 comprobaciones; 25 ejercicios + ⚡). Los seis tutoriales listos. Fase B5 completa. Tag `phase-b5`.
- **2026-12-23** · Ruta 4: lección `agents` (`CountingAgent` con `premain` y `agentmain`, `CountingTransformer` con ASM, `ShopApp` con cuatro modos; 7 pruebas en JVMs hijas: premain, `getObjectSize`, manifiesto inválido, Attach API con el aviso de JEP 451 y sin él, redefinición en caliente; 25 ejercicios + ⚡; guía).
- **2026-12-23** · Ruta 4: lección `jvm25` (`ObjectSizes`, `AotDemo`, `UnsafeMemory`; 7 pruebas con JDK 25 en JVMs hijas: compact headers, caché AOT, GC, JFR method-timing, `Unsafe` y SecurityManager; 25 ejercicios + ⚡; guía).
- **2026-12-23** · Ruta 4 · JVM completa: lección `ffm` (`OffHeap` con arenas, segmentos y el struct `point`; `Libc` con `strlen` y `qsort` con upcall; 7 pruebas con JDK 25; 25 ejercicios + ⚡ binding a sqlite3 o zlib; guía). Con JDK 25, `26-java25` suma 53 pruebas. Tag `ruta-4`.
- **2026-12-23** · Revisión de documentos y **decisión 21 resuelta**: ruta 11 · El JDK a fondo (`08-jdk-apis`, `10-gui`, `apache`) y paso opcional de la ruta 5 (`annotationprocessing`, `codegen`). Corregidos los pasos ya hechos de B1 y B2, el estado de B6 y B12, la infraestructura (tags, Ant) y las marcas (B5), (B10) y (B11) de la ruta 10.
- **2026-12-23** · Ruta 5, paso opcional: lección `annotationprocessing` (`BuilderProcessor` para records y `ServiceProcessor` al estilo AutoService, `MemoryCompilation` para probarlos; `processor-usage` los usa; 18 pruebas: rondas, errores con su línea, `MirroredTypeException`, límites del `Filer`; 25 ejercicios + ⚡; guía). La guía de `mapping` pasa de `03` a `04`, su orden en el temario.
- **2026-12-23** · Ruta 5, paso opcional completo: lección `codegen` (`SourceGenerators` con cuatro formas de emitir un record, `RuntimeCompiler`, `BytecodeRules` con ByteBuddy, `MoneyPlugin` de javac; 14 pruebas; 25 ejercicios + ⚡; guía). JavaPoet, ByteBuddy, FreeMarker y Velocity fijados. Fase B6 completa. Tag `phase-b6`.
- **2026-12-23** · JDK base: Zulu 21.0.8 → **21.0.12** en `.sdkmanrc` y los documentos (la 21.0.8 ya no estaba instalada y `sdk env` la pedía). El curso ya se verificaba con 21.0.12.
- **2026-12-23** · Ruta 11: lección `apache` (`Texts`, `Catalog`, `Archives`, `ReportOptions`, `TerminalPool`, `Documents` y `SearchIndex`; 30 pruebas, con Text4Shell, la cadena de gadgets de 2015, fugas en tres pools, un tar que intenta salirse y el `SpanishAnalyzer` que separa «café» de «cafés»; 25 ejercicios + ⚡; guía). Commons, HttpClient 5, POI, PDFBox, Tika, Lucene y Guava fijados; el conflicto de SLF4J, resuelto en `dependencyManagement`. Fase B8 completa. Tag `phase-b8`.
- **2026-12-23** · Ruta 11: lección `security` (`Digests`, `Passwords`, `AesGcm`, `PublicKeys` y `KeyVault`; 22 pruebas: ECB que enseña patrones, CBC alterado sin la clave, el IV repetido en GCM, un `Random` adivinado con dos valores, PKCS12 frente a JKS y JAAS; 25 ejercicios + ⚡; guía). Abre B7. Decisiones con el usuario para el cierre: pruebas que abren ventanas en un profile aparte, scripts de `22-cli-labs` al final y el 🐉 como hitos con stubs y pruebas de contrato, sin solución.
- **2026-12-23** · Ruta 11: lección `networking` (`Addresses`, `StockBeacon`, `PriceClient`, `EchoWebSocket`, `Tls` y `LocalChannel`; 20 pruebas sin internet: SSRF disfrazado, datagramas cortados, multicast, el 404 en los dos clientes, HTTP/2 rechazado, un proxy que resuelve el nombre, un saludo TLS en memoria y el `SSLSocket` que no comprueba el host; 25 ejercicios + ⚡; guía).
- **2026-12-23** · Ruta 11: lección `xmltext` (`CatalogXml` con los tres parsers, `ParserLab`, `SafeXml`, `CatalogTools` con XSD, XPath y XSLT, `Invoices` en tres idiomas y `Unicode`; 23 pruebas: XXE contra las fábricas por defecto, DOM sin memoria donde SAX y StAX terminan, el apóstrofo de `MessageFormat`, un emoji de 11 `char` y charsets equivocados; 25 ejercicios + ⚡; guía). Medido: el formato compacto de `es-MX` se queda en miles (`2000 k`) en 21 y 25.
- **2026-12-23** · Ruta 11: lección `platform` (`JdkModules`, `ShopMonitor` con su MXBean, `JmxLink`, `Commands` y `RemotePrices`; 22 pruebas: JMX remoto con contraseña y notificaciones, una tubería llena, nietos que sobreviven al hijo, simulación en paralelo reproducible, RMI que copia argumentos y los módulos removidos en 11; 25 ejercicios + ⚡; guía).
- **2026-12-23** · Ruta 11: lección `imaging` (`Filters`, `ProductCard`, `ImageFiles`, `AsciiArt` y `PpmReaderSpi`; 22 pruebas sin pantalla: el marco negro de `ConvolveOp`, un JPEG con transparencia que no se escribe y no avisa, 25 megapíxeles en menos de 10 KB y un formato nuevo por SPI; 25 ejercicios + ⚡; guía). `08-jdk-apis` corre sus pruebas con `java.awt.headless=true`. Corregida en el README la columna 🎯 de `apache` y `platform`, que tenía ítems de Effective Java.
- **2026-12-23** · Ruta 11: lección `sound` (`Waves`, `WavFiles`, `Melody` y `Speaker`; 14 pruebas sin tarjeta de sonido, que miden frecuencias en lugar de oírlas: Nyquist, armónicos, 8 bits, un WAV byte a byte y MIDI que ocupa mil veces menos; 25 ejercicios + ⚡; guía). `08-jdk-apis` completa.
- **2026-12-23** · Ruta 11: lección `awt` (`TaskViewerAwt`, `ColumnsLayout`, `SlowEvents`, `ActiveCanvas` y `Receipt`; 15 pruebas sin ventanas y 2 con ventanas; 25 ejercicios + ⚡; guía). `10-gui` estrena el profile `windows`: `verify` corre sin pantalla y las pruebas con `@Tag("window")` van aparte. OpenJFX 21.0.13.1 fijado. El paquete `taskviewer` tiene los datos comunes del visor de tareas.
- **2026-12-23** · Ruta 11: lección `swing` (`TaskViewerSwing`, `TaskTableModel`, `LoadWorker`, `EdtGuard` y `SkuFilter`; 15 pruebas sin ventanas y 1 con ventana: índices de vista y de modelo, un millón de filas que pintan veinte, errores callados de `SwingWorker`, accesos fuera del EDT y vistas retenidas por su modelo; 25 ejercicios + ⚡; guía).
- **2026-12-23** · Ruta 11: lección `javafx` (`TaskViewerModel`, `TaskViewerController` con FXML y CSS, `LoadTask` y `StockBadge`; 10 pruebas sin arrancar JavaFX y 6 con ventanas; probada con un JDK que trae JavaFX y con otro que no; 25 ejercicios + ⚡; guía). **Cierra B7** (tag `phase-b7`) **y la ruta 11** (tag `ruta-11`).
- **2026-12-23** · **🐉 Jefe final** en `04-jvm-internals` (paquete `interpreter`): enunciado en nueve hitos, stubs (`ClassFile.parse`, `Interpreter`), ocho clases invitadas y 58 pruebas de contrato con `@Tag("boss")` y el profile `boss`. El contrato se comprobó con una solución temporal que no está en el repo (58 de 58). Scripts de `22-cli-labs` (`gc`, `cli`, `debug`, `jar`) que comparan las cinco JDK, con sus resultados: el *pacing* de Shenandoah, ZGC ausente en la 11 de macOS, y qué clase elige un JAR multi-release. **Cierra B12** (tag `phase-b12`) **y la ruta 10** (tag `ruta-10`).
- **2026-12-23** · Verificación final: `./mvnw verify` con JDK 21 (1,158 pruebas) y con JDK 25 (1,211), más los `check.sh` de los seis tutoriales, `19-gradle`, `20-ant` y `24-ci`. La JDK 25 encontró una prueba de `xmltext` atada a la 21: el límite de expansión de entidades bajó de 64,000 a 2,500; corregidas la prueba y su guía.
- **2026-12-24** · Validación final: builds completos en limpio con JDK 21 y 25, pruebas con ventanas y los nueve `check.sh`, todo en
  verde; corregidos 14 enlaces de `Exercises.md` a su guía. Creadas las 17 run configurations de `.run/`, probadas desde la terminal con
  su misma JDK, flags y argumentos.
