# Java Champion Review

Repaso de Java senior para entrevistas, de Java 8 (legacy) a **Java 21 LTS** (base), con Java 22–25 como radar: lenguaje, concurrencia, la JVM por
dentro, la CLI del JDK, build, empaquetado, APIs del JDK, web, persistencia, logging, diseño, testing y calidad.
Cada lección tiene código que corre, pruebas, de 25 a 40 ejercicios graduados **sin soluciones** y un miniproyecto
⚡ Saiyajin.

> **Estado:** estructura creada, contenido en desarrollo. El avance está en [`CHECKLIST.md`](CHECKLIST.md).

**Salto rápido:** [Documentos](#documentos) · [Requisitos](#requisitos) · [Cómo se usa](#cómo-se-usa) ·
[Índice de secciones](#índice-de-secciones) · [Convenciones](#convenciones)

## Documentos

| Documento | Para qué |
|---|---|
| [`docs/Temario.md`](docs/Temario.md) | Temario completo: 79 lecciones en 27 secciones, arquitectura, preguntas tipo entrevista, miniproyectos y decisiones |
| [`docs/EffectiveJava.md`](docs/EffectiveJava.md) | Los 90 ítems de *Effective Java* (3.ª ed.) llevados a Java 21 y 25 |
| [`CHECKLIST.md`](CHECKLIST.md) | Bitácora de avance por sección y por lección |

## Requisitos

- **JDK 21** (base del curso). Con SDKMAN, `sdk env` en la raíz lee [`.sdkmanrc`](.sdkmanrc).
- **JDK 25** solo para [`26-java25/`](26-java25/), el radar de Java 22–25 (tiene su propio `.sdkmanrc`).
- Opcionales para labs y comparaciones: JDK 8, 11, 17 y 21 (SDKMAN), Docker (bases de datos y Jenkins).
- No hace falta instalar Maven ni Gradle: el repo trae Maven Wrapper (3.10.0) y Gradle Wrapper (9.9.0).

## Cómo se usa

**En el IDE:**

- **IntelliJ IDEA**: abrir la carpeta raíz. Importa el agregador Maven, enlaza los tres proyectos de `19-gradle/` y
  registra `20-ant/build.xml`. El SDK del proyecto se llama `zulu-21`; si en tu IntelliJ tiene otro nombre,
  elígelo en *Project Structure*. `26-java25` se importa como proyecto Maven aparte y necesita JDK 25 como SDK
  de sus módulos (*Project Structure → Modules*).
- **VS Code**: abrir [`java-champion-review.code-workspace`](java-champion-review.code-workspace).
- Cada lección se corre dando play a su `main`, pero la verdad está en sus pruebas.

**En la terminal** (desde la raíz):

```bash
sdk env                                                   # JDK 21
./mvnw verify                                             # construye y prueba todos los proyectos Maven (con JDK 25 suma 26-java25)
./mvnw -f 02-language/pom.xml verify                      # una sección
./mvnw -f 02-language/pom.xml test -Dtest='*Strings*'     # pruebas de una lección
./mvnw -f 02-language/pom.xml exec:java -Dlesson=strings  # el Main de una lección
(cd 19-gradle/mirror && ./gradlew build)                  # proyectos Gradle (fuera del agregador)
ant -f 20-ant/build.xml                                   # Ant (fuera del agregador)
```

## Índice de secciones

El número del directorio es el orden de estudio. El nivel indica qué tan complejo es el build de la sección.

| Sección | Tema | Build | Lecciones | Temario |
|---|---|---|---|---|
| [`tutorials/`](tutorials/) | Tutoriales de herramientas del JDK | 0 · sin build | `jshell`, `clibuild`, `decompile`, `clidiagnostics`, `clidebug`, `climisc` | [ver](docs/Temario.md#tutorials-tutoriales-de-herramientas-del-jdk) |
| [`01-unit-testing/`](01-unit-testing/) | Pruebas unitarias desde el día uno | 1 · Maven simple | `unittesting` | [ver](docs/Temario.md#01-unit-testing-pruebas-unitarias-desde-el-día-uno) |
| [`02-language/`](02-language/) | Lenguaje de 8 a 25 | 1 · Maven simple | `basics`, `strings`, `oop`, `immutability`, `patterns`, `generics`, `exceptions`, `collections`, `functional`, `datetime`, `io`, `serialization` | [ver](docs/Temario.md#02-language-lenguaje-de-8-a-25) |
| [`03-concurrency/`](03-concurrency/) | Concurrencia | 1 · Maven simple | `jmm`, `locks`, `concurrentcollections`, `executors`, `loom`, `concurrencyproblems`, `resilience` | [ver](docs/Temario.md#03-concurrency-concurrencia) |
| [`04-jvm-internals/`](04-jvm-internals/) | La JVM por dentro | 2 · Maven + deps | `classloading`, `bytecode`, `memory`, `gc`, `jit` | [ver](docs/Temario.md#04-jvm-internals-la-jvm-por-dentro) |
| [`05-metaprogramming/`](05-metaprogramming/) | Metaprogramación | Multi-módulo | `reflection`, `annotations`, `annotationprocessing`, `mapping`, `codegen`, `agents` | [ver](docs/Temario.md#05-metaprogramming-metaprogramación) |
| [`06-packaging/`](06-packaging/) | Empaquetado: el JAR por dentro | 3 · empaquetado | `jar` | [ver](docs/Temario.md#06-packaging-empaquetado-el-jar-por-dentro) |
| [`07-modules/`](07-modules/) | Módulos (JPMS) | 3 · multi-módulo | `modules` | [ver](docs/Temario.md#07-modules-módulos-jpms) |
| [`08-jdk-apis/`](08-jdk-apis/) | Paqueterías especiales del JDK | 2 · Maven + deps | `imaging`, `sound`, `networking`, `security`, `xmltext`, `platform` | [ver](docs/Temario.md#08-jdk-apis-paqueterías-especiales-del-jdk) |
| [`09-sockets/`](09-sockets/) | Sockets: cliente-servidor frente a I/O asíncrono | 3 · multi-módulo | `sockets` | [ver](docs/Temario.md#09-sockets-sockets-cliente-servidor-frente-a-io-asíncrono) |
| [`10-gui/`](10-gui/) | GUI de escritorio | 2 · Maven + deps | `awt`, `swing`, `javafx` | [ver](docs/Temario.md#10-gui-gui-de-escritorio) |
| [`11-web/`](11-web/) | Web desde las tripas | 2 · Maven + deps | `httpraw`, `servlets` | [ver](docs/Temario.md#11-web-web-desde-las-tripas) |
| [`12-data/`](12-data/) | Persistencia | 2 · Maven + deps | `persistence`, `dataaccess` | [ver](docs/Temario.md#12-data-persistencia) |
| [`13-logging/`](13-logging/) | Logging | Multi-módulo | `logging` | [ver](docs/Temario.md#13-logging-logging) |
| [`14-libraries/`](14-libraries/) | Apache y librerías casi core | 2 · Maven + deps | `apache` | [ver](docs/Temario.md#14-libraries-apache-y-librerías-casi-core) |
| [`15-design/`](15-design/) | Diseño: SOLID, patrones y arquitectura en core Java | 1 · Maven simple | `solid`, `gof`, `peaa`, `architecture` | [ver](docs/Temario.md#15-design-diseño-solid-patrones-y-arquitectura-en-core-java) |
| [`16-testing/`](16-testing/) | Testing a fondo | Multi-módulo | `junit`, `mockito`, `testingtools`, `pitest` | [ver](docs/Temario.md#16-testing-testing-a-fondo) |
| [`17-quality/`](17-quality/) | Calidad de código | 4 · herramientas | `coverage`, `codequality` | [ver](docs/Temario.md#17-quality-calidad-de-código) |
| [`18-maven/`](18-maven/) | Maven | 4 · herramientas | `maven`, `mavenadvanced` | [ver](docs/Temario.md#18-maven-maven) |
| [`19-gradle/`](19-gradle/) | Gradle | 4 · Gradle | `gradle`, `gradleadvanced` | [ver](docs/Temario.md#19-gradle-gradle) |
| [`20-ant/`](20-ant/) | Apache Ant | 4 · Ant | `ant` | [ver](docs/Temario.md#20-ant-apache-ant) |
| [`21-docs/`](21-docs/) | Documentación | 4 · herramientas | `javadoc` | [ver](docs/Temario.md#21-docs-documentación) |
| [`22-cli-labs/`](22-cli-labs/) | Labs de CLI | 5 · CLI | — (apps víctima y scripts) | [ver](docs/Temario.md#22-cli-labs-labs-de-cli) |
| [`23-legacy-jdks/`](23-legacy-jdks/) | Versiones y migraciones | 5 · CLI | `versions` | [ver](docs/Temario.md#23-legacy-jdks-versiones-y-migraciones) |
| [`24-ci/`](24-ci/) | Integración continua | 5 · Docker | `jenkins` | [ver](docs/Temario.md#24-ci-integración-continua) |
| [`25-interview/`](25-interview/) | Remate de entrevista | 1 · Maven simple | `livecoding` | [ver](docs/Temario.md#25-interview-remate-de-entrevista) |
| [`26-java25/`](26-java25/) | Radar de Java 22 a 25 | Radar 25 · multi-módulo | `language25`, `apis25`, `concurrency25`, `jvm25`, `ffm` | [ver](docs/Temario.md#26-java25-radar-de-java-22-a-25) |

## Convenciones

- **Código en inglés, comentarios en español.** Identificadores, paquetes, directorios y módulos en inglés;
  comentarios, Javadoc, tutoriales, ejercicios y documentos en español.
- Paquete raíz: `dev.raul.oskar.learning.java`; cada lección es un subpaquete (`…java.strings`, `…java.locks`).
- Cada proyecto Maven es autocontenido (sin parent común); el `pom.xml` raíz solo agrega.
- Ejercicios: solución en `<lesson>/practice/ExNN<Name>.java` y prueba en el espejo de `src/test`. Los stubs lanzan
  `UnsupportedOperationException("ejercicio NN")`.
- Semáforo de ejercicios: 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · ⚡ Saiyajin · 🐉 jefe final · 🎤 pregunta
  de entrevista · 🎯 prioritario.
