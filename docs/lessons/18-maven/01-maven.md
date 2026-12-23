# 01 · `maven` — Maven a fondo

<!-- toc -->
## Índice

- [01 · `maven` — Maven a fondo](#01--maven--maven-a-fondo)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Cómo prueba esta lección a Maven](#1-cómo-prueba-esta-lección-a-maven)
    - [2. Mediación: quién gana un conflicto](#2-mediación-quién-gana-un-conflicto)
    - [3. Tomar el control: `dependencyManagement`, BOMs y exclusiones](#3-tomar-el-control-dependencymanagement-boms-y-exclusiones)
    - [4. Scopes y su propagación](#4-scopes-y-su-propagación)
    - [5. El enforcer](#5-el-enforcer)
    - [6. POM efectivo, herencia y agregación](#6-pom-efectivo-herencia-y-agregación)
    - [7. Ciclo de vida, reactor y perfiles](#7-ciclo-de-vida-reactor-y-perfiles)
    - [8. Lo demás: repositorios, publicar y Maven 4](#8-lo-demás-repositorios-publicar-y-maven-4)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `18-maven` · **Paquete:** `dev.raul.oskar.learning.java.maven` · **Lección:** 66 de 79
**Enlaces:** [temario](../../Temario.md#18--maven--maven-a-fondo) · [ejercicios](../../../18-maven/src/main/java/dev/raul/oskar/learning/java/maven/Exercises.md) · [código](../../../18-maven/src/main/java/dev/raul/oskar/learning/java/maven/) · [pruebas](../../../18-maven/src/test/java/dev/raul/oskar/learning/java/maven/MavenTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo resuelve Maven dependencias, fases y módulos, visto corriendo Maven de verdad sobre proyectos de prueba con
artefactos inventados: quién gana un conflicto de versiones, cómo se toma el control con `dependencyManagement`, BOMs
y exclusiones, cómo se propagan los scopes, qué hace el enforcer, cómo se arma el POM efectivo, qué corre `mvn verify`,
cómo ordena el reactor y cómo se activa un perfil. Es la base de `mavenadvanced` (plugins y extensiones por dentro).

[↑ Volver al índice](#índice)

## Teoría

### 1. Cómo prueba esta lección a Maven

`MavenRunner` corre el **Maven 3.10.0 del wrapper** (`~/.m2/wrapper/dists`) en otro proceso, con un **repositorio local
temporal** y un `settings.xml` cuyo mirror apunta al `~/.m2` real, que se lee como si fuera un repositorio remoto. No
hay red y no se ensucia el `~/.m2`. `FakeRepo` publica artefactos inventados (`fake:c:1.0`, `fake:b:1.0` → `c:2.0`…)
con la misma estructura que Maven Central, y `Poms` arma los POMs como texto. Cada corrida tarda unos 2 s.

### 2. Mediación: quién gana un conflicto

Cuando dos caminos traen versiones distintas de la misma librería, Maven elige **una sola**:

- **Nearest wins**: gana la más **cercana** en el árbol. `b → c:2.0` (profundidad 2) le gana a `d → e → c:1.0`
  (profundidad 3), y el árbol verboso dice `omitted for conflict with 2.0` (`nearestWins`).
- **A igual profundidad, gana la primera declarada**: con `b` antes que `f`, sale `c:2.0`; al invertir el orden,
  `c:1.0` (`atTheSameDepthTheFirstDeclarationWins`). Reordenar dependencias cambia el classpath.

Gradle, en cambio, elige la **más alta** (lección `gradle`). Ninguna de las dos garantiza que la elegida sea
compatible: el error aparece en runtime como `NoSuchMethodError` (ejercicio 17). Es la pregunta 🎤 de la lección.

### 3. Tomar el control: `dependencyManagement`, BOMs y exclusiones

- **`dependencyManagement`** no agrega dependencias: **fija versiones**, también las transitivas. Con `c:1.0`
  gestionada, `b → c` resuelve `1.0` y el árbol dice `version managed from 2.0`
  (`dependencyManagementPinsTransitiveVersions`).
- Un **BOM** es un POM con solo `dependencyManagement`, importado con `<type>pom</type><scope>import</scope>`
  (`aBomIsADependencyManagementYouImport`). Así se alinean familias como Jackson, JUnit o Spring. A diferencia del
  parent, se pueden importar varios.
- Una **exclusión** corta una dependencia transitiva (`anExclusionCutsATransitiveDependency`).

### 4. Scopes y su propagación

| Scope | En compilación | En pruebas | En runtime | Transitivo |
|---|---|---|---|---|
| `compile` (por defecto) | sí | sí | sí | sí |
| `provided` | sí | sí | no (lo da el contenedor) | no |
| `runtime` | no | sí | sí | sí |
| `test` | no | sí | no | no |
| `import` | — | — | — | solo para BOMs en `dependencyManagement` |

Lo que llega a través de una dependencia `provided` o `test` toma ese scope: `g` provided trae `h` provided, y `b` de
test trae `c` de test (`scopesPropagateTransitively`).

### 5. El enforcer

`maven-enforcer-plugin` convierte reglas en un build fallido: `dependencyConvergence` falla si el grafo tiene dos
versiones de la misma librería, y lista los caminos (`theEnforcerTurnsConflictsIntoAFailedBuild`). Otras reglas:
`requireUpperBoundDeps`, la versión de Java y la de Maven.

### 6. POM efectivo, herencia y agregación

- **Herencia** (`<parent>`): el hijo recibe propiedades, `dependencyManagement`, plugins y versión.
- **Agregación** (`<modules>`): el agregador solo lista módulos para construirlos juntos. Este repo agrega sin
  heredar, a propósito.
- El **POM efectivo** (`help:effective-pom`) es lo que Maven usa de verdad: el POM con el padre, el super POM (con los
  plugins por defecto) y las propiedades **interpoladas**. `${project.artifactId}-${project.version}` queda en
  `hijo-3.1` (`theEffectivePomIsInterpolatedAndInherited`).

### 7. Ciclo de vida, reactor y perfiles

- Hay tres ciclos de vida: `clean`, `default` y `site`. **Correr una fase corre todas las anteriores**, y cada fase
  ejecuta los goals que liga el *packaging*. Para `jar`, `mvn verify` corre `resources:resources`, `compiler:compile`,
  `resources:testResources`, `compiler:testCompile`, `surefire:test` y `jar:jar`, en ese orden
  (`verifyRunsEveryPhaseBeforeItWithTheGoalsOfTheJarPackaging`).
- El **reactor** ordena los módulos por sus dependencias, no por como se declaran: `core` se construye antes que `web`
  aunque se liste después. Con `-pl web -am` se construye `web` más lo que necesita
  (`theReactorOrdersModulesByTheirDependencies`). También existen `-amd`, `-rf` (retomar) y `-T 1C` (en paralelo).
- Un **perfil** se activa por propiedad, JDK, sistema operativo o archivo (`aProfileActivatesByProperty`). Usarlos en
  exceso es un olor: el build deja de ser el mismo en todos lados.

→ [Introducción al ciclo de vida][lifecycle] · [Mecanismo de dependencias][dependencies]

### 8. Lo demás: repositorios, publicar y Maven 4

- **Repositorios**: el local (`~/.m2`), los remotos, los mirrors y `settings.xml` (con credenciales cifradas), Nexus y
  Artifactory, `-o` (sin red) y `-U` (forzar SNAPSHOTs) (ejercicios 2, 14 y 24).
- **Publicar**: `install` (al repositorio local) frente a `deploy` (al remoto), firmas GPG y Maven Central
  (ejercicios 16 y 19).
- **Versiones *CI-friendly*** con `${revision}` y `flatten-maven-plugin` (ejercicio 10).
- **El wrapper** (`mvnw`), `.mvn/maven.config` (este repo lo usa; lección `codequality`) y `.mvn/jvm.config`.
- **Maven 4**: POM de build frente a POM de consumidor, `<subprojects>`, inferencia del parent, Java 17 para correr y
  `mvnup` para migrar (ejercicio 20).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 18-maven/pom.xml test -Dtest='MavenTest'            # unos 20 s: once corridas de Maven
./mvnw -f 18-maven/pom.xml exec:java -Dlesson=maven           # dónde está el Maven del wrapper
```

Necesita que el wrapper ya haya bajado Maven 3.10.0, lo que pasa con cualquier `./mvnw` del repo.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `MavenRunner.java`: cómo se corre Maven aislado.
2. `FakeRepo.java` y `Poms.java`: el repositorio y los POMs de prueba.
3. `MavenTest.java`: `Mediation`, `TakingControl` y `PomsAndLifecycle`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `MavenRunner.java` | Maven del wrapper en otro proceso, con repositorio temporal | `run`, `findMaven`, `Result` | `MavenTest` |
| `FakeRepo.java` | Un repositorio con artefactos inventados | `publish`, `publishBom` | `MavenTest` |
| `Poms.java` | POMs de prueba como texto | `pom`, `dependency`, `dependencyManagement`, `repository` | `MavenTest` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Introducción al ciclo de vida][lifecycle] y [mecanismo de dependencias][dependencies] (maven.apache.org).
- [Referencia del POM][pom] (maven.apache.org).
- [Maven Enforcer: reglas incluidas][enforcer] (maven.apache.org).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas (`MavenTest`, con Maven 3.10.0 en procesos hijos y sin red); 25 ejercicios (6 🎤) y su ⚡
  (`champion-maven-plugin` y una core extension); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[lifecycle]: https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html
[dependencies]: https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html
[pom]: https://maven.apache.org/pom.html
[enforcer]: https://maven.apache.org/enforcer/enforcer-rules/index.html
