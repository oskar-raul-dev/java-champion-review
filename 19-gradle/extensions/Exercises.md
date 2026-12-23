# Ejercicios: plugins, caché y extensiones de Gradle

<!-- toc -->
## Índice

- [Ejercicios: plugins, caché y extensiones de Gradle](#ejercicios-plugins-caché-y-extensiones-de-gradle)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `gradleadvanced` · **Guía:** [`docs/lessons/19-gradle/02-gradleadvanced.md`](../../docs/lessons/19-gradle/02-gradleadvanced.md) ·
> **Dónde se resuelven:** en `19-gradle/extensions`: tareas y plugins nuevos en `src/main/java/.../gradleadvanced/practice/`
> (registrados en el bloque `gradlePlugin`) y sus pruebas con TestKit en `src/test/java/.../gradleadvanced/practice/` ·
> **Correr:** `(cd 19-gradle/extensions && ./gradlew test --tests '*practice*')`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. `java-gradle-plugin` ya deja el
> classpath listo para TestKit (`withPluginClasspath()`); copia el patrón de `ChecksumPluginTest`. Kotlin para plugins
> (`kotlin-dsl` o el plugin de Kotlin) se fija en `docs/Versions.md` al usarlo.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿`up-to-date` o `from-cache`?** Explica la diferencia con `aSecondRunIsUpToDate` y
`theBuildCacheRestoresTheOutputAfterAClean`.
- En `NOTAS.md`: la respuesta (las salidas siguen ahí frente a traerlas de la caché) y qué hace falta para cada una.

**02 🟢 Una entrada más.** Agrega a `ChecksumTask` un `@Input` `uppercase` (booleano) y comprueba que cambiarlo invalida la tarea.
- Casos: con el mismo valor, `UP-TO-DATE`; al cambiarlo, `SUCCESS`.

**03 🟢 `@Internal` y `@Optional`.** Agrega una propiedad que no afecte el resultado (`@Internal`) y otra opcional.
- Casos: cambiar la `@Internal` no invalida la tarea; la opcional sin valor no falla.

**04 🟢 Un script aplicado.** Mueve la configuración de `checksums` a `gradle/checksums.gradle.kts` y aplícalo con `apply(from = ...)`.
- Casos: el resultado es el mismo; en un comentario, por qué un plugin binario es mejor que un script aplicado.

**05 🟢 🎤 ¿Qué hace a una tarea cacheable?** Rompe la cacheabilidad de `ChecksumTask` de tres maneras (una entrada sin declarar,
rutas absolutas, una salida con fecha) y explica cada una.
- Casos: después de cada rotura, `FROM-CACHE` deja de aparecer. En `NOTAS.md`: la respuesta.

**06 🟢 Valores por defecto con `convention`.** Usa `convention` para el directorio de salida y muestra la diferencia con `set`.
- Casos: un `set` en el build del usuario gana a la `convention` del plugin.

**07 🟢 `tasks` y descripciones.** Muestra la tarea en `./gradlew tasks` con su grupo y descripción, y en `help --task checksums`.
- Casos: los dos listados contienen la descripción.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Provider API a fondo.** Conecta la salida de `checksums` como entrada de otra tarea (`zipChecksums`) con `map` y `flatMap`,
sin `dependsOn` explícito.
- Casos: pedir `zipChecksums` corre `checksums` antes solo por la conexión de providers.

**09 🟡 🎤 ¿Por qué `register` y no `create`?** Mide la configuración de un build con 500 tareas creadas con `create` y con
`register`, y explica la *configuration avoidance*.
- Casos: `theTaskIsNotConfiguredUnlessSomethingNeedsIt` ampliada a 500 tareas. En `NOTAS.md`: la respuesta y la
  medición.

**10 🟡 Un convention plugin.** Un plugin de convención en `build-logic` (build incluido) que configure toolchain, JUnit y
`-Xlint:all`, aplicado a los proyectos de `mirror`.
- Casos: `mirror` queda con builds de proyecto de tres líneas y el mismo resultado.

**11 🟡 Worker API.** Paraleliza el cálculo de checksums con la Worker API (`WorkQueue`, `noIsolation`) y mide con 1,000 archivos.
- Casos: el resultado es el mismo y el tiempo baja; en un comentario, los modos de aislamiento.

**12 🟡 Un settings plugin.** Un plugin de `settings` que incluya automáticamente cada subdirectorio con `build.gradle.kts`.
- Casos: un proyecto nuevo aparece en `projects` sin editar `settings.gradle.kts`.

**13 🟡 🎤 La caché de configuración.** Rompe la compatibilidad de la tarea con la caché de configuración (usar `project` en
`doLast`) y arréglala.
- Casos: con la rotura, `--configuration-cache` falla con su reporte; arreglada, se reutiliza. En `NOTAS.md`: qué
  restricciones impone y por qué acelera.

**14 🟡 Publicar el plugin.** Publica el plugin en un repositorio en disco con `maven-publish` y úsalo desde otro build por sus
coordenadas.
- Casos: el *marker artifact* (`dev.raul.oskar.checksums.gradle.plugin`) está publicado y el consumidor lo resuelve.

**15 🟡 Init scripts.** Un init script que agregue un repositorio y un listener que imprima el tiempo de cada tarea.
- Casos: con `--init-script`, cualquier build del curso imprime los tiempos.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 El plugin en Kotlin.** Reescribe `ChecksumPlugin` en Kotlin (con `kotlin-dsl` o el plugin de Kotlin) y corre las mismas
pruebas de TestKit.
- Casos: las 8 pruebas pasan contra la versión en Kotlin.

**17 🟠 🎤 Variantes y atributos.** Explica con `dependencyInsight` cómo eligió Gradle el JAR de SLF4J para una JVM 21 (atributos
`org.gradle.jvm.version`, `usage`) en `mirror`.
- En `NOTAS.md`: la respuesta; una variante propia publicada con un atributo inventado.

**18 🟠 Transformaciones de artefactos.** Una transformación que, al resolver, extraiga los `.class` de un JAR y cuente las clases,
usada por una tarea.
- Casos: la tarea recibe el conteo sin descomprimir el JAR ella misma; la transformación se cachea.

**19 🟠 Caché remota.** Levanta un nodo de caché remota (Develocity Build Cache Node o un servidor HTTP simple) y comparte la
salida de `checksums` entre dos copias del proyecto.
- Casos: la segunda copia obtiene `FROM-CACHE` desde el remoto.

**20 🟠 Una tarea de prueba propia.** Una tarea `Test` adicional (`integrationTest`) con su source set, que corra después de `test`.
- Casos: `check` corre las dos; los reportes salen separados.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Gradle frente a Maven en una tabla.** Modelo, extensión, caché, conflictos, reproducibilidad y curva de aprendizaje,
con evidencia de `mavenadvanced` y de esta lección.
- En `NOTAS.md`: la tabla y la respuesta de entrevista.

**22 🔴 Incrementalidad fina.** Una tarea que compile archivos de una "plantilla" propia a Java, incremental por archivo y con
borrado de salidas huérfanas.
- Casos: cambiar una plantilla regenera solo su archivo; borrarla borra su salida.

**23 🔴 Un plugin para el espejo.** Convierte `syncLesson` y `verifyMirror` de la lección `gradle` en un plugin binario con su
extensión (`mirror { section = "01-unit-testing"; lesson = "unittesting" }`).
- Casos: el mismo espejo con dos líneas de configuración.

**24 🔴 Perfilado del daemon.** Mide la memoria del daemon con un build grande y ajusta `org.gradle.jvmargs`.
- En `NOTAS.md`: las mediciones (`jcmd` sobre el daemon, lección `clidiagnostics`) y la configuración.

**25 🔴 Pruebas cruzadas de versiones.** Corre las pruebas de TestKit contra Gradle 8.x y 9.x (`withGradleVersion`) y documenta las
diferencias.
- Casos: las pruebas pasan en las dos, o se marcan las que dependen de la versión.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ El `champion-maven-plugin` portado a Gradle.** Un plugin binario de Gradle (Java y Kotlin), con TestKit y tarea cacheable
(es el mismo ⚡ de `gradle`, aquí con el foco en cómo se escribe y se prueba un plugin).
- Requisitos: tarea `championIndex` cacheable e incremental, extensión con la ruta del repositorio y los marcadores del
  README, versión en Java y en Kotlin con las mismas pruebas, y publicación en un repositorio en disco.
- **Se verifica con:** TestKit: `SUCCESS`, `UP-TO-DATE`, `FROM-CACHE` desde otro directorio, la caché de configuración
  reutilizada, y el índice igual al del plugin de Maven de `mavenadvanced`.

[↑ Volver al índice](#índice)
