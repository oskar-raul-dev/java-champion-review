# 02 · `gradleadvanced` — Plugins, caché y extensiones de Gradle

<!-- toc -->
## Índice

- [02 · `gradleadvanced` — Plugins, caché y extensiones de Gradle](#02--gradleadvanced--plugins-caché-y-extensiones-de-gradle)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un plugin binario en Java](#1-un-plugin-binario-en-java)
    - [2. Una tarea bien declarada](#2-una-tarea-bien-declarada)
    - [3. Up-to-date, caché e incremental](#3-up-to-date-caché-e-incremental)
    - [4. Configuración perezosa y caché de configuración](#4-configuración-perezosa-y-caché-de-configuración)
    - [5. Probar con TestKit](#5-probar-con-testkit)
    - [6. Lo demás](#6-lo-demás)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `19-gradle` · **Proyecto:** `19-gradle/extensions` · **Paquete:** `dev.raul.oskar.learning.java.gradleadvanced` · **Lección:** 69 de 79
**Enlaces:** [temario](../../Temario.md#19--gradleadvanced--plugins-caché-y-extensiones-de-gradle) · [ejercicios](../../../19-gradle/extensions/Exercises.md) · [código](../../../19-gradle/extensions/src/main/java/dev/raul/oskar/learning/java/gradleadvanced/) · [pruebas](../../../19-gradle/extensions/src/test/java/dev/raul/oskar/learning/java/gradleadvanced/ChecksumPluginTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se extiende Gradle con un plugin binario escrito en Java: una extensión con la Provider API, una tarea con
entradas y salidas declaradas que Gradle sabe saltar (`UP-TO-DATE`), traer de la caché (`FROM-CACHE`) y procesar de
forma incremental, todo perezoso y compatible con la caché de configuración, probado con TestKit sobre proyectos de
verdad.

[↑ Volver al índice](#índice)

## Teoría

### 1. Un plugin binario en Java

El plugin `java-gradle-plugin` empaqueta un plugin y genera su descriptor desde el bloque `gradlePlugin` (id
`dev.raul.oskar.checksums`). `ChecksumPlugin implements Plugin<Project>`:

- crea la **extensión** `checksums` (`project.getExtensions().create`): el bloque `checksums { ... }` del build de
  quien lo aplica (`ChecksumExtension`, con `Property` y `ConfigurableFileCollection`);
- **registra** la tarea `checksums` y conecta sus propiedades con las de la extensión
  (`t.getAlgorithm().set(extension.getAlgorithm())`): conectadas, no copiadas;
- reacciona a otros plugins con `withPlugin("base", ...)`: si está `base`, `assemble` depende de la tarea
  (`assembleDependsOnTheTaskWhenBaseIsApplied`).

Las alternativas para compartir lógica de build son los scripts aplicados, los *convention plugins* en `buildSrc` o en
un build incluido (`build-logic`) y los plugins publicados en el Plugin Portal (ejercicios 4, 10 y 14).

### 2. Una tarea bien declarada

`ChecksumTask` declara todo lo que lee y escribe:

| Anotación | Qué dice | En la tarea |
|---|---|---|
| `@InputFiles` + `@PathSensitive(NAME_ONLY)` | Estos archivos son entrada; importa su nombre, no su ruta | `getSources()` |
| `@Input` | Un valor que afecta el resultado | `getAlgorithm()` |
| `@OutputDirectory` | Aquí escribo | `getOutputDirectory()` |
| `@Incremental` | Puedo procesar solo lo que cambió | en `getSources()` |
| `@CacheableTask` | Mi salida se puede guardar y reutilizar | la clase |

Con esa declaración Gradle calcula una huella de las entradas y decide si ejecutar.

### 3. Up-to-date, caché e incremental

- **`UP-TO-DATE`**: entradas y salidas iguales que la última vez, así que no corre (`aSecondRunIsUpToDate`).
- **`FROM-CACHE`**: las salidas no están (hubo un `clean`), pero la caché de builds tiene el resultado para esa huella
  y Gradle lo restaura **sin ejecutar** (`theBuildCacheRestoresTheOutputAfterAClean`, con `--build-cache`). Con una
  caché remota, eso se comparte entre máquinas y con el CI (ejercicio 19).
- **Incremental**: con `InputChanges`, la tarea recibe solo los archivos cambiados, agregados o borrados. Tras cambiar
  uno y borrar otro: "1 procesados, 1 borrados (incremental)" (`onlyTheChangedFileIsProcessedAgain`).

Una entrada sin declarar, una ruta absoluta en la huella o una salida con la fecha de hoy rompen la cacheabilidad
(ejercicio 5).

### 4. Configuración perezosa y caché de configuración

- **Provider API**: `Property` y `Provider` guardan valores que se leen **al ejecutar**. Configurar
  `checksums { algorithm = "MD5" }` después de aplicar el plugin funciona (`theExtensionIsReadLazily`).
- **`register`, no `create`** (*configuration avoidance*): el bloque de configuración de la tarea solo corre si alguien
  la necesita. Con `help` no se configura; con `checksums`, sí (`theTaskIsNotConfiguredUnlessSomethingNeedsIt`).
- **Caché de configuración**: Gradle guarda el grafo de tareas ya configurado y la segunda corrida se salta la fase de
  configuración ("Reusing configuration cache.", `itWorksWithTheConfigurationCache`). Exige no tocar `project` al
  ejecutar (ejercicio 13).

→ [Configuración perezosa][lazy] · [Caché de builds][build-cache]

### 5. Probar con TestKit

`ChecksumPluginTest` arma en cada prueba un proyecto real en un directorio temporal (`settings.gradle.kts`,
`build.gradle.kts` con `plugins { id("dev.raul.oskar.checksums") }` y archivos de datos) y corre Gradle con
**`GradleRunner`**. `withPluginClasspath()` usa el classpath que prepara `java-gradle-plugin`. Las aserciones miran el
resultado de cada tarea (`TaskOutcome.SUCCESS`, `UP_TO_DATE`, `FROM_CACHE`), la salida del log y los archivos
generados. Es el equivalente de lo que hace `MavenadvancedTest` con Maven.

→ [Probar plugins con TestKit][testkit]

### 6. Lo demás

- **Worker API** para paralelizar dentro de una tarea (ejercicio 11); *settings plugins* e *init scripts*
  (ejercicios 12 y 15).
- **Variantes, atributos y transformaciones de artefactos**: cómo elige Gradle el JAR correcto para una JVM o
  plataforma (ejercicios 17 y 18).
- **Rendimiento**: build scans, `--profile`, paralelismo y la memoria del daemon (ejercicio 24).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
(cd 19-gradle/extensions && ./gradlew test)            # las 8 pruebas de TestKit (unos 15 s)
(cd 19-gradle/extensions && ./gradlew -q build -x test)                       # compilar el plugin
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `build.gradle.kts`: el bloque `gradlePlugin`.
2. `ChecksumExtension.java` y `ChecksumTask.java`.
3. `ChecksumPlugin.java`.
4. `ChecksumPluginTest.java`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `ChecksumExtension.java` | La extensión con la Provider API | `getAlgorithm`, `getSources` | `theExtensionIsReadLazily` |
| `ChecksumTask.java` | Tarea incremental y cacheable | `run`, `@CacheableTask`, `@Incremental` | `ChecksumPluginTest` |
| `ChecksumPlugin.java` | El plugin: extensión, tarea registrada, `withPlugin` | `apply` | `ChecksumPluginTest` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Configuración perezosa][lazy], [caché de builds][build-cache] y [TestKit][testkit] (docs.gradle.org).
- [Tareas incrementales][incremental] (docs.gradle.org).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** plugin, extensión y tarea en `19-gradle/extensions`; 8 pruebas con TestKit (`ChecksumPluginTest`); 25 ejercicios
  (6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[lazy]: https://docs.gradle.org/9.9.0/userguide/lazy_configuration.html
[build-cache]: https://docs.gradle.org/9.9.0/userguide/build_cache.html
[testkit]: https://docs.gradle.org/9.9.0/userguide/test_kit.html
[incremental]: https://docs.gradle.org/9.9.0/userguide/custom_tasks.html#incremental_tasks
