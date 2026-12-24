# Ejercicios: carga de clases

<!-- toc -->
## Índice

- [Ejercicios: carga de clases](#ejercicios-carga-de-clases)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `classloading` · **Guía:** [`docs/lessons/04-jvm-internals/01-classloading.md`](../../../../../../../../../../docs/lessons/04-jvm-internals/01-classloading.md) ·
> **Dónde se resuelven:** `classloading/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../classloading/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 04-jvm-internals/pom.xml test -Dtest='**/classloading/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[9]`…`[15]` = versión. Esta lección no es de la ruta corta: no tiene 🎯. El
> helper `ClassloadingTest.compile` compila fuentes en memoria a un directorio, ideal para armar "plugins" en las
> pruebas. Para ver la carga en vivo: `-Xlog:class+load`, `-verbose:class` y `jcmd <pid> VM.classloaders`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cómo carga la JVM una clase?** Las tres fases (carga, enlace con verificación, preparación y resolución, e
inicialización) con `-Xlog:class+load` y `-Xlog:class+init` sobre `InitOrder`.
- En `NOTAS.md`: la respuesta de entrevista con la salida de los dos logs.

**02 🟢 Los usos activos.** Una prueba por cada uso que inicializa una clase (instancia, método estático, campo estático no constante,
reflexión con `Class.forName`, subclase) y por cada uno que no.
- Casos: el `LOG` de `InitOrder` confirma cada caso.

**03 🟢 La trampa de la constante.** Muestra que cambiar `Catalog.CURRENCY` y recompilar solo `Catalog` no cambia a quien la usa
(javac la copió).
- Casos: con dos fuentes compiladas por separado, el consumidor sigue viendo el valor viejo hasta recompilarse.

**04 🟢 La cadena de padres.** Imprime la cadena de classloaders de una clase de la app, del JDK (`java.sql`, `java.base`) y de una
clase cargada con un `URLClassLoader` propio.
- Casos: tres cadenas esperadas; en un comentario, por qué `exec:java` agrega `ExecJavaClassLoader`.

**05 🟢 🎤 ¿Qué es la delegación al padre y por qué existe?** Intenta cargar tu propio `java.lang.String` desde un classloader.
- Casos: `defineClass` de `java.lang.String` falla con `SecurityException` ("Prohibited package name"). En `NOTAS.md`: la
  respuesta.

**06 🟢 `Class.forName` frente a `loadClass`.** Compara `Class.forName(name)`, `Class.forName(name, false, loader)` y
`loader.loadClass(name)` en cuanto a inicialización.
- Casos: solo el primero inicializa.

**07 🟢 El orden de `<clinit>`.** Una clase con varios campos estáticos y bloques `static` intercalados, y el orden en que corren.
- Casos: el orden del código fuente; un campo leído antes de su inicialización vale su valor por defecto.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Un classloader desde la red.** Un classloader que carga clases desde un `HttpServer` local (lección `httpraw`).
- Casos: el plugin se carga por HTTP y corre; una clase que no está da `ClassNotFoundException`.

**09 🟡 🎤 ¿Cómo aísla Tomcat las aplicaciones?** Arma dos "webapps" con versiones distintas de la misma librería y un loader
child-first por app.
- Casos: cada app ve su versión; las dos comparten las clases del JDK. En `NOTAS.md`: la respuesta (jerarquía de Tomcat).

**10 🟡 Detectar una fuga de classloader.** Reproduce tres fugas típicas (un `ThreadLocal`, un hilo que sigue vivo, un registro
estático como `DriverManager`) y detecta cada una con una `WeakReference`.
- Casos: con la fuga, el loader no se recolecta; sin ella, sí.

**11 🟡 Errores de carga.** Provoca `ClassNotFoundException`, `NoClassDefFoundError` (estaba al compilar, falta al correr) y
`ExceptionInInitializerError` (falla un `static`).
- Casos: un caso por error; en un comentario, la diferencia entre los dos primeros.

**12 🟡 Contexto del hilo.** Muestra el problema que resuelve `Thread.getContextClassLoader()` (una librería del padre que carga
clases de la app) con `ServiceLoader`.
- Casos: sin poner el loader de contexto, el servicio no aparece; con él, sí.

**13 🟡 🎤 ¿Qué es CDS y por qué acelera el arranque?** Mide el arranque de una app con y sin CDS por defecto (`-Xshare:off`) y con
AppCDS.
- Casos: `theJdkClassesComeFromTheDefaultCdsArchiveAndAppCdsAddsYours` más la medición. En `NOTAS.md`: la respuesta.

**14 🟡 `jcmd VM.classloaders`.** Corre una app con tres classloaders propios y lista su jerarquía con `jcmd <pid> VM.classloaders`.
- En `NOTAS.md`: la salida y cómo se relaciona con `Loaders.chain`.

**15 🟡 Clases ocultas para lambdas.** Muestra que las lambdas se implementan con clases ocultas (`isHidden()` sobre la clase de una
lambda) y qué ve un stack trace.
- Casos: la clase de una lambda es oculta y su nombre contiene `$$Lambda`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Verificación de bytecode.** Carga una clase con bytecode inválido (generado a mano o modificado) y provoca un `VerifyError`.
- Casos: el error y su mensaje; en `NOTAS.md`, qué comprueba el verificador.

**17 🟠 🎤 Diseña un sistema de plugins.** Interfaz en el padre, implementaciones en loaders aislados, descubrimiento con
`ServiceLoader` y descarga segura.
- En `NOTAS.md`: la respuesta y los problemas típicos (versiones, fugas, clases compartidas).

**18 🟠 Un classloader que cifra.** Clases cifradas en disco que un loader propio descifra al cargar.
- Casos: sin el loader, las clases no se pueden usar; con él, corren.

**19 🟠 Módulos y classloaders.** Una capa de módulos propia (`ModuleLayer`) con dos versiones de un módulo (lección `modules`).
- Casos: dos capas con el mismo módulo en versiones distintas conviven.

**20 🟠 `-Xlog:class+unload`.** Provoca la descarga de clases de un loader recolectado y obsérvala en el log.
- Casos: el log muestra la descarga de `plugin.Greeter` tras soltar el loader.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Hot reload en producción.** Explica qué hacen JRebel, DCEVM y el hot swap del depurador (redefinición de clases), y sus
límites frente a recargar con un loader nuevo.
- En `NOTAS.md`: la respuesta; una prueba con `Instrumentation.redefineClasses` (lección `agents`).

**22 🔴 Un classloader para tests aislados.** Corre la misma prueba dos veces en loaders distintos para aislar estado estático.
- Casos: un contador estático empieza en cero en cada corrida.

**23 🔴 CDS a fondo.** Compara el archivo estático (`-Xshare:dump` con una lista de clases) con el dinámico y mide el tamaño y el
arranque.
- En `NOTAS.md`: la tabla y la relación con la caché AOT de Leyden (`jvm25`).

**24 🔴 Carga paralela.** Muestra el problema de deadlock de classloaders viejos y cómo lo resuelve `registerAsParallelCapable`.
- En `NOTAS.md`: la explicación y una prueba con dos hilos cargando clases cruzadas.

**25 🔴 Un loader sobre un JAR anidado.** Un loader que carga clases de un JAR dentro de otro JAR sin extraerlo (lección `jar`).
- Casos: una clase del JAR anidado se carga y corre.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Hot reload de plugins con classloaders aislados.** Un host que vigila un directorio y recarga un plugin cuando cambia su
JAR.
- Firma: `final class PluginHost implements AutoCloseable { PluginHost(Path dir); <T> T get(Class<T> api); }`
- Requisitos: API compartida en el loader del host; cada versión del plugin en su propio loader child-first;
  `WatchService` (lección `io`) para detectar el JAR nuevo; cambio atómico de versión; el loader viejo se cierra y se
  verifica que se recolecta (sin fugas).
- **Se verifica con:** una prueba que publica v1, la usa, publica v2 y ve el cambio sin reiniciar; una `WeakReference`
  al loader viejo que queda libre; y una carga concurrente durante la recarga sin errores.

[↑ Volver al índice](#índice)
