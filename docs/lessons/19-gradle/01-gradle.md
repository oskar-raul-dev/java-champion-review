# 01 · `gradle` — Gradle con DSL de Groovy y de Kotlin

<!-- toc -->
## Índice

- [01 · `gradle` — Gradle con DSL de Groovy y de Kotlin](#01--gradle--gradle-con-dsl-de-groovy-y-de-kotlin)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. El modelo: proyectos, tareas y tres fases](#1-el-modelo-proyectos-tareas-y-tres-fases)
    - [2. Kotlin o Groovy](#2-kotlin-o-groovy)
    - [3. Multiproyecto y catálogo de versiones](#3-multiproyecto-y-catálogo-de-versiones)
    - [4. `api` frente a `implementation`](#4-api-frente-a-implementation)
    - [5. Conflictos: highest wins](#5-conflictos-highest-wins)
    - [6. El espejo de una lección de Maven](#6-el-espejo-de-una-lección-de-maven)
    - [7. Lo demás: toolchains, wrapper, platforms y publicar](#7-lo-demás-toolchains-wrapper-platforms-y-publicar)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `19-gradle` · **Proyectos:** `19-gradle/mirror` (DSL de Kotlin) y `19-gradle/groovy` (DSL de Groovy) · **Lección:** 68 de 79
**Enlaces:** [temario](../../Temario.md#19--gradle--gradle-con-dsl-de-groovy-y-de-kotlin) · [ejercicios](../../../19-gradle/mirror/Exercises.md) · [mirror](../../../19-gradle/mirror/) · [groovy](../../../19-gradle/groovy/) · [comprobaciones](../../../19-gradle/check.sh)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo funciona Gradle y en qué se diferencia de Maven, con un build multiproyecto en DSL de Kotlin (`mirror`) y uno
sencillo en DSL de Groovy (`groovy`): las tres fases y la trampa de hacer trabajo al configurar, el catálogo de
versiones, `api` frente a `implementation`, el conflicto que Gradle resuelve al revés que Maven, `strictly`, y el
espejo que compila y prueba una lección de Maven con Gradle y comprueba que corren las mismas pruebas. `check.sh`
comprueba cada afirmación en una copia temporal.

[↑ Volver al índice](#índice)

## Teoría

### 1. El modelo: proyectos, tareas y tres fases

Un build de Gradle es un **grafo de tareas** (un DAG). Se arma en tres fases:

1. **Inicialización**: `settings.gradle.kts` dice qué proyectos hay (`include("rounding", "money", ...)`).
2. **Configuración**: se ejecutan los scripts de build de **todos** los proyectos para armar el grafo.
3. **Ejecución**: corren solo las tareas pedidas y sus dependencias.

El error clásico es hacer trabajo en la fase 2. El `println` del cuerpo de `mirror/build.gradle.kts` sale **en cada
build**, aunque se pida otra cosa. `tasks.register` es **perezoso**: el bloque de `lazyTask` solo se configura si
alguien la pide, y el trabajo de verdad va en `doLast`, en la fase 3. `check.sh` lo comprueba en "2. Fases".

### 2. Kotlin o Groovy

| | DSL de Kotlin (`.kts`, `mirror`) | DSL de Groovy (`groovy`) |
|---|---|---|
| Tipado | Estático: errores al compilar el script | Dinámico: errores al ejecutarlo |
| IDE | Autocompletado y navegación completos | Limitados |
| Sintaxis | `implementation(libs.slf4j)`, `"..."` | `implementation 'g:a:v'`, paréntesis opcionales |
| Propiedades extra | `val`, `extra["iva"]` | `ext.iva = 16` |
| Por defecto | En builds nuevos desde Gradle 8.2 | El histórico |

`groovy/build.gradle` usa `ext.iva` para pasar una propiedad del sistema a las pruebas y para su tarea propia
`receipt`. El bloque `plugins {}` reemplaza al viejo `buildscript {}` en los dos DSL.

### 3. Multiproyecto y catálogo de versiones

- `settings.gradle.kts` declara los proyectos y, en `dependencyResolutionManagement`, los repositorios **una vez**
  para todos (`FAIL_ON_PROJECT_REPOS` prohíbe redeclararlos). La raíz no usa `allprojects` ni `subprojects`: cada
  proyecto aplica su plugin (`java-library`, `application`). Configurar todo desde la raíz es un antipatrón
  (ejercicio 13).
- **`gradle/libs.versions.toml`** es el catálogo de versiones: versiones y coordenadas en un solo lugar, usadas como
  `libs.junit.bom` o `libs.slf4j.legacy`, con autocompletado.

### 4. `api` frente a `implementation`

- **`implementation`**: la dependencia es un detalle interno. Quien use `money` **no** ve `rounding` al compilar.
  `Direct.java`, que usa `Rounding` desde `checkout`, no compila ("package ... rounding does not exist").
- **`api`**: la dependencia es parte de la API, y se filtra a quien te usa. Con `-PmoneyApi=true`, `Direct.java`
  compila.

`implementation` es lo correcto por defecto: encapsula y evita recompilar a los consumidores cuando cambia un detalle
interno. `api` es para lo que aparece en tus firmas públicas. Es la pregunta 🎤 de la lección.

### 5. Conflictos: highest wins

`checkout` pide SLF4J 1.7.36 y `money` trae 2.0.20. Gradle elige **la más alta**: en runtime hay 2.0.20
(`CheckoutTest.theHighestSlf4jWonTheConflict`). `dependencyInsight` lo explica: "By conflict resolution: between
versions 2.0.20 and 1.7.36", y `dependencies` lo marca como `1.7.36 -> 2.0.20`. **Maven**, con el mismo grafo,
elegiría la más **cercana**: 1.7.36 (lección `maven`). Por eso los dos pueden armar classpaths distintos.

Para tomar el control hay **versiones ricas**: con `-PpinSlf4j=true`, `checkout` declara SLF4J con
`strictly("1.7.36")` y un `because(...)`, y gana aunque la transitiva sea más alta. Hay también `require`, `prefer`,
`reject`, restricciones (`constraints`) y platforms (ejercicios 8 y 9).

→ [Gradle: resolución de conflictos][conflicts]

### 6. El espejo de una lección de Maven

El proyecto `lesson` compila y prueba la lección `unittesting` de `01-unit-testing` (Maven) con Gradle:

- `syncLesson` (una tarea `Sync`) copia sus fuentes a `build/synced`, y los source sets apuntan ahí.
- `verifyMirror` lee los reportes XML de JUnit de los dos builds, que tienen el mismo formato
  (`target/surefire-reports` y `build/test-results/test`), y comprueba que corrieron **las mismas 27 pruebas**.

Es la idea del ejercicio de espejo del temario: el mismo código con dos herramientas y la misma evidencia. El temario
lo planteaba con Ant (`sync-gradle`), y eso queda como ejercicio 18.

### 7. Lo demás: toolchains, wrapper, platforms y publicar

- **Toolchains**: `java.toolchain.languageVersion = 21` elige la JDK con la que se compila y se prueba, aunque Gradle
  corra con otra (`javaToolchains` lista las detectadas).
- **Wrapper**: `gradlew` y `gradle-wrapper.properties` fijan la versión (9.9.0), con su checksum opcional. Además:
  daemon, `--offline`, `--refresh-dependencies`, `--scan`.
- **Platforms y BOMs** (`platform()`, `enforcedPlatform()`), **dependency locking** y **verificación de dependencias**
  (ejercicios 9 a 11).
- **Publicar** con `maven-publish` y `signing`; Gradle Module Metadata frente al POM (ejercicios 16 y 17).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
(cd 19-gradle/mirror && ./gradlew build)                                    # los cuatro proyectos, con pruebas
(cd 19-gradle/mirror && ./gradlew -q :checkout:run -PpinSlf4j=true)         # strictly en acción
./mvnw -f 01-unit-testing/pom.xml test && (cd 19-gradle/mirror && ./gradlew -q :lesson:verifyMirror)
19-gradle/check.sh                                                          # las 20 comprobaciones de la guía
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `mirror/settings.gradle.kts` y `gradle/libs.versions.toml`.
2. `mirror/build.gradle.kts`: las fases.
3. `rounding`, `money` y `checkout`: `api` frente a `implementation` y el conflicto.
4. `lesson/build.gradle.kts`: el espejo.
5. `groovy/build.gradle`; luego `check.sh`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Lo prueba |
|---|---|---|
| `mirror/settings.gradle.kts` | Proyectos y repositorios centralizados | `check.sh` §3 |
| `mirror/gradle/libs.versions.toml` | Catálogo de versiones | `check.sh` §3 |
| `mirror/build.gradle.kts` | Fase de configuración y `register` perezoso | `check.sh` §2 |
| `mirror/money/build.gradle.kts`, `checkout/build.gradle.kts` | `api`/`implementation`, conflicto y `strictly` | `MoneyTest`, `CheckoutTest`, `check.sh` §4 y §5 |
| `mirror/lesson/build.gradle.kts` | El espejo de `unittesting` | `check.sh` §6 |
| `groovy/build.gradle` | DSL de Groovy, `ext`, tarea propia | `MainTest`, `check.sh` §7 |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Gradle: aprender lo básico][basics], [resolución de conflictos][conflicts] y [catálogos de versiones][catalogs]
  (docs.gradle.org).
- [Gradle: `api` frente a `implementation`][java-library] (docs.gradle.org).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** `mirror` multiproyecto y `groovy`; `check.sh` con 20 comprobaciones; pruebas JUnit en `money` (2), `checkout` (2),
  `groovy` (2) y el espejo de `unittesting` (27); 25 ejercicios (6 🎤) y su ⚡; 0 resueltos.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[basics]: https://docs.gradle.org/9.9.0/userguide/gradle_basics.html
[conflicts]: https://docs.gradle.org/9.9.0/userguide/dependency_resolution.html
[catalogs]: https://docs.gradle.org/9.9.0/userguide/version_catalogs.html
[java-library]: https://docs.gradle.org/9.9.0/userguide/java_library_plugin.html
