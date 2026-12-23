# 01 · `classloading` — Carga de clases

<!-- toc -->
## Índice

- [01 · `classloading` — Carga de clases](#01--classloading--carga-de-clases)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Carga, enlace e inicialización](#1-carga-enlace-e-inicialización)
    - [2. La jerarquía y la delegación](#2-la-jerarquía-y-la-delegación)
    - [3. Una clase es nombre más classloader](#3-una-clase-es-nombre-más-classloader)
    - [4. Plugins, hot reload y fugas](#4-plugins-hot-reload-y-fugas)
    - [5. Clases ocultas](#5-clases-ocultas)
    - [6. CDS y AppCDS](#6-cds-y-appcds)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `04-jvm-internals` · **Paquete:** `dev.raul.oskar.learning.java.classloading` · **Lección:** 27 de 79
**Enlaces:** [temario](../../Temario.md#04--classloading--carga-de-clases) · [ejercicios](../../../04-jvm-internals/src/main/java/dev/raul/oskar/learning/java/classloading/Exercises.md) · [código](../../../04-jvm-internals/src/main/java/dev/raul/oskar/learning/java/classloading/) · [pruebas](../../../04-jvm-internals/src/test/java/dev/raul/oskar/learning/java/classloading/ClassloadingTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo llega una clase a la JVM: cuándo se inicializa (y cuándo no), la jerarquía de classloaders y la delegación al
padre, por qué dos clases con el mismo nombre pueden ser distintas, cómo aíslan los contenedores las aplicaciones con
loaders *child-first*, cómo se recarga un plugin y cómo se fuga un classloader, las clases ocultas, y CDS/AppCDS para
arrancar más rápido. Los "plugins" de las pruebas se compilan en el momento.

[↑ Volver al índice](#índice)

## Teoría

### 1. Carga, enlace e inicialización

1. **Carga**: un classloader encuentra los bytes y crea el `Class`.
2. **Enlace**: verificación del bytecode, preparación (campos estáticos con su valor por defecto) y resolución de
   referencias simbólicas.
3. **Inicialización**: corre `<clinit>` (los bloques `static` y los inicializadores de campos estáticos), en el
   **primer uso activo**.

Son usos activos crear una instancia, llamar a un método estático, leer o escribir un campo estático no constante,
`Class.forName(nombre)` e inicializar una subclase, porque el padre va primero
(`theFirstActiveUseRunsStaticInitializersParentFirst`). **No** inicializan cargar con
`Class.forName(nombre, false, loader)`, crear un arreglo ni leer una **constante**: javac copia `CURRENCY = "MXN"` en
quien la usa (`loadingIsNotInitializing`). Implementar una interfaz tampoco inicializa la interfaz; leer su campo no
constante, sí (`implementingAnInterfaceDoesNotInitializeIt`).

### 2. La jerarquía y la delegación

| Loader | Carga | Ejemplo |
|---|---|---|
| **bootstrap** (nativo, `null` en Java) | `java.base` y los módulos básicos | `String` |
| **platform** [9] (antes *extension*) | Otros módulos del JDK | `java.sql.Driver` |
| **app** (o *system*) | El classpath y el module path de la app | tus clases |

(`bootstrapPlatformAndApplication`). Por defecto, un loader **pregunta primero a su padre** y solo busca él mismo si
el padre no la encuentra (*parent-first*). Así nadie reemplaza `java.lang.String`. Con `exec:java` aparece un loader
más (`ExecJavaClassLoader`), como muestra `Main`.

### 3. Una clase es nombre más classloader

Dos loaders independientes que cargan los mismos bytes de `plugin.Greeter` crean **dos clases distintas**. Una
instancia de una no se puede convertir a la otra: "Cannot cast plugin.Greeter to plugin.Greeter"
(`sameNameInTwoLoadersMeansTwoDifferentClasses`). Ese error desconcertante aparece en servidores de aplicaciones
cuando una librería está duplicada en dos loaders.

**Child-first**: `Loaders.ChildFirst` busca primero en sus rutas (salvo `java.*`) y después delega. Con el padre y el
plugin trayendo versiones distintas de `Greeter`, el loader normal da la del padre y el child-first, la del plugin
(`childFirstLetsAPluginOverrideTheParentsVersion`). Así aísla Tomcat las librerías de cada webapp.

### 4. Plugins, hot reload y fugas

- **Hot reload** es crear un **loader nuevo** con la versión nueva: v2 corre en el nuevo, y las instancias viejas
  siguen siendo v1 (`hotReloadIsANewClassloader`). Una clase cargada no se puede cambiar; para eso hace falta la
  redefinición de un agente (lección `agents`).
- **Fuga de classloader**: un loader se recolecta solo cuando nada apunta a él, ni a ninguna de sus clases, ni a
  ninguna instancia de ellas. Una instancia del plugin guardada en un mapa estático del padre lo retiene para siempre
  (`anUnreferencedLoaderIsCollectedButAStaticReferenceLeaksIt`). Es la causa clásica del `OutOfMemoryError` de
  Metaspace tras varios redeploys (lección `memory`).
- **`ServiceLoader`** encuentra implementaciones en `META-INF/services` del loader que le pasen
  (`serviceLoaderFindsImplementationsInAClassloader`).

### 5. Clases ocultas

`Lookup.defineHiddenClass` [15] (JEP 371) crea una clase **sin nombre utilizable**: `...Hidden/0x...` no se encuentra
con `Class.forName`, y se descarga en cuanto nadie la usa (`hiddenClassesHaveNoNameToLookUp`). Es lo que usan las
lambdas y los frameworks que generan clases en runtime.

### 6. CDS y AppCDS

**CDS** (*Class Data Sharing*) guarda clases ya cargadas y verificadas en un archivo que la JVM mapea al arrancar. Las
del JDK vienen del archivo por defecto [12]: `java.lang.Object source: shared objects file`. **AppCDS** agrega las de
tu app: `-XX:ArchiveClassesAtExit=app.jsa` lo crea al salir [13], y `-XX:SharedArchiveFile=app.jsa` lo usa, con lo que
`plugin.App source: shared objects file (top)`
(`theJdkClassesComeFromTheDefaultCdsArchiveAndAppCdsAddsYours`). AppCDS solo archiva clases que vienen de **JARs**,
no de directorios: la prueba empaqueta la app antes. La caché AOT de Leyden [24/25] es el paso siguiente (`jvm25`).

→ [JVMS, cap. 5: carga, enlace e inicialización][jvms5] · [JEP 371: clases ocultas][jep371]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 04-jvm-internals/pom.xml exec:java -Dlesson=classloading       # la jerarquía y una inicialización
./mvnw -f 04-jvm-internals/pom.xml test -Dtest='ClassloadingTest'         # las pruebas (unos 2 s)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `InitOrder.java`: los usos activos.
2. `Loaders.java`: la cadena de padres y `ChildFirst`.
3. `ClassloadingTest.java`: `Initialization`, `Hierarchy`, `PluginsAndReload` y `Cds`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `InitOrder.java` | Cuándo corre `<clinit>` | `Catalog`, `DigitalCatalog`, `Rates`, `Shop`, `LOG` | `ClassloadingTest.Initialization` |
| `Loaders.java` | Jerarquía y delegación invertida | `chain`, `ChildFirst` | `ClassloadingTest.Hierarchy` |
| `ClassloadingTest.java` | Plugins compilados en el momento | `compile`, `greeter` | — |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JVMS, capítulo 5][jvms5] (docs.oracle.com, Java SE 21).
- [JEP 371][jep371] y [JEP 350: archivos CDS dinámicos][jep350] (openjdk.org).
- [`ClassLoader`][classloader] (docs.oracle.com, Java SE 21).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas (`ClassloadingTest`); 25 ejercicios (6 🎤) y su ⚡ (hot reload de plugins); 0 resueltos en
  `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jvms5]: https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-5.html
[jep371]: https://openjdk.org/jeps/371
[jep350]: https://openjdk.org/jeps/350
[classloader]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/ClassLoader.html
