# Temario: Java Champion Review

Qué enseña el curso, lección por lección: el **concepto y su mecanismo** (lo que hay debajo de la API), la
**versión** de cada construcción, las **trampas**, las preguntas 🎤 y el **⚡** que la cierra. Repaso de Java senior
para entrevistas, del Java 8 legacy a **Java 21 LTS (base del curso)**, con Java 22–25 como radar. Cubre 27
secciones: 6 tutoriales y 73 lecciones, 79 entradas en total.

**Lo que se comparte con `kotlin-for-java-devs`** (mismo formato): un proyecto por sección, un paquete por lección,
demos que corren, pruebas, de 25 a 40 ejercicios graduados **sin soluciones** y un ⚡ Saiyajin por lección; los
tutoriales numerados en `tutorials/`; las guías de estudio en `docs/lessons/`; el avance y el plan por fases en
`CHECKLIST.md`; y las decisiones, versiones y rutas en `docs/`.

> **Estado:** temario cerrado (B0, 22 de diciembre de 2026): las 79 entradas tienen su ⚡ y las 17 lecciones 🎯 están
> marcadas; la producción empieza por ellas ([`CHECKLIST.md`](../CHECKLIST.md#rc-en-detalle)).
> La estructura del repo y los builds existen (fase A cerrada); qué lecciones están listas lo dice la [trazabilidad](#trazabilidad). El caso de
> estudio común está en [`Casos.md`](Casos.md).

- Avance y orden de las fases: [`CHECKLIST.md`](../CHECKLIST.md#fase-b). Decisiones: [`Decisions.md`](Decisions.md).
  Versiones fijadas: [`Versions.md`](Versions.md). Rutas de estudio: [`Rutas.md`](Rutas.md). Caso común: [`Casos.md`](Casos.md). JDK viejas y
  migraciones: [`LegacyJdks.md`](LegacyJdks.md). Guías de estudio: [`lessons/`](lessons/README.md).
- Este documento describe **qué** se enseña; el código, las pruebas, los ejercicios y las guías se escriben de B1 en
  adelante, fase por fase.

**Salto rápido:** [Principios](#principios) · [Leyenda](#leyenda) · [Arquitectura](#arquitectura) ·
[Mapa general](#mapa-general) ·
[`tutorials`](#tutorials) · [`01-unit-testing`](#01-unit-testing) · [`02-language`](#02-language) ·
[`03-concurrency`](#03-concurrency) · [`04-jvm-internals`](#04-jvm-internals) ·
[`05-metaprogramming`](#05-metaprogramming) · [`06-packaging`](#06-packaging) · [`07-modules`](#07-modules) ·
[`08-jdk-apis`](#08-jdk-apis) · [`09-sockets`](#09-sockets) · [`10-gui`](#10-gui) · [`11-web`](#11-web) ·
[`12-data`](#12-data) · [`13-logging`](#13-logging) · [`14-libraries`](#14-libraries) · [`15-design`](#15-design) ·
[`16-testing`](#16-testing) · [`17-quality`](#17-quality) · [`18-maven`](#18-maven) · [`19-gradle`](#19-gradle) ·
[`20-ant`](#20-ant) · [`21-docs`](#21-docs) · [`22-cli-labs`](#22-cli-labs) · [`23-legacy-jdks`](#23-legacy-jdks) ·
[`24-ci`](#24-ci) · [`25-interview`](#25-interview) · [`26-java25`](#26-java25) ·
[Tracks](#tracks-transversales) · [Preguntas tipo](#preguntas-tipo-entrevista) · [Trazabilidad](#trazabilidad) ·
[🐉 Jefe final](#-jefe-final) · [Matrices](#matrices-de-referencia)

---

## Principios

1. **Un paquete por tópico.** Cada lección lleva `Main` (solo demo), la lógica en clases que se pueden probar, su
   `<Lección>Test` y un `Exercises.md` con 25 a 40 ejercicios graduados (más si el tema lo pide) y su ⚡.
2. **Todo lleva versión.** Cada concepto se etiqueta con la versión en que apareció, se deprecó o se removió.
   "¿Desde cuándo existe X?" es una pregunta clásica de entrevista.
3. **Ver las tripas, no solo usar la API.** Cada lección incluye al menos un experimento que muestra el mecanismo:
   `javap`, JOL, logs de GC, `jcmd`, un stack trace o una medición con JMH.
4. **Lo que no se prueba con JUnit va a un lab.** GC, CLI y debugging se practican con tutoriales en
   `tutorials/` y con apps "víctima" y scripts de `22-cli-labs/` que corren en las cinco LTS.
5. **Código en inglés, comentarios en español.** Identificadores, paquetes, directorios y módulos en inglés;
   comentarios, Javadoc, ejercicios y documentos en español.
6. **Play en el IDE, verdad en las pruebas.** Toda lección se corre dando play a su `main` (o con una run
   configuration de `.run/`), pero desde `01-unit-testing` cada caso se demuestra con una prueba.
7. **Build mínimo.** Cada sección es un proyecto con el build más simple que le alcance; el multi-módulo y los
   plugins pesados aparecen solo donde el tema los exige.

## Leyenda

| Marca | Significado |
|---|---|
| 🟢 | Fácil: una idea de la lección. 5–15 min |
| 🟡 | Medio: combina dos o tres ideas o tiene bordes delicados. 15–30 min |
| 🟠 | Difícil: diseño, algoritmo no trivial o comportamiento que hay que demostrar. 30–90 min |
| 🔴 | Muy difícil: experimento con medición o diseño grande. Una sesión |
| ⚡ | **Saiyajin:** miniproyecto que cierra la lección. Varias sesiones |
| 🐉 | **Jefe final:** proyecto que cruza varias secciones |
| 🎤 | Pregunta típica de entrevista |
| 🎯 | Prioritario: tema que se pregunta mucho en entrevistas senior |
| `[8]` `[11]` `[17]` `[21]` `[25]` | Versión en que aparece (final) |
| `[pv N]` / `[inc N]` | Preview o incubator en la versión N |
| `[dep N]` / `[rm N]` | Deprecado o removido en la versión N |
| **L** / **E** / **Lab** | En la lección (demo + prueba) / solo en ejercicios / en un laboratorio con scripts |
| Nivel 0–5 | Nivel de build del proyecto de la sección (ver [Arquitectura](#arquitectura)) |
| **B0–B12** | Fase del plan en que se escribe la lección ([`CHECKLIST.md`](../CHECKLIST.md#fase-b)) |
| ⚠️ | Por verificar o decidir al escribir la lección |

## Arquitectura

**Monorepo de proyectos independientes**, uno por sección, cada uno con **el build mínimo que necesita**.
Nada de un gran armazón común: una lección de tipos o de POO se corre con play en el IDE o en jshell y su
`pom.xml` cabe en una pantalla.

**Niveles de build:**

| Nivel | Qué lleva | Secciones |
|---|---|---|
| **0. Sin build** | Tutoriales `.md`, scripts `.jsh`, `java Archivo.java` | `tutorials/` |
| **1. Maven simple** | Un `pom.xml` autocontenido: compilador (`release 21`), JUnit 6, AssertJ, Surefire y `exec` | `01-unit-testing`, `02-language`, `03-concurrency`, `15-design`, `25-interview` |
| **2. Maven con dependencias** | Nivel 1 + las librerías del tema | `04-jvm-internals`, `08-jdk-apis`, `10-gui`, `11-web`, `12-data`, `14-libraries` |
| **3. Maven de empaquetado** | Todos los plugins de empaquetado: jar, shade, assembly, source, javadoc, gpg, jlink, jpackage | `06-packaging`, `07-modules`, `09-sockets` |
| **Multi-módulo** | Solo cuando el tema lo exige (orden de compilación o classpaths distintos) | `05-metaprogramming`, `09-sockets`, `13-logging`, `16-testing`, `07-modules` |
| **4. Herramientas de build** | Plugins y extensiones de Maven, Gradle, Ant, linters, Javadoc | `17-quality`, `18-maven`, `19-gradle`, `20-ant`, `21-docs` |
| **Radar 25** | Multi-módulo con `release 25` y `--enable-preview`; entra al agregador solo con JDK 25 (profile `java25`) | `26-java25` |
| **5. CLI y operaciones** | Apps víctima, scripts por JDK, JDKs viejas, Jenkins | `22-cli-labs`, `23-legacy-jdks`, `24-ci` |

```
java-champion-review/
├── README.md, CHECKLIST.md, CLAUDE.md
├── docs/                    Temario, Decisions, Versions, Rutas, LegacyJdks, EffectiveJava y lessons/ (guías de estudio)
├── pom.xml                  agregador SIN herencia: solo <modules>, para importar todo en el IDE y construir todo
├── mvnw, .mvn/              Maven Wrapper de la raíz (06-packaging y 09-sockets traen el suyo): ./mvnw -f 02-language/pom.xml verify
├── tutorials/               nivel 0: 01-jshell/ … 06-climisc/, cada uno con README.md, Exercises.md y check.sh
├── 01-unit-testing/         JUnit 6 + AssertJ básicos
├── 02-language/             basics … serialization (12 lecciones)
├── 03-concurrency/          jmm … resilience
├── 04-jvm-internals/        classloading, bytecode, memory, gc, jit (JOL, JMH)
├── 05-metaprogramming/      multi-módulo: core, processor, processor-usage, agent, mapping
├── 06-packaging/            lección jar, con su propio mvnw
├── 07-modules/              multi-módulo JPMS + jlink + jpackage
├── 08-jdk-apis/             imaging, sound, networking, security, xmltext, platform
├── 09-sockets/              multi-módulo: protocol, server, client, load-generator; con su propio mvnw y binarios
├── 10-gui/                  awt, swing, javafx
├── 11-web/                  httpraw, servlets (WAR + Tomcat/Jetty embebidos)
├── 12-data/                 persistence, dataaccess (+ docker/ con PostgreSQL y MySQL)
├── 13-logging/              multi-módulo: jul, logback, log4j2, conflicts
├── 14-libraries/            Apache Commons y compañía
├── 15-design/               solid, gof, peaa, architecture
├── 16-testing/              multi-módulo: junit-legacy, junit-modern, mutation
├── 17-quality/              Checkstyle, PMD, SpotBugs, Error Prone, NullAway, Spotless, JaCoCo; config/ compartida
├── 18-maven/                el curso de Maven + extensions/ (plugin, core extension y proyecto consumidor)
├── 19-gradle/               FUERA del agregador: mirror/ (DSL de Kotlin), groovy/, extensions/
├── 20-ant/                  FUERA del agregador: tutorial .md + build.xml
├── 21-docs/                 doclet y taglets propios; genera el HTML del curso
├── 22-cli-labs/             apps víctima + scripts por JDK para los tutoriales de CLI y el lab de GC
├── 23-legacy-jdks/          toolchains 8/11/17: lo que no compila o se comporta distinto
├── 24-ci/                   Jenkins en Docker: controller, agente, JCasC, Jenkinsfile del repo
├── 25-interview/            livecoding y simulacros
└── 26-java25/               radar 22–25: language25, apis25, concurrency25, jvm25, ffm (release 25, JDK 25)
```

- **Código en inglés, comentarios en español.** En inglés van identificadores, paquetes, directorios, módulos y
  nombres de archivos de código; en español van comentarios, Javadoc, tutoriales, `Exercises.md` y documentos.
- Paquete raíz: `dev.raul.oskar.learning.java`; cada lección es un subpaquete (`…java.strings`, `…java.locks`).
- **El `pom.xml` raíz agrega pero no hereda**: cada proyecto se construye solo con `-f` y sus `pom.xml` son
  autocontenidos. Las versiones se repiten a propósito, y un ejercicio de `20-ant` revisa que coincidan. Esto mismo
  ilustra la diferencia entre agregación y herencia de la lección `maven`.
- **Correr**: play en el `main` de cada lección (run configurations compartidas en `.run/` cuando hacen falta
  flags: `--enable-preview`, `-javaagent`, `-XX:…`, `--add-opens`, JavaFX con una clase `Launcher`); desde la CLI,
  `./mvnw -f 02-language/pom.xml exec:java -Dlesson=strings`.
- **Probar**: desde `01-unit-testing`, cada caso de una lección se demuestra con una prueba;
  `./mvnw -f 02-language/pom.xml verify` corre todo y deja el reporte en `target/surefire-reports`.
- Los proyectos de Gradle y Ant están fuera del agregador; IntelliJ los importa aparte.
- JDKs disponibles vía SDKMAN: 8, 11, 17, 21 y 25 (Zulu, Temurin 25 y builds con FX). `22-cli-labs` elige la JDK
  con `JAVA_HOME`; `23-legacy-jdks` compila con `--release 8/11/17` y corre pruebas en la JVM real vía toolchains.
- Ejercicios en `<lesson>/practice/ExNN<Name>.java`, con su prueba en el espejo de `src/test`. Los stubs lanzan
  `UnsupportedOperationException("ejercicio NN")`.

## Mapa general

La numeración global (1 a 79) es la de cada entrada (**Lección:** N de 79) y la de [`CHECKLIST.md`](../CHECKLIST.md#lecciones); la fase dice cuándo se escribe ([plan](../CHECKLIST.md#fase-b)). La pregunta que responde cada lección está en su entrada y el resumen por lección, en la [trazabilidad](#trazabilidad).

| Sección | Tema | Build | Lecciones | Fase |
|---|---|---|---|---|
| [`tutorials`](#tutorials) | Tutoriales de herramientas del JDK | nivel 0 | `jshell`, `clibuild`, `decompile`, `clidiagnostics`, `clidebug`, `climisc` | B1 y B5 |
| [`01-unit-testing`](#01-unit-testing) | Pruebas unitarias desde el día uno | nivel 1 | `unittesting` | B2 |
| [`02-language`](#02-language) | Lenguaje de 8 a 25 | nivel 1 | `basics`, `strings`, `oop`, `immutability`, `patterns`, `generics`, `exceptions`, `collections`, `functional`, `datetime`, `io`, `serialization` | B2 y B3 |
| [`03-concurrency`](#03-concurrency) | Concurrencia | nivel 1 | `jmm`, `locks`, `concurrentcollections`, `executors`, `loom`, `concurrencyproblems`, `resilience` | B4 |
| [`04-jvm-internals`](#04-jvm-internals) | La JVM por dentro | nivel 2 | `classloading`, `bytecode`, `memory`, `gc`, `jit` | B5 |
| [`05-metaprogramming`](#05-metaprogramming) | Metaprogramación | nivel multi-módulo | `reflection`, `annotations`, `annotationprocessing`, `mapping`, `codegen`, `agents` | B6 |
| [`06-packaging`](#06-packaging) | Empaquetado: el JAR por dentro | nivel 3 | `jar` | B6 |
| [`07-modules`](#07-modules) | Módulos (JPMS) | nivel 3 + multi-módulo | `modules` | B6 |
| [`08-jdk-apis`](#08-jdk-apis) | Paqueterías especiales del JDK | nivel 2 | `imaging`, `sound`, `networking`, `security`, `xmltext`, `platform` | B7 |
| [`09-sockets`](#09-sockets) | Sockets: cliente-servidor frente a I/O asíncrono | nivel 3 + multi-módulo | `sockets` | B7 |
| [`10-gui`](#10-gui) | GUI de escritorio | nivel 2 | `awt`, `swing`, `javafx` | B7 |
| [`11-web`](#11-web) | Web desde las tripas | nivel 2 | `httpraw`, `servlets` | B8 |
| [`12-data`](#12-data) | Persistencia | nivel 2 | `persistence`, `dataaccess` | B8 |
| [`13-logging`](#13-logging) | Logging | nivel multi-módulo | `logging` | B8 |
| [`14-libraries`](#14-libraries) | Apache y librerías casi core | nivel 2 | `apache` | B8 |
| [`15-design`](#15-design) | Diseño: SOLID, patrones y arquitectura en core Java | nivel 1 | `solid`, `gof`, `peaa`, `architecture` | B9 |
| [`16-testing`](#16-testing) | Testing a fondo | nivel multi-módulo | `junit`, `mockito`, `testingtools`, `pitest` | B9 |
| [`17-quality`](#17-quality) | Calidad de código | nivel 4 | `coverage`, `codequality` | B9 |
| [`18-maven`](#18-maven) | Maven | nivel 4 | `maven`, `mavenadvanced` | B10 |
| [`19-gradle`](#19-gradle) | Gradle | nivel 4 | `gradle`, `gradleadvanced` | B10 |
| [`20-ant`](#20-ant) | Apache Ant | nivel 4 | `ant` | B10 |
| [`21-docs`](#21-docs) | Documentación | nivel 4 | `javadoc` | B10 |
| [`22-cli-labs`](#22-cli-labs) | Labs de CLI | nivel 5 | — (apps víctima y scripts) | B5 |
| [`23-legacy-jdks`](#23-legacy-jdks) | Versiones y migraciones | nivel 5 | `versions` | B11 |
| [`24-ci`](#24-ci) | Integración continua | nivel 5 | `jenkins` | B11 |
| [`25-interview`](#25-interview) | Remate de entrevista | nivel 1 | `livecoding` | B11 |
| [`26-java25`](#26-java25) | Radar de Java 22 a 25 | radar 25 (multi-módulo con `release 25` y `--enable-preview`) | `language25`, `apis25`, `concurrency25`, `jvm25`, `ffm` | B12 |

**Total:** 79 entradas en 27 secciones: 6 tutoriales en `tutorials` y 73 lecciones en las 26 secciones numeradas (`22-cli-labs` no tiene lecciones propias: es material de los tutoriales y del lab de `gc`).

---

## tutorials

Tutoriales de herramientas del JDK. **Build:** nivel 0 · **Fase:** B1 y B5 · 6 tutoriales.

Carpeta `tutorials/` en la raíz con lo que se aprende en la terminal. No es un proyecto Maven: cada tutorial es una
carpeta numerada en orden de lectura (`01-jshell/` … `06-climisc/`) con su `README.md` (el recorrido), un
`Exercises.md` y un `check.sh` que vuelve a correr los comandos del texto y compara sus salidas. Usan los proyectos
del curso como material; las katas de CLI y las apps víctima están en `22-cli-labs/`. Índice y convenciones en
[`tutorials/README.md`](../tutorials/README.md). Los tutoriales no tienen guía en `docs/lessons/`: su `README.md` ya
es el recorrido.

Momento recomendado: `01-jshell` y `02-clibuild` al empezar; `03-decompile` junto con `02-language`;
`04-clidiagnostics`, `05-clidebug` y `06-climisc` después de `03-concurrency` y `04-jvm-internals` (por eso nacen en
B5, con las apps víctima de `22-cli-labs`).

### T · `jshell` — REPL, scripts y Java sin build

**Pregunta:** ¿Cómo pruebo Java al vuelo sin proyecto ni IDE?
**Lección:** 1 de 79 · **Sección:** `tutorials` · **Fase:** B1 · **Estado:** listo · **Tutorial:** `tutorials/01-jshell/`
**⚡:** REPL propio con la API de JShell que carga las clases de una sección y trae comandos del curso (`/lesson strings`)

Se lee al empezar: da un REPL gratis sobre todo el curso.

- `jshell` [9]: snippets, expresiones sin `;`, variables temporales (`$1`), declaraciones que se reemplazan,
  *forward references*.
- Comandos: `/help`, `/vars`, `/methods`, `/types`, `/imports`, `/list`, `/edit` (con `/set editor`), `/drop`,
  `/save`, `/open`, `/reload`, `/history`, `/env`, `/exit` con código de salida.
- Modos de retroalimentación (`/set feedback`), scripts de arranque (`/set start`, `DEFAULT`, `PRINTING`,
  `JAVASE`), atajos de teclado (Tab para completar y ver documentación, `Shift+Tab i` para imports).
- **Usar el curso desde jshell**: `./mvnw -f 02-language/pom.xml compile` y luego
  `jshell --class-path 02-language/target/classes`; `--enable-preview`, `--add-modules`, `-R` y `-J` para
  opciones de la JVM.
- Scripts `.jsh` ejecutables y jshell en pipelines (`jshell script.jsh < input`).
- La API de JShell (`jdk.jshell`) para evaluar código desde Java.
- **Java sin build**: source launcher `java Hello.java` [11], programas de varios archivos [22], shebang
  (`#!/usr/bin/env -S java --source 25`), compact source files e instance `main` [25] (estos dos últimos se practican en `language25`).

🎤 ¿Cuándo usas jshell en el trabajo diario? ¿Cómo pruebas rápido una regex o un formato de fecha?

### T · `clibuild` — Compilar, empaquetar y distribuir

**Pregunta:** ¿Cómo compilo, empaqueto y distribuyo sin IDE?
**Lección:** 2 de 79 · **Sección:** `tutorials` · **Fase:** B1 · **Estado:** listo · **Tutorial:** `tutorials/02-clibuild/`
**⚡:** Construir y distribuir la tienda sin Maven: script que compila con `javac` y `@argfiles`, empaqueta un JAR ejecutable, arma un runtime con `jlink` y un instalador con `jpackage`; `check.sh` verifica que el runtime pesa menos de 60 MB y arranca

| Herramienta | Qué se practica |
|---|---|
| `java` | Opciones estándar, `-X`, `-XX`, `@argfiles` [9], source launcher [11], multi-archivo [22], `-XshowSettings` |
| `javac` | `--release` frente a `-source/-target`, `-Xlint`, `-parameters`, `-processor`, `-h` |
| `jar` | Comandos básicos; la anatomía completa está en la lección `jar` |
| `jshell` [9] | Snippets, `/vars`, `/edit`, scripts, classpath |
| `javadoc` | Comandos básicos; documentación y personalización completas en la lección `javadoc` |
| `jdeps` | Dependencias, APIs internas, `--generate-module-info` |
| `jlink` [9] | Runtime mínimo propio |
| `jpackage` [16] | Instaladores nativos |
| `jmod`, `jdeprscan` | Módulos JMOD, uso de APIs deprecadas |
| `javac` + `jar` a pelo | Compilar y empaquetar un multi-módulo sin Maven, para saber qué hace Maven por ti |

### T · `decompile` — `javap`, decompiladores y lectura de bytecode

**Pregunta:** ¿Qué generó javac realmente y cómo leo un `.class`?
**Lección:** 3 de 79 · **Sección:** `tutorials` · **Fase:** B1 · **Estado:** listo · **Tutorial:** `tutorials/03-decompile/`
**⚡:** Catálogo "qué genera javac": 20 construcciones con su bytecode y su decompilación en tres decompiladores, verificado con pruebas

Se usa desde `02-language` (boxing, concatenación, lambdas) y es la base de
`bytecode`.

- **`javap`**: `-c` (instrucciones), `-v` (constant pool, atributos, flags), `-p` (privados), `-s` (descriptores),
  `-l` (tabla de líneas y variables locales), sobre `.class`, sobre JARs y sobre clases del JDK (`javap
  java.lang.String`).
- Leer lo que genera javac para: autoboxing (`valueOf`/`intValue`), concatenación con indy, lambdas y method
  references (`invokedynamic` + `LambdaMetafactory`), `switch` sobre `String` (`hashCode` + `equals`) y sobre
  enums (`$SwitchMap$`), try-with-resources, clases internas y nestmates, records (`ObjectMethods`), enums,
  pattern matching (`SwitchBootstraps`), genéricos y bridge methods.
- **Decompiladores**: Vineflower (fork vivo de Fernflower, el que usa IntelliJ), CFR, Procyon; JD-GUI como
  histórico. Qué recuperan bien y dónde fallan (lambdas, `switch` moderno, código ofuscado).
- Herramientas visuales y de edición: Bytecode Viewer, Recaf; el plugin "Show Bytecode" de IntelliJ.
- Clases del propio JDK: `jimage list`/`jimage extract` sobre `lib/modules`, `src.zip`.
- Ofuscación (ProGuard) y por qué no es seguridad; aspectos legales de decompilar código ajeno.

🎤 ¿Qué genera javac para un `switch` sobre `String`? ¿Cómo verificas qué hace realmente tu código compilado?

### T · `clidiagnostics` — Mirar una JVM viva

**Pregunta:** ¿Cómo miro una JVM viva?
**Lección:** 4 de 79 · **Sección:** `tutorials` · **Fase:** B5 · **Estado:** listo · **Tutorial:** `tutorials/04-clidiagnostics/`
**⚡:** **Tablero de una JVM en la terminal**: script que, con solo `jcmd` y `jstat`, muestra cada pocos segundos heap, GC, hilos, clases cargadas y la grabación JFR de una app víctima, y avisa cuando el old gen crece entre ciclos

| Herramienta | Qué se practica |
|---|---|
| `jcmd` | `help`, `VM.info` (con la sección del cgroup), `VM.flags`, `VM.set_flag`, `VM.log` (activar el log de GC en caliente), `VM.system_properties`, `VM.classloader_stats`, `VM.metaspace`, `VM.native_memory`, `GC.heap_info`, `GC.class_histogram`, `GC.heap_dump -gz`, `Thread.print -e`, `Thread.dump_to_file -format=json` [21], `JFR.start`/`JFR.view` [21], `ManagementAgent.start` (JMX en caliente), `System.trim_native_heap`, `PerfCounter.print` |
| `jps`, `jinfo` | Listar JVMs, leer y cambiar flags manejables |
| `jstat` | `-gcutil`, `-gccause`, `-class`, `-compiler` |
| `jstack` | Hilos, locks, deadlocks; el formato del `nid` según la versión |
| `jmap` | `-histo`, `-dump` |
| `jhsdb` [9] | Serviceability Agent: core dumps, procesos colgados; `jhsdb jstack` en lugar de `jstack -F` |
| `jfr` + JMC | Grabar, eventos propios, `jfr print`, `jfr summary`, `jfr view` [21] |
| `jconsole`, VisualVM | JMX en vivo; JMX remoto (`rmi.port` y `hostname`) |
| Eclipse MAT | Leak Suspects, dominator tree, path to GC roots, comparar dos dumps |
| async-profiler | Perfiles de CPU, asignación, locks y wall-clock; flame graphs |

- Requisitos del attach: mismo usuario, mismo `/tmp`, sin `-XX:+DisableAttachMechanism`.
- Tabla de "cómo se toma cada cosa" en 6, 8, 11, 17 y 21 (`jhat`, `jmap -permstat`, JFR comercial en 8).

### T · `clidebug` — Depurar a pelo y responder a incidentes

**Pregunta:** ¿Cómo depuro a pelo y respondo a un incidente?
**Lección:** 5 de 79 · **Sección:** `tutorials` · **Fase:** B5 · **Estado:** listo · **Tutorial:** `tutorials/05-clidebug/`
**⚡:** **Forense JVM**: una víctima en "producción" y solo puedes usar la CLI del JDK
**🎯 Prioritaria** (ruta corta): el incidente en cinco partes, thread dump frente a heap dump, CPU al 100 % y fuga de descriptores

- **`jdb`**: breakpoints, `step`, `locals`, `watch`, `catch`, hilos; sin IDE.
- JDWP (`-agentlib:jdwp`, `address=*:5005` desde 9), debug remoto, adjuntarse a un contenedor.
- Thread dump frente a heap dump: el heap dump detiene la JVM y contiene datos personales; tomar 3–5 thread
  dumps espaciados.
- Recetas de incidente con las apps víctima de `22-cli-labs/`:
  - OOM de heap: `-XX:+HeapDumpOnOutOfMemoryError`, `HeapDumpPath`, `ExitOnOutOfMemoryError` y MAT.
  - OOM de metaspace: fuga de classloaders.
  - OOM de memoria directa y de *native thread*.
  - CPU al 100 %: `top -H` → nid → `jstack`.
  - **Lento, parece colgado y la CPU baja**: deadlock frente a contención frente a inanición frente a memoria.
  - Fuga de descriptores: `Too many open files`, conexiones en `CLOSE_WAIT`.
  - Fuga lenta "a las 48 horas".
  - Pinning de hilos virtuales.
- **Capa Linux y contenedores**: la JVM como PID 1 y `ENTRYPOINT` en forma exec, imágenes distroless sin
  `jcmd`, `kubectl debug --target`, `docker run --pid=container:`, `kubectl logs --previous`, `port-forward` para
  JMX, exit codes 137/143/134, `hs_err_pid`, `top -H`, `ps -o nlwp`, `/proc/<pid>/limits` y `fd`, `lsof`, `ss`,
  `vmstat`, `iostat`, `dmesg` (OOM killer), archivos del cgroup.
- **Contar un incidente en cinco partes**: síntoma, evidencia, causa raíz, acción y verificación con la misma
  métrica que disparó la alarma.

🎤 "Cuéntame un incidente real de Java en producción: síntoma, evidencia, causa raíz, acción,
verificación."
🎤 "Muy lento, parece colgado, CPU baja: thread dump frente a heap dump; ¿cómo distingues deadlock,
contención, inanición y memoria?" Repregunta: "¿Thread dump en un contenedor sin JDK?"

### T · `climisc` — El resto del `bin/`

**Pregunta:** ¿Qué más trae el `bin/` del JDK?
**Lección:** 6 de 79 · **Sección:** `tutorials` · **Fase:** B5 · **Estado:** listo · **Tutorial:** `tutorials/06-climisc/`
**⚡:** Tienda servida en HTTPS de punta a punta con la CLI: almacén y certificado con `keytool`, JAR firmado y verificado con `jarsigner`, sitio estático con `jwebserver`; `check.sh` falla si la firma o el certificado no validan

- `keytool` y `jarsigner`, `jwebserver` [18], `serialver`, `rmiregistry`.
- Cementerio: `jjs` (Nashorn) [rm 15], `javah` [rm 10], `native2ascii` [rm 9], `jaotc` [rm 17], `appletviewer` [rm 11].
- Recorrido de `java --list-modules` y `jimage list` para ver qué trae cada JDK.

---

## 01-unit-testing

Pruebas unitarias desde el día uno. **Build:** nivel 1 · **Fase:** B2 · 1 lección.

### 01 · `unittesting` — Pruebas unitarias desde el primer día

**Pregunta:** ¿Cómo demuestro con pruebas lo que hace mi código desde el primer día?
**Lección:** 7 de 79 · **Sección:** `01-unit-testing` · **Fase:** B2 · **Estado:** listo · **Guía:** [`01-unittesting.md`](lessons/01-unit-testing/01-unittesting.md)
**⚡:** Conversor entre números romanos y arábigos hecho con TDD estricto, con un commit por cada paso rojo → verde → refactor

Va antes que todo el lenguaje a propósito: desde aquí, cada caso de una lección se demuestra con una prueba y no
dando play y mirando la consola. Lo avanzado (historia de JUnit, extensiones, Mockito, PIT) queda en
`16-testing`.

- Anatomía de una prueba con JUnit 6: `@Test`, *arrange-act-assert*, nombres con `@DisplayName`, `assertEquals`,
  `assertThrows`, `assertAll`.
- **AssertJ** básico: `assertThat(...).isEqualTo`, colecciones (`containsExactly`, `extracting`), excepciones
  (`assertThatThrownBy`), y por qué los mensajes de error son mejores.
- Pruebas parametrizadas sencillas (`@ParameterizedTest` con `@ValueSource` y `@CsvSource`).
- **Correr pruebas**: un método, una clase o todas, en el IDE (iconos del margen, re-ejecutar fallidas) y con
  `./mvnw -f 02-language/pom.xml test -Dtest='StringsTest#*'`; `verify` frente a `test`.
- **Leer reportes**: consola, `target/surefire-reports` (TXT y XML), el reporte HTML de Surefire; qué dice un
  stack trace de una prueba fallida.
- El ciclo de los ejercicios del curso: stub que lanza `UnsupportedOperationException` → prueba en rojo →
  implementación → verde → refactor.
- TDD mínimo: escribir la prueba primero en tres ejercicios cortos.
- `Main` frente a prueba: el `Main` de cada lección es un recorrido corto para leer; la verdad está en las
  pruebas.

---

## 02-language

Lenguaje de 8 a 25. **Build:** nivel 1 · **Fase:** B2 y B3 · 12 lecciones.

### 02 · `basics` — Primitivos, boxing y números

**Pregunta:** ¿Qué pasa de verdad con primitivos, boxing y números?
**Lección:** 8 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`01-basics.md`](lessons/02-language/01-basics.md)
**⚡:** Calculadora de precisión arbitraria con parser de expresiones y `BigDecimal`
**🎯 Prioritaria** (ruta corta): dinero con `BigDecimal`, caché de `Integer` y `==`, overflow y numérico extremo

- Primitivos, rangos, literales (`1_000`, `0b`, `0x`), widening y narrowing, promoción numérica en expresiones.
- Overflow silencioso y `Math.addExact`/`multiplyExact` [8]; `Math.abs(Integer.MIN_VALUE)`; `(long) x * y`
  frente a `(long) (x * y)`.
- División y módulo con negativos: `-7 % 3` frente a `Math.floorMod` [8]; `>>` frente a `>>>`; operaciones de
  bits (`Integer.bitCount`, `numberOfLeadingZeros`, `& 0xFFFFFFFFL`), `BitSet`, `BigInteger`.
- `double`: `0.1 + 0.2`, `NaN != NaN`, `-0.0`, `strictfp` y por qué ya no hace falta [17].
- **Numérico extremo**: `Math.pow` → `Infinity`, factorial que desborda en 21! con `long` y en 171! con
  `double`, underflow (`exp(-1500) == 0.0`), `NaN < umbral` siempre `false` (la alerta que nunca salta), calcular
  en logaritmos.
- **Dinero**: `BigDecimal` desde `String` o `valueOf` (nunca `new BigDecimal(0.1)`), `equals` frente a
  `compareTo` (`2.0` y `2.00`), división periódica sin escala (`ArithmeticException`), `HALF_EVEN` frente a
  `HALF_UP` como decisión de negocio, escala por moneda, value object `Money`, `NUMERIC(19,4)` en la base.
- **Autoboxing por dentro**: `Integer.valueOf` y su caché −128..127, `-XX:AutoBoxCacheMax`, `==` entre wrappers,
  NPE al hacer unboxing, la trampa del ternario con tipos mezclados, boxing en bucles calientes medido con JMH.
- `javap -c` para ver dónde mete javac `valueOf` e `intValue`.

🎤 ¿Por qué `Integer a = 127, b = 127; a == b` da `true` y con 128 da `false`?
🎤 ¿Qué imprime `Object o = true ? 1 : "a";` y `Integer x = null; int y = cond ? x : 0;`?
🎤 Revisión de código con dinero en `double`: qué falla y cómo se arregla.

### 02 · `strings` — Inmutabilidad, pool, intern y regex

**Pregunta:** ¿Por qué `String` es como es, dónde vive y cómo uso regex?
**Lección:** 9 de 79 · **Sección:** `02-language` · **Fase:** B2 · **Estado:** listo · **Guía:** [`02-strings.md`](lessons/02-language/02-strings.md)
**⚡:** Pool de interning propio con `WeakReference`, comparado contra `String.intern` con JMH
**🎯 Prioritaria** (ruta corta): pool e `intern`, concatenación, regex compilada y Unicode (la palabra con mayor puntaje)

- Por qué `String` es inmutable: seguridad, hash cacheado, uso como llave.
- **String pool**: literales, `intern()`, su paso de PermGen al heap [7], `-XX:StringTableSize`, `jcmd VM.stringtable`.
- Compact Strings [9] (`LATIN1` frente a `UTF16`, campo `coder`); medición del ahorro en un heap real.
- Concatenación: `StringBuilder` en 8 frente a `invokedynamic` + `StringConcatFactory` [9], solo si se recompila
  con `--release 9+`; verlo con `javap`.
- Deduplicación en G1 (`-XX:+UseStringDeduplication`) frente a `intern`.
- API nueva: `strip`, `isBlank`, `lines`, `repeat` [11]; text blocks [15]; `formatted` [15]; `indent`, `transform` [12].
- `substring` compartía el arreglo antes de 7u6 (memory leak histórico).
- **Regex** (`java.util.regex`): `Pattern` compilado una sola vez (costo de compilar en un bucle), grupos con
  nombre, cuantificadores perezosos y posesivos, backtracking catastrófico (ReDoS), `split` y el `""` inicial
  que deja, `split` con límite negativo.
- **Unicode**: clases `\p{L}`, `\p{N}`, `\p{M}`, `(?U)` y `UNICODE_CHARACTER_CLASS`, espacio NBSP que `\s` no
  atrapa, `Normalizer` NFD para quitar tildes, `toLowerCase(Locale.ROOT)` (la i turca), `codePoints` frente a
  `chars` con emojis.
- 🎤 String Templates: preview en 21 y 22, **retirados en 23**.

### 02 · `oop` — Clases, herencia e inicialización

**Pregunta:** ¿En qué orden se inicializa todo y cómo se modela bien?
**Lección:** 10 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`03-oop.md`](lessons/02-language/03-oop.md)
**⚡:** Evaluador de expresiones con records + sealed + switch, sin Visitor
**🎯 Prioritaria** (ruta corta): contrato `equals`/`hashCode`, orden de inicialización, records y sealed

- **Orden de inicialización**: bloques `static`, campos, bloques de instancia, constructores, y llamar un método
  sobrescrito desde el constructor (el campo todavía vale `null`).
- Clases anidadas `static`, internas (referencia oculta a `this$0`), locales y anónimas.
- Interfaces: métodos `default` y `static` [8], `private` [9]; el diamante con defaults.
- Contrato `equals`/`hashCode`/`compareTo`, simetría con herencia, `getClass` frente a `instanceof`.
  - Llave mutable en un `HashSet`: el elemento "desaparece" y se vuelve fuga.
  - `equals` de entidades JPA con id generado: cambia al persistir.
- Records [16]: constructor compacto, accesores, lo que genera javac (`ObjectMethods` vía indy); records como
  DTO y como llave de mapa; records frente a `@Value` de Lombok.
- Sealed [17]: `permits`, `non-sealed`, combinado con records para tipos algebraicos (`sealed interface
  LoadResult` con `Loaded | NotFound | Failed`).
- Enums: cuerpo por constante, singleton por enum, `EnumMap`/`EnumSet` por dentro (bit vector); enum o sealed en
  vez de `String` sueltos.
- Invariantes en el constructor o en una fábrica (`Order.place`): por qué un builder debe terminar en un
  constructor que valida.
- Herencia frente a composición; `final` y por qué Hibernate y Mockito lo odian.

### 02 · `immutability` — Tipos inmutables

**Pregunta:** ¿Qué es inmutable de verdad?
**Lección:** 11 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`04-immutability.md`](lessons/02-language/04-immutability.md)
**⚡:** `Money` y `Order` inmutables a prueba de todo: copias defensivas, colecciones no modificables y builders que validan, con una batería de pruebas que intenta romperlos (reflexión excluida) y una prueba de publicación segura entre hilos

- `final` no es inmutable: referencias mutables, copias defensivas, fuga de `this` en el constructor.
- `Collections.unmodifiableList` (vista) frente a `List.of` [9] y `List.copyOf` [10] (copia, sin `null`).
- `Collectors.toUnmodifiableList` [10] frente a `Stream.toList()` [16].
- Value-based classes (`Optional`, `LocalDate`, wrappers) y por qué no se sincroniza sobre ellas (avisos en 16+).
- Inmutabilidad y concurrencia: la semántica de campos `final` en el JMM (se profundiza en `jmm`).
- Radar: Valhalla (value classes) [en desarrollo; posterior a 25].

### 02 · `patterns` — Pattern matching y la sintaxis moderna

**Pregunta:** ¿Qué cambió en `switch` e `instanceof` de 14 a 25?
**Lección:** 12 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`05-patterns.md`](lessons/02-language/05-patterns.md)
**⚡:** Evaluador de expresiones con records + sealed + switch, sin Visitor

- Switch expressions y `yield` [14].
- `instanceof` con patrón [16].
- Patrones en `switch` y patrones de record [21], guardas con `when`, exhaustividad con sealed.
- ➡️ Radar: `_` [22], patrones primitivos [pv 23–25], flexible constructor bodies, compact source files e
  `import module` [25] se practican en `language25` (`26-java25`).
- Data-oriented programming: records + sealed + switch como alternativa al Visitor.

### 02 · `generics` — Erasure, comodines y PECS

**Pregunta:** ¿Qué borra el erasure y qué sobrevive?
**Lección:** 13 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`06-generics.md`](lessons/02-language/06-generics.md)
**⚡:** Contenedor de dependencias tipado con type tokens y super type tokens (`TypeRef<List<Order>>`), cotas recursivas y PECS en su API, sin un solo cast sin comprobar ni `@SuppressWarnings` en el código de usuario

- Erasure: qué se borra, qué queda en la firma (`Signature` en el `.class`), bridge methods con `javap`.
- Invarianza, comodines, PECS, captura de comodines.
- Heap pollution, varargs genéricos, `@SafeVarargs`.
- Tipos reificables, `new T[]` imposible, type tokens y super type tokens (`TypeReference` de Jackson).
- Cotas recursivas (`<T extends Comparable<? super T>>`, `Enum<E extends Enum<E>>`).
- Inferencia: diamante [7], diamante con anónimas [9], `var` [10], `var` en lambdas [11].

### 02 · `exceptions` — Checked, try-with-resources y causas

**Pregunta:** ¿Cómo se manejan los errores sin perder información?
**Lección:** 14 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`07-exceptions.md`](lessons/02-language/07-exceptions.md)
**⚡:** Jerarquía de errores de la tienda con traducción entre capas y un `Result<T, E>` sellado; un registro de fallos que conserva `cause` y `suppressed`, comparado con JMH contra excepciones sin stack trace
**🎯 Prioritaria** (ruta corta): try-with-resources y `suppressed`, `finally` que se traga excepciones, traducción entre capas

- Checked frente a unchecked, y el debate.
- Try-with-resources [7], con variables efectivamente finales [9], `suppressed`, orden de cierre.
- Trampas de `finally`: `return` que se traga la excepción.
- Multi-catch [7], rethrow preciso.
- Costo de crear excepciones (`fillInStackTrace`), excepciones sin stack trace, `-XX:-OmitStackTraceInFastThrow`.
- Helpful NullPointerExceptions [14].
- Diseño: jerarquías de dominio, `cause`, traducción entre capas.

### 02 · `collections` — Colecciones por dentro

**Pregunta:** ¿Cómo está hecho `HashMap` por dentro?
**Lección:** 15 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`08-collections.md`](lessons/02-language/08-collections.md)
**⚡:** `HashMap` propio con treeify, comparado con el del JDK
**🎯 Prioritaria** (ruta corta): `HashMap` por dentro, treeify, iteradores fail-fast y LRU con `LinkedHashMap`

- `HashMap` por dentro: tabla, hash perturbado, resize, **treeify** a partir de 8 elementos [8], ataques de colisión;
  `HashMap` compartido entre hilos se corrompe (y en 7 podía entrar en un ciclo infinito al hacer resize).
- `LinkedHashMap` en modo de acceso como LRU, `TreeMap` (rojinegro) y su navegación (`floorKey`, `ceilingEntry`,
  `headMap`), `IdentityHashMap`, `WeakHashMap`.
- `ArrayList` frente a `LinkedList` medido, `ArrayDeque` en lugar de `Stack`/`Vector`, `PriorityQueue` (min-heap,
  `reverseOrder`, top-k en O(N log k)).
- `Map.merge`, `computeIfAbsent`, `getOrDefault` para frecuencias y agrupaciones.
- `List.remove(int)` frente a `remove(Object)`; comparator con resta que desborda.
- Ordenamiento: `Arrays.sort(int[])` es dual-pivot quicksort (no estable), `Arrays.sort(Object[])` y
  `List.sort` usan TimSort (estable).
- Iteradores fail-fast y `ConcurrentModificationException`.
- Sequenced Collections [21]: `getFirst`, `reversed`.
- `Comparator` combinators [8] (y su costo si se construyen dentro de un bucle), testigo de tipo en
  `Comparator.<int[]>comparingInt`, `Arrays.mismatch` y `compare` [9].
- Las colecciones concurrentes van en la lección `concurrentcollections`.

### 02 · `functional` — Lambdas y Streams

**Pregunta:** ¿Qué es una lambda en bytecode y cómo fluye un Stream?
**Lección:** 16 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`09-functional.md`](lessons/02-language/09-functional.md)
**⚡:** Librería de Gatherers propios (ventanas, dedupe, rate limit)
**🎯 Prioritaria** (ruta corta): lambdas en bytecode, pereza de los streams y parallel streams frente al common pool

- Interfaces funcionales del JDK, `@FunctionalInterface`, method references (las cuatro formas).
- **Lambdas por dentro**: `invokedynamic`, `LambdaMetafactory`, clases ocultas [15], captura y "efectivamente final".
- `Optional` [8] con `or`, `ifPresentOrElse`, `stream` [9], `orElseThrow()` [10], `isEmpty` [11]; usos malos.
- Streams: pereza, operaciones con estado, cortocircuito, `Spliterator`, características (`SIZED`, `ORDERED`).
- Parallel streams y el common pool de ForkJoin: cuándo empeoran las cosas.
- `takeWhile`/`dropWhile`/`iterate` con predicado [9], `teeing` [12], `toList` y `mapMulti` [16].
- ➡️ Radar: **Gatherers** [24] para escribir operaciones intermedias propias, en `apis25` (`26-java25`).

### 02 · `datetime` — `java.time` bien usado

**Pregunta:** ¿`java.time` bien usado y por qué `Date` no?
**Lección:** 17 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`10-datetime.md`](lessons/02-language/10-datetime.md)
**⚡:** Calendario de entregas de la tienda: días hábiles por país con festivos, horario de verano, corte a las 14:00 en la zona del almacén y promesas de entrega calculadas con un `Clock` inyectado, probado en las transiciones de DST

- `java.time` [8]: `Instant`, `LocalDate`, `ZonedDateTime`, `OffsetDateTime`, `Duration` frente a `Period`.
- `Clock` inyectado para pruebas, zonas y horario de verano, `uuuu` frente a `yyyy` con `ResolverStyle.STRICT`.
- Legado: `Date`, `Calendar`, `SimpleDateFormat` no es thread-safe (demostrado), conversión entre ambos mundos.

### 02 · `io` — `java.io`, NIO y NIO.2

**Pregunta:** ¿`java.io`, NIO y NIO.2: cuál, cuándo y por qué?
**Lección:** 18 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`11-io.md`](lessons/02-language/11-io.md)
**⚡:** `tail -f` y `grep` de los logs de la tienda en Java puro: `WatchService`, `FileChannel` y `MappedByteBuffer` sobre un archivo de 1 GB, con lectura por líneas en UTF-8 sin cargarlo entero y una medición frente a `BufferedReader`

- Streams de bytes y de caracteres, decoradores, `BufferedReader`, codificaciones.
- NIO: `ByteBuffer` (posición, límite, `flip`), heap frente a directo, `FileChannel`, `transferTo` (zero-copy).
- Archivos mapeados a memoria (`MappedByteBuffer`) y su problema para liberarlos.
- NIO.2 [7]: `Path`, `Files`, `walk`, atributos, `WatchService`; `Files.readString`/`writeString` [11],
  `Files.mismatch` [12].
- `AsynchronousFileChannel`; `InputStream.transferTo` [9], `readAllBytes` [9], `readNBytes` [11].
- Consola: `System.console()`, `Console` mejorado en 22.

### 02 · `serialization` — Serialización nativa y sus riesgos

**Pregunta:** ¿Por qué la serialización nativa es peligrosa?
**Lección:** 19 de 79 · **Sección:** `02-language` · **Fase:** B3 · **Estado:** listo · **Guía:** [`12-serialization.md`](lessons/02-language/12-serialization.md)
**⚡:** Explotar y blindar: una gadget chain de juguete que ejecuta código al deserializar, el filtro (JEP 290 / 415) que la bloquea y la migración del mismo `Order` a JSON con versionado de esquema

- `Serializable`, `serialVersionUID` (y `serialver`), `transient`, `writeObject`/`readObject`.
- `readResolve` para singletons, `Externalizable`, serialización de records [16].
- **Gadget chains** (el caso commons-collections), filtros de deserialización (JEP 290 [9], JEP 415 [17]).
- Alternativas: JSON (Jackson), Protobuf; por qué Brian Goetz quiere rehacerla.

---

## 03-concurrency

Concurrencia. **Build:** nivel 1 · **Fase:** B4 · 7 lecciones.

### 03 · `jmm` — Java Memory Model

**Pregunta:** ¿Qué garantiza el Java Memory Model?
**Lección:** 20 de 79 · **Sección:** `03-concurrency` · **Fase:** B4 · **Estado:** listo · **Guía:** [`01-jmm.md`](lessons/03-concurrency/01-jmm.md)
**⚡:** Pruebas jcstress que demuestran reordenamientos reales
**🎯 Prioritaria** (ruta corta): happens-before, `volatile` que no basta para un contador, publicación segura

- Los tres problemas: **atomicidad, visibilidad y ordenación**, y qué resuelve cada uno.
- Reordenamiento por compilador y CPU, demostrado; reglas de **happens-before**: orden del programa, monitor,
  `volatile`, `Thread.start`, `Thread.join`, inicialización de campos `final`, transitividad.
- `volatile`: visibilidad y orden, no atomicidad (`count++` roto, demostrado); hace atómicas las lecturas y
  escrituras de `long`/`double` (*word tearing* en 32 bits).
- Semántica de campos `final`, *safe publication* (las cuatro formas), fuga de `this` en el constructor.
- Double-checked locking roto y arreglado con `volatile`; holder idiom; enum.
- JSR-133: el JMM no cambió desde Java 5; qué agregó `VarHandle` [9] (opaque, acquire/release).
- **Cómo se prueba la concurrencia**: `CountDownLatch` como pistoletazo de salida, N hilos × M incrementos ==
  N·M, cientos de repeticiones, timeouts en todo, `-Xint`, `taskset` y `--cpus` para cambiar el entrelazado,
  watchdog con `ThreadMXBean.findDeadlockedThreads`, **jcstress** para reordenamientos reales.

🎤 "Contador compartido; lo cambiaron a `volatile` y sigue mal. ¿Por qué? ¿Qué garantiza
`volatile` y qué no? ¿Cómo lo arreglas y cómo lo validas?" Repreguntas: "¿Entonces para qué sirve `volatile`?",
"¿Por qué `LongAdder` es más rápido?"

### 03 · `locks` — Sincronización

**Pregunta:** ¿Qué primitiva de sincronización uso?
**Lección:** 21 de 79 · **Sección:** `03-concurrency` · **Fase:** B4 · **Estado:** listo · **Guía:** [`02-locks.md`](lessons/03-concurrency/02-locks.md)
**⚡:** Pruebas jcstress que demuestran reordenamientos reales
**🎯 Prioritaria** (ruta corta): `synchronized` frente a `ReentrantLock`, deadlock y cómo verlo en un thread dump

- `synchronized`, monitores, reentrancia; el mark word y los estados del lock; biased locking [dep 15, rm 18].
- `wait`/`notify` siempre en `while`: despertares espurios y el hilo que se adelanta entre el `notify` y la
  readquisición; `notify` frente a `notifyAll`.
- `ReentrantLock`: `tryLock` con plazo, `lockInterruptibly`, fairness, varias `Condition`, `unlock` en `finally`.
- `ReadWriteLock`: inanición del escritor sin fairness, **no se puede subir de lectura a escritura** (interbloqueo
  inmediato), bajar sí.
- `StampedLock`: lectura optimista con `validate`; no es reentrante y se interbloquea consigo mismo.
- Sincronizadores y sus trampas:
  - `Semaphore` no tiene dueño: cualquiera puede hacer `release` sin `acquire`.
  - `CountDownLatch` es de un solo uso.
  - `CyclicBarrier` queda `broken` si un hilo falla y su acción corre en el último hilo que llega.
  - `Phaser` para fases dinámicas, `Exchanger`, `LockSupport.park/unpark`.
- Atomics y CAS; el problema ABA y `AtomicStampedReference`; la función de `updateAndGet` puede ejecutarse
  varias veces (sin efectos secundarios).
- `LongAdder` frente a `AtomicLong` medido, y por qué `sum()` no es una foto atómica.
- `VarHandle` [9] y sus modos de acceso.
- **Deadlock**: las cuatro condiciones de Coffman, orden global de locks (por id, con desempate por
  `identityHashCode`, y por qué `hashCode` no basta), `tryLock` con backoff, livelock, inanición.
- Estados de hilo (`BLOCKED`, `WAITING`, `TIMED_WAITING`) y la firma de deadlock, contención e inanición en un
  thread dump.

### 03 · `concurrentcollections` — Colecciones concurrentes

**Pregunta:** ¿Qué colecciones son seguras entre hilos y qué sigue sin ser atómico?
**Lección:** 22 de 79 · **Sección:** `03-concurrency` · **Fase:** B4 · **Estado:** listo · **Guía:** [`03-concurrentcollections.md`](lessons/03-concurrency/03-concurrentcollections.md)
**⚡:** Inventario concurrente de la tienda: reservas y liberaciones de stock con `ConcurrentHashMap.compute`, sin sobreventa bajo 64 hilos, comparado con `synchronizedMap` y con una versión rota de check-then-act que la prueba atrapa

- `Collections.synchronizedMap`: iterar exige sincronizar a mano; atomicidad de cada operación, no de la
  secuencia.
- `ConcurrentHashMap` en 7 (segmentos) frente a 8+ (CAS + `synchronized` por bin), `size` frente a
  `mappingCount`, sin `null`.
- **Check-then-act no es atómico** aunque el mapa sea concurrente: `computeIfAbsent`, `merge`, `compute`,
  `putIfAbsent`.
- La función de `computeIfAbsent` bloquea el bin: nada de E/S adentro ni modificar el mismo mapa (recursión que
  lanza `IllegalStateException` o se cuelga).
- Catálogo: `CopyOnWriteArrayList`, `ConcurrentLinkedQueue`, `ConcurrentLinkedDeque`, `ConcurrentSkipListMap`,
  colas bloqueantes (`ArrayBlockingQueue`, `LinkedBlockingQueue`, `PriorityBlockingQueue`, `DelayQueue`,
  `SynchronousQueue`, `LinkedTransferQueue`).
- Iteradores débilmente consistentes frente a fail-fast.
- Objetos compartidos seguros e inseguros: `ObjectMapper` y `DateTimeFormatter` sí, `SimpleDateFormat` no;
  `static final Comparator` inmutable.

### 03 · `executors` — Pools y `CompletableFuture`

**Pregunta:** ¿Cómo funcionan los pools y `CompletableFuture`?
**Lección:** 23 de 79 · **Sección:** `03-concurrency` · **Fase:** B4 · **Estado:** listo · **Guía:** [`04-executors.md`](lessons/03-concurrency/04-executors.md)
**⚡:** Thread pool propio con work stealing
**🎯 Prioritaria** (ruta corta): `ThreadPoolExecutor` core/max/cola paso a paso, tamaño de pools y `CompletableFuture`

- `ThreadPoolExecutor` por dentro, **orden real de crecimiento**: hilos hasta core → cola → hilos hasta max →
  rechazo. Con cola sin límite nunca pasa de core (`newFixedThreadPool` y su `LinkedBlockingQueue` infinita).
- Las cuatro políticas de rechazo; `CallerRunsPolicy` como contrapresión.
- `newCachedThreadPool` sin límite → miles de hilos → `unable to create native thread`.
- Apagado ordenado: `shutdown`, `awaitTermination`, `shutdownNow`, interrupción cooperativa; `ExecutorService`
  como `AutoCloseable` [19]; `ThreadFactory` con nombres; `UncaughtExceptionHandler`.
- `submit` se traga la excepción hasta el `get()`; `execute` no. `invokeAll` e `invokeAny`.
- **Inanición por subtareas enviadas al mismo pool**: parece deadlock pero no lo es (`findDeadlockedThreads`
  devuelve `null`).
- `ScheduledExecutorService` (una excepción cancela las ejecuciones futuras), `ForkJoinPool` y work stealing,
  `RecursiveTask`.
- **`CompletableFuture`**:
  - `supplyAsync` sin executor usa el `commonPool`, el mismo de los parallel streams.
  - `thenApply` frente a `thenApplyAsync`: en qué hilo corre cada etapa.
  - `allOf`/`anyOf`, fan-out de E/S con un pool propio y `join`.
  - `orTimeout` y `completeOnTimeout` [9]; excepciones que se pierden si nadie llama a `join` ni agrega
    `exceptionally`/`handle`.
- **Parallel streams**: el common pool tiene `availableProcessors() - 1` hilos (en un contenedor de 2 CPU queda
  en 1); correrlos dentro de un `ForkJoinPool` propio funciona por implementación, no por especificación.
- **Dimensionar pools**: ley de Little (tasa × latencia), CPU ≈ núcleos (+1), E/S ≈ núcleos × (1 + espera /
  cálculo) con tope en lo que aguanta el destino; `availableProcessors` y `-XX:ActiveProcessorCount` en
  contenedores; pools de conexiones (Hikari: 10 por defecto; Apache HttpClient 4: 2 por ruta y 20 en total).
- Flow API [9] y backpressure.

🎤 "`ThreadPoolExecutor` con core 5, max 10 y cola acotada: paso a paso, ¿qué pasa al llenarse la
cola, al llegar al máximo, en el rechazo? ¿Cómo cambia para CPU-bound frente a I/O-bound?" Repregunta: "¿Por qué
no `newFixedThreadPool`?"
🎤 "¿Por qué parallel streams y no `CompletableFuture` en todos lados? ¿Cómo dimensionaste los
pools?"

### 03 · `loom` — Hilos virtuales

**Pregunta:** ¿Qué cambian los hilos virtuales?
**Lección:** 24 de 79 · **Sección:** `03-concurrency` · **Fase:** B4 · **Estado:** listo · **Guía:** [`05-loom.md`](lessons/03-concurrency/05-loom.md)
**⚡:** Servidor de chat: hilos de plataforma frente a hilos virtuales bajo carga
**🎯 Prioritaria** (ruta corta): hilos virtuales, pinning y límite de concurrencia con semáforos

- Hilos virtuales [21]: carriers (un `ForkJoinPool` propio), montaje y desmontaje, continuations; las pilas
  viven en el heap como `StackChunk`.
- Pinning con `synchronized` y con código nativo (su arreglo en [24] se mide en `concurrency25`); `-Djdk.tracePinnedThreads`, evento
  JFR `jdk.VirtualThreadPinned`; medición de 10,000 tareas con `synchronized` + `sleep` frente a `ReentrantLock`.
- **El límite lo pone un `Semaphore`, no el número de hilos**: llamadas a un servicio externo, pool de conexiones
  como cuello de botella real.
- `ThreadLocal` con 200,000 hilos (cientos de MB); la alternativa, Scoped Values [25], está en `concurrency25`.
- Observabilidad: `jcmd Thread.print` no lista los virtuales, hace falta `Thread.dump_to_file -format=json`;
  `ThreadMXBean` no los cuenta.
- ➡️ Radar: Structured Concurrency [pv 21–25] en `concurrency25` (`26-java25`).
- En Spring Boot: `spring.threads.virtual.enabled` frente a los 200 hilos de Tomcat y `@Async`.
- Cuándo **no** sirven: CPU-bound, trabajo que de todos modos espera un recurso limitado.

🎤 "Hoy usaría hilos virtuales para el fan-out de E/S y un pool fijo para CPU": defenderlo.

### 03 · `concurrencyproblems` — Problemas clásicos y patrones de concurrencia

**Pregunta:** ¿Cómo resuelvo los problemas clásicos y cómo pruebo una carrera?
**Lección:** 25 de 79 · **Sección:** `03-concurrency` · **Fase:** B4 · **Estado:** listo · **Guía:** [`06-concurrencyproblems.md`](lessons/03-concurrency/06-concurrencyproblems.md)
**⚡:** **Ascensores**: 10 pisos, N cabinas, despachador single-writer, fallas de cabina y prueba de carga que demuestre que ninguna petición se atiende dos veces
**🎯 Prioritaria** (ruta corta): ascensores, outbox tras publicar el evento, duplicados en un worker con réplicas

Cada problema se resuelve de varias maneras y se mide; todos llevan una prueba que fuerza la carrera.

| Problema | Soluciones que se comparan |
|---|---|
| Check-then-act (`existsBy…` + `save`) | `synchronized`, `putIfAbsent`, restricción `UNIQUE` en la base como árbitro |
| Productor-consumidor | A mano con `wait`/`notifyAll` en `while`, `ArrayBlockingQueue`, *poison pill* por consumidor |
| Filósofos comensales | Orden global, `Semaphore(N-1)`, `tryLock` con backoff aleatorio (y su livelock) |
| Lectores-escritores | `ReadWriteLock`, `StampedLock`, copy-on-write sobre `AtomicReference<Map>` |
| Transferencias bancarias | Orden de locks por id, desempate con `identityHashCode` |
| Estacionamiento / rate limiter | `Semaphore`, token bucket, leaky bucket |
| Arranque coordinado y fases | `CountDownLatch`, `CyclicBarrier`, `Phaser` |
| Caché *single-flight* (estampida) | `ConcurrentHashMap<K, CompletableFuture<V>>`, quitar el futuro si falla |
| Ascensores (10 pisos, 2 cabinas) | Despachador como *single writer* con `BlockingQueue` acotada, snapshots inmutables, heartbeat |
| Límite de llamadas a un tercero | `Semaphore` local frente a global con varias réplicas, scheduler justo por tenant |
| Contador de alto tráfico | `synchronized`, `AtomicLong`, `LongAdder`, *striping* |

- Patrones de concurrencia (POSA 2 y Doug Lea): immutable object, monitor object, guarded suspension, balking,
  thread-per-message, worker thread, future, two-phase termination, active object, half-sync/half-async,
  leader/followers, thread-specific storage.
- Concurrencia que sale del proceso: "12 réplicas: ¿dónde vive la exclusión mutua?", optimistic locking por
  versión o estado (`UPDATE … WHERE status = …`), `SELECT … FOR UPDATE SKIP LOCKED`, locks distribuidos
  (Redisson `RLock`), idempotencia (`tryClaim`, `Idempotency-Key`).

🎤 "10 pisos, 2 ascensores: clases, estado, asignación; ¿cómo evitas que dos ascensores atiendan la
misma petición? ¿Muchos usuarios? ¿Y si un ascensor falla?"
🎤 "Si `save()` se llama antes de `publish()`, ¿cómo puede ocurrir un error de base de datos después de
publicar la orden?"

### 03 · `resilience` — Resiliencia en Java puro

**Pregunta:** ¿Cómo evito que un servicio lento me tumbe?
**Lección:** 26 de 79 · **Sección:** `03-concurrency` · **Fase:** B4 · **Estado:** listo · **Guía:** [`07-resilience.md`](lessons/03-concurrency/07-resilience.md)
**⚡:** Mini Resilience4j: timeout, retry con jitter, circuit breaker y bulkhead componibles, con un proveedor lento simulado y métricas

- Timeouts en todo (conexión, lectura, total) y por qué el default infinito es el bug más común.
- Retry con backoff exponencial y jitter; qué es idempotente y qué no.
- **Circuit breaker** (cerrado, abierto, semiabierto) escrito a mano y comparado con Resilience4j.
- **Bulkhead** con semáforos o pools separados; agotamiento de hilos y caída en cascada por un servicio lento.
- Rate limiting (token bucket) y *load shedding*; fallback.
- Cachés y estampida; cache-aside, invalidación y datos obsoletos.
- Métricas que lo demuestran: latencias p99, hilos ocupados, rechazos (Micrometer, JFR).

🎤 "Una caché hace que los usuarios vean información vieja: problemas, estrategias, métricas.
¿Local o distribuida?"

---

## 04-jvm-internals

La JVM por dentro. **Build:** nivel 2 · **Fase:** B5 · 5 lecciones.

El lab de GC y las apps víctima viven en `22-cli-labs/`.

### 04 · `classloading` — Carga de clases

**Pregunta:** ¿Cómo llega una clase a la JVM?
**Lección:** 27 de 79 · **Sección:** `04-jvm-internals` · **Fase:** B5 · **Estado:** listo · **Guía:** [`01-classloading.md`](lessons/04-jvm-internals/01-classloading.md)
**⚡:** Hot reload de plugins con classloaders aislados

- Carga, enlace (verificación, preparación, resolución) e inicialización; cuándo se dispara `<clinit>`.
- Jerarquía: bootstrap, extension → platform [9], application; delegación al padre y cómo romperla.
- Classloaders propios, aislamiento (como en Tomcat), hot reload y fugas de classloader.
- `ServiceLoader` y SPI.
- Clases ocultas [15].
- Arranque rápido: CDS, AppCDS [10], CDS por defecto [12]; la caché AOT de Leyden [24/25] está en `jvm25`.

### 04 · `bytecode` — El bytecode que genera javac

**Pregunta:** ¿Qué compila javac exactamente?
**Lección:** 28 de 79 · **Sección:** `04-jvm-internals` · **Fase:** B5 · **Estado:** listo · **Guía:** [`02-bytecode.md`](lessons/04-jvm-internals/02-bytecode.md)
**⚡:** Ofuscador simple con ASM (y su versión con la ClassFile API en `apis25`)

- Formato `.class`: constant pool, descriptores, atributos; leerlo con `javap -v`.
- Máquina de pila, frames, `StackMapTable`.
- `invokestatic`, `invokevirtual`, `invokeinterface`, `invokespecial`, `invokedynamic`; condy [11].
- Nestmates [11] y por qué desaparecieron los accesores sintéticos.
- Generar y transformar clases con **ASM** en 21; la **ClassFile API** [24] que lo reemplaza está en `apis25`.

### 04 · `memory` — Memoria y tamaño de los objetos

**Pregunta:** ¿Dónde vive cada cosa y cuánto pesa un objeto?
**Lección:** 29 de 79 · **Sección:** `04-jvm-internals` · **Fase:** B5 · **Estado:** listo · **Guía:** [`03-memory.md`](lessons/04-jvm-internals/03-memory.md)
**⚡:** Detector de fugas: analizar un heap dump con la API de `jhsdb` o un parser HPROF propio
**🎯 Prioritaria** (ruta corta): qué cambió de 8 a 21 en memoria, tamaño de objetos y fugas lentas

- Áreas: heap (jóvenes y viejas), stacks, metaspace (PermGen removido en [8]), code cache (segmentado [9],
  JEP 197), memoria directa y nativa; el flag y el `OutOfMemoryError` de cada una (los siete OOM).
- Layout de objetos con JOL: header, mark word, klass pointer, padding, compressed oops y class pointers.
- ➡️ Radar: Compact Object Headers [25] (de 12 a 8 bytes de header), medido en `jvm25`.
- Escape analysis y scalar replacement, medidos.
- Referencias Soft, Weak y Phantom, `ReferenceQueue`; `Cleaner` [9] frente a `finalize` [dep 9, dep-rm 18].
- **JVM en contenedores**:
  - El proceso ocupa más que `-Xmx` (metaspace, stacks, code cache, directa, GC): OOMKilled con exit 137.
  - `UseContainerSupport` desde 8u191, cgroups v2 desde 11.0.16; `-XX:MaxRAMPercentage` [10].
  - Ergonomía: con 1 CPU y menos de ~2 GB elige SerialGC y un heap del 25 %.
  - La JVM devuelve memoria al sistema solo con uncommit (JEP 346 [12] en G1) y `SoftMaxHeapSize`; un HPA que
    escala por memoria nunca baja de réplicas.
- Native Memory Tracking (`-XX:NativeMemoryTracking`, `jcmd VM.native_memory`), `System.trim_native_heap`.
- **Catálogo de fugas**: mapa estático, listeners, `ThreadLocal` en pool, recursos sin cerrar, llaves mutables,
  classloaders (redeploys), mapa que nunca expulsa en un stream infinito (ring buffer como alternativa).
- **Carga frente a fuga**: memoria en vuelo ≈ tasa × latencia × memoria por petición; mirar la vieja después de
  un GC completo y comparar dos heap dumps.
- **Presión de asignación**: `orElse` frente a `orElseGet`, lambdas que capturan en bucles, `Optional` en caminos
  calientes, boxing, logs sin `{}`, `Pattern.compile`/`DateTimeFormatter.ofPattern`/`new ObjectMapper` en bucles;
  perfilar con JFR y async-profiler.

🎤 "De 8 a 21, ¿qué cambió en memoria?" (respuesta modelo de nueve pasos).

### 04 · `gc` — Todos los recolectores en todas las versiones

**Pregunta:** ¿Qué GC elijo, en qué versión y cómo lo leo?
**Lección:** 30 de 79 · **Sección:** `04-jvm-internals` · **Fase:** B5 · **Estado:** listo · **Guía:** [`04-gc.md`](lessons/04-jvm-internals/04-gc.md)
**⚡:** **Olimpiadas GC**: misma carga × cada GC × cinco JDKs, parseo de logs y reporte
**🎯 Prioritaria** (ruta corta): qué recolector elegir, flags que rompen el arranque en 17 y leer un log de GC

- Teoría: generaciones, marcado, barreras, remembered sets, pausas frente a throughput frente a footprint.
- Serial, Parallel, **CMS** [dep 9, rm 14] (fragmentación, *concurrent mode failure*), **G1** (por defecto desde
  [9]; regiones, humongous, *evacuation failure*, mixed collections), **ZGC** (colored pointers, load barriers,
  *allocation stall*, qué arregló el modo generacional), **Shenandoah**, **Epsilon** [11].
- Leer logs reales: `-XX:+PrintGCDetails` en 8 frente a unified logging `-Xlog:gc*` [9] con rotación; líneas de
  G1 como `Pause Full 63M->63M`.
- Síntomas: GC que se come la CPU con basura de vida corta, pausa de GC como intermitencia sin error en el log,
  "¿por qué no darle más memoria al pod?".
- Afinación básica: `-Xms`/`-Xmx`, `MaxGCPauseMillis`, tamaño de regiones, ergonomía en contenedores.
- Métricas: `jvm_gc_pause_seconds` en Micrometer, `jstat -gccause`.
- **Lab de migración de flags**: arrancar con los flags típicos de 8 (`PrintGCDateStamps`, `-Xloggc`,
  `UseConcMarkSweepGC`, `MaxPermSize`, `UnlockCommercialFeatures`…) en 11, 17, 21 y 25, y clasificar cuáles
  fallan, cuáles avisan y cuáles se ignoran.
- **Lab:** la misma carga en cada GC disponible, en 8, 11, 17, 21 y 25, con reporte de pausas. Ver la
  [matriz de GCs](#matriz-de-recolectores).

### 04 · `jit` — JIT y optimizaciones en caliente

**Pregunta:** ¿Qué optimiza la JVM mientras corre?
**Lección:** 31 de 79 · **Sección:** `04-jvm-internals` · **Fase:** B5 · **Estado:** listo · **Guía:** [`05-jit.md`](lessons/04-jvm-internals/05-jit.md)
**⚡:** Laboratorio JMH de la JIT: inlining, megamorfismo, escape analysis y eliminación de bounds checks, cada uno con un benchmark, el log de `PrintCompilation`/`PrintInlining` que lo explica y la flag que lo desactiva

- Intérprete, C1, C2, compilación escalonada (tiered) y sus niveles.
- `-XX:+PrintCompilation`, `-XX:+PrintInlining`, desoptimización, OSR.
- Intrinsics, loop unrolling, eliminación de bounds checks.
- Perfiles monomórficos, bimórficos y megamórficos; *profile pollution*.
- Escape analysis que elimina lambdas y objetos temporales; `-XX:-DoEscapeAnalysis` para comprobarlo.
- **JMH**: por qué los microbenchmarks a mano mienten (dead code elimination, constant folding, warm-up),
  `Blackhole`, `-prof gc` para medir asignaciones, `@OperationsPerInvocation`.
- Graal como JIT y GraalVM native image (vistazo).

---

## 05-metaprogramming

Metaprogramación. **Build:** nivel multi-módulo · **Fase:** B6 · 6 lecciones.

Multi-módulo porque el procesador de anotaciones y el agente se compilan antes que quien los usa, y porque
Lombok y MapStruct quedan aislados en `mapping/` para no contaminar al resto.

### 05 · `reflection` — Reflexión en runtime

**Pregunta:** ¿Qué puedo inspeccionar y cambiar en runtime?
**Lección:** 32 de 79 · **Sección:** `05-metaprogramming` · **Fase:** B6 · **Estado:** listo · **Guía:** [`01-reflection.md`](lessons/05-metaprogramming/01-reflection.md)
**⚡:** Mini contenedor de DI con scopes, detección de ciclos y proxies

- `Class`, `Field`, `Method`, `Constructor`, `Modifier`; obtener `Class` de las cuatro formas.
- `setAccessible` y el encapsulamiento fuerte: avisos [9], denegado por defecto [16], sin escape [17];
  `InaccessibleObjectException` al migrar.
- Genéricos en runtime: `ParameterizedType`, `TypeVariable`, `WildcardType`.
- Reflexión sobre records [16] y sealed [17].
- `MethodHandles` [7] y `Lookup`; reflexión reimplementada sobre method handles [18]; rendimiento medido.
- `java.lang.reflect.Proxy` y `InvocationHandler`; proxies por subclase (CGLIB, ByteBuddy) y por qué necesitan
  clases no `final`.
- **Cómo usa Spring todo esto**: `@Transactional` como proxy (commit al *salir* del método, la autoinvocación se
  salta el proxy, rollback solo con unchecked salvo `rollbackFor`), JDK Proxy frente a CGLIB, `BeanPostProcessor`
  como decorador, singleton que depende de un prototype.

### 05 · `annotations` — Definir y leer anotaciones

**Pregunta:** ¿Cómo se definen y leen anotaciones?
**Lección:** 33 de 79 · **Sección:** `05-metaprogramming` · **Fase:** B6 · **Estado:** listo · **Guía:** [`02-annotations.md`](lessons/05-metaprogramming/02-annotations.md)
**⚡:** Mini contenedor de DI con scopes, detección de ciclos y proxies

- Declaración, elementos, valores por defecto, `@Retention`, `@Target`, `@Inherited`, `@Documented`.
- `@Repeatable` [8], type annotations [8] (`@NonNull List<@NonNull String>`).
- Lectura en runtime y cómo frameworks como JUnit, Spring y Jakarta Validation las usan.

### 05 · `annotationprocessing` — Procesadores de anotaciones

**Pregunta:** ¿Cómo genero código en tiempo de compilación?
**Lección:** 34 de 79 · **Sección:** `05-metaprogramming` · **Fase:** B6 · **Estado:** listo · **Guía:** [`03-annotationprocessing.md`](lessons/05-metaprogramming/03-annotationprocessing.md)
**⚡:** Generador de builders y mappers con errores de compilación propios

- `AbstractProcessor`, `@SupportedAnnotationTypes`, registro con `META-INF/services` o `-processor`.
- Modelo de elementos y tipos (`javax.lang.model`), `Messager` para errores de compilación propios.
- `Filer` para generar fuentes y recursos; rondas de procesamiento.
- Procesamiento incremental en Gradle; depurar un procesador.
- Cómo funcionan AutoValue, MapStruct, Dagger e Immutables; por qué Lombok es otra cosa (modifica el AST de javac).

### 05 · `mapping` — Lombok, MapStruct y librerías de mapeo

**Pregunta:** ¿Qué generan Lombok y MapStruct y qué alternativa elijo?
**Lección:** 35 de 79 · **Sección:** `05-metaprogramming` · **Fase:** B6 · **Estado:** listo · **Guía:** [`04-mapping.md`](lessons/05-metaprogramming/04-mapping.md)
**⚡:** Mapper propio en tres sabores (reflexión, `MethodHandle`, generado al compilar) medido con JMH contra MapStruct y ModelMapper

Encaja aquí porque casi todas son procesadores de anotaciones o reflexión: se usan y luego se abren para ver cómo
funcionan.

- **Lombok**: `@Getter`/`@Setter`, `@Value`, `@Data`, `@Builder` (y `@Singular`, `toBuilder`), `@With`,
  `@RequiredArgsConstructor`, `@Slf4j`, `@SneakyThrows`, `@Cleanup`, `lombok.config`.
  - Por dentro: no genera archivos, modifica el AST de javac con APIs internas. Por eso se rompe con cada JDK
    nuevo y necesita `--add-opens`; `delombok` para ver el código real.
  - Trampas: `@Data` en entidades JPA (`equals`/`hashCode` con relaciones lazy, ciclos en `toString`),
    `@Builder` con herencia (`@SuperBuilder`), `@SneakyThrows` y el *sneaky throw* con genéricos.
  - 🎤 `@Value` frente a `record` [16]: qué reemplazan los records y qué no (builders, `@With`, herencia).
- **MapStruct**: interfaces `@Mapper`, `@Mapping` (source, target, expression, `qualifiedByName`), mapeo anidado,
  colecciones, `@AfterMapping`, `@Context`, `@MappingTarget` para actualizar, `componentModel`,
  `unmappedTargetPolicy = ERROR`, mapeo a records y desde records, `lombok-mapstruct-binding` para el orden de
  procesadores. Leer el código generado en `target/generated-sources`.
- **ModelMapper**: mapeo por reflexión en runtime, estrategias de coincidencia (`STANDARD`, `STRICT`, `LOOSE`),
  `TypeMap`, y por qué sus errores aparecen en producción y no al compilar.
- **Jackson como mapper** (`convertValue`), **Dozer** (legado, XML), **Orika** (generaba bytecode con Javassist;
  abandonado), **JMapper**, **Selma**, y mapeo a mano con records y fábricas estáticas.
- Otras librerías de "menos boilerplate": **Immutables**, **AutoValue**, **RecordBuilder**; validación con
  **Jakarta Bean Validation** (Hibernate Validator) sobre DTOs y records.
- Criterios: tiempo de compilación frente a runtime, errores tempranos, rendimiento medido con JMH, depuración,
  compatibilidad con JPMS y con versiones nuevas del JDK.
- DTO, entidad y objeto de dominio: dónde mapear en una arquitectura hexagonal (enlaza con `architecture`).

### 05 · `codegen` — Generadores de código

**Pregunta:** ¿Qué otras formas hay de generar código?
**Lección:** 36 de 79 · **Sección:** `05-metaprogramming` · **Fase:** B6 · **Estado:** listo · **Guía:** [`05-codegen.md`](lessons/05-metaprogramming/05-codegen.md)
**⚡:** Generador de DTOs y mappers para la tienda a partir de un esquema JSON propio, en dos versiones (JavaPoet emitiendo fuentes y ClassFile API emitiendo bytecode), con pruebas que compilan en memoria lo generado

- JavaPoet (Palantir) para emitir Java legible.
- ClassFile API y ByteBuddy para emitir bytecode.
- `javax.tools.JavaCompiler`: compilar en memoria en runtime; la API de JShell.
- Plugins de javac (`com.sun.source.util.Plugin`).
- Plantillas con FreeMarker y Velocity (Apache).
- Generación desde esquemas: OpenAPI Generator, XSD con xjc (JAXB fuera del JDK desde [11]).

### 05 · `agents` — Agentes e instrumentación

**Pregunta:** ¿Cómo modifico clases que ya están cargadas?
**Lección:** 37 de 79 · **Sección:** `05-metaprogramming` · **Fase:** B6 · **Estado:** listo · **Guía:** [`06-agents.md`](lessons/05-metaprogramming/06-agents.md)
**⚡:** Profiler-agente con ASM que inyecta medición de tiempos y escribe un flame graph

- `premain` y `agentmain`, `MANIFEST.MF`, `-javaagent`.
- `Instrumentation`: transformar, retransformar, redefinir; `getObjectSize`.
- Attach API para cargar un agente en una JVM viva; restricciones de carga dinámica [21] (JEP 451).
- Cómo lo usan Mockito, los APMs y JaCoCo.

---

## 06-packaging

Empaquetado: el JAR por dentro. **Build:** nivel 3 · **Fase:** B6 · 1 lección.

Proyecto con todos los plugins de empaquetado y su propio `mvnw`, porque produce artefactos para entregar.

### 06 · `jar` — Anatomía de un JAR

**Pregunta:** ¿Qué hay dentro de un JAR y cómo lo lee la JVM?
**Lección:** 38 de 79 · **Sección:** `06-packaging` · **Fase:** B6 · **Estado:** listo · **Guía:** [`01-jar.md`](lessons/06-packaging/01-jar.md)
**⚡:** Inspector de JARs: parser del ZIP y del manifiesto, detector de clases duplicadas en el classpath y verificador de reproducibilidad

- Un JAR es un ZIP: local file headers, data descriptors y **central directory**; leerlo con `unzip -lv`,
  `zipinfo` y un parser propio de 100 líneas; compresión *stored* frente a *deflated*.
- `META-INF/` por dentro: `MANIFEST.MF`, `services/` (SPI), firmas (`*.SF`, `*.RSA`/`*.EC`), `versions/N/`
  (multi-release [9]), `maven/<groupId>/<artifactId>/pom.properties`, `INDEX.LIST` (histórico),
  `module-info.class` en la raíz o en `versions/`.
- **El manifiesto**:
  - Formato: `Nombre: valor`, líneas de 72 bytes con continuación por espacio, el salto de línea final que si
    falta hace que se pierda el último atributo.
  - Atributos principales: `Main-Class`, `Class-Path` (rutas relativas y con espacios), `Created-By`,
    `Implementation-*` y `Specification-*` (leídos con `Package.getImplementationVersion()`), `Sealed`,
    `Multi-Release`.
  - Atributos para módulos y agentes: `Automatic-Module-Name`, `Add-Opens`/`Add-Exports` (solo en JAR
    ejecutable), `Launcher-Agent-Class`, `Premain-Class`/`Agent-Class`/`Can-Retransform-Classes`,
    `Enable-Native-Access` [22].
  - Secciones por entrada y su relación con las firmas.
- Crear JARs a mano: `jar --create`, `--main-class`, `--manifest`, `--release` para multi-release, `jar --update`,
  `jar --describe-module`; y por API con `JarOutputStream` y `Manifest`.
- Leerlos: `JarFile`, `JarURLConnection`, URLs `jar:file:…!/`, `ZipFileSystem` (NIO.2), cómo los abre el
  classloader y por qué un JAR abierto no se puede borrar en Windows.
- Ejecutables: `java -jar` (ignora `-cp`), fat/uber JARs (**Shade** con *relocation* y *transformers* de
  `services` y manifiesto, Assembly), JARs anidados de Spring Boot y su `LaunchedClassLoader`, el truco del
  shebang para un JAR "ejecutable" en Unix.
- Firmas: `jarsigner`, verificación, por qué un fat JAR rompe firmas y lo que pasa con un JAR firmado y
  modificado.
- **JARs reproducibles**: orden de entradas, timestamps (`project.build.outputTimestamp`), permisos; comprobar dos
  builds byte a byte.
- Formatos vecinos: WAR (`WEB-INF/classes`, `WEB-INF/lib`), EAR, JMOD (`jmod`), `lib/modules` como jimage
  (`jimage list`), AAR de Android.
- Seguridad: *zip slip*, zip bombs, JARs con clases duplicadas (el orden del classpath decide cuál gana).

🎤 ¿Por qué `java -cp lib/* -jar app.jar` no ve las librerías? ¿Qué pasa si dos JARs traen la misma clase?

---

## 07-modules

Módulos (JPMS). **Build:** nivel 3 + multi-módulo · **Fase:** B6 · 1 lección.

### 07 · `modules` — JPMS

**Pregunta:** ¿Qué resolvió JPMS y qué rompió?
**Lección:** 39 de 79 · **Sección:** `07-modules` · **Fase:** B6 · **Estado:** listo · **Guía:** [`01-modules.md`](lessons/07-modules/01-modules.md)
**⚡:** La tienda modularizada: `domain`, `persistence` y `app` con `module-info`, un `ServiceLoader` para los medios de pago, un JAR multi-release y un runtime con `jlink`; prueba de que `app` no puede tocar internos de `domain`

- `module-info.java`: `requires`, `requires transitive`, `requires static`, `exports`, `opens`, `uses`, `provides`.
- Módulos con nombre, automáticos y el módulo sin nombre; classpath frente a module path.
- `--add-opens`, `--add-exports`, `--illegal-access` [9–16] y su remoción [17].
- Split packages, JARs multi-release.
- Migración real: 8 → 11 (JAXB, `javax.annotation`, CORBA) y 11 → 17 (encapsulamiento fuerte).

---

## 08-jdk-apis

Paqueterías especiales del JDK. **Build:** nivel 2 · **Fase:** B7 · 6 lecciones.

Arranca con `java --list-modules` y no deja módulo sin visitar.

### 08 · `imaging` — Imágenes con el JDK

**Pregunta:** ¿Cómo proceso imágenes con el JDK puro?
**Lección:** 40 de 79 · **Sección:** `08-jdk-apis` · **Fase:** B7 · **Estado:** listo · **Guía:** [`01-imaging.md`](lessons/08-jdk-apis/01-imaging.md)
**⚡:** Pipeline de filtros por CLI (blur, sepia, bordes, ASCII art)

- `BufferedImage`, `Raster`, `WritableRaster`, `ColorModel`, `SampleModel`; tipos de imagen.
- Operaciones: `ConvolveOp` (blur, sharpen, bordes), `LookupOp`, `RescaleOp`, `AffineTransformOp`.
- Java2D: `Graphics2D`, antialiasing, fuentes, formas, composición.
- `ImageIO`: lectores y escritores, metadatos, soporte TIFF [9]; plugins con SPI.
- Modo headless (`-Djava.awt.headless=true`) para servidores.

### 08 · `sound` — Audio y MIDI

**Pregunta:** ¿Cómo genero y reproduzco audio y MIDI?
**Lección:** 41 de 79 · **Sección:** `08-jdk-apis` · **Fase:** B7 · **Estado:** listo · **Guía:** [`02-sound.md`](lessons/08-jdk-apis/02-sound.md)
**⚡:** Sintetizador: notación de texto a WAV y MIDI

- `javax.sound.sampled`: `AudioFormat`, generar ondas (seno, cuadrada, sierra), escribir WAV, `Clip`,
  `SourceDataLine`, mezcladores, captura del micrófono.
- `javax.sound.midi`: `Sequencer`, `Synthesizer`, `Soundbank`, crear y guardar archivos MIDI.

### 08 · `networking` — Redes: sockets, NIO y `HttpClient`

**Pregunta:** ¿Sockets, NIO y `HttpClient` por dentro?
**Lección:** 42 de 79 · **Sección:** `08-jdk-apis` · **Fase:** B7 · **Estado:** listo · **Guía:** [`03-networking.md`](lessons/08-jdk-apis/03-networking.md)
**⚡:** Proxy HTTP con NIO

- Los modelos cliente-servidor sobre TCP (bloqueante, NIO, AIO, hilos virtuales) van en `sockets`.
- UDP con `DatagramChannel`, multicast.
- `URL`/`URLConnection` (y `URL` deprecando constructores [20]); `InetAddress` y DNS.
- `HttpClient` [11]: síncrono, asíncrono, HTTP/2, WebSocket.
- Unix domain sockets [16], TLS con `SSLSocket` y `SSLEngine`, proxies.

### 08 · `security` — Criptografía con JCA/JCE

**Pregunta:** ¿Cómo cifro y firmo con JCA/JCE?
**Lección:** 43 de 79 · **Sección:** `08-jdk-apis` · **Fase:** B7 · **Estado:** listo · **Guía:** [`04-security.md`](lessons/08-jdk-apis/04-security.md)
**⚡:** Bóveda de archivos cifrados con AES-GCM y llaves derivadas de contraseña

- Arquitectura de providers JCA/JCE; `MessageDigest`, `Mac`, `Cipher` (AES-GCM, y por qué no ECB).
- `KeyPairGenerator`, `Signature`, `KeyAgreement`, `KeyStore` (JKS frente a PKCS12 por defecto [9]).
- `SecureRandom` y sus algoritmos; EdDSA [15].
- ➡️ Radar: ML-KEM y ML-DSA [24], KDF API [25] y PEM [pv 25] en `apis25` (`26-java25`).
- SecurityManager: [dep 17], deshabilitado permanentemente [24]. JAAS.

### 08 · `xmltext` — XML, texto e i18n

**Pregunta:** ¿XML seguro e internacionalización correcta?
**Lección:** 44 de 79 · **Sección:** `08-jdk-apis` · **Fase:** B7 · **Estado:** listo · **Guía:** [`05-xmltext.md`](lessons/08-jdk-apis/05-xmltext.md)
**⚡:** Importador de catálogo XML de 500 MB con StAX validado contra XSD y blindado contra XXE, más facturas en tres idiomas con `MessageFormat`, `NumberFormat` y orden con `Collator`

- DOM, SAX, StAX: memoria y velocidad comparadas con un archivo grande.
- XPath, XSLT (`javax.xml.transform`), validación con XSD.
- **XXE** y cómo blindar los parsers.
- `Locale`, `ResourceBundle`, `NumberFormat`, `MessageFormat`, `CompactNumberFormat` [12].
- `Collator`, `Normalizer`, `BreakIterator`, code points frente a `char`, emojis.
- `Charset`, UTF-8 por defecto [18] (JEP 400), `HexFormat` [17].

### 08 · `platform` — El resto del JDK

**Pregunta:** ¿Qué otros módulos del JDK existen y sirven?
**Lección:** 45 de 79 · **Sección:** `08-jdk-apis` · **Fase:** B7 · **Estado:** listo · **Guía:** [`06-platform.md`](lessons/08-jdk-apis/06-platform.md)
**⚡:** Consola de operación de la tienda por JMX: MBeans propios con métricas y operaciones (vaciar caché, cambiar nivel de log), notificaciones y un cliente JMX remoto que los consulta

- JMX: MBeans propios, `ManagementFactory`, JMX remoto.
- `ProcessBuilder`, `ProcessHandle` [9]; trampas de `Runtime.exec`.
- `System.Logger` [9] y `java.util.logging`: se ven a fondo en `logging`.
- `java.util.zip`, `CRC32C` [9], JAR por API.
- `RandomGenerator` [17], `Random` frente a `SplittableRandom` frente a `ThreadLocalRandom`.
- `javax.script` y la salida de Nashorn [rm 15]; JNDI y LDAP; RMI (activación [rm 17]); `java.util.prefs`;
  `javax.print`; `java.sql`/`javax.sql` (`DataSource`, `RowSet`).
- 🎤 Qué módulos se fueron en [11] (JEP 320): `java.xml.ws`, `java.xml.bind`, `java.activation`, `java.corba`,
  `java.transaction`, `java.xml.ws.annotation`.

---

## 09-sockets

Sockets: cliente-servidor frente a I/O asíncrono. **Build:** nivel 3 + multi-módulo · **Fase:** B7 · 1 lección.

Multi-módulo (`protocol`, `server`, `client`, `load-generator`) con su propio `mvnw`: empaqueta binarios
ejecutables de cliente y servidor.

### 09 · `sockets` — Cliente-servidor bloqueante frente a I/O asíncrono

**Pregunta:** ¿Hilo por conexión, NIO, AIO o hilos virtuales?
**Lección:** 46 de 79 · **Sección:** `09-sockets` · **Fase:** B7 · **Estado:** listo · **Guía:** [`01-sockets.md`](lessons/09-sockets/01-sockets.md)
**⚡:** Chat con protocolo binario propio en los seis modelos de servidor, con generador de carga y tabla C10K de hilos, memoria y p99

El mismo servidor (eco, luego un chat con protocolo propio) escrito en cada modelo y medido con miles de
conexiones.

- **Fundamentos TCP desde Java**: `ServerSocket` y `Socket`, backlog, el handshake y `accept`, cierre parcial
  (`shutdownOutput`), `SO_TIMEOUT` frente al timeout de conexión, `TCP_NODELAY` (Nagle), `SO_REUSEADDR`,
  `SO_KEEPALIVE`, `SO_LINGER`, tamaños de buffer; estados `TIME_WAIT` y `CLOSE_WAIT` vistos con `ss`/`netstat`.
- **Diseño de protocolo**: framing por delimitador frente a longitud prefijada, `DataInputStream`/
  `DataOutputStream`, lecturas parciales, codificación de texto, versionado del protocolo; por qué
  `ObjectInputStream` sobre la red es mala idea (enlaza con `serialization`).
- **Modelos de servidor**, del más simple al más escalable:
  1. Iterativo (un cliente a la vez).
  2. **Un hilo por conexión** (y su techo: memoria de pilas, cambio de contexto).
  3. Pool de hilos con cola acotada.
  4. **NIO no bloqueante con `Selector`** [1.4]: `SelectionKey`, interés de lectura y escritura, buffers por
     conexión, patrón **Reactor** (uno y varios reactores).
  5. **NIO.2 asíncrono** [7]: `AsynchronousServerSocketChannel`, `CompletionHandler` frente a `Future`,
     `AsynchronousChannelGroup`, patrón **Proactor**.
  6. **Hilos virtuales** [21]: vuelve el código bloqueante de "un hilo por conexión" con escala de NIO.
- **Por debajo**: `select`/`poll`, `epoll` (Linux), `kqueue` (macOS) e IOCP (Windows); por qué AIO en Linux se
  emula con epoll y un pool; reimplementación de `Socket` sobre NIO [13] (JEP 353) y de `DatagramSocket` [15]
  (JEP 373), que hizo posible Loom.
- Cliente: conexiones concurrentes, reconexión con backoff, pools de conexiones, heartbeat.
- Frameworks sobre NIO como referencia: **Netty** (4.2.x, `EventLoop`, `ChannelPipeline`, `ByteBuf`) y **Apache
  MINA** (2.2.x); qué resuelven que el JDK no.
- **Medición**: C10K con cada modelo (hilos, memoria, latencia p99, throughput), con un generador de carga
  propio.

🎤 ¿Bloqueante, NIO o AIO: cuál elegirías hoy con Java 21+ y por qué? ¿Qué es el patrón Reactor? ¿Por qué un
servidor acumula conexiones en `CLOSE_WAIT`?

---

## 10-gui

GUI de escritorio. **Build:** nivel 2 · **Fase:** B7 · 3 lecciones.

Las tres lecciones comparten una misma app de ejemplo (un visor de tareas) para comparar el mismo problema
resuelto con cada toolkit. JavaFX llega desde Maven Central (OpenJFX).

### 10 · `awt` — El toolkit nativo

**Pregunta:** ¿Cómo pinta y despacha eventos el toolkit nativo?
**Lección:** 47 de 79 · **Sección:** `10-gui` · **Fase:** B7 · **Estado:** listo · **Guía:** [`01-awt.md`](lessons/10-gui/01-awt.md)
**⚡:** Simulación de partículas con render activo (`BufferStrategy`), bucle de juego y FPS medidos

- Historia: AWT [1.0] con componentes pesados (*peers* nativos) y por qué nació Swing encima.
- `Toolkit`, `Frame`, `Canvas`, `Panel`; layout managers (`BorderLayout`, `FlowLayout`, `GridLayout`,
  `GridBagLayout`, `CardLayout`) y cómo escribir uno propio.
- Modelo de eventos por delegación [1.1]: listeners, adapters, `EventQueue` y el hilo que despacha.
- Pintado: `paint` frente a `update` frente a `repaint`, pintado pedido por el sistema frente al pedido por la app,
  parpadeo y doble buffer.
- Render activo con `BufferStrategy` y `VolatileImage` para bucles de juego; aceleración por hardware
  (pipelines OpenGL y Metal [17] en macOS).
- Java2D aplicado a componentes: `Graphics2D`, `RenderingHints`, transformaciones, clipping.
- Integración con el escritorio: `Robot`, `SystemTray`, `Desktop` y `Taskbar` [9] (JEP 272), portapapeles,
  drag and drop (`java.awt.datatransfer`, `java.awt.dnd`), impresión con `PrinterJob`.
- HiDPI [9] (JEP 263), modo headless y qué falla en un servidor sin pantalla (`HeadlessException`).
- Particularidades de macOS: barra de menú, `-Xdock`, `apple.awt.*`.
- Applets: [dep 9], deprecados para remoción en [17] (JEP 398). 🎤 Por qué murieron (plugin del navegador, seguridad).

### 10 · `swing` — JFC por dentro

**Pregunta:** ¿Cómo está armado Swing y por qué un solo hilo?
**Lección:** 48 de 79 · **Sección:** `10-gui` · **Fase:** B7 · **Estado:** listo · **Guía:** [`02-swing.md`](lessons/10-gui/02-swing.md)
**⚡:** Editor de texto con resaltado de sintaxis, deshacer/rehacer y compilación en segundo plano con `SwingWorker`

- Componentes ligeros: todo se pinta en Java sobre un único peer pesado (`JFrame`, `JRootPane`, `JLayeredPane`,
  glass pane).
- Arquitectura modelo + UI delegate: `ComponentUI`, modelos (`ButtonModel`, `ListModel`, `TableModel`,
  `Document`, `TreeModel`) separados de la vista.
- **La regla del Event Dispatch Thread**: por qué Swing no es thread-safe, `invokeLater` frente a
  `invokeAndWait`, detectar violaciones con un `RepaintManager` propio.
- `SwingWorker` (progreso, `publish`/`process`, cancelación); `javax.swing.Timer` frente a `java.util.Timer`.
- `JTable` a fondo: renderers, editores, `RowSorter`, filtros, modelos grandes y virtualización.
- `JTree`, `JList`, `JComboBox` con modelos propios.
- Texto: `Document`, `StyledDocument`, `JTextPane`, `JEditorPane` con HTML, resaltado y `UndoManager`.
- `Action`, key bindings (`InputMap`/`ActionMap`) frente a `KeyListener`; menús y aceleradores.
- Layouts: `BoxLayout`, `GroupLayout`, `SpringLayout`; MigLayout como referencia externa.
- Pintado propio en `paintComponent`, `JLayer` [7] para decoradores, `Painter` de Nimbus.
- Look and Feel: Metal, Nimbus, el del sistema; FlatLaf para Swing moderno.
- Fugas de memoria por listeners y cómo encontrarlas con un heap dump (enlaza con `memory`).
- Pruebas de GUI: AssertJ Swing.

🎤 ¿Por qué la UI se congela cuando hago una consulta en un `ActionListener`, y cómo se arregla?

### 10 · `javafx` — La GUI moderna fuera del JDK

**Pregunta:** ¿Qué cambió con JavaFX y cómo se usa hoy fuera del JDK?
**Lección:** 49 de 79 · **Sección:** `10-gui` · **Fase:** B7 · **Estado:** listo · **Guía:** [`03-javafx.md`](lessons/10-gui/03-javafx.md)
**⚡:** **Mini VisualVM**: se conecta por Attach API + JMX a otra JVM y grafica heap, hilos y GC en vivo

- Historia: JavaFX Script → JavaFX 2 [2011] → incluido en el JDK de Oracle 8 → **fuera desde 11**, ahora como
  OpenJFX con su propio ciclo de versiones (21, 25…). Dos formas de usarlo: dependencias `org.openjfx` desde
  Maven o un JDK que ya lo trae (los builds `fx` de Zulu).
- Módulos (`javafx.base`, `.graphics`, `.controls`, `.fxml`, `.media`, `.web`, `.swing`) y el lío del module
  path frente al classpath (el famoso "JavaFX runtime components are missing").
- Ciclo de vida de `Application`: `init`, `start`, `stop`; el hilo del launcher frente al **JavaFX Application
  Thread**; `Platform.runLater`.
- Scene graph: `Stage`, `Scene`, `Node`, `Parent`; panes de layout (`BorderPane`, `GridPane`, `VBox`,
  `StackPane`).
- **Properties y bindings**: `ObservableValue`, `InvalidationListener` frente a `ChangeListener`, evaluación
  perezosa, bindings bidireccionales, `Bindings`, listeners débiles y fugas.
- Colecciones observables (`ObservableList`, `FilteredList`, `SortedList`) y `TableView`/`ListView` con
  virtualización de celdas.
- FXML, controladores, inyección con `@FXML`; Scene Builder.
- Estilos con CSS, pseudo-clases propias, skins y controles propios.
- Concurrencia: `Task`, `Service`, `ScheduledService` y la interfaz `Worker`.
- `Canvas` frente al scene graph; animaciones (`Timeline`, transiciones, `AnimationTimer`); gráficas
  (`javafx.scene.chart`); 3D básico.
- `WebView` (WebKit embebido) y puente Java ↔ JavaScript; `javafx.media`.
- Interoperabilidad: `SwingNode` (Swing dentro de FX) y `JFXPanel` (FX dentro de Swing), cada uno con su hilo.
- Distribución: `jlink` con módulos de FX y `jpackage` (enlaza con `clibuild`).
- Panorama: Gluon y GraalVM para móvil, Compose Multiplatform y SWT como alternativas.
- Pruebas de GUI: TestFX.

🎤 Diferencias de modelo de hilos entre Swing y JavaFX, y qué pasa si mezclas ambos.

### Transversal GUI

- La misma app (visor de tareas con tabla, filtro y carga en segundo plano) en AWT, Swing y JavaFX.
- Arquitecturas de presentación: MVC, MVP y MVVM, y cuál encaja con cada toolkit.
- Accesibilidad: Java Access Bridge, `AccessibleContext` y su equivalente en FX.

---

## 11-web

Web desde las tripas. **Build:** nivel 2 · **Fase:** B8 · 2 lecciones.

### 11 · `httpraw` — HTTP desde un socket

**Pregunta:** ¿Qué es HTTP visto desde un socket?
**Lección:** 50 de 79 · **Sección:** `11-web` · **Fase:** B8 · **Estado:** listo · **Guía:** [`01-httpraw.md`](lessons/11-web/01-httpraw.md)
**⚡:** **Mini servlet container**: HTTP/1.1, filtros, sesiones y despacho

- HTTP/1.1 sobre `ServerSocket`: request line, headers, cuerpo, `Content-Length`, chunked, keep-alive.
- El mismo servidor con NIO y con hilos virtuales; medición de carga.
- `com.sun.net.httpserver` (y su uso por `jwebserver`).
- HTTP/2 y HTTP/3 en concepto: multiplexación y por qué cambia el modelo de hilos.

### 11 · `servlets` — Contenedores de servlets

**Pregunta:** ¿Cómo funciona un contenedor de servlets?
**Lección:** 51 de 79 · **Sección:** `11-web` · **Fase:** B8 · **Estado:** listo · **Guía:** [`02-servlets.md`](lessons/11-web/02-servlets.md)
**⚡:** **Mini servlet container**: HTTP/1.1, filtros, sesiones y despacho

- Especificación: `Servlet`, ciclo de vida (`init`, `service`, `destroy`), un hilo por request y estado compartido.
- `ServletContext`, `ServletConfig`, `HttpServletRequest`/`Response` a fondo.
- Filtros (cadena, orden), listeners (contexto, sesión, request).
- Sesiones: cookies, `JSESSIONID`, reescritura de URL, replicación.
- `RequestDispatcher` (`forward` frente a `include`), errores y páginas de error.
- Async [3.0] y non-blocking IO [3.1]; multipart.
- `web.xml` frente a anotaciones; `ServletContainerInitializer` (así arranca Spring Boot sin `web.xml`).
- JSP compilado a servlet por Jasper: leer el `.java` generado.
- Jakarta WebSocket y Server-Sent Events.
- `javax.*` → `jakarta.*` (Jakarta EE 9) y su impacto en migraciones.
- Tomcat y Jetty embebidos: pipeline de Tomcat (Connector, Engine, Host, Context, Valves).

---

## 12-data

Persistencia. **Build:** nivel 2 · **Fase:** B8 · 2 lecciones.

SQLite y H2 en memoria para correr sin nada instalado; PostgreSQL y MySQL con Docker (`12-data/docker/`).

### 12 · `persistence` — JDBC, JPA y Hibernate por dentro

**Pregunta:** ¿Qué hacen JDBC, JPA y `@Transactional` por debajo?
**Lección:** 52 de 79 · **Sección:** `12-data` · **Fase:** B8 · **Estado:** listo · **Guía:** [`01-persistence.md`](lessons/12-data/01-persistence.md)
**⚡:** Reproducir y arreglar los bugs del `OrderService`: duplicados por check-then-act, publicar antes del commit, `@Data` en entidades, N+1
**🎯 Prioritaria** (ruta corta): `@Transactional` por dentro, N+1, aislamiento y locking optimista

Las entrevistas preguntan por transacciones y JPA aunque el puesto sea "Java"; aquí se ven sin Spring y luego se
explica lo que Spring agrega.

- JDBC a fondo: `DataSource`, pools (HikariCP por dentro), `PreparedStatement` y batch, transacciones a mano,
  niveles de aislamiento y sus anomalías (dirty read, non-repeatable read, phantom, lost update).
- Locking: optimista (`@Version`, `UPDATE … WHERE version = ?`) frente a pesimista (`SELECT … FOR UPDATE`,
  `SKIP LOCKED`); una transferencia bancaria con cada uno.
- Hibernate: contexto de persistencia (Unit of Work + Identity Map), *dirty checking*, escritura diferida hasta
  el flush (y la excepción con `IDENTITY` frente a `SEQUENCE`), `saveAndFlush`.
- LAZY frente a EAGER, **N+1** y `join fetch`/entity graphs, `LazyInitializationException`, proxies de
  Hibernate.
- Violación de restricción → transacción rollback-only: capturarla afuera y releer en una transacción nueva.
- Entidades: `equals`/`hashCode` con id generado, `@Data` de Lombok prohibido, no exponer entidades (DTOs).
- Patrón outbox transaccional, relay por polling o CDC; consumidor idempotente.
- Pruebas con Testcontainers y PostgreSQL frente a H2 (lo que H2 no detecta).

🎤 Revisión en vivo de un `OrderService`: duplicados, dinero, transacciones, publicación de eventos,
Lombok.

### 12 · `dataaccess` — Más allá de JPA (SQL mappers, DSLs, JDO y otros ORM)

**Pregunta:** ¿Qué hay más allá de JPA y cuándo conviene cada opción?
**Lección:** 53 de 79 · **Sección:** `12-data` · **Fase:** B8 · **Estado:** listo · **Guía:** [`02-dataaccess.md`](lessons/12-data/02-dataaccess.md)
**⚡:** La misma app con JDBC, JDBI, MyBatis, jOOQ, JPA y JDO: SQL generado, consultas por petición y benchmark

El mismo dominio (catálogo de productos y órdenes) implementado con cada familia, para comparar el SQL que se
escribe o se genera, cómo se mapea, qué se descubre al compilar y qué en runtime, y cómo mete cada una su "magia"
(reflexión, procesador de anotaciones, generación desde el esquema o *bytecode enhancement*).

**Familias y qué se practica:**

- **JDBC con ayudas**: Apache Commons DbUtils (`QueryRunner`, `ResultSetHandler`), Spring `JdbcTemplate` y
  `JdbcClient` (usados como librería, sin contenedor), **JDBI 3** (API fluida y SQL Objects por proxy), Sql2o.
- **SQL mappers**: **MyBatis** (sucesor de **iBatis**, que pasó al Attic de Apache en 2010): mappers XML y por
  anotaciones, SQL dinámico (`<if>`, `<foreach>`), `ResultMap`, caché de primer y segundo nivel, plugins
  (interceptores), MyBatis Dynamic SQL; MyBatis-Plus como extensión muy usada en Asia; **Doma 2** (DAOs generados
  por procesador de anotaciones).
- **DSLs de SQL con tipos**: **jOOQ** (genera clases desde el esquema; SQL como código Java; licencia dual: la
  edición open source cubre bases open source, las comerciales cubren Oracle, SQL Server y otras), **Querydsl**
  (el proyecto original está sin releases desde 2024 y sigue el fork de OpenFeign), Blaze-Persistence (CTEs,
  keyset pagination y entity views sobre JPA), Jinq, Exposed (Kotlin, como referencia).
- **Otros ORM**: **EclipseLink** (implementación de referencia de JPA, *weaving*), **Apache OpenJPA**, **Ebean**
  (enhancement en compilación, *query beans*), **Apache Cayenne** (modelador visual, ObjectContext), Apache
  Torque (generado desde XML), ActiveJDBC (Active Record con instrumentación), Reladomo (temporal, bitemporal).
- **JDO**: la otra especificación de persistencia de Java (JSR 12/243), ahora en Apache JDO 3.2.1 (2022);
  **DataNucleus** como implementación viva de JDO y JPA. Enhancement de bytecode, `PersistenceManager`, JDOQL;
  por qué JPA ganó la guerra de estándares.
- **Repositorios declarativos**: Spring Data JPA/JDBC, Micronaut Data (consultas generadas al compilar), Quarkus
  Panache, **Jakarta Data 1.0** (Jakarta EE 11): repositorios estándar sin Spring.
- **Reactivo y asíncrono**: R2DBC, Hibernate Reactive, clientes SQL de Vert.x; ¿siguen valiendo la pena con hilos
  virtuales [21]?
- **Infraestructura**: migraciones con **Flyway** y **Liquibase**; pools (**HikariCP**, c3p0, DBCP2, Tomcat
  JDBC) y por qué Hikari es rápido (`ConcurrentBag`, `FastList`, bytecode generado).
- **NoSQL con mapeo de objetos** (vistazo): Spring Data MongoDB, Morphia, Jakarta NoSQL / Eclipse JNoSQL.
- **Históricos** (solo para reconocerlos en código legado): iBatis, Apache OJB (Attic), Hibernate OGM (archivado),
  TopLink (origen de EclipseLink), EJB 2 entity beans.

**Estado verificado en Maven Central (2026-11-09):**

| Librería | Última estable (fecha) | En desarrollo | Estado |
|---|---|---|---|
| Hibernate ORM | 7.4.15.Final | 8.0.0.Beta4 (nov 2026) | ✅ Activa |
| EclipseLink | 5.0.2 | 6.0.0-M1 (nov 2026) | ✅ Activa |
| Apache OpenJPA | 4.1.1 (may 2025) | — | 🟡 Poca actividad |
| DataNucleus (core, JDO, JPA) | 6.0.11 (abr 2025) | — | ✅ Activa (repo con cambios en oct 2026) |
| Apache JDO (API) | 3.2.1 (may 2022) | — | 🟡 Especificación estable, sin cambios |
| MyBatis | 3.6.0 (oct 2026) | — | ✅ Activa |
| MyBatis Dynamic SQL | 2.0.0 (mar 2026) | — | ✅ Activa |
| MyBatis-Plus | 3.5.18 (oct 2026) | — | ✅ Activa |
| Doma 2 | 3.15.0 (nov 2026) | — | ✅ Activa |
| jOOQ | 3.21.9 (sep 2026) | — | ✅ Activa (licencia dual) |
| Querydsl (OpenFeign) | 7.7 (sep 2026) | — | ✅ Activa; el original (5.1.0, ene 2024) está parado |
| Blaze-Persistence | 1.6.20 (jul 2026) | — | ✅ Activa |
| Jinq | 2.0.3 (jun 2025) | — | 🟡 Poca actividad |
| JDBI 3 | 3.55.0 (sep 2026) | — | ✅ Activa |
| Sql2o | 1.9.2 (ago 2026) | — | ✅ Activa |
| Commons DbUtils | 1.8.1 (sep 2023) | — | 🟡 Estable, sin releases recientes |
| Spring JDBC (`JdbcClient`) | 7.0.10 | 7.1.0-RC2 (nov 2026) | ✅ Activa |
| Ebean | 19.6.0 (sep 2026) | — | ✅ Activa |
| Apache Cayenne | 4.2.3 (nov 2025) | 5.0-RC1 (nov 2026) | ✅ Activa |
| Apache Torque | 7.0 (ago 2025) | — | 🟡 Poca actividad |
| ActiveJDBC (JavaLite) | 3.5-j11 (nov 2024) | — | 🟡 Poca actividad |
| Reladomo | 18.1.0 (feb 2022) | — | 🟠 Sin releases desde 2022 |
| Exposed (Kotlin) | 1.6.1 (nov 2026) | — | ✅ Activa |
| Spring Data JPA/JDBC | 4.1.2 | 4.2.0-RC1 (oct 2026) | ✅ Activa |
| Micronaut Data | 5.2.5 (nov 2026) | — | ✅ Activa |
| Jakarta Data | 1.0.2 | 1.1.0-M4 (ago 2026) | ✅ Activa |
| Jakarta Persistence (API) | 3.2.0 | 4.0.0-M8 (nov 2026) | ✅ Activa |
| Quarkus Panache | 3.40.1 | 4.0.0.Beta3 (nov 2026) | ✅ Activa |
| Hibernate Reactive | 4.5.14.Final | 5.1.0.Beta1 (nov 2026) | ✅ Activa |
| Vert.x SQL clients | 5.2.3 (nov 2026) | — | ✅ Activa |
| R2DBC SPI | 1.0.0 (abr 2022) | — | 🟡 SPI estable; drivers aparte |
| Flyway | 13.12.1 (nov 2026) | — | ✅ Activa |
| Liquibase | 5.0.4 (ago 2026) | — | ✅ Activa |
| HikariCP | 7.1.0 (jun 2026) | — | ✅ Activa |
| c3p0 | 0.15.1 (nov 2026) | — | ✅ Activa |
| Commons DBCP2 | 2.14.0 (dic 2025) | — | ✅ Activa |
| Spring Data MongoDB | 5.1.2 | 5.2.0-RC1 (oct 2026) | ✅ Activa |
| Morphia | 2.5.3 (may 2026) | — | ✅ Activa |
| Eclipse JNoSQL | 1.2.0 | 2.0.0-M1 (nov 2026) | ✅ Activa |
| ORMLite | 6.1 (dic 2021) | — | 🟠 Sin releases desde 2021 |
| Speedment | 3.2.10 (ago 2020) | — | 🔴 Inactiva |
| Requery | 1.6.0 (may 2019) | — | 🔴 Inactiva |
| FluentJdbc | 1.8.6 (oct 2020) | — | 🔴 Inactiva |
| Hibernate OGM | 5.4.2.Final | — | 🔴 Repositorio archivado |
| iBatis | 3.0-beta-10 (feb 2010) | — | 🔴 Apache Attic (→ MyBatis) |
| Apache OJB | — | — | 🔴 Apache Attic |

> "Última estable" sin fecha: el metadato de Maven Central da la fecha de la última publicación del artefacto
> (que fue una preview); la fecha de la estable se confirma al fijar versiones en el `pom.xml`.

- **A fondo** (con ejercicios): JDBI, MyBatis, jOOQ, Querydsl, JDO con DataNucleus, Flyway, HikariCP.
- **Comparación** (misma app, menos ejercicios): EclipseLink, Ebean, Cayenne, Doma 2, Blaze-Persistence, Jakarta
  Data, R2DBC.
- **Vistazo o histórico**: el resto de la tabla.

🎤 JPA frente a MyBatis frente a jOOQ: ¿cuándo cada uno? ¿Qué es *bytecode enhancement* y quién lo usa?

---

## 13-logging

Logging. **Build:** nivel multi-módulo · **Fase:** B8 · 1 lección.

Un módulo por backend (`jul`, `logback`, `log4j2`) y uno con conflictos a propósito (`conflicts`), porque cada
uno necesita su propio classpath.

### 13 · `logging` — Logging desde el principio y por dentro

**Pregunta:** ¿Cómo funciona el logging en Java y por qué hay tantas librerías?
**Lección:** 54 de 79 · **Sección:** `13-logging` · **Fase:** B8 · **Estado:** listo · **Guía:** [`01-logging.md`](lessons/13-logging/01-logging.md)
**⚡:** Fachada de logging propia: providers por `ServiceLoader`, appender asíncrono con ring buffer, MDC que sobrevive a pools e hilos virtuales, comparada con Logback y Log4j 2

**Historia, porque explica el desorden actual:**

| Año | Pieza | Qué trajo |
|---|---|---|
| 80 | `System.out`/`System.err` | Nada de niveles ni destinos; todavía aparece en código legado |
| 1999–2001 | **Log4j 1.x** | Loggers jerárquicos, niveles, appenders, layouts; EOL en 2015 y con CVEs sin parche |
| 2002 | **`java.util.logging`** (JUL) [1.4] | Logging en el JDK con `Handler`, `Formatter`, `LogManager`, `logging.properties` |
| 2002 | Jakarta Commons Logging (JCL) | Fachada con descubrimiento dinámico; el "infierno de classloaders" |
| 2005 | **SLF4J** | Fachada con *binding* estático; mensajes parametrizados `{}` |
| 2006 | **Logback** | Implementación nativa de SLF4J, del autor de Log4j 1 |
| 2014 | **Log4j 2** | Reescritura: plugins, async loggers con LMAX Disruptor, logging sin basura |
| 81 | `System.Logger` [9] (JEP 264) | Fachada mínima del JDK, enrutable a cualquier backend |
| 2021 | **Log4Shell** (CVE-2021-44228) | Lookups JNDI en mensajes de log: el incidente que todos deben poder explicar |
| 2022 | SLF4J 2.x | API fluida, providers por `ServiceLoader` en lugar del binding estático |

Además, por si aparecen: JBoss Logging (Hibernate, Quarkus), tinylog y Flogger (Google).

**Las tripas:**

- Jerarquía de loggers por nombre, herencia de nivel y **additividad** (logs duplicados por appenders heredados).
- Niveles y su costo: `isDebugEnabled`, mensajes parametrizados, `Supplier`/lambdas, qué se evalúa aunque el
  nivel esté apagado.
- Appenders y handlers (consola, archivo, rolling por tamaño y fecha, syslog, socket), layouts y encoders,
  patrones (`%d %-5level [%thread] %logger{36} - %msg%n`), filtros, marcadores.
- **Información de ubicación** (clase, método, línea): por qué es cara (recorrer la pila; `StackWalker` [9]).
- **Logging asíncrono**: `AsyncAppender` de Logback (cola, descarte de TRACE/DEBUG/INFO cuando se llena,
  `neverBlock`) frente a los async loggers de Log4j 2 (ring buffer del Disruptor), y qué se pierde si la JVM muere.
- **Logging sin basura** de Log4j 2: reutilizar objetos con `ThreadLocal`, y medirlo con JMH y `-prof gc`.
- **MDC / ThreadContext**: correlation id por petición, cómo se pierde en pools y en `CompletableFuture`, cómo
  propagarlo (decorar el executor), y qué cambia con hilos virtuales (scoped values [25] en `concurrency25`).
- Configuración: archivos, recarga en caliente, cambiar niveles en runtime (JMX, endpoints), variables por entorno.
- **Bridges y el lío de dependencias**: `jcl-over-slf4j`, `jul-to-slf4j` (`SLF4JBridgeHandler` y el costo de
  JUL sin `LevelChangePropagator`), `log4j-over-slf4j`, `log4j-to-slf4j`, `log4j-slf4j2-impl`; ciclos infinitos
  al combinar puentes opuestos; "multiple SLF4J providers", "no providers found" y NOP; leer el árbol con
  `mvn dependency:tree` y excluir lo que sobra.
- Cómo encuentra cada fachada su implementación: binding estático de SLF4J 1.x, `ServiceLoader` en SLF4J 2.x y en
  `System.LoggerFinder`, propiedades de sistema en JCL y JUL.
- **Logging estructurado**: JSON con `logstash-logback-encoder`, `JsonTemplateLayout` de Log4j 2, ECS; correlación
  con trazas (OpenTelemetry, trace id y span id en el MDC).
- Logs en contenedores: a stdout (doce factores), rotación fuera de la app, costo del I/O síncrono.
- **Seguridad**: Log4Shell paso a paso (lookups, JNDI, por qué el parche fue quitar los lookups de los mensajes),
  inyección en logs (CRLF, entradas falsificadas), datos personales y secretos (enmascarar), logs como
  vector de DoS.
- **Los logs de la propia JVM** (no son de la app): unified logging `-Xlog` [9] (`gc`, `safepoint`,
  `class+load`, `os+container`), `jcmd VM.log` para cambiarlo en caliente, `hs_err_pid`, JFR como "log binario"
  de la JVM. Enlaza con `gc` y `clidiagnostics`.
- Logs de librerías que usan JUL o JBoss Logging dentro de una app con Logback (Hibernate, Tomcat, sqlite-jdbc).

🎤 ¿Por qué SLF4J y no Log4j directo? ¿Qué pasó con Log4Shell y por qué afectó a tanta gente que "no usaba
Log4j"? ¿Cómo se propaga un correlation id en código asíncrono?

---

## 14-libraries

Apache y librerías casi core. **Build:** nivel 2 · **Fase:** B8 · 1 lección.

### 14 · `apache` — Apache Commons y librerías casi core

**Pregunta:** ¿Qué librerías casi core debo dominar?
**Lección:** 55 de 79 · **Sección:** `14-libraries` · **Fase:** B8 · **Estado:** listo · **Guía:** [`01-apache.md`](lessons/14-libraries/01-apache.md)
**⚡:** Buscador de documentos con Lucene + Tika

| Librería | Qué se practica |
|---|---|
| commons-lang3 | `StringUtils`, `ObjectUtils`, builders de `equals`/`hashCode`/`toString` |
| commons-io | Utilidades de archivos, `Tailer`, `FileAlterationMonitor` |
| commons-text | `StringSubstitutor`, distancias de edición, escapes |
| commons-collections4 | `MultiValuedMap`, `MultiSet` (sustituye a `Bag`, en desuso desde 4.6), `BidiMap`; y el caso de la gadget chain |
| commons-codec | Base64, hex, hashes, Soundex |
| commons-csv | Lectura y escritura robusta de CSV |
| commons-compress | ZIP, TAR, GZIP, 7z |
| commons-cli | Parsear argumentos (enlaza con los tutoriales de CLI) |
| commons-pool2 / dbcp2 | Pools de objetos y de conexiones por dentro |
| commons-math | Estadística y álgebra lineal |
| HttpComponents 5 | Cliente HTTP con pools, comparado con el `HttpClient` del JDK |
| POI / PDFBox / Tika | Excel, PDF y detección de formatos |
| Lucene | Índice invertido por dentro, analyzers, scoring |
| Casi Apache | Guava, Jackson (el logging va en su propia lección, `logging`) |

---

## 15-design

Diseño: SOLID, patrones y arquitectura en core Java. **Build:** nivel 1 · **Fase:** B9 · 4 lecciones.

Todo con Java puro (JDBC, `ServiceLoader`, JPMS, servlets de `11-web`), sin Spring, para que se vea el
mecanismo y no la magia del framework. Cada patrón responde cuatro preguntas: qué problema resuelve, la versión
clásica, la versión con Java moderno (lambdas, records, sealed, enums) y **dónde aparece en el JDK**.

### 15 · `solid` — Principios y código limpio

**Pregunta:** ¿Cómo aplico SOLID y detecto cuándo se viola?
**Lección:** 56 de 79 · **Sección:** `15-design` · **Fase:** B9 · **Estado:** listo · **Guía:** [`01-solid.md`](lessons/15-design/01-solid.md)
**⚡:** Rescate de legado: una clase dios de 1,500 líneas, primero pruebas de caracterización y luego refactor guiado por patrones
**🎯 Prioritaria** (ruta corta): los cinco principios aplicados a la revisión de un `OrderService`

- **SRP, OCP, LSP, ISP, DIP**, cada uno con un ejemplo que lo viola, el refactor y la prueba que lo protege.
- LSP en el propio JDK: `List.of(...).add(...)` lanza `UnsupportedOperationException`; `Stack extends Vector`;
  `java.sql.Timestamp extends Date`. 🎤 El cuadrado y el rectángulo, resuelto con records inmutables.
- OCP con sealed: abierto o cerrado según quién agrega casos (expression problem: switch con patrones frente a
  polimorfismo).
- DIP sin framework: constructor injection, `Supplier`, `ServiceLoader`, composition root a mano.
- Más allá de SOLID: GRASP (experto en información, creador, bajo acoplamiento, alta cohesión), Ley de Demeter,
  Tell Don't Ask, DRY/KISS/YAGNI, composición frente a herencia.
- *Code smells* y el catálogo de *Refactoring* (Fowler, 2.ª ed.): extraer función, reemplazar condicional por
  polimorfismo, objeto parámetro, reemplazar primitivo por objeto (records como value objects).
- Trabajar con código legado (Feathers): *seams*, pruebas de caracterización, *sprout* y *wrap*.

### 15 · `gof` — Patrones de diseño (los 23 del GoF)

**Pregunta:** ¿Qué patrón uso, cómo se ve en Java moderno y dónde está en el JDK?
**Lección:** 57 de 79 · **Sección:** `15-design` · **Fase:** B9 · **Estado:** listo · **Guía:** [`02-gof.md`](lessons/15-design/02-gof.md)
**⚡:** Rescate de legado: una clase dios de 1,500 líneas, primero pruebas de caracterización y luego refactor guiado por patrones
**🎯 Prioritaria** (ruta corta): los nueve patrones más preguntados y cuándo no usarlos

| Grupo | Patrón → dónde vive en el JDK |
|---|---|
| Creacionales | Factory Method (`List.of`, `Calendar.getInstance`), Abstract Factory (`DocumentBuilderFactory`), Builder (`HttpClient.newBuilder`, `StringBuilder`), Prototype (`clone`), Singleton (`Runtime.getRuntime`) |
| Estructurales | Adapter (`Arrays.asList`, `InputStreamReader`), Bridge (JDBC `Driver`), Composite (AWT `Container`), Decorator (`java.io`, `Collections.synchronizedList`), Facade (`java.net.http.HttpClient`), Flyweight (caché de `Integer`, pool de `String`), Proxy (`java.lang.reflect.Proxy`) |
| De comportamiento | Chain of Responsibility (filtros de servlets, `java.util.logging.Handler`), Command (`Runnable`, `Callable`), Interpreter (`java.util.regex.Pattern`), Iterator, Mediator (`ExecutorService`), Memento (serialización), Observer (`PropertyChangeListener`, Flow API), State, Strategy (`Comparator`), Template Method (`AbstractList`, `HttpServlet.service`), Visitor (`FileVisitor`, `ElementVisitor` de `javax.lang.model`) |

- Versión moderna de cada uno: Strategy y Command como lambdas, Visitor reemplazado por sealed + switch, Singleton
  con enum, Builder frente a record, Observer con Flow [9], State con enums o sealed.
- Patrones más allá del GoF: Null Object y Special Case, Specification, Object Pool (`commons-pool2`), Dependency
  Injection, Event Bus, Pipeline.
- Antipatrones: God Object, Service Locator, Singleton como estado global, Anemic Domain Model, herencia para
  reutilizar código.

### 15 · `peaa` — Patrones de aplicaciones empresariales (Fowler)

**Pregunta:** ¿Qué hace un ORM por debajo (patrones de Fowler)?
**Lección:** 58 de 79 · **Sección:** `15-design` · **Fase:** B9 · **Estado:** listo · **Guía:** [`03-peaa.md`](lessons/15-design/03-peaa.md)
**⚡:** **Mini ORM** sobre JDBC: Data Mapper + Unit of Work + Identity Map + Lazy Load + Optimistic Lock, configurado con anotaciones

Los patrones de *Patterns of Enterprise Application Architecture* implementados sobre JDBC puro, para entender
qué hacen JPA, Hibernate y Spring Data por debajo.

| Grupo | Patrones |
|---|---|
| Lógica de dominio | Transaction Script, Domain Model, Table Module, Service Layer |
| Acceso a datos | Table Data Gateway, Row Data Gateway, Active Record, Data Mapper |
| Comportamiento O/R | **Unit of Work**, **Identity Map**, **Lazy Load** (virtual proxy, ghost, value holder) |
| Estructura O/R | Identity Field, Foreign Key Mapping, Association Table Mapping, Embedded Value, Serialized LOB, herencia en una tabla, una tabla por clase y una por clase concreta |
| Metadatos | Metadata Mapping, Query Object, **Repository** |
| Presentación web | MVC, Page Controller, **Front Controller**, Template View, Application Controller (enlaza con `servlets`) |
| Distribución | Remote Facade, **DTO** (enlaza con `mapping`) |
| Concurrencia offline | **Optimistic Offline Lock** (versión), Pessimistic Offline Lock, Coarse-Grained Lock |
| Estado de sesión | Client, Server y Database Session State |
| Base | Gateway, Mapper, Layer Supertype, Separated Interface, Registry, **Value Object**, **Money**, Special Case, Plugin, Service Stub |

🎤 Active Record frente a Data Mapper; qué es el *dirty checking* de Hibernate (Unit of Work) y el problema N+1
(Lazy Load).

### 15 · `architecture` — Arquitectura dentro de un proceso Java

**Pregunta:** ¿Cómo organizo un sistema en capas, hexagonal o DDD sin framework?
**Lección:** 59 de 79 · **Sección:** `15-design` · **Fase:** B9 · **Estado:** listo · **Guía:** [`04-architecture.md`](lessons/15-design/04-architecture.md)
**⚡:** Hexagonal + DDD: el mismo dominio con adaptadores CLI, HTTP y JDBC, reglas en ArchUnit y circuit breaker propio

- Capas, **hexagonal (puertos y adaptadores)**, Clean Architecture y Onion: el mismo dominio con un adaptador de
  CLI, otro HTTP (`httpserver` o servlet) y otro de persistencia (JDBC o memoria).
- Hacer cumplir las reglas: paquetes y módulos JPMS (`exports` solo de los puertos) y pruebas con **ArchUnit**.
- **DDD táctico**: Entity, Value Object (records), Aggregate y sus invariantes, Domain Event, Domain Service,
  Repository, Factory, Specification.
- CQRS y Event Sourcing en memoria: comandos, eventos, proyecciones y reconstrucción del estado.
- Monolito modular con JPMS; microkernel con plugins (`ServiceLoader` + classloaders aislados).
- Pipes and filters, event-driven dentro del proceso, outbox.
- Resiliencia entre componentes: se ve a fondo en `resilience` (`03-concurrency`).
- Patrones de integración (*Enterprise Integration Patterns*) en vistazo: mensaje, canal, router, agregador,
  idempotent receiver.

---

## 16-testing

Testing a fondo. **Build:** nivel multi-módulo · **Fase:** B9 · 4 lecciones.

Multi-módulo: `junit-legacy` (JUnit 3 y 4 + Vintage), `junit-modern` (JUnit 6, Mockito, herramientas) y
`mutation` (PIT). Versiones de referencia al 2026-11-10: **JUnit 6.1.3**, JUnit 4.13.2 (último 4.x, febrero de
2021), **Mockito 5.24.0**, **PIT 1.30.2**, AssertJ 3.27.7, TestNG 7.12.0.

### 16 · `junit` — De JUnit 3 a JUnit 6

**Pregunta:** ¿Qué cambió de JUnit 3 a JUnit 6 y cómo se extiende?
**Lección:** 60 de 79 · **Sección:** `16-testing` · **Fase:** B9 · **Estado:** listo · **Guía:** [`01-junit.md`](lessons/16-testing/01-junit.md)
**⚡:** Extensión propia de JUnit que reemplaza una `@Rule` de JUnit 4, con migración de una suite legada de JUnit 3/4 a 6

- **JUnit 3**: heredar de `TestCase`, métodos `testXxx` por convención de nombres (el ítem 39 de Effective
  Java), `setUp`/`tearDown`, `TestSuite`. Se ve porque sigue apareciendo en código legado.
- **JUnit 4** (2006): anotaciones (`@Test`, `@Before`, `@BeforeClass`, `@Ignore`), `@Test(expected, timeout)`,
  `@RunWith` y runners (`Parameterized`, `Suite`, `Enclosed`, `MockitoJUnitRunner`), `@Rule`/`@ClassRule`
  (`TemporaryFolder`, `ExpectedException`, `Timeout`, reglas propias), categorías, `Assume`. Por qué un solo
  runner por clase fue su límite.
- **JUnit 5** (2017): arquitectura **Platform + Jupiter + Vintage**, el `Launcher` y los *engines*; ciclo de vida
  (`@BeforeEach`, `@BeforeAll`, `@TestInstance(PER_CLASS)`), `@DisplayName`, `@Nested`, `@Tag`,
  `@Disabled`, condiciones (`@EnabledOnOs`, `@EnabledIf`), `assertAll`, `assertThrows`, `assertTimeout`
  frente a `assertTimeoutPreemptively`.
- Pruebas parametrizadas: `@ValueSource`, `@CsvSource`, `@CsvFileSource`, `@MethodSource`, `@EnumSource`,
  `@ArgumentsSource`, conversores y agregadores propios.
- Pruebas dinámicas (`@TestFactory`), `@RepeatedTest`, `@TempDir`, `@Timeout`, orden de métodos y de clases.
- **Modelo de extensiones**: `BeforeEachCallback`, `ParameterResolver`, `TestExecutionExceptionHandler`,
  `InvocationInterceptor`, `TestWatcher`, `ExtensionContext.Store`; registro declarativo, programático
  (`@RegisterExtension`) y automático (`ServiceLoader`). Escribir una extensión que reemplace a una `@Rule`.
- Ejecución en paralelo (`junit.jupiter.execution.parallel.*`, `@ResourceLock`), `junit-platform.properties`,
  suites con `@Suite`.
- **JUnit 6** (2025): Java 17 como mínimo, una sola versión para Platform, Jupiter y Vintage, anotaciones de
  nulabilidad JSpecify, soporte de funciones `suspend` de Kotlin, Vintage deprecado y limpieza de APIs
  deprecadas. Qué rompe al migrar de 5 a 6 (se verifica en el repo).
- Migración 4 → 5/6: Vintage para convivir, equivalencias (reglas → extensiones, runners → extensiones),
  OpenRewrite para automatizarla.
- Ejecutar sin IDE: Surefire y Failsafe, `ConsoleLauncher`, filtros por tag, reportes XML.
- TestNG como alternativa (grupos, dependencias entre pruebas, `@DataProvider`), y por qué JUnit ganó.

🎤 ¿Diferencias entre JUnit 4 y 5? ¿Qué reemplazó a `@Rule` y a `@RunWith`? ¿Cómo comparte estado una extensión?

### 16 · `mockito` — Dobles de prueba y Mockito por dentro

**Pregunta:** ¿Cómo funcionan los mocks y qué cambió en cada Mockito?
**Lección:** 61 de 79 · **Sección:** `16-testing` · **Fase:** B9 · **Estado:** listo · **Guía:** [`02-mockito.md`](lessons/16-testing/02-mockito.md)
**⚡:** Mini Mockito: proxies con `Proxy` y ByteBuddy, `when/thenReturn`, `verify` y matchers, para entender el `ThreadLocal` y la pila de matchers

- Taxonomía de Meszaros: dummy, stub, spy, mock y fake; pruebas de estado frente a pruebas de interacción;
  escuela clásica (Detroit) frente a mockista (Londres).
- **Mockito por versiones**:
  - 1.x (2008): proxies con CGLIB, `when/thenReturn`, `verify`.
  - 2.x (2016): ByteBuddy en lugar de CGLIB, soporte de lambdas de Java 8 en answers y matchers, *strict stubs*, mock maker *inline* opcional para clases `final`.
  - 3.x (2019): Java 8 como mínimo, `MockedStatic` (3.4) y `MockedConstruction` (3.5).
  - 4.x (2021): limpieza de APIs deprecadas.
  - **5.x (2023)**: mock maker *inline* por defecto (clases y métodos `final`), Java 11 como mínimo; en JDK 21+
    el aviso por carga dinámica de agentes (JEP 451) y cómo declarar Mockito como `-javaagent` en Surefire.
- API completa: `mock`, `spy`, `@Mock`/`@Spy`/`@InjectMocks`/`@Captor` con `MockitoExtension`, `when` frente a
  `doReturn` (spies y métodos `void`), `thenAnswer`, matchers (`any`, `eq`, `argThat`) y por qué no se mezclan
  con valores crudos, `ArgumentCaptor`, `verify` con `times`, `never`, `inOrder`, `verifyNoMoreInteractions`,
  `RETURNS_DEEP_STUBS`, BDDMockito (`given/then`), estrictitud (`UnnecessaryStubbingException`).
- **Por dentro**: cómo funciona `when(mock.metodo())` (la "invocación en curso" guardada en un `ThreadLocal`),
  la pila de matchers, subclases generadas con ByteBuddy frente a retransformación inline con un agente, cómo
  mockea `static` y constructores, por qué `equals`/`hashCode` no se pueden stubear.
- Malas prácticas: mockear lo que no es tuyo, mocks que devuelven mocks, pruebas que solo repiten la
  implementación, `@InjectMocks` que esconde dependencias, spies parciales.
- El resto del ecosistema: EasyMock (5.7, activo), **PowerMock** (sin releases desde 2020; no funciona bien con
  Java 9+), JMockit (inactivo), fakes escritos a mano, WireMock para HTTP, Testcontainers en lugar de mocks de
  infraestructura.

🎤 ¿Mock frente a stub frente a spy? ¿Cómo mockea Mockito una clase `final` o un método estático? ¿Por qué
`any()` y un valor literal no se pueden mezclar?

### 16 · `testingtools` — El resto de la caja de herramientas

**Pregunta:** ¿Qué más necesito para probar de verdad?
**Lección:** 62 de 79 · **Sección:** `16-testing` · **Fase:** B9 · **Estado:** listo · **Guía:** [`03-testingtools.md`](lessons/16-testing/03-testingtools.md)
**⚡:** Suite de pruebas completa del `OrderService`: propiedades con jqwik, integración con Testcontainers (PostgreSQL), HTTP simulado con WireMock, asincronía con Awaitility y reglas de capas con ArchUnit

- Aserciones: **AssertJ** (fluent, soft assertions, aserciones propias generadas), Hamcrest, Truth.
- Cobertura y análisis estático tienen lecciones propias: `coverage` y `codequality`.
- Pruebas de integración: Testcontainers (bases, Kafka, contenedores propios) frente a H2; WireMock;
  REST Assured; Awaitility para asincronía sin `sleep`.
- Property-based testing con **jqwik**: generadores, *shrinking*, invariantes.
- Pruebas de arquitectura con **ArchUnit** (enlaza con `architecture`).
- Pruebas de contrato (Pact, Spring Cloud Contract), approval/snapshot testing, pruebas de caracterización para
  legado.
- Pruebas de concurrencia (latch, repeticiones, jcstress; ver `jmm`) y de rendimiento (JMH, Gatling).
- Diseño de pruebas: pirámide frente a trofeo, test data builders y *object mothers*, pruebas lentas y
  *flaky* (cómo detectarlas y aislarlas), nombres que documentan, TDD en vivo.

### 16 · `pitest` — Pruebas de mutación

**Pregunta:** ¿Mis pruebas detectan defectos o solo ejecutan código?
**Lección:** 63 de 79 · **Sección:** `16-testing` · **Fase:** B9 · **Estado:** listo · **Guía:** [`04-pitest.md`](lessons/16-testing/04-pitest.md)
**⚡:** Llevar una lección del repo a 100 % de mutantes muertos (salvo equivalentes documentados) y meter PIT incremental en el build

- La idea: introducir defectos pequeños (mutantes) y ver si las pruebas los detectan. Estados: **killed**,
  **survived**, no coverage, timed out, memory error, run error. *Mutation score* frente a cobertura de líneas.
- **Cómo funciona PIT por dentro**: muta bytecode (ASM) en memoria, sin recompilar; primero mide cobertura por
  prueba y solo corre las pruebas que tocan cada mutante; lanza JVMs hijas (*minions*) para aislar mutantes que
  cuelgan o revientan la JVM.
- **Mutadores**: los de por defecto (conditionals boundary, negate conditionals, math, increments,
  invert negatives, return values: empty, false, true, null y primitive returns, void method calls), los grupos
  `STRONGER` y `ALL`, y los experimentales; leer el mutante exacto en el reporte HTML.
- **Mutantes equivalentes**: los que no cambian el comportamiento observable y por eso nunca mueren; cómo
  reconocerlos y cuándo aceptar un sobreviviente.
- Configuración en Maven (`pitest-maven`): `targetClasses`, `targetTests`, `mutators`, `threads`,
  `mutationThreshold`, `coverageThreshold`, `timestampedReports`, `excludedMethods`, `avoidCallsTo` (logging).
- JUnit 5/6 con el plugin `pitest-junit5-plugin` (1.2.3; su compatibilidad con JUnit 6 se verifica en el repo).
- Hacerlo usable en proyectos grandes: análisis incremental (`withHistory`), mutar solo lo cambiado en el PR
  (`scmMutationCoverage`), Arcmutate (extensiones comerciales: Git, Kotlin, Spring), límites por tiempo.
- **Descartes** (*extreme mutation*): vacía métodos completos para encontrar *pseudo-tested methods*, métodos que
  se ejecutan en las pruebas pero ninguna aserción los vigila.
- Flujo de trabajo: correr PIT sobre una lección de este repo, matar los sobrevivientes uno por uno y explicar
  en la prueba qué mutante mataba cada aserción nueva.

🎤 ¿Por qué el 90 % de cobertura no garantiza buenas pruebas? ¿Qué es un mutante sobreviviente y uno
equivalente? ¿Cómo meterías PIT en el CI sin que tarde una hora?

---

## 17-quality

Calidad de código. **Build:** nivel 4 · **Fase:** B9 · 2 lecciones.

Proyecto con todos los linters, formatters y la cobertura configurados en `config/`. Analiza su propio código
con olores a propósito y las lecciones que el `build.xml` de `20-ant` le copia. En el resto del curso solo
corre `-Xlint:all`.

### 17 · `coverage` — Cobertura de código

**Pregunta:** ¿Qué mide la cobertura y cómo la obtiene JaCoCo?
**Lección:** 64 de 79 · **Sección:** `17-quality` · **Fase:** B9 · **Estado:** listo · **Guía:** [`01-coverage.md`](lessons/17-quality/01-coverage.md)
**⚡:** La regla "prohibido `new BigDecimal(double)`" escrita en Checkstyle, PMD, SpotBugs y Error Prone, y un quality gate en Maven con JaCoCo, PIT y SpotBugs

Vive en `17-quality/`, junto con los linters.

- Qué mide cada métrica: instrucciones, ramas, líneas, métodos, clases y complejidad ciclomática; por qué la de
  ramas es la que importa y por qué 100 % no significa probado (enlaza con `pitest`).
- **JaCoCo por dentro**: agente *on-the-fly* (`-javaagent`, transforma clases al cargarse) frente a
  instrumentación offline (para entornos sin agente), **sondas** (un `boolean[]` por clase insertado en el
  bytecode), archivo `jacoco.exec`, *session id*, volcado por TCP o JMX desde una JVM viva.
- Con Maven: `prepare-agent`, `report`, `check` con reglas y umbrales por paquete o clase, `merge` y
  `report-aggregate` para multi-módulo, integración con Surefire y Failsafe (`argLine`).
- Filtros: qué excluye JaCoCo automáticamente (código sintético, `@Generated` de Lombok, partes de records,
  enums, try-with-resources, `switch` con strings) y cómo excluir a mano sin hacer trampa.
- Leer el reporte: diamantes amarillos (ramas parciales), líneas rojas, y cómo convertir eso en casos de prueba.
- Alternativas: OpenClover (5.x, activo), la cobertura de IntelliJ, Cobertura (sin releases desde 2015).
- Cobertura en el CI: umbrales que suben con el tiempo (*ratchet*), cobertura solo del código nuevo (Sonar),
  por qué un umbral global fijo invita a pruebas sin aserciones.

### 17 · `codequality` — Análisis estático y estilo

**Pregunta:** ¿Qué detecta cada herramienta de análisis estático y cómo se extiende?
**Lección:** 65 de 79 · **Sección:** `17-quality` · **Fase:** B9 · **Estado:** listo · **Guía:** [`02-codequality.md`](lessons/17-quality/02-codequality.md)
**⚡:** La regla "prohibido `new BigDecimal(double)`" escrita en Checkstyle, PMD, SpotBugs y Error Prone, y un quality gate en Maven con JaCoCo, PIT y SpotBugs

Vive en `17-quality/`: un proyecto Maven con todas las herramientas configuradas, que analiza las
lecciones que `ant sync-quality` le copia y su propio código con olores a propósito.

Versiones de referencia al 2026-11-10: Checkstyle 14.4.0, PMD 7.29.0, SpotBugs 4.10.5, Error Prone 2.52.0,
NullAway 0.14.3, JSpecify 1.0.1, Spotless (Maven) 3.11.0, google-java-format 2.0.0.

| Herramienta | Qué analiza | Cómo funciona por dentro |
|---|---|---|
| **Checkstyle** | Estilo y convenciones (nombres, imports, Javadoc, longitud, llaves) | Árbol sintáctico propio (ANTLR) y *checks* con patrón visitor |
| **PMD** | Malas prácticas, código muerto, complejidad, diseño; **CPD** para código duplicado | AST de Java y reglas en Java o en **XPath**; PMD 7 cambió la API de reglas |
| **SpotBugs** (sucesor de FindBugs) | Bugs reales: NPE probables, `equals` roto, recursos sin cerrar, sincronización inconsistente, `Integer ==` | Analiza **bytecode** (BCEL/ASM) con detectores y análisis de flujo |
| **Find Security Bugs** | Inyección SQL, XXE, criptografía débil, deserialización | Plugin de SpotBugs |
| **Error Prone** (Google) | Bugs en tiempo de compilación, con sugerencias de arreglo | **Plugin de javac**: `BugChecker` sobre el AST de `com.sun.source` |
| **NullAway** + **JSpecify** | Nulidad: `@Nullable`/`@NonNull`, `@NullMarked` | Checker de Error Prone; JSpecify como estándar de anotaciones (lo adoptan JUnit 6 y Spring 7) |
| **SonarQube / SonarCloud** | Todo lo anterior más deuda técnica, *quality gates* y código nuevo | Servidor + `sonar-maven-plugin`; importa reportes de JaCoCo |
| **Spotless** + google-java-format / Palantir | Formato automático | Reescribe el código; `spotless:check` en CI y `spotless:apply` en local |
| **OpenRewrite** | Refactors y migraciones automáticas (JUnit 4→6, Java 8→21, `javax`→`jakarta`) | Árbol sin pérdida (LST) y recetas |
| **Modernizer** | Uso de APIs legadas (`Vector`, Guava donde ya hay JDK) | Bytecode |
| **OWASP Dependency-Check** | Dependencias con CVEs conocidos | Compara coordenadas contra la base NVD |
| **ArchUnit** | Reglas de arquitectura como pruebas | Ver `architecture` |

- Integración en Maven: `check` que rompe el build frente a `report` informativo, en qué fase engancharlos,
  configuración compartida en un solo lugar (`17-quality/config/`) y supresiones (`@SuppressWarnings`, archivos de
  supresión, *baselines* para código legado).
- **Escribir reglas propias**: un check de Checkstyle, una regla de PMD en XPath y otra en Java, un detector de
  SpotBugs y un `BugChecker` de Error Prone, todos para la misma regla (por ejemplo: "prohibido `new
  BigDecimal(double)`"), comparando qué ve cada uno: texto, AST o bytecode.
- Cuándo cada herramienta: estilo (Checkstyle, Spotless), bugs al compilar (Error Prone), bugs en bytecode
  (SpotBugs), diseño y duplicados (PMD), visión de conjunto (Sonar).
- Falsos positivos, ruido y cómo meter análisis estático en un proyecto legado sin bloquear a nadie.

🎤 ¿Qué diferencia hay entre analizar código fuente y bytecode? ¿Cómo introducirías calidad en un legado con
10,000 avisos?

---

## 18-maven

Maven. **Build:** nivel 4 · **Fase:** B10 · 2 lecciones.

Versiones de referencia al 2026-11-10: **Maven 3.10.0** (estable) y **Maven 4.0.0-rc-7** (candidata).

### 18 · `maven` — Maven a fondo

**Pregunta:** ¿Cómo resuelve Maven dependencias, fases y módulos?
**Lección:** 66 de 79 · **Sección:** `18-maven` · **Fase:** B10 · **Estado:** listo · **Guía:** [`01-maven.md`](lessons/18-maven/01-maven.md)
**⚡:** Plugin `champion-maven-plugin` que genera el índice de lecciones y ejercicios del README, más una core extension que mide el tiempo de cada mojo

- Convención sobre configuración: estructura estándar de directorios, coordenadas (GAV + packaging +
  classifier), SNAPSHOT frente a release, rangos de versiones (y por qué evitarlos).
- **Ciclos de vida** `clean`, `default` y `site`; fases frente a goals; *bindings* por packaging; qué corre
  exactamente con `mvn verify` (`help:describe`, `-X`).
- POM: herencia (parent) frente a agregación (modules), **POM efectivo** (`help:effective-pom`),
  interpolación de propiedades, `${project.*}`, `${revision}` (CI-friendly versions) y `flatten-maven-plugin`.
- **Dependencias**:
  - Scopes (`compile`, `provided`, `runtime`, `test`, `system`, `import`) y cómo se propagan transitivamente.
  - **Mediación "nearest wins"** (frente a "highest wins" de Gradle), con el caso que rompe en runtime.
  - `dependencyManagement`, **BOMs** (`import`), exclusiones, `optional`.
  - `dependency:tree`, `dependency:analyze` (usadas sin declarar y declaradas sin usar),
    `enforcer` (`dependencyConvergence`, `requireUpperBoundDeps`, versión de Java y de Maven).
- Repositorios: local (`~/.m2`), remotos, mirrors, `settings.xml`, credenciales cifradas, Nexus y Artifactory,
  `-o` offline, `-U`, resolución de SNAPSHOTs.
- Perfiles: activación por JDK, SO, propiedad o archivo; por qué abusar de ellos es un olor.
- Multi-módulo y **reactor**: orden de build, `-pl`, `-am`, `-amd`, `-rf`, `-T 1C` (builds en paralelo).
- Plugins del día a día: compiler (`release`, procesadores de anotaciones, `--enable-preview`), resources
  (filtering), surefire frente a failsafe (`*Test` frente a `*IT`), jar, source, javadoc, shade, assembly,
  exec, dependency, versions (`display-dependency-updates`), toolchains (compilar o probar con otra JDK), jacoco,
  pitest.
- Maven Wrapper (`mvnw`), `.mvn/maven.config` y `.mvn/jvm.config`.
- Publicar: `install` frente a `deploy`, firmar con GPG, Maven Central (Central Portal), `distributionManagement`.
- **Maven 4** [rc]: POM de build frente a POM de consumidor, `modelVersion` 4.1.0, `<subprojects>`, inferencia
  del parent, requiere Java 17 para correr, `mvnup` para migrar; probarlo sobre este mismo repo.

🎤 Dos librerías traen versiones distintas de Jackson: ¿cuál gana y cómo lo controlas? ¿Diferencia entre
`dependencyManagement` y `dependencies`? ¿Qué es un BOM?

### 18 · `mavenadvanced` — Plugins, extensiones y el núcleo de Maven

**Pregunta:** ¿Cómo extiendo Maven con plugins y extensiones?
**Lección:** 67 de 79 · **Sección:** `18-maven` · **Fase:** B10 · **Estado:** listo · **Guía:** [`02-mavenadvanced.md`](lessons/18-maven/02-mavenadvanced.md)
**⚡:** Plugin `champion-maven-plugin` que genera el índice de lecciones y ejercicios del README, más una core extension que mide el tiempo de cada mojo

Vive en `18-maven/extensions/`: un plugin, una core extension y un proyecto consumidor que los usa.

- Arquitectura: Maven Core, Maven Resolver (antes Aether), el modelo (`Model`, `ModelBuilder`), Plexus frente a
  Sisu/JSR-330 para inyección, `MavenSession`, `MavenProject`, el classloading de plugins (cada plugin con su
  realm aislado, ClassWorlds).
- **Escribir un plugin**:
  - Packaging `maven-plugin`, una clase `AbstractMojo` con `@Mojo`, `@Parameter` (`property`,
    `defaultValue`, `required`), `@Component`/inyección, fase por defecto, `requiresDependencyResolution`.
  - Leer el proyecto y sus dependencias, generar fuentes y agregarlas al build
    (`project.addCompileSourceRoot`), fallar el build con `MojoFailureException` frente a
    `MojoExecutionException`.
  - Descriptor generado (`plugin.xml`) con `maven-plugin-plugin`; goal `help` autogenerado.
  - Pruebas: `maven-invoker-plugin` (proyectos de prueba reales) y `maven-plugin-testing-harness`.
  - La API nueva de plugins de Maven 4 (`org.apache.maven.api`), inmutable.
- **Extensiones**:
  - *Build extensions* (`<extensions>true</extensions>` en un plugin): ciclos de vida y packagings propios
    (`components.xml` / `LifecycleMapping`).
  - *Core extensions* en `.mvn/extensions.xml`: `AbstractMavenLifecycleParticipant` (`afterProjectsRead`,
    `afterSessionEnd`), `EventSpy`, `ExecutionListener`; casos reales (Develocity, maven-buildtime, polyglot).
  - *Wagon* y transportes del Resolver.
- **Arquetipos**: crear uno desde un proyecto (`archetype:create-from-project`), `archetype-metadata.xml`,
  propiedades requeridas.
- Procesadores de anotaciones dentro de Maven: `annotationProcessorPaths`, orden con Lombok y MapStruct,
  incrementalidad.
- Rendimiento del build: `-T`, caché de builds (Maven Build Cache Extension), perfiles de tiempo, mvnd (Maven
  Daemon).
- Reproducibilidad y seguridad de la cadena de suministro: `outputTimestamp`, verificación de checksums y
  firmas, SBOM con CycloneDX, `dependency-check`.
- Gradle como contraste: se ve a fondo en `gradle` y `gradleadvanced`.

---

## 19-gradle

Gradle. **Build:** nivel 4 · **Fase:** B10 · 2 lecciones.

Fuera del agregador de Maven: `mirror/` (DSL de Kotlin, recibe código del curso), `groovy/` (DSL de Groovy) y
`extensions/` (proyecto sencillo para plugins).

### 19 · `gradle` — Gradle con DSL de Groovy y de Kotlin

**Pregunta:** ¿Cómo funciona Gradle y en qué se diferencia de Maven?
**Lección:** 68 de 79 · **Sección:** `19-gradle` · **Fase:** B10 · **Estado:** listo · **Guía:** [`01-gradle.md`](lessons/19-gradle/01-gradle.md)
**⚡:** Portar el `champion-maven-plugin` a un plugin binario de Gradle (Java y Kotlin), con TestKit y tarea cacheable

Versión de referencia al 2026-11-10: **Gradle 9.9.0**. Vive en `19-gradle/mirror/` (DSL de Kotlin) y
`19-gradle/groovy/` (DSL de Groovy).

- **Ejercicio de espejo**: copiar lecciones del curso a `gradle-mirror` con `ant sync-gradle`, armar el build
  equivalente y demostrar con `ant verify-mirror` que compila y prueba igual (mismas pruebas, mismos resultados,
  mismas clases). Cada diferencia que aparezca (versiones resueltas, flags, recursos) se explica.

- Modelo: proyecto, tareas y el **grafo de tareas** (DAG); las tres fases: inicialización (`settings.gradle(.kts)`),
  configuración y ejecución, y el error clásico de hacer trabajo en la fase de configuración.
- DSL de Groovy frente a DSL de Kotlin: dinámico frente a tipado, autocompletado, `buildscript` frente al
  bloque `plugins {}`; Kotlin es el default para builds nuevos desde Gradle 8.2.
- Plugin `java` y `java-library`: source sets, tareas (`compileJava`, `test`, `jar`, `build`, `check`),
  configuraciones de dependencias (`implementation`, `api`, `compileOnly`, `runtimeOnly`, `testImplementation`,
  `annotationProcessor`) y por qué `api` frente a `implementation` importa en multi-proyecto.
- **Resolución de conflictos**: "highest wins" frente al "nearest wins" de Maven, `dependencyInsight`,
  `dependencies`, restricciones (`constraints`), versiones `strictly`/`require`/`prefer`, exclusiones,
  capacidades.
- **Catálogos de versiones** (`gradle/libs.versions.toml`), platforms y BOMs (`platform()`,
  `enforcedPlatform()`), dependency locking, verificación de dependencias (checksums y firmas).
- **Toolchains** de Java con aprovisionamiento automático; `--release`; preview features.
- Multi-proyecto: `include`, configuración compartida y por qué `allprojects`/`subprojects` es un antipatrón.
- Gradle Wrapper (`gradlew`, `gradle-wrapper.properties`, verificación del checksum del distributable),
  daemon, `--offline`, `--refresh-dependencies`, `--scan`.
- Tareas de uso diario: `test` con filtros, `application` (`run`), `jar` con manifiesto, `javadoc`, `publishing`
  a Maven Central con `maven-publish` y `signing`.

🎤 ¿Diferencia entre `api` e `implementation`? ¿Por qué Gradle y Maven pueden elegir versiones distintas de la
misma dependencia?

### 19 · `gradleadvanced` — Plugins, caché y extensiones de Gradle

**Pregunta:** ¿Cómo extiendo Gradle con tareas, plugins y caché?
**Lección:** 69 de 79 · **Sección:** `19-gradle` · **Fase:** B10 · **Estado:** listo · **Guía:** [`02-gradleadvanced.md`](lessons/19-gradle/02-gradleadvanced.md)
**⚡:** Portar el `champion-maven-plugin` a un plugin binario de Gradle (Java y Kotlin), con TestKit y tarea cacheable

Vive en `19-gradle/extensions/`, un proyecto sencillo hecho solo para escribir y probar plugins.

- **Configuración perezosa**: Provider API (`Property`, `Provider`, `map`, `flatMap`), registrar tareas con
  `tasks.register` frente a crearlas, *configuration avoidance*.
- **Tareas propias**: clases con `@Input`, `@InputFiles`, `@OutputFile`, `@OutputDirectory`, `@Nested`,
  `@Internal`; tareas **incrementales** (`InputChanges`); `up-to-date` frente a `FROM-CACHE`.
- **Build cache** local y remoto, y qué hace a una tarea cacheable; **configuration cache** y sus restricciones.
- **Plugins**:
  - Scripts aplicados, convention plugins en `buildSrc` frente a `build-logic` con `includeBuild` (composite
    builds).
  - Plugins binarios en Java y en Kotlin con `java-gradle-plugin`: `Plugin<Project>`, *extensions*
    (`project.extensions.create`), tareas que el plugin registra, publicación en el Plugin Portal.
  - Pruebas con **TestKit** (`GradleRunner`) y pruebas funcionales.
  - Settings plugins e init scripts; `Worker API` para paralelizar dentro de una tarea.
- Transformaciones de artefactos, variantes y atributos (cómo Gradle elige el JAR correcto para una JVM o
  plataforma).
- Rendimiento: build scans, profiling (`--profile`), paralelismo, daemon y su memoria.
- Gradle frente a Maven en una tabla: modelo, extensión, caché, conflictos, reproducibilidad, curva de aprendizaje.

---

## 20-ant

Apache Ant. **Build:** nivel 4 · **Fase:** B10 · 1 lección.

Fuera del agregador de Maven.

### 20 · `ant` — Apache Ant (tutorial con build.xml)

**Pregunta:** ¿Cómo era el build antes de Maven y cómo se migra?
**Lección:** 70 de 79 · **Sección:** `20-ant` · **Fase:** B10 · **Estado:** listo · **Guía:** [`01-ant.md`](lessons/20-ant/01-ant.md)
**⚡:** Migrar un build de Ant + Ivy a Maven y a Gradle, comparando los JARs byte a byte

Vive en `20-ant/`: un tutorial `.md` y un `build.xml` con ejercicios sencillos. Ant 1.10.18 (septiembre de 2026)
e Ivy 2.6.0 (julio de 2026) siguen vivos pero son legado: se estudian para leer builds viejos (migraciones desde
Java 6) y porque `maven-antrun-plugin` sigue en uso.

- Conceptos mínimos: proyecto, targets, `depends`, `default`, propiedades **inmutables** (la primera asignación
  gana), paths, filesets y selectores, condiciones (`if`/`unless`), `macrodef`.
- Tareas que se usan en los ejercicios: `copy`, `sync`, `delete`, `mkdir`, `replaceregexp`, `checksum`, `exec`,
  `javac`, `jar`, `zip`.
- **Ejercicio 1**: copiar una lección de un proyecto a otro (por ejemplo de `02-language` a `17-quality` para
  lintearla), cambiando el paquete con `replaceregexp` y verificando la copia con `checksum`.
- **Ejercicio 2**: migrar de Maven a Gradle: copiar fuentes y pruebas a `19-gradle/mirror` y lanzar ambos builds
  con `exec` para comparar resultados.
- **Ejercicio 3**: generar un entregable en otro directorio (estructura, JAR, documentación, `README`) e
  inicializar ahí un repositorio de git con un primer commit.
- **Ejercicio 4**: verificar que las versiones de dependencias coinciden en todos los `pom.xml` del repo.
- **Ejercicio 5**: target `clean` de todo el monorepo o de secciones específicas
  (`ant clean -Dsections=02-language,19-gradle`): borrar residuos de construcción (`target/`, `build/`, `.gradle/`,
  `out/`, `bin/`, `*.class`, logs, dumps `*.hprof` y `*.jfr`) con `fileset`/`dirset`, `delete` con
  `includeemptydirs`, un modo de prueba que solo lista lo que borraría (`-Ddry.run=true`) y el espacio liberado al
  final. Comparar con `mvn clean` y `gradle clean`, que solo limpian su propio proyecto.
- **Ejercicio 6**: exportar un repo de tutorial con secciones seleccionadas
  (`ant export-tutorial -Dsections=01-unit-testing,02-language -Dexport.dir=../java-tutorial`):
  - Copiar solo código fuente (`src/`), `pom.xml`, `*.md` de las secciones y los wrappers necesarios para que el
    repo exportado compile solo.
  - Excluir lo interno y lo personal: `CLAUDE.md`, `.claude/`, `.idea/`, `.run/`, `*.code-workspace`, `.sdkmanrc`,
    `CHECKLIST.md`, `docs/` y todos los residuos de construcción (reusar los patrones del ejercicio 5).
  - Generar un `pom.xml` agregador con solo los módulos exportados (plantilla con `copy` + `filterset` o
    `replaceregexp`) y un `README.md` reducido a las secciones elegidas.
  - Inicializar el repo con `git init` y un primer commit, y verificar que el export construye con `./mvnw verify`.
- Contexto: tarea propia en Java (`Task`), Ivy para dependencias, `maven-antrun-plugin` y cuándo es razonable.

---

## 21-docs

Documentación. **Build:** nivel 4 · **Fase:** B10 · 1 lección.

### 21 · `javadoc` — Documentación del código y su HTML

**Pregunta:** ¿Cómo documento una API y personalizo el HTML que genera Javadoc?
**Lección:** 71 de 79 · **Sección:** `21-docs` · **Fase:** B10 · **Estado:** listo · **Guía:** [`01-javadoc.md`](lessons/21-docs/01-javadoc.md)
**⚡:** Doclet propio que genera el índice de lecciones en Markdown, más un taglet `@java` que pinta la versión como insignia y una hoja de estilos del repo

- Comentarios de documentación: dónde van (`/** */`), primera oración como resumen, HTML permitido, `{@code}`,
  `{@link}`/`{@linkplain}`, `{@value}`, `{@inheritDoc}`, `{@literal}`, `{@index}`, `{@summary}` [10],
  `{@systemProperty}` [12], `{@return}` [16].
- Etiquetas de bloque: `@param` (incluidos parámetros de tipo `<T>`), `@return`, `@throws`, `@see`, `@since`,
  `@deprecated` junto con `@Deprecated(since, forRemoval)`, `@author`, `@version`, `@serial*`, `@hidden`,
  `@implSpec`, `@implNote`, `@apiNote` (las que usa el propio JDK).
- **`{@snippet}` [18]** (JEP 413): fragmentos en línea o externos, regiones, resaltado y enlaces dentro del código,
  validación al compilar.
- Comentarios en Markdown [23] (JEP 467, `///`): radar, ver `language25`.
- Documentar paquetes (`package-info.java`), módulos (`module-info.java`), records (`@param` en el
  encabezado), enums, anotaciones y la página `overview.html`.
- **Generar el HTML**:
  - A pelo con `javadoc -d`, `--source-path`, `--module-source-path`, `-subpackages`, `-private`/`-package`.
  - `-link` y `-linkoffline` a la documentación del JDK, `-linksource`, `-Xdoclint:all` (y `-Xdoclint` en
    `javac`), búsqueda integrada.
  - Con Maven: `maven-javadoc-plugin` (`javadoc:javadoc`, `javadoc:jar` para publicar en Central, `aggregate`
    para multi-módulo, `additionalOptions`); javadoc.io.
- **Personalizar el HTML generado** ("plantilla"):
  - Estilos: `--main-stylesheet`/`-stylesheetfile` y `--add-stylesheet`; recursos con `-docfilessubdirs`;
    `-header`, `-footer`, `-bottom`, `-top`, `-doctitle`, `-windowtitle`; el tema claro y oscuro del Javadoc
    moderno. Cuáles existen en cada JDK se verifica en el lab.
  - **Etiquetas propias**: `-tag nombre:lugares:"Encabezado"` y *taglets* con `jdk.javadoc.doclet.Taglet`
    (por ejemplo `@ejercicio` o `@version-java` que pinten una insignia).
  - **Doclets propios** con `jdk.javadoc.doclet.Doclet` y `DocletEnvironment` (el modelo de `javax.lang.model`
    y el árbol de `com.sun.source.doctree`): generar Markdown, un índice JSON o reportes de cobertura de
    documentación. La API vieja `com.sun.javadoc` se removió en [13].
  - Post-procesar el HTML cuando las opciones no alcanzan.
- Más allá de Javadoc: Maven Site (`site`, reportes), AsciiDoc con Asciidoctor, documentación de APIs REST
  (OpenAPI), ADRs y README como documentación viva.

🎤 ¿`@apiNote` frente a `@implNote` frente a `@implSpec`? ¿Cómo evitas que un ejemplo en Javadoc se quede
desactualizado (`{@snippet}` externo con pruebas)?

---

## 22-cli-labs

Labs de CLI. **Build:** nivel 5 · **Fase:** B5 · sin lecciones propias.

Es el material práctico de `tutorials/` y del lab de `gc`. Contiene las apps víctima
(leak, deadlock, CPU al 100 %, pinning, OOM, descriptores) y scripts que comparan las cinco JDK (`gc/`, `cli/`, `debug/`, `jar/`).
Resultados medidos en su [`README.md`](../22-cli-labs/README.md).

---

## 23-legacy-jdks

Versiones y migraciones. **Build:** nivel 5 · **Fase:** B11 · 1 lección.

### 23 · `versions` — Versiones de 6 a 25 y migraciones

**Pregunta:** ¿Qué cambió de 6 a 25 y cómo se migra?
**Lección:** 72 de 79 · **Sección:** `23-legacy-jdks` · **Fase:** B11 · **Estado:** listo · **Guía:** [`01-versions.md`](lessons/23-legacy-jdks/01-versions.md)
**⚡:** Migrar de punta a punta una app de pedidos escrita en Java 8 (JAXB, `javax`, Nashorn, flags de CMS) a 21: inventario con `jdeps` y `jdeprscan`, una prueba de humo en cada LTS y un informe de rupturas

- Matriz de **6 a 25**: qué se agregó, qué se deprecó y qué se removió en cada versión. Ver
  [matriz de LTS](LegacyJdks.md#qué-trajo-cada-lts). Java 6 y 7 entran porque todavía hay sistemas legados que migrar desde ahí.
- Trampas de migración en cada salto y cómo detectarlas (`jdeps`, `jdeprscan`, `--release`):
  - 6/7 → 8: PermGen → metaspace, `substring`, try-with-resources y diamante [7].
  - 8 → 11: módulos Java EE y CORBA removidos, `InaccessibleObjectException`, flags de GC, JavaFX fuera.
  - 11 → 17: encapsulamiento fuerte, CMS y Nashorn removidos.
  - 17 → 21 → 25: SecurityManager deshabilitado, avisos de agentes dinámicos, `Unsafe`, ZGC no generacional
    removido.
- `javax` → `jakarta` y los paquetes que siguen siendo del JDK (`javax.sql`, `javax.crypto`, `javax.net.ssl`).
- Actualizar lo que se engancha al JDK: Lombok, Mockito, JaCoCo, agentes APM.
- Orden de una migración con Spring: Boot 2.7 → JDK 17 → Boot 3; OpenRewrite para automatizarla; springfox →
  springdoc; Spring Security 6 con `SecurityFilterChain`; HttpClient 4 → 5.
- Modelo de releases: cada seis meses, LTS cada dos años desde 17; distribuciones (Oracle, Temurin, Zulu,
  Corretto) y licencias.

🎤 "¿Qué flags rompen el arranque en 17? ¿Cómo pruebas una migración?"

---

## 24-ci

Integración continua. **Build:** nivel 5 · **Fase:** B11 · 1 lección.

### 24 · `jenkins` — Integración continua con Jenkins en un contenedor

**Pregunta:** ¿Cómo armo un pipeline de CI reproducible para un repo Java?
**Lección:** 73 de 79 · **Sección:** `24-ci` · **Fase:** B11 · **Estado:** listo · **Guía:** [`01-jenkins.md`](lessons/24-ci/01-jenkins.md)
**⚡:** Pipeline completo del repo en Jenkins dockerizado: matriz de JDK 8–25, espejo Gradle verificado, quality gate y labs de CLI

Vive en `24-ci/`: un Jenkins en Docker que construye este mismo repo.

- Jenkins en Docker: controller y agente, volumen de `JENKINS_HOME`, agentes por SSH, inbound o Docker; Docker
  dentro del pipeline (socket montado frente a Docker-in-Docker) y sus riesgos.
- **Configuration as Code** (JCasC) y plugins declarados en un archivo, para que el Jenkins sea reproducible.
- **Jenkinsfile declarativo**: `agent`, `stages`, `steps`, `post`, `environment`, `options` (timeouts,
  reintentos), `when`, `parallel`, **`matrix`** (el build en JDK 8, 11, 17, 21 y 25), `input` para aprobaciones.
- Pipeline scripted y Groovy: cuándo hace falta, *CPS* y por qué no todo Groovy funciona dentro del pipeline,
  sandbox y aprobación de scripts.
- **Shared libraries** (`vars/`, `src/`): pasos propios reutilizables.
- Publicar resultados: JUnit, JaCoCo, PIT, PMD y SpotBugs (Warnings NG), archivar artefactos, fingerprints.
- Credenciales y secretos, multibranch y webhooks, caché de `~/.m2` entre builds.
- El pipeline del repo: curso con Maven → `ant sync-gradle` + `verify-mirror` → `ant sync-quality` + linters →
  labs de CLI en varias JDK.
- Contraste: GitHub Actions y GitLab CI con el mismo pipeline.

🎤 ¿Pipeline declarativo o scripted? ¿Cómo corres el build en varias versiones de Java a la vez?

---

## 25-interview

Remate de entrevista. **Build:** nivel 1 · **Fase:** B11 · 1 lección.

### 25 · `livecoding` — Entrevista de código en vivo

**Pregunta:** ¿Cómo resuelvo y pruebo código en vivo en 35 minutos?
**Lección:** 74 de 79 · **Sección:** `25-interview` · **Fase:** B11 · **Estado:** listo · **Guía:** [`01-livecoding.md`](lessons/25-interview/01-livecoding.md)
**⚡:** Cinco simulacros cronometrados de 35 minutos con retos tipo entrevista, pruebas sin JUnit y repreguntas

- Protocolo para 35–45 minutos: aclarar, casos borde primero, solución ingenua, mejorar, probar en voz alta.
- Escribir pruebas sin JUnit (un helper `check()`), como en las plataformas de live coding.
- Kit de Java para practicar en HackerRank o CoderPad: `BufferedReader` + `StringTokenizer` frente a `Scanner`, `ArrayDeque`,
  `PriorityQueue`, `TreeMap`, pila profunda con `new Thread(null, r, n, 1 << 26)`.
- Problemas tipo: tokenizar texto Unicode y calcular métricas en una sola pasada (media, máximo, mínimo sin
  inicializar en 0), top-k con heap, ventana deslizante y ring buffer, leer un archivo enorme en streaming,
  map-reduce particionando por hash.
- Repreguntas típicas: "exponlo como servicio", "¿y si no cabe en memoria?", "¿cómo lo paralelizas?".
- Revisión de código en vivo (con o sin IA): qué buscar primero (dinero, concurrencia, transacciones, nulos,
  fechas, pruebas que no prueban nada) y cómo priorizar los hallazgos.
- Simulacros cronometrados con retos tipo entrevista.

---

## 26-java25

Radar de Java 22 a 25. **Build:** radar 25 (multi-módulo con `release 25` y `--enable-preview`) · **Fase:** B12 · 5 lecciones.

Todo lo posterior a Java 21 vive aquí, en proyectos aparte, para que el núcleo del curso compile y corra en Java 21.
El agregador raíz solo incluye esta sección con el profile `java25`, que se activa solo al correr Maven con JDK 25;
la sección trae su propio `.sdkmanrc` (`java=25.0.4-tem`). Cada lección compara con lo que había en 21 y remite a
la lección del núcleo donde nace el tema.

### 26 · `language25` — El lenguaje después de 21

**Pregunta:** ¿Qué cambió en el lenguaje después de 21?
**Lección:** 75 de 79 · **Sección:** `26-java25` · **Fase:** B12 · **Estado:** listo · **Guía:** [`01-language25.md`](lessons/26-java25/01-language25.md)
**⚡:** Reescribir tres lecciones del núcleo con lo nuevo de 22–25 (Gatherers, ClassFile API, flexible constructors) y medir qué se gana

Viene de `patterns`, `oop` y del tutorial de `jshell`.

- Variables y patrones sin nombre `_` [22] (JEP 456): `catch (Exception _)`, lambdas, patrones de record.
- **Flexible constructor bodies** [25] (JEP 513): validar y calcular antes de `super(…)`; qué sigue prohibido.
- **Compact source files e instance `main`** [25] (JEP 512): programas sin clase ni `static`, `IO.println`.
- **Module import declarations** [25] (JEP 511): `import module java.base;` y sus ambigüedades.
- Patrones primitivos en `switch` e `instanceof` [pv 23–25] (JEP 507).
- Programas de varios archivos con el source launcher [22] (JEP 458).
- Comentarios de documentación en Markdown [23] (JEP 467).
- Lo que se retiró: String Templates (preview en 21 y 22, **retirados en 23**).

### 26 · `apis25` — APIs nuevas de 22 a 25

**Pregunta:** ¿Qué APIs nuevas trajeron 22 a 25 y qué reemplazan?
**Lección:** 76 de 79 · **Sección:** `26-java25` · **Fase:** B12 · **Estado:** listo · **Guía:** [`02-apis25.md`](lessons/26-java25/02-apis25.md)
**⚡:** Reescribir tres lecciones del núcleo con lo nuevo de 22–25 (Gatherers, ClassFile API, flexible constructors) y medir qué se gana

Viene de `functional`, `bytecode` y `security`.

- **Stream Gatherers** [24] (JEP 485): `Gatherer`, integrador, estado, combinador; los gatherers incluidos
  (`windowFixed`, `windowSliding`, `fold`, `scan`, `mapConcurrent`); escribir los propios.
- **ClassFile API** [24] (JEP 484): leer, transformar y generar clases sin ASM; el mismo ejemplo que `bytecode`
  resuelve con ASM en 21.
- **Stable Values** [pv 25] (JEP 502): inicialización perezosa que la JVM trata como constante.
- Criptografía: **KDF API** [25] (JEP 510), ML-KEM [24] (JEP 496) y ML-DSA [24] (JEP 497) post-cuánticos,
  codificación PEM [pv 25] (JEP 470).
- Vector API [inc] (JEP 508 en 25): SIMD desde Java y por qué sigue en incubadora.

### 26 · `concurrency25` — Concurrencia después de 21

**Pregunta:** ¿Cómo cambian scoped values y structured concurrency el código concurrente?
**Lección:** 77 de 79 · **Sección:** `26-java25` · **Fase:** B12 · **Estado:** listo · **Guía:** [`03-concurrency25.md`](lessons/26-java25/03-concurrency25.md)
**⚡:** El servidor de chat de `sockets` con scoped values y structured concurrency, corrido en 21 y en 25 con compact headers y caché AOT: tabla de memoria, arranque y pinning

Viene de `loom` y `logging`.

- **Scoped Values** [25] (JEP 506): reemplazo de `ThreadLocal` para hilos virtuales; `ScopedValue.where(…).run(…)`,
  rebinding, herencia en subtareas; el MDC de logging con scoped values.
- **Structured Concurrency** [pv 25] (JEP 505): `StructuredTaskScope`, *joiners*, cancelación y propagación de
  errores; comparación con `CompletableFuture` y `ExecutorService`.
- **Hilos virtuales sin pinning en `synchronized`** [24] (JEP 491): la misma carga medida en 21 y en 25.

### 26 · `jvm25` — La JVM de 22 a 25

**Pregunta:** ¿Qué cambió dentro de la JVM de 21 a 25 y cómo se mide?
**Lección:** 78 de 79 · **Sección:** `26-java25` · **Fase:** B12 · **Estado:** listo · **Guía:** [`04-jvm25.md`](lessons/26-java25/04-jvm25.md)
**⚡:** El servidor de chat de `sockets` con scoped values y structured concurrency, corrido en 21 y en 25 con compact headers y caché AOT: tabla de memoria, arranque y pinning

Viene de `classloading`, `memory`, `gc`, `clidiagnostics` y `versions`.

- **Compact Object Headers** [25] (JEP 519): de 12 a 8 bytes de header; medir con JOL el mismo objeto en 21 y en 25.
- **Caché AOT** de Leyden: carga y enlace anticipados [24] (JEP 483), ergonomía de línea de comandos [25] (JEP 514),
  perfiles de métodos [25] (JEP 515); medir el arranque frente a CDS en 21.
- GC: Shenandoah generacional [25] (JEP 521), ZGC solo generacional [24] (JEP 490).
- JFR en 25: perfilado por tiempo de CPU [exp] (JEP 509), muestreo cooperativo (JEP 518), medición y traza de
  métodos (JEP 520).
- Lo que se cierra: avisos por acceso a memoria con `sun.misc.Unsafe` [24] (JEP 498), SecurityManager
  deshabilitado [24] (JEP 486), fin del puerto x86 de 32 bits [25] (JEP 503).

### 26 · `ffm` — Memoria fuera del heap y código nativo

**Pregunta:** ¿Cómo salgo del heap y llamo código nativo?
**Lección:** 79 de 79 · **Sección:** `26-java25` · **Fase:** B12 · **Estado:** listo · **Guía:** [`05-ffm.md`](lessons/26-java25/05-ffm.md)
**⚡:** Binding a una librería C (sqlite3 o zlib) sin JNI

Viene de `04-jvm-internals`: la FFM API es final desde Java 22, así que vive aquí.

- `sun.misc.Unsafe`: qué hacía y su camino a la salida (JEP 471 [23], avisos JEP 498 [24]).
- **Foreign Function & Memory API** [22]: `Arena`, `MemorySegment`, `Linker`; llamar `strlen` y `qsort` de libc.
- `jextract` para generar bindings; comparación con JNI (`javac -h`).
- Vector API [inc 16–25].

---

## Tracks transversales

### Effective Java

Los 90 ítems de *Effective Java* (3.ª edición, la última publicada) mapeados a lecciones y releídos con Java
10–25, en [`EffectiveJava.md`](EffectiveJava.md). Resumen por capítulo:

| Capítulo | Ítems | Lecciones principales | Lo que más cambió |
|---|---|---|---|
| 2. Crear y destruir objetos | 1–9 | `oop`, `memory`, `gof` | Fábricas `of` [9], `Cleaner` y la muerte de `finalize` |
| 3. Métodos comunes | 10–14 | `oop`, `collections` | Records generan `equals`/`hashCode`/`toString` |
| 4. Clases e interfaces | 15–25 | `oop`, `immutability`, `patterns`, `modules` | Sealed + records reemplazan clases etiquetadas; JPMS |
| 5. Genéricos | 26–33 | `generics` | `var` y patrones de record genéricos |
| 6. Enums y anotaciones | 34–41 | `oop`, `annotations` | Switch exhaustivo; interfaces selladas |
| 7. Lambdas y streams | 42–48 | `functional` | `toList`, `mapMulti`, Gatherers |
| 8. Métodos | 49–56 | `exceptions`, `immutability`, `functional` | `List.copyOf`, `Optional` ampliado, `{@snippet}` |
| 9. Programación general | 57–68 | `basics`, `strings`, `ffm`, `jit` | Concatenación con indy, FFM en lugar de JNI |
| 10. Excepciones | 69–77 | `exceptions` | Helpful NPE, resultados sellados |
| 11. Concurrencia | 78–84 | `jmm`, `locks`, `executors`, `loom` | Hilos virtuales, `ExecutorService` cerrable |
| 12. Serialización | 85–90 | `serialization` | Records como proxy, filtros |

### Pruebas en cada lección

Desde `01-unit-testing`, todas las lecciones demuestran sus casos con pruebas; el `Main` es solo un
recorrido para leer. Los ejercicios siguen el ciclo stub → rojo → verde.

---

## Preguntas tipo entrevista

Ideas de preguntas y retos típicos de una entrevista senior de Java y la lección que los cubre. De aquí salen las
17 lecciones 🎯 (decisión 10 de [`Decisions.md`](Decisions.md)): `basics`, `strings`, `oop`, `collections`,
`exceptions`, `functional`, `jmm`, `locks`, `executors`, `loom`, `concurrencyproblems`, `memory`, `gc`, `clidebug`,
`persistence`, `solid` y `gof`. Cada una marca de 0 a 6 ejercicios 🎯 en su `Exercises.md`.

| Pregunta o reto | Lección |
|---|---|
| Contar un incidente de Java en producción: síntoma, evidencia, causa raíz, acción, verificación | `clidebug` |
| Contador con `volatile` que sigue mal | `jmm`, `locks` |
| `ThreadPoolExecutor` core 5 / max 10 / cola acotada, paso a paso | `executors` |
| Lento, parece colgado, CPU baja: thread dump frente a heap dump | `clidebug`, `locks` |
| Ascensores: 10 pisos, 2 cabinas, sin atender dos veces | `concurrencyproblems` |
| Caché con datos viejos | `resilience` |
| De 8 a 21, ¿qué cambió en memoria? Flags que rompen 17 | `memory`, `gc`, `versions` |
| Instancia en la nube que se reemplaza cada pocos días (fuga de descriptores) | `clidebug` |
| Revisión de un `OrderService`: duplicados, dinero, transacciones, Lombok | `persistence`, `basics`, `mapping` |
| Error de base de datos después de publicar el evento | `concurrencyproblems`, `persistence` |
| Palabra con mayor puntaje + media, máximo y mínimo en 35 min | `livecoding`, `strings` |
| Parallel streams frente a `CompletableFuture`, tamaño de pools | `executors` |
| Revisión de un PR con IA: numérico extremo (Poisson), `java.time`, memoria en stream infinito | `basics`, `datetime`, `memory` |
| Worker de fan-out: límite C con 5 réplicas, duplicados, hilos virtuales | `loom`, `concurrencyproblems`, `resilience` |
| Versiones, `equals`/`hashCode`, records, `Optional`, GC, CPU 100 %, `volatile`, pools, deadlock, fuga a las 48 h | `02-language`, `03-concurrency`, `04-jvm-internals`, `clidebug` |
| SOLID y los nueve GoF más preguntados | `solid`, `gof` |
| Spring y JPA: `@Transactional`, N+1, aislamiento, locking | `reflection`, `persistence` |
| Migración de Java 6 a 21, Jakarta EE, Servlets y JSP | `versions`, `servlets` |
| SOLID, TDD, patrones, clean architecture, DDD | `15-design` |

## Trazabilidad

Una fila por entrada del temario, agrupada por sección: su número global, su ⚡ (el miniproyecto que la cierra), cuántos ejercicios tiene su `Exercises.md` (— mientras no existe), la fase en que se escribe y su estado. Las ⚡ compartidas (`oop` / `patterns`, `jmm` / `locks`…) son un solo miniproyecto que cierra las dos lecciones. Cuando una lección cambia de estado se actualizan esta tabla, su entrada y [`CHECKLIST.md`](../CHECKLIST.md) en el mismo cambio.

**Revisión de consistencia (2026-12-12):** las 79 entradas tienen pregunta, sección, fase y estado; las 79 tienen ⚡ (las 17 que faltaban se definieron al cerrar B0, decisión 13 de [`Decisions.md`](Decisions.md)). Comprobado con un script, no a ojo.

**`tutorials`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 1 | `jshell` | REPL propio con la API de JShell que carga las clases de una sección y trae comandos del curso (`/lesson strings`) | 25 | B1 | listo |
| 2 | `clibuild` | Construir y distribuir la tienda sin Maven: script que compila con `javac` y `@argfiles`, empaqueta un JAR ejecutable, arma un runtime con `jlink` y un instalador con `jpackage`; `check.sh` verifica que el runtime pesa menos de 60 MB y arranca | 25 | B1 | listo |
| 3 | `decompile` | Catálogo "qué genera javac": 20 construcciones con su bytecode y su decompilación en tres decompiladores, verificado con pruebas | 25 | B1 | listo |
| 4 | `clidiagnostics` | **Tablero de una JVM en la terminal**: script que, con solo `jcmd` y `jstat`, muestra cada pocos segundos heap, GC, hilos, clases cargadas y la grabación JFR de una app víctima, y avisa cuando el old gen crece entre ciclos | 25 | B5 | listo |
| 5 | `clidebug` 🎯 | **Forense JVM**: una víctima en "producción" y solo puedes usar la CLI del JDK | 25 | B5 | listo |
| 6 | `climisc` | Tienda servida en HTTPS de punta a punta con la CLI: almacén y certificado con `keytool`, JAR firmado y verificado con `jarsigner`, sitio estático con `jwebserver`; `check.sh` falla si la firma o el certificado no validan | 25 | B5 | listo |

**`01-unit-testing`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 7 | `unittesting` | Conversor entre números romanos y arábigos hecho con TDD estricto, con un commit por cada paso rojo → verde → refactor | 25 | B2 | listo |

**`02-language`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 8 | `basics` 🎯 | Calculadora de precisión arbitraria con parser de expresiones y `BigDecimal` | 29 | B3 | listo |
| 9 | `strings` 🎯 | Pool de interning propio con `WeakReference`, comparado contra `String.intern` con JMH | 30 | B2 | listo |
| 10 | `oop` 🎯 | Evaluador de expresiones con records + sealed + switch, sin Visitor | 28 | B3 | listo |
| 11 | `immutability` | `Money` y `Order` inmutables a prueba de todo: copias defensivas, colecciones no modificables y builders que validan, con una batería de pruebas que intenta romperlos (reflexión excluida) y una prueba de publicación segura entre hilos | 25 | B3 | listo |
| 12 | `patterns` | Evaluador de expresiones con records + sealed + switch, sin Visitor | 25 | B3 | listo |
| 13 | `generics` | Contenedor de dependencias tipado con type tokens y super type tokens (`TypeRef<List<Order>>`), cotas recursivas y PECS en su API, sin un solo cast sin comprobar ni `@SuppressWarnings` en el código de usuario | 25 | B3 | listo |
| 14 | `exceptions` 🎯 | Jerarquía de errores de la tienda con traducción entre capas y un `Result<T, E>` sellado; un registro de fallos que conserva `cause` y `suppressed`, comparado con JMH contra excepciones sin stack trace | 25 | B3 | listo |
| 15 | `collections` 🎯 | `HashMap` propio con treeify, comparado con el del JDK | 26 | B3 | listo |
| 16 | `functional` 🎯 | Librería de Gatherers propios (ventanas, dedupe, rate limit) | 25 | B3 | listo |
| 17 | `datetime` | Calendario de entregas de la tienda: días hábiles por país con festivos, horario de verano, corte a las 14:00 en la zona del almacén y promesas de entrega calculadas con un `Clock` inyectado, probado en las transiciones de DST | 25 | B3 | listo |
| 18 | `io` | `tail -f` y `grep` de los logs de la tienda en Java puro: `WatchService`, `FileChannel` y `MappedByteBuffer` sobre un archivo de 1 GB, con lectura por líneas en UTF-8 sin cargarlo entero y una medición frente a `BufferedReader` | 25 | B3 | listo |
| 19 | `serialization` | Explotar y blindar: una gadget chain de juguete que ejecuta código al deserializar, el filtro (JEP 290 / 415) que la bloquea y la migración del mismo `Order` a JSON con versionado de esquema | 25 | B3 | listo |

**`03-concurrency`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 20 | `jmm` 🎯 | Pruebas jcstress que demuestran reordenamientos reales | 25 | B4 | listo |
| 21 | `locks` 🎯 | Pruebas jcstress que demuestran reordenamientos reales | 25 | B4 | listo |
| 22 | `concurrentcollections` | Inventario concurrente de la tienda: reservas y liberaciones de stock con `ConcurrentHashMap.compute`, sin sobreventa bajo 64 hilos, comparado con `synchronizedMap` y con una versión rota de check-then-act que la prueba atrapa | 25 | B4 | listo |
| 23 | `executors` 🎯 | Thread pool propio con work stealing | 25 | B4 | listo |
| 24 | `loom` 🎯 | Servidor de chat: hilos de plataforma frente a hilos virtuales bajo carga | 25 | B4 | listo |
| 25 | `concurrencyproblems` 🎯 | **Ascensores**: 10 pisos, N cabinas, despachador single-writer, fallas de cabina y prueba de carga que demuestre que ninguna petición se atiende dos veces | 25 | B4 | listo |
| 26 | `resilience` | Mini Resilience4j: timeout, retry con jitter, circuit breaker y bulkhead componibles, con un proveedor lento simulado y métricas | 25 | B4 | listo |

**`04-jvm-internals`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 27 | `classloading` | Hot reload de plugins con classloaders aislados | 25 | B5 | listo |
| 28 | `bytecode` | Ofuscador simple con ASM (y su versión con la ClassFile API en `apis25`) | 25 | B5 | listo |
| 29 | `memory` 🎯 | Detector de fugas: analizar un heap dump con la API de `jhsdb` o un parser HPROF propio | 25 | B5 | listo |
| 30 | `gc` 🎯 | **Olimpiadas GC**: misma carga × cada GC × cinco JDKs, parseo de logs y reporte | 25 | B5 | listo |
| 31 | `jit` | Laboratorio JMH de la JIT: inlining, megamorfismo, escape analysis y eliminación de bounds checks, cada uno con un benchmark, el log de `PrintCompilation`/`PrintInlining` que lo explica y la flag que lo desactiva | 25 | B5 | listo |

**`05-metaprogramming`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 32 | `reflection` | Mini contenedor de DI con scopes, detección de ciclos y proxies | 25 | B6 | listo |
| 33 | `annotations` | Mini contenedor de DI con scopes, detección de ciclos y proxies | 25 | B6 | listo |
| 34 | `annotationprocessing` | Generador de builders y mappers con errores de compilación propios | 25 | B6 | listo |
| 35 | `mapping` | Mapper propio en tres sabores (reflexión, `MethodHandle`, generado al compilar) medido con JMH contra MapStruct y ModelMapper | 25 | B6 | listo |
| 36 | `codegen` | Generador de DTOs y mappers para la tienda a partir de un esquema JSON propio, en dos versiones (JavaPoet emitiendo fuentes y ClassFile API emitiendo bytecode), con pruebas que compilan en memoria lo generado | 25 | B6 | listo |
| 37 | `agents` | Profiler-agente con ASM que inyecta medición de tiempos y escribe un flame graph | 25 | B6 | listo |

**`06-packaging`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 38 | `jar` | Inspector de JARs: parser del ZIP y del manifiesto, detector de clases duplicadas en el classpath y verificador de reproducibilidad | 25 | B6 | listo |

**`07-modules`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 39 | `modules` | La tienda modularizada: `domain`, `persistence` y `app` con `module-info`, un `ServiceLoader` para los medios de pago, un JAR multi-release y un runtime con `jlink`; prueba de que `app` no puede tocar internos de `domain` | 25 | B6 | listo |

**`08-jdk-apis`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 40 | `imaging` | Pipeline de filtros por CLI (blur, sepia, bordes, ASCII art) | 25 | B7 | listo |
| 41 | `sound` | Sintetizador: notación de texto a WAV y MIDI | 25 | B7 | listo |
| 42 | `networking` | Proxy HTTP con NIO | 25 | B7 | listo |
| 43 | `security` | Bóveda de archivos cifrados con AES-GCM y llaves derivadas de contraseña | 25 | B7 | listo |
| 44 | `xmltext` | Importador de catálogo XML de 500 MB con StAX validado contra XSD y blindado contra XXE, más facturas en tres idiomas con `MessageFormat`, `NumberFormat` y orden con `Collator` | 25 | B7 | listo |
| 45 | `platform` | Consola de operación de la tienda por JMX: MBeans propios con métricas y operaciones (vaciar caché, cambiar nivel de log), notificaciones y un cliente JMX remoto que los consulta | 25 | B7 | listo |

**`09-sockets`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 46 | `sockets` | Chat con protocolo binario propio en los seis modelos de servidor, con generador de carga y tabla C10K de hilos, memoria y p99 | 25 | B7 | listo |

**`10-gui`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 47 | `awt` | Simulación de partículas con render activo (`BufferStrategy`), bucle de juego y FPS medidos | 25 | B7 | listo |
| 48 | `swing` | Editor de texto con resaltado de sintaxis, deshacer/rehacer y compilación en segundo plano con `SwingWorker` | 25 | B7 | listo |
| 49 | `javafx` | **Mini VisualVM**: se conecta por Attach API + JMX a otra JVM y grafica heap, hilos y GC en vivo | 25 | B7 | listo |

**`11-web`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 50 | `httpraw` | **Mini servlet container**: HTTP/1.1, filtros, sesiones y despacho | 25 | B8 | listo |
| 51 | `servlets` | **Mini servlet container**: HTTP/1.1, filtros, sesiones y despacho | 25 | B8 | listo |

**`12-data`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 52 | `persistence` 🎯 | Reproducir y arreglar los bugs del `OrderService`: duplicados por check-then-act, publicar antes del commit, `@Data` en entidades, N+1 | 25 | B8 | listo |
| 53 | `dataaccess` | La misma app con JDBC, JDBI, MyBatis, jOOQ, JPA y JDO: SQL generado, consultas por petición y benchmark | 25 | B8 | listo |

**`13-logging`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 54 | `logging` | Fachada de logging propia: providers por `ServiceLoader`, appender asíncrono con ring buffer, MDC que sobrevive a pools e hilos virtuales, comparada con Logback y Log4j 2 | 25 | B8 | listo |

**`14-libraries`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 55 | `apache` | Buscador de documentos con Lucene + Tika | 25 | B8 | listo |

**`15-design`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 56 | `solid` 🎯 | Rescate de legado: una clase dios de 1,500 líneas, primero pruebas de caracterización y luego refactor guiado por patrones | 25 | B9 | listo |
| 57 | `gof` 🎯 | Rescate de legado: una clase dios de 1,500 líneas, primero pruebas de caracterización y luego refactor guiado por patrones | 25 | B9 | listo |
| 58 | `peaa` | **Mini ORM** sobre JDBC: Data Mapper + Unit of Work + Identity Map + Lazy Load + Optimistic Lock, configurado con anotaciones | 25 | B9 | listo |
| 59 | `architecture` | Hexagonal + DDD: el mismo dominio con adaptadores CLI, HTTP y JDBC, reglas en ArchUnit y circuit breaker propio | 25 | B9 | listo |

**`16-testing`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 60 | `junit` | Extensión propia de JUnit que reemplaza una `@Rule` de JUnit 4, con migración de una suite legada de JUnit 3/4 a 6 | 25 | B9 | listo |
| 61 | `mockito` | Mini Mockito: proxies con `Proxy` y ByteBuddy, `when/thenReturn`, `verify` y matchers, para entender el `ThreadLocal` y la pila de matchers | 25 | B9 | listo |
| 62 | `testingtools` | Suite de pruebas completa del `OrderService`: propiedades con jqwik, integración con Testcontainers (PostgreSQL), HTTP simulado con WireMock, asincronía con Awaitility y reglas de capas con ArchUnit | 25 | B9 | listo |
| 63 | `pitest` | Llevar una lección del repo a 100 % de mutantes muertos (salvo equivalentes documentados) y meter PIT incremental en el build | 25 | B9 | listo |

**`17-quality`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 64 | `coverage` | La regla "prohibido `new BigDecimal(double)`" escrita en Checkstyle, PMD, SpotBugs y Error Prone, y un quality gate en Maven con JaCoCo, PIT y SpotBugs | 25 | B9 | listo |
| 65 | `codequality` | La regla "prohibido `new BigDecimal(double)`" escrita en Checkstyle, PMD, SpotBugs y Error Prone, y un quality gate en Maven con JaCoCo, PIT y SpotBugs | 25 | B9 | listo |

**`18-maven`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 66 | `maven` | Plugin `champion-maven-plugin` que genera el índice de lecciones y ejercicios del README, más una core extension que mide el tiempo de cada mojo | 25 | B10 | listo |
| 67 | `mavenadvanced` | Plugin `champion-maven-plugin` que genera el índice de lecciones y ejercicios del README, más una core extension que mide el tiempo de cada mojo | 25 | B10 | listo |

**`19-gradle`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 68 | `gradle` | Portar el `champion-maven-plugin` a un plugin binario de Gradle (Java y Kotlin), con TestKit y tarea cacheable | 25 | B10 | listo |
| 69 | `gradleadvanced` | Portar el `champion-maven-plugin` a un plugin binario de Gradle (Java y Kotlin), con TestKit y tarea cacheable | 25 | B10 | listo |

**`20-ant`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 70 | `ant` | Migrar un build de Ant + Ivy a Maven y a Gradle, comparando los JARs byte a byte | 25 | B10 | listo |

**`21-docs`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 71 | `javadoc` | Doclet propio que genera el índice de lecciones en Markdown, más un taglet `@java` que pinta la versión como insignia y una hoja de estilos del repo | 25 | B10 | listo |

**`23-legacy-jdks`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 72 | `versions` | Migrar de punta a punta una app de pedidos escrita en Java 8 (JAXB, `javax`, Nashorn, flags de CMS) a 21: inventario con `jdeps` y `jdeprscan`, una prueba de humo en cada LTS y un informe de rupturas | 25 | B11 | listo |

**`24-ci`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 73 | `jenkins` | Pipeline completo del repo en Jenkins dockerizado: matriz de JDK 8–25, espejo Gradle verificado, quality gate y labs de CLI | 25 | B11 | listo |

**`25-interview`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 74 | `livecoding` | Cinco simulacros cronometrados de 35 minutos con retos tipo entrevista, pruebas sin JUnit y repreguntas | 25 | B11 | listo |

**`26-java25`**

| # | Lección | ⚡ | Ejercicios | Fase | Estado |
|---|---|---|---|---|---|
| 75 | `language25` | Reescribir tres lecciones del núcleo con lo nuevo de 22–25 (Gatherers, ClassFile API, flexible constructors) y medir qué se gana | 25 | B12 | listo |
| 76 | `apis25` | Reescribir tres lecciones del núcleo con lo nuevo de 22–25 (Gatherers, ClassFile API, flexible constructors) y medir qué se gana | 25 | B12 | listo |
| 77 | `concurrency25` | El servidor de chat de `sockets` con scoped values y structured concurrency, corrido en 21 y en 25 con compact headers y caché AOT: tabla de memoria, arranque y pinning | 25 | B12 | listo |
| 78 | `jvm25` | El servidor de chat de `sockets` con scoped values y structured concurrency, corrido en 21 y en 25 con compact headers y caché AOT: tabla de memoria, arranque y pinning | 25 | B12 | listo |
| 79 | `ffm` | Binding a una librería C (sqlite3 o zlib) sin JNI | 25 | B12 | listo |

---

## 🐉 Jefe final

**Intérprete de bytecode: leer `.class` y ejecutar un subconjunto de instrucciones.** Cruza `04-jvm-internals` (`bytecode`, `classloading`) y el tutorial `decompile`. **Fase:** B12 · **Estado:** listo (enunciado, stubs y contrato; sin solución) · **Enunciado:** [`Exercises.md`](../04-jvm-internals/src/main/java/dev/raul/oskar/learning/java/interpreter/Exercises.md).

Nueve hitos, cada uno con sus pruebas (58 en total): leer el `.class`, pila y variables, saltos, llamadas, objetos, arreglos y clases del
JDK, excepciones, `invokedynamic` y programas completos. Vive en el paquete `interpreter` de `04-jvm-internals` y su contrato corre
con `-Pboss`, fuera de `verify`.

---

## Matrices de referencia

### Matriz de recolectores

| GC | 8 | 11 | 17 | 21 | 25 |
|---|---|---|---|---|---|
| Serial | ✓ | ✓ | ✓ | ✓ | ✓ |
| Parallel | ✓ por defecto | ✓ | ✓ | ✓ | ✓ |
| CMS | ✓ | deprecado [9] | ✗ removido [14] | ✗ | ✗ |
| G1 | ✓ | por defecto desde [9] | ✓ | ✓ | ✓ |
| ZGC | — | experimental | producción [15] | generacional opcional | solo generacional [24] |
| Shenandoah | según build | backport en 11u | ✓ | ✓ | modo generacional [25] |
| Epsilon | — | experimental | ✓ | ✓ | ✓ |

> Comprobado con los builds instalados en macOS (`22-cli-labs/scripts/gc/compare.sh`): Zulu 8 no trae Shenandoah y Zulu 11 sí; ZGC no
> está en la 11 de macOS, porque ahí llegó en 14; Temurin 25 trae los dos.

### Matriz de LTS

Vive en [`LegacyJdks.md`](LegacyJdks.md#qué-trajo-cada-lts): qué trajo, qué deprecó y qué removió cada LTS de 6 a 25, junto con cómo se corren las JDK viejas.

