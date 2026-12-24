# JDK viejas: de 6 a 25 y cómo correrlas

Guía de las versiones de Java que el curso toca además de la base: qué trajo cada LTS, qué JDK hay instaladas y cómo
se corre cada una, ya sea con `--release`, con toolchains o con `JAVA_HOME`. Es el equivalente de `LegacyKotlin.md`
en `kotlin-for-java-devs`, pero sin contenedores (decisión 20 de [`Decisions.md`](Decisions.md)). Escrita el
**12 de diciembre de 2026**; lo marcado con ⚠️ se verifica al desarrollar `22-cli-labs` (B5) y `23-legacy-jdks` (B11).

**Salto rápido:** [Por qué](#por-qué-jdk-reales) · [Qué trajo cada LTS](#qué-trajo-cada-lts) ·
[JDK instaladas](#jdk-instaladas) · [Cómo se corren](#cómo-se-corren) · [Trampas](#trampas) · [Pendiente](#pendiente)

## Por qué JDK reales

Mucho código Java en producción no está en 21: servicios en 8 u 11, Spring Boot 2.x con `javax` y librerías que
todavía cargan con JAXB o con el SecurityManager. Leer ese código y migrarlo exige saber qué no existía y qué se
comportaba distinto.

Para el **compilador** basta `--release N`: `javac` 21 o 25 con `--release 8` rechaza las APIs posteriores y genera
bytecode que corre en la JVM 8 (probado al armar el temario, decisión 1). Para el **comportamiento de la JVM** no
basta: GC por defecto, flags que ya no existen, PermGen, el formato de los thread dumps, JFR comercial en 8 o
`--illegal-access` solo se ven con la JVM real. Por eso los labs eligen la JDK con `JAVA_HOME`.

## Qué trajo cada LTS

| Versión | Lenguaje | APIs y plataforma | Removido o deprecado |
|---|---|---|---|
| **6** (2006) / **7** (2011) | Diamante, try-with-resources, multi-catch, `switch` con `String` [7] | NIO.2, fork/join, invokedynamic [7] | Todavía con PermGen; `substring` compartía el arreglo hasta 7u6 |
| **8** (2014) | Lambdas, method refs, defaults en interfaces, type annotations | Streams, `Optional`, `java.time`, `CompletableFuture`, metaspace | PermGen removido |
| **11** (2018) | `var` en lambdas | `HttpClient`, métodos nuevos de `String`, `Files.readString`, source launcher, Epsilon, ZGC experimental, nestmates | Java EE y CORBA [rm 11], JavaFX fuera |
| **17** (2021) | Records, sealed, `instanceof` con patrón, text blocks, switch expressions | `RandomGenerator`, `HexFormat` (en 17), filtros de deserialización por contexto | Encapsulamiento fuerte, SecurityManager [dep], CMS [rm 14], Nashorn [rm 15] |
| **21** (2023) | Patrones en switch, patrones de record | Hilos virtuales, Sequenced Collections, ZGC generacional | Avisos por carga dinámica de agentes |
| **25** (2025) | Flexible constructor bodies, compact source files, `import module` | Scoped values, KDF API, compact object headers, caché AOT, Gatherers [24], ClassFile API [24], FFM [22] | SecurityManager deshabilitado [24], ZGC no generacional [rm 24], x86 de 32 bits [rm 25] |

> La columna del 21 cuenta lo que llegó entre 18 y 21; la del 25, lo que llegó entre 22 y 25. Cada lección
> detalla la versión exacta.

El detalle por lección (con la versión exacta de cada construcción, `[11]`, `[pv 23]`, `[rm 15]`…) está en
[`Temario.md`](Temario.md); las trampas de cada salto, en la lección
[`versions`](Temario.md#23-legacy-jdks). La matriz de recolectores sigue en el
[temario](Temario.md#matriz-de-recolectores).

## JDK instaladas

| JDK | SDKMAN | Ruta | Usos en el curso |
|---|---|---|---|
| 8 | `8.0.502.fx-zulu` | `~/.sdkman/candidates/java/8.0.502.fx-zulu` | Labs de CLI y GC, `versions`, JavaFX histórico |
| 11 | `11.0.32.fx-zulu` | `~/.sdkman/candidates/java/11.0.32.fx-zulu` | Labs, migración 8 → 11 |
| 17 | `17.0.16-zulu` | `~/.sdkman/candidates/java/17.0.16-zulu` | Labs, migración 11 → 17 |
| 21 | `21.0.12-zulu` | `~/.sdkman/candidates/java/21.0.12-zulu` | Base del curso (`.sdkmanrc` de la raíz) |
| 25 | `25.0.4-tem` | `~/.sdkman/candidates/java/25.0.4-tem` | Radar `26-java25` (su `.sdkmanrc`) |

Java 6 y 7 entran en el temario solo como lectura y migración: no se instalan.

## Cómo se corren

| Necesito… | Cómo | Dónde |
|---|---|---|
| Que el código **no compile** con APIs nuevas | `javac --release 8` (o `maven.compiler.release`) | Ejercicios de `versions` |
| Correr las **pruebas en la JVM real** | Toolchains de Maven (`maven-toolchains-plugin` y `~/.m2/toolchains.xml`) ⚠️ | `23-legacy-jdks` (hoy compila con `release 21`; las toolchains se agregan en B11) |
| Ver el **comportamiento de la JVM** (GC, flags, dumps) | `JAVA_HOME=~/.sdkman/candidates/java/<id> <script>` | `22-cli-labs/scripts/{gc,cli,debug,jar}` (B5) |
| Una terminal con otra JDK | `sdk use java <id>` (solo en esa terminal) | Tutoriales |
| El radar 22–25 | `JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw verify` (profile `java25`) | `26-java25` |

## Trampas

- **`release 21` genera bytecode 65 aunque Maven corra con JDK 25**; `26-java25` genera 69. Comprobar con
  `javap -v` (`major version`).
- **`exec:java` corre dentro de la JVM de Maven**: las lecciones de `26-java25` con preview necesitan
  `--enable-preview` en `MAVEN_OPTS` o una run configuration de IntelliJ (`.run/`).
- **JavaFX**: solo los builds `fx` de Zulu lo traen dentro del JDK; en 11+ lo normal es OpenJFX como dependencia
  (`10-gui`).
- **`-source/-target` no es `--release`**: con `-source 8 -target 8` sobre un JDK 21 se compila contra las APIs de
  21 y el `.class` falla en la JVM 8 con `NoSuchMethodError`.

## Pendiente

- ⚠️ Toolchains de `23-legacy-jdks` y `~/.m2/toolchains.xml` (B11).
- ⚠️ Scripts de `22-cli-labs` por JDK y qué GC trae cada build instalado de Zulu y Temurin (B5).
