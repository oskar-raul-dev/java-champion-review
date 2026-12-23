# 02 · `mavenadvanced` — Plugins, extensiones y el núcleo de Maven

<!-- toc -->
## Índice

- [02 · `mavenadvanced` — Plugins, extensiones y el núcleo de Maven](#02--mavenadvanced--plugins-extensiones-y-el-núcleo-de-maven)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. La arquitectura en una página](#1-la-arquitectura-en-una-página)
    - [2. Un plugin: `stamp-maven-plugin`](#2-un-plugin-stamp-maven-plugin)
    - [3. Una core extension: `guard-extension`](#3-una-core-extension-guard-extension)
    - [4. Cómo se prueba](#4-cómo-se-prueba)
    - [5. Lo demás: build extensions, arquetipos, rendimiento y seguridad](#5-lo-demás-build-extensions-arquetipos-rendimiento-y-seguridad)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `18-maven` · **Paquete:** `dev.raul.oskar.learning.java.mavenadvanced` (y `18-maven/extensions/`) · **Lección:** 67 de 79
**Enlaces:** [temario](../../Temario.md#18--mavenadvanced--plugins-extensiones-y-el-núcleo-de-maven) · [ejercicios](../../../18-maven/src/main/java/dev/raul/oskar/learning/java/mavenadvanced/Exercises.md) · [plugin y extensión](../../../18-maven/extensions/) · [pruebas](../../../18-maven/src/test/java/dev/raul/oskar/learning/java/mavenadvanced/MavenadvancedTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se extiende Maven, con un plugin y una core extension de verdad: `stamp-maven-plugin` genera código antes de
compilar, y `guard-extension` revisa el reactor antes de que corra un solo mojo. Los dos viven en
`18-maven/extensions/`, y la prueba los instala en un repositorio temporal y los usa desde un proyecto consumidor.
También: la arquitectura de Maven (núcleo, Resolver, Sisu, *realms*), cómo se prueban los plugins y el resto del
ecosistema de extensión.

[↑ Volver al índice](#índice)

## Teoría

### 1. La arquitectura en una página

- **Maven Core** lee los POMs (`ModelBuilder` arma el modelo efectivo), calcula el plan de ejecución y corre los mojos.
- **Maven Resolver** (antes Aether) resuelve y baja artefactos: lo que vimos en `maven` con el mirror al `~/.m2`.
- **Sisu** (JSR-330 sobre Guice, sucesor de Plexus) inyecta componentes: `MavenSession`, `MavenProject` y tus
  extensiones, que encuentra por el índice `META-INF/sisu/javax.inject.Named`.
- **ClassWorlds**: cada plugin corre en su propio *realm* (classloader aislado), así que dos plugins pueden usar
  versiones distintas de la misma librería (ejercicio 9). Por eso la API de Maven va `provided`: la pone el núcleo.

### 2. Un plugin: `stamp-maven-plugin`

Un plugin es un JAR con *packaging* `maven-plugin` y uno o más **mojos** (*Maven plain Old Java Object*): clases
`AbstractMojo` anotadas. `StampMojo`:

- `@Mojo(name = "stamp", defaultPhase = GENERATE_SOURCES, requiresDependencyResolution = COMPILE)`: el goal, su fase
  por defecto y que necesita las dependencias resueltas para contarlas.
- `@Parameter(defaultValue = "${project}", readonly = true)` inyecta el `MavenProject`. `@Parameter(property =
  "stamp.package", required = true)` es un parámetro obligatorio que también se puede pasar con `-D`.
- Genera `BuildInfo.java` en `target/generated-sources/stamp` y llama a **`project.addCompileSourceRoot`**. Sin esa
  línea, el compilador no vería el archivo. El consumidor compila código que no está en su `src/`
  (`aConsumerCompilesCodeThePluginGenerated`). Así trabajan los generadores de OpenAPI, protobuf o jOOQ.
- **`MojoFailureException`** es un error de configuración del usuario ("BUILD FAILURE": un paquete inválido,
  `aBadParameterIsAFailureNotAnError`). **`MojoExecutionException`** es un problema inesperado, como no poder escribir
  el archivo.
- `maven-plugin-plugin` lee las anotaciones y genera el **descriptor** `META-INF/maven/plugin.xml`, con goal, fase,
  parámetros y prefijo (`itCarriesADescriptorGeneratedFromTheAnnotations`). Gracias al `goalPrefix`, se puede escribir
  `stamp:stamp`.

→ [Guía para escribir plugins][plugin-guide]

### 3. Una core extension: `guard-extension`

Una **core extension** se declara en `.mvn/extensions.xml` del proyecto. Maven la carga **antes** de leer los
proyectos, así que puede intervenir en toda la sesión. `GuardParticipant` extiende
`AbstractMavenLifecycleParticipant`:

- `afterProjectsRead` corre con el reactor ya armado y **antes de cualquier mojo**: imprime cuántos proyectos hay
  (`itRunsAroundTheWholeSession`). Con `-Dguard.releases=true`, rechaza dependencias SNAPSHOT o con rangos, y el build
  se detiene sin que corra nada (`itStopsTheBuildBeforeAnythingRuns`).
- `afterSessionEnd` corre al final, con el resultado de la sesión.
- Sisu la encuentra por `@Named` y el índice `META-INF/sisu/javax.inject.Named` (a mano aquí; normalmente lo genera
  `sisu-maven-plugin`).

Casos reales: Develocity (Gradle Enterprise para Maven), maven-buildtime y polyglot (POMs en otros formatos). Otros
puntos de extensión son `EventSpy` y `ExecutionListener` (ejercicio 11 y el ⚡).

→ [Guía de core extensions][extensions]

### 4. Cómo se prueba

`MavenadvancedTest` hace lo que hace `maven-invoker-plugin`: **instala** los artefactos en un repositorio local
temporal (`mvn install` sobre `18-maven/extensions` con `MavenRunner`, de la lección `maven`) y corre Maven de verdad
sobre un proyecto consumidor (`Consumer.write`). Las alternativas son `maven-invoker-plugin`, con proyectos en
`src/it` y un script de verificación (ejercicio 10), y `maven-plugin-testing-harness`, que corre el mojo sin Maven
completo. El agregador del repo construye `18-maven/extensions` antes que `18-maven`, para que sus dependencias estén
en `~/.m2` cuando la prueba las pida.

### 5. Lo demás: build extensions, arquetipos, rendimiento y seguridad

- **Build extensions**: un plugin con `<extensions>true</extensions>` puede aportar *packagings* y ciclos de vida
  propios (ejercicios 12 y 24).
- **Arquetipos**: `archetype:create-from-project` y `archetype-metadata.xml` (ejercicio 14).
- **Procesadores de anotaciones** en `annotationProcessorPaths` y su orden (Lombok y MapStruct, lección `mapping`).
- **Rendimiento**: `-T`, la Maven Build Cache Extension y mvnd (ejercicios 16 y 20).
- **Cadena de suministro**: `outputTimestamp` (lección `jar`), checksums y firmas, SBOM con CycloneDX y
  `dependency-check` (ejercicios 18 y 23).
- **Maven 4**: una API de plugins nueva e inmutable (`org.apache.maven.api`, ejercicio 19).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 18-maven/extensions/pom.xml install                         # construir el plugin y la extensión (también en ./mvnw verify)
./mvnw -f 18-maven/pom.xml test -Dtest='MavenadvancedTest'             # instalarlos en un repo temporal y usarlos (~12 s)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `extensions/stamp-maven-plugin`: el `pom.xml` (packaging y `maven-plugin-plugin`) y `StampMojo.java`.
2. `extensions/guard-extension`: `GuardParticipant.java` y `META-INF/sisu/javax.inject.Named`.
3. `Consumer.java`: cómo los adopta un proyecto.
4. `MavenadvancedTest.java`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `extensions/stamp-maven-plugin/…/StampMojo.java` | Un mojo que genera código | `execute`, `@Mojo`, `@Parameter` | `MavenadvancedTest.ThePlugin` |
| `extensions/guard-extension/…/GuardParticipant.java` | Una core extension | `afterProjectsRead`, `afterSessionEnd` | `MavenadvancedTest.TheCoreExtension` |
| `mavenadvanced/Consumer.java` | El proyecto consumidor | `write` | `MavenadvancedTest` |
| `mavenadvanced/Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Guía para escribir plugins][plugin-guide] y [anotaciones de plugin-tools][annotations] (maven.apache.org).
- [Guía de core extensions][extensions] (maven.apache.org).
- [Maven Invoker Plugin][invoker] (maven.apache.org).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** `stamp-maven-plugin` y `guard-extension` en `18-maven/extensions` (dentro del agregador); 5 pruebas
  (`MavenadvancedTest`); 25 ejercicios (6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[plugin-guide]: https://maven.apache.org/guides/plugin/guide-java-plugin-development.html
[annotations]: https://maven.apache.org/plugin-tools/maven-plugin-tools-annotations/index.html
[extensions]: https://maven.apache.org/guides/mini/guide-using-extensions.html
[invoker]: https://maven.apache.org/plugins/maven-invoker-plugin/
