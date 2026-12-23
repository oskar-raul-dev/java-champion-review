# Ejercicios: JPMS

<!-- toc -->
## Índice

- [Ejercicios: JPMS](#ejercicios-jpms)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `modules` · **Guía:** [`docs/lessons/07-modules/01-modules.md`](../docs/lessons/07-modules/01-modules.md) ·
> **Dónde se resuelven:** en el módulo que corresponda, en un paquete `practice` (`api/…/modules/api/practice/`,
> `impl/…`, `app/…`), o en módulos nuevos de `07-modules` cuando el ejercicio los pida; las pruebas en el espejo de
> `src/test`. **Correr:** `./mvnw -f 07-modules/pom.xml verify`.
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[9]`/`[11]`/`[16]`/`[17]` = versión de Java · `[rm N]` = removido. Esta lección
> no es de la ruta corta: no tiene 🎯. Para comparar classpath y module path, corre en JVMs aparte como
> `ModulesTest.java`; las JDK 8 y 11 de SDKMAN sirven para las migraciones.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué resolvió JPMS?** Explica con pruebas tres problemas del classpath que JPMS resuelve: dependencias que
faltan (se descubren en runtime), clases públicas que no deberían usarse y JARs duplicados.
- Casos: una prueba por problema con classpath y module path (como `ModulesTest`). En `NOTAS.md`: la respuesta de
  entrevista y qué rompió JPMS al llegar en 9.

**02 🟢 Las directivas.** Escribe un `module-info.java` que use cada directiva (`requires`, `requires transitive`,
`requires static`, `exports`, `exports … to`, `opens`, `uses`, `provides`) y explica cada una en un comentario.
- Casos: el módulo compila; `java --describe-module` muestra cada directiva.

**03 🟢 `requires transitive`.** Quita el `transitive` de `impl` y muestra qué deja de compilar en un consumidor que usa los
tipos de la API a través de `impl`.
- Casos: el error de compilación; con `transitive`, compila.

**04 🟢 Un servicio más.** Agrega un `TransferProvider` (1.5 %) en un módulo nuevo y comprueba que `app` lo descubre sin
cambiar su código.
- Casos: el `ServiceLoader` devuelve tres medios; `app` no se recompila.

**05 🟢 🎤 Classpath frente a module path.** Corre la tienda con `-cp` y con `-p`/`-m`, y anota tres diferencias.
- Casos: los servicios (sin `META-INF/services` en el classpath), la reflexión sobre internos y el error cuando falta un
  módulo (al arrancar frente a `NoClassDefFoundError` en runtime).

**06 🟢 Módulos del JDK.** Lista con `java --list-modules` los módulos de tu JDK y con `java --describe-module java.sql` lo
que exporta y requiere.
- En `NOTAS.md`: cuántos hay, cuáles son `jdk.*` (no estándar) y qué `requires transitive` tiene `java.sql`.

**07 🟢 `exports … to`.** Exporta el paquete interno de la API solo a `impl` (export calificado) y muestra que `app` sigue
sin poder usarlo.
- Casos: `impl` compila usándolo; `app` no.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Módulos automáticos.** Pon un JAR sin `module-info` (por ejemplo, AssertJ de `~/.m2`) en el module path y averigua su
nombre automático y qué exporta.
- Casos: `jar --describe-module` muestra el nombre (de `Automatic-Module-Name` o del nombre del archivo); un módulo
  automático lee todo y exporta todo.

**09 🟡 🎤 `opens` para frameworks.** Un framework de inyección (o un serializador JSON) que usa reflexión profunda sobre
tus clases: qué pasa en el module path sin `opens` y con él.
- Casos: sin `opens`, `InaccessibleObjectException`; con `opens paquete to framework`, funciona. En un comentario: por qué
  Spring, Hibernate y Jackson piden `opens`.

**10 🟡 `requires static`.** Una dependencia opcional en tiempo de ejecución (por ejemplo, una anotación de compilación)
declarada con `requires static`.
- Casos: compila con la dependencia; corre sin ella mientras no se use en runtime.

**11 🟡 Capas de módulos.** Carga un módulo en runtime con `ModuleLayer` y `ModuleFinder` (un "plugin" que no estaba al
arrancar) y usa su servicio.
- Casos: el servicio aparece después de crear la capa; la capa se puede descartar.

**12 🟡 Split packages.** Dos módulos que tienen el mismo paquete: el error al resolverlos y cómo se arregla.
- Casos: `java -p a:b -m …` falla con "Package … in both module a and module b"; en el classpath no falla (pero mezcla
  clases). En un comentario: el caso de `javax.annotation`.

**13 🟡 🎤 Migrar de 8 a 11.** Un programa de Java 8 que usa JAXB y `javax.annotation.PostConstruct`: córrelo en 8, en 11 y
arréglalo para 11.
- Casos: en 11, `ClassNotFoundException` o `NoClassDefFoundError` para JAXB; el arreglo con las dependencias de Jakarta
  (fija versiones en `docs/Versions.md`). En `NOTAS.md`: la lista de módulos removidos en 11 (JEP 320).

**14 🟡 `jdeps` para migrar.** Corre `jdeps --jdk-internals` y `--generate-module-info` sobre un JAR viejo y modularízalo.
- Casos: el `module-info` generado compila; el JAR corre en el module path (tutorial `clibuild`).

**15 🟡 Encapsulamiento fuerte [17].** Un programa que usa `sun.misc.Unsafe` y otro que hace reflexión profunda sobre
`java.lang`: en 11 (avisos), en 16 (`--illegal-access=deny` por defecto) y en 17 (sin opción).
- Casos: el comportamiento en cada JDK con su mensaje; `jdk.unsupported` sigue exportando `sun.misc.Unsafe`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 JAR multiversión modular.** Un módulo con una clase distinta para 21 y 25 en `META-INF/versions/25/`.
- Casos: con JDK 21 carga la versión base y con 25 la otra (lección `jar`).

**17 🟠 🎤 "¿Usarías módulos en tu aplicación?"** Escribe la respuesta: costos (frameworks, `opens`, herramientas) y beneficios
(`jlink`, encapsulamiento, dependencias explícitas), con un ejemplo de cada lado.
- En `NOTAS.md`: la respuesta y una prueba que demuestre un beneficio concreto (por ejemplo, el runtime de `jlink`).

**18 🟠 Pruebas en el module path.** Configura las pruebas de `api` para que corran dentro del módulo (parcheado con
`--patch-module`) y prueben el paquete interno sin exportarlo.
- Casos: la prueba de `Rounding` corre en el module path; anota qué hace Surefire por ti.

**19 🟠 Grafo de módulos.** Con `ModuleLayer.boot().configuration()`, dibuja (en texto) el grafo de lectura de la tienda y de
`java.se`.
- Casos: el grafo de la tienda tiene las aristas esperadas; `java.se` agrega sus `requires transitive`.

**20 🟠 `--add-exports` frente a `--add-opens`.** Un código que usa una clase de un paquete no exportado (compila y corre con
`--add-exports`) y otro que necesita reflexión profunda (`--add-opens`).
- Casos: cada uno falla sin su opción y funciona con ella; en un comentario, la diferencia (acceso a lo público frente
  a lo privado).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Migrar una aplicación de 8 a 21 con módulos.** Toma la tienda en Java 8 (lección `versions`) y llévala a 21 con
`module-info`: inventario con `jdeps`, dependencias de Jakarta, `opens` para los frameworks y un runtime con `jlink`.
- En `NOTAS.md`: el plan, los problemas y la respuesta de entrevista.

**22 🔴 Un contenedor de plugins.** Una aplicación que carga plugins de un directorio, cada uno en su propia capa con su
classloader, y los descarga.
- Casos: dos plugins con versiones distintas de la misma librería conviven; descargar uno libera su classloader
  (`WeakReference` limpia, lección `memory`).

**23 🔴 `jlink` con servicios.** Un runtime de `jlink` que incluya los proveedores del servicio sin que `app` los requiera
(`--bind-services` o `--add-modules`).
- Casos: sin incluirlos, el runtime no encuentra servicios; con `--bind-services`, sí. Mide el tamaño.

**24 🔴 Reflexión segura con `MethodHandles.privateLookupIn`.** Accede a un campo privado de un paquete abierto con
`privateLookupIn` en lugar de `setAccessible`, y explica qué exige el sistema de módulos.
- Casos: funciona con `opens`; falla sin él.

**25 🔴 Modularizar una librería real.** Elige una librería pequeña de `~/.m2` sin `module-info`, agrégale uno (o un
`Automatic-Module-Name`) y publícala en el repositorio local.
- En `NOTAS.md`: las decisiones de nombre, exportaciones y `opens`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ La tienda modularizada.** `domain`, `persistence` y `app` con `module-info`, un `ServiceLoader` para los medios de
pago, un JAR multiversión y un runtime con `jlink`; prueba de que `app` no puede tocar internos de `domain`.
- Firma: tres módulos Maven nuevos en `07-modules` (o un proyecto aparte en `practice/`), con sus `module-info.java`
- Requisitos: `domain` exporta solo su API (records y servicios), con un paquete interno; `persistence` provee un
  repositorio por servicio; los medios de pago llegan por `ServiceLoader` desde módulos separados; un JAR multiversión
  con una optimización para 25; `jlink` arma un runtime con `--bind-services`.
- **Se verifica con:** pruebas en JVMs aparte que demuestran que `app` no compila contra un paquete interno de `domain`
  y que la reflexión sobre él falla en el module path; que el runtime de `jlink` arranca y encuentra los servicios; y
  que el JAR multiversión elige la clase correcta en 21 y en 25.

[↑ Volver al índice](#índice)
