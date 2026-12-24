# Versiones: Java 8 a 25

Versiones fijadas en el curso y de dónde salen. Revisada el **12 de diciembre de 2026** contra los `pom.xml`, los
wrappers y los `.sdkmanrc` del repo; no se volvió a consultar Maven Central. Lo marcado con ⚠️ se verifica al
desarrollar la sección.

**Salto rápido:** [Base](#versiones-fijadas-en-la-base) · [JDK](#jdk) · [Por sección](#por-sección) ·
[Por qué estas](#por-qué-estas-versiones) · [Cómo actualizar](#cómo-actualizar)

## Versiones fijadas en la base

| Pieza | Versión | Notas |
|---|---|---|
| JDK base | **21** (Zulu 21.0.12) | `.sdkmanrc` de la raíz (`java=21.0.12-zulu`); `release 21` en el núcleo (`01` a `25`) |
| JDK del radar | **25** (Temurin 25.0.4) | `26-java25/.sdkmanrc` (`java=25.0.4-tem`); `release 25` con `--enable-preview` |
| Maven | **3.10.0** | Por Maven Wrapper 3.3.4 (`distributionType=only-script`) en la raíz, `06-packaging` y `09-sockets` |
| Gradle | **9.9.0** | Un wrapper en cada proyecto de `19-gradle/` (`mirror`, `groovy`, `extensions`), con toolchain 21 |
| Ant | **1.10.18** | Con SDKMAN (`sdk install ant 1.10.18`), fuera del agregador; lo usa `20-ant` |
| JUnit | **6.1.3** | `junit.version` en cada `pom.xml`; BOM `org.junit:junit-bom` en Gradle |
| AssertJ | **3.27.7** | `assertj.version` |
| maven-compiler-plugin | **3.16.0** | Con `-Xlint:all` |
| maven-surefire-plugin | **3.6.1** | |
| exec-maven-plugin | **3.7.0** | `exec:java -Dlesson=<lección>` |

Las cinco versiones de JUnit, AssertJ y plugins están repetidas a propósito en los 23 `pom.xml` (sin parent común) y
hoy coinciden en todos (comprobado con `grep` el 12 de diciembre de 2026).

## JDK

Instaladas con SDKMAN en `~/.sdkman/candidates/java/`. Las usan los labs (`22-cli-labs`, por `JAVA_HOME`), las
toolchains de `23-legacy-jdks` y las comparaciones de los tutoriales. Cómo se corre cada una: [`LegacyJdks.md`](LegacyJdks.md).

| JDK | Identificador de SDKMAN | Para qué |
|---|---|---|
| 8 | `8.0.502.fx-zulu` | Lo legacy; con JavaFX incluido (`10-gui`) |
| 11 | `11.0.32.fx-zulu` | Labs y migraciones; con JavaFX |
| 17 | `17.0.16-zulu` | Labs y migraciones |
| 21 | `21.0.12-zulu` | Base del curso |
| 25 | `25.0.4-tem` | Radar (`26-java25`) |

## Por sección

Cada sección empieza con la base (compilador, Surefire, `exec`, JUnit y AssertJ). Las librerías del tema se agregan y
se fijan aquí **al empezar su fase**, no antes; la columna dice qué hay que fijar.

| Sección | Hoy | A fijar en su fase |
|---|---|---|
| `tutorials` | Las JDK de SDKMAN; **Vineflower 1.12.0** y **CFR 0.152** (JAR de Maven Central, bajados por `03-decompile/check.sh`; fijados para `decompile`) | Herramientas de `04-clidiagnostics` y `06-climisc` (B5) |
| `01-unit-testing`, `02-language`, `25-interview` | Base | JMH para el ⚡ de `strings` y las lecciones que midan, al resolverlos ⚠️ |
| `15-design` | Base + **H2 2.6.260** (la misma de `12-data`; para `peaa`) | ArchUnit si `architecture` lo usa (B9) |
| `03-concurrency` | Base | jcstress (B4) |
| `04-jvm-internals` | Base + **JOL 0.17** (`jol.version`, `jol-core`; fijada en RC 13 para `memory`) + **ASM 9.11.1** (`asm.version`; fijada para `bytecode`) | JMH (B5, `jit`) |
| `05-metaprogramming` | Base, multi-módulo + **Lombok 1.18.48**, **MapStruct 1.6.3** (con `lombok-mapstruct-binding` 0.2.0), **ModelMapper 3.2.8** y **Jackson 3.3.1** (`tools.jackson`) en `mapping` (fijados para `mapping`) + **ASM 9.11.1** en `agent` (la misma de `04-jvm-internals`; fijada para `agents`) + **JavaPoet 0.24.0** (`com.palantir.javapoet`), **ByteBuddy 1.18.17**, **FreeMarker 2.3.35** y **Velocity 2.5** en `core` (fijados para `codegen`) | OpenAPI Generator, xjc: al resolver sus ejercicios |
| `06-packaging`, `07-modules`, `09-sockets` | Base y wrapper propio en `06` y `09` | Plugins de empaquetado: shade, assembly, source, javadoc, gpg, jlink, jpackage (B6, B7) |
| `08-jdk-apis` | Base | — |
| `10-gui` | Base + **OpenJFX 21.0.13.1** (`javafx-controls` y `javafx-fxml`; la línea 21 es la que pide JDK 21; fijada para la sección) | TestFX, FlatLaf: al resolver sus ejercicios |
| `12-data` | Base + **H2 2.6.260** y **Hibernate ORM 7.4.18.Final** (Jakarta Persistence 3.2; fijadas en RC 16 para `persistence`) + **JDBI 3.56.0**, **MyBatis 3.6.0**, **jOOQ 3.21.10** (open source), **HikariCP 7.1.0**, **Flyway 13.15.0**, **slf4j-simple 2.0.20** y, solo al compilar, `spotbugs-annotations` 4.10.5 y `error_prone_annotations` 2.54.0 que pide JDBI (fijadas para `dataaccess`) | Drivers de PostgreSQL y MySQL, Testcontainers, Spring `JdbcClient`, DataNucleus: al resolver sus ejercicios |
| `11-web` | Base + **Tomcat 11.0.30** embebido (`tomcat-embed-core`, trae Jakarta Servlet 6.1; fijado para `servlets`) | Jetty 12 embebido (ejercicios) (B8) |
| `13-logging` | Base, multi-módulo + **SLF4J 2.0.20**, **Logback 1.6.10**, **Log4j 2.26.1**, **Commons Logging 1.4.0** y **maven-dependency-plugin 3.11.0** (copia jars para `conflicts`); `error_prone_annotations` 2.54.0 solo al compilar `log4j2` (fijados para `logging`) | LMAX Disruptor, `logstash-logback-encoder`, OpenTelemetry: al resolver sus ejercicios |
| `14-libraries` | Base + **commons** lang3 3.22.0, io 2.22.0, text 1.15.0, collections4 4.6.0, codec 1.23.0, csv 1.14.1, compress 1.28.0, cli 1.11.0, pool2 2.13.1, dbcp2 2.14.0 y math3 3.6.1; **HttpClient 5.7**, **POI 6.0.1**, **PDFBox 3.0.8**, **Tika 4.3.0** (core y los módulos pdf, microsoft y text), **Lucene 10.6.1**, **Guava 33.8.0-jre**; SLF4J 2.0.20 y Commons Logging 1.4.0 en `dependencyManagement`; H2 2.6.260 en pruebas y `spotbugs-annotations` 4.10.5 solo al compilar (fijados para `apache`) | — |
| `16-testing` | Base + **JUnit 4.13.2** y el motor Vintage de la BOM (en `junit-legacy`; fijado para `junit`) + **Mockito 5.25.0** y **maven-dependency-plugin 3.11.0** (en `junit-modern`, Mockito como `-javaagent`; fijados para `mockito`) + **jqwik 1.10.2**, **Awaitility 4.4.1**, **ArchUnit 1.5.1**, **WireMock 3.13.3** (standalone), **Testcontainers 2.0.5** (imagen `postgres:17-alpine`), **PostgreSQL JDBC 42.7.15**, **H2 2.6.260** y **slf4j-simple 1.7.36** (la API que trae Testcontainers) (en `junit-modern`; fijados para `testingtools`) + **PIT 1.31.1** (`pitest-maven` y `pitest-entry`) y **pitest-junit5-plugin 1.2.3** (en `mutation`; fijados para `pitest`; Descartes 1.3.4 solo en los ejercicios) | — |
| `17-quality` | Base + **JaCoCo 0.8.16** (`jacoco-maven-plugin` y `org.jacoco.core`; fijado para `coverage`) + **Checkstyle 14.5.0** (plugin 3.6.0), **PMD 7.30.0** (plugin 3.28.0), **SpotBugs 4.10.5** (plugin 4.10.5.0), **Error Prone 2.54.0**, **NullAway 0.14.4** y **JSpecify 1.0.1** (fijados para `codequality`) | Spotless, Find Security Bugs, Modernizer, Dependency-Check: al resolver sus ejercicios |
| `18-maven` | Base; `18-maven/extensions` con **maven-plugin-api** y **maven-core 3.10.0** (provided, la versión del wrapper), **maven-plugin-annotations** y **maven-plugin-plugin 3.16.0** y **javax.inject 1** (fijados para `mavenadvanced`) | Invoker, plugin-testing-harness, Build Cache, CycloneDX: al resolver sus ejercicios |
| `19-gradle`, `20-ant`, `21-docs` | Base, Gradle 9.9.0 (`mirror` con catálogo `gradle/libs.versions.toml`: JUnit 6.1.3, AssertJ 3.27.7, SLF4J 1.7.36 y 2.0.20; `extensions` con `java-gradle-plugin` y TestKit de Gradle) | Ivy, Kotlin para plugins: al resolver sus ejercicios |
| `22-cli-labs`, `23-legacy-jdks` | Base | Ninguna: usan las JDK de la tabla de arriba (B5, B11) |
| `24-ci` | **jenkins/jenkins:2.580.3-lts-jdk21** y los plugins fijados en `24-ci/jenkins/plugins.txt` (configuration-as-code, job-dsl, workflow-aggregator, git, junit, timestamper, pipeline-stage-view; fijados para `jenkins`) | Agentes por JDK, Warnings NG, JaCoCo, PIT: al resolver sus ejercicios |
| `26-java25` | Base con `release 25` | Ninguna por ahora (B12) |

Bases de datos en Docker para `12-data`: PostgreSQL y MySQL, versiones a fijar al resolver el ejercicio 19 de `dataaccess`.

## Por qué estas versiones

- **Java 21 como base y 25 como radar** (decisión 7 de [`Decisions.md`](Decisions.md)): 21 es la LTS que más se
  pide hoy en entrevistas; lo de 22 a 25 vive aparte para que el núcleo compile con `release 21`.
- **JUnit 6.** El curso de Kotlin se quedó en JUnit 5 porque `kotlin-test-junit5` está hecho para esa línea; en Java no
  hay esa atadura. El paso de JUnit 3/4/5 a 6 se ve en `16-testing`.
- **Maven 3.10.0 por wrapper**: nadie necesita instalar Maven; el wrapper `only-script` baja la distribución la
  primera vez.
- **`release 21` y bytecode.** `release 21` genera bytecode 65 aunque Maven corra con JDK 25; `26-java25` genera
  bytecode 69.

## Cómo actualizar

1. Consultar la última estable en Maven Central (`maven-metadata.xml` del artefacto) y en
   `https://services.gradle.org/versions/current`.
2. Cambiar la versión en **cada** `pom.xml` (no hay parent común), en los `build.gradle(.kts)` de `19-gradle` y en
   esta tabla.
3. `./mvnw verify` con JDK 21 y con JDK 25 (suma `26-java25`), y `./gradlew build` en cada proyecto de `19-gradle`:
   mismas pruebas, sin warnings de `-Xlint:all`.
4. Actualizar README, CLAUDE.md y `CHECKLIST.md` (bitácora) en el mismo cambio.
