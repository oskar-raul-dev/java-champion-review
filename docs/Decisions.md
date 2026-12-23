# Decisiones del curso

Las decisiones de diseño del curso, con su estado y fecha. Las 1 a 8 salieron de armar el temario y la estructura
del repo (10 de noviembre de 2026) y antes vivían al final de `docs/Temario.md`. Las 9 a 14 cerraron B0 y las de
15 en adelante salieron de alinear los documentos con `kotlin-for-java-devs` (12 de diciembre de 2026). El avance y el orden de lo que falta
están en [`CHECKLIST.md`](../CHECKLIST.md#fase-b); el contenido de cada lección, en [`Temario.md`](Temario.md).

**Salto rápido:** [Decisiones](#decisiones) · [Pendientes](#pendientes)

## Decisiones

| # | Decisión | Estado |
|---|---|---|
| 1 | **Build: Maven** con Maven Wrapper. Gradle y Ant tienen sus propias lecciones (`19-gradle`, `20-ant`). Para el "no compila en Java 8" basta `javac` 25 con `--release 8` (probado: rechaza APIs posteriores y el bytecode corre en la JVM 8); lo que exige una JVM vieja va a `22-cli-labs/` y `23-legacy-jdks/` | ✅ 10 nov 2026 |
| 2 | **Estructura: monorepo de proyectos independientes**, uno por sección, con el build mínimo que necesita (niveles 0–5); `tutorials/` en la raíz para jshell y las herramientas de CLI; `pom.xml` raíz que agrega sin heredar; Gradle y Ant fuera del agregador. Ver la [arquitectura](Temario.md#arquitectura) | ✅ 10 nov 2026 |
| 3 | **Versiones repetidas** en cada `pom.xml` (autocontenidos, sin parent común), con un ejercicio de `20-ant` que verifica que coincidan. La tabla de referencia está en [`Versions.md`](Versions.md) | ✅ 10 nov 2026 |
| 4 | **Maven Wrapper en la raíz**; `06-packaging` y `09-sockets` traen el suyo porque producen entregables | ✅ 10 nov 2026 |
| 5 | **Correr y probar**: play en el IDE (run configurations en `.run/` cuando hay flags), `exec:java` en los proyectos simples para la CLI y `verify` para las pruebas | ✅ 10 nov 2026 |
| 6 | **Código en inglés, comentarios en español**; paquetes, directorios y módulos en inglés | ✅ 10 nov 2026 |
| 7 | **Versión base: Java 21 LTS.** Todo el núcleo (secciones `01` a `25`) compila con `release 21`. **Java 22–25 va en proyectos aparte**, en la sección `26-java25` (`release 25`, `--enable-preview`, `.sdkmanrc` propio con JDK 25); el agregador raíz la incluye solo con el profile `java25`, que se activa al correr con JDK 25. Las lecciones del núcleo remiten allí con ➡️. Lo posterior a 25 queda fuera | ✅ 10 nov 2026 |
| 8 | **Volumen: de 25 a 40 ejercicios por lección**, más si el tema lo pide, además del ⚡. Con 79 entradas son más de 2,000 enunciados, así que se escriben por fases, lección por lección | ✅ 10 nov 2026 |
| 9 | **Orden de construcción confirmado**: el plan B0–B12 de [`CHECKLIST.md`](../CHECKLIST.md#fase-b) tal cual, B6 a B11 incluidos (respeta las dependencias: metaprogramación antes de web y datos, diseño antes de build) | ✅ 12 dic 2026 |
| 10 | **🎯 por lección, con el alcance de la ruta corta**: `basics`, `strings`, `oop`, `collections`, `exceptions`, `functional`, `jmm`, `locks`, `executors`, `loom`, `concurrencyproblems`, `memory`, `gc`, `clidebug`, `persistence`, `solid` y `gof`. Cada `Exercises.md` de esas lecciones marca de 0 a 6 ejercicios 🎯 | ✅ 12 dic 2026 |
| 11 | **Spring fuera como framework**; se ven sus tripas (servlets, proxies, `@Transactional`, DI, `ServletContainerInitializer`) y JDBC/JPA entran en `12-data` | ✅ 12 dic 2026 |
| 12 | **Herramientas externas** (Eclipse MAT, JMC, VisualVM, `jextract`, async-profiler, Vineflower o CFR) se instalan cuando el tutorial o lab que las usa se construye, y se fijan en [`Versions.md`](Versions.md) en esa fase | ✅ 12 dic 2026 |
| 13 | **Las 17 ⚡ que faltan se definen ya en B0** (ajustables al llegar a su fase) | ✅ 12 dic 2026 |
| 14 | **Un caso de estudio común: tienda de pedidos y pagos** (`Money`, `Order`, `OrderService`, inventario, pagos, eventos), documentado en [`Casos.md`](Casos.md) | ✅ 12 dic 2026 |
| 15 | **Documentos con el formato de `kotlin-for-java-devs`**: `docs/` con `Temario.md`, `Decisions.md`, `Versions.md`, `Rutas.md`, `LegacyJdks.md` (el equivalente de `LegacyKotlin.md`), `EffectiveJava.md` y `lessons/`; `CHECKLIST.md` con el plan por fases (A: estructura, B: contenido), y bitácora en viñetas con fecha | ✅ 12 dic 2026 |
| 16 | **Tutoriales numerados en orden de lectura**: `tutorials/01-jshell/` … `06-climisc/`, cada uno con `README.md`, `Exercises.md` y `check.sh`, como en el curso de Kotlin. El nombre sigue al de la lección, sin guiones (`clibuild`, no `cli-build`). Los paquetes Java de los ejemplos no llevan el número (`…tutorials.jshell`), porque un paquete no puede empezar con un dígito | ✅ 12 dic 2026 |
| 17 | **Guías de estudio en `docs/lessons/<sección>/NN-<lección>.md`**: teoría, comparación entre versiones de Java, mapa del código y fuentes verificadas (inglés primero, español marcado *(es)*). Nacen con el código de la lección, nunca antes; los tutoriales no tienen guía. Sus enlaces externos se comprueban con `scripts/check-guide-links.sh` (el mismo del curso de Kotlin). Reglas y plantilla en [`lessons/README.md`](lessons/README.md) | ✅ 12 dic 2026 |
| 18 | **Entradas del temario con el formato de Kotlin**: encabezado ``### SS · `lección` — Título`` (`T` en los tutoriales), seguido de pregunta, número global (**Lección:** N de 79), sección, fase, estado y ⚡. Las secciones se titulan solo con su directorio (`## 02-language`), así que sus anclas son cortas (`Temario.md#02-language`). El mapa general es por sección y el resumen por lección está en la trazabilidad | ✅ 12 dic 2026 |
| 19 | **Rutas de estudio** en [`Rutas.md`](Rutas.md): corta, lenguaje moderno, concurrencia, JVM y diagnóstico, backend sin framework, build y empaquetado, diseño y calidad, legacy y migraciones, entrevista y completa. Las lecciones que todavía no existen se marcan con su fase | ✅ 12 dic 2026 |
| 20 | **Las JDK viejas corren en nativo con SDKMAN**, no en contenedores como los tracks legacy de Kotlin: Java ya trae `--release N` y toolchains, y las cinco LTS están instaladas. Docker queda solo para bases de datos (`12-data`) y Jenkins (`24-ci`). Detalle en [`LegacyJdks.md`](LegacyJdks.md) | ✅ 12 dic 2026 |
| 22 | **La ruta corta se produce primero**: sus 17 lecciones 🎯 y `tutorials/01-jshell` se escriben antes que el resto, en orden de dependencias y con `strings` como piloto del formato ([`CHECKLIST.md`](../CHECKLIST.md#rc-en-detalle)). Cada lección se escribe completa (definición de "lista"), no solo sus ejercicios 🎯. El plan B1–B12 de la decisión 9 sigue como mapa de dependencias: una fase se cierra cuando están todas sus lecciones | ✅ 22 dic 2026 |
| 23 | **Después de la ruta corta, se produce por rutas, de la más corta a la más larga**, contando las entradas que le faltan a cada una y recalculando al cerrar cada ruta (el bloque común y las lecciones compartidas acortan las siguientes). Orden resultante: 9 · Entrevista (1), 3 · Concurrencia (8), 2 · Lenguaje (7, incluido su paso opcional de radar), 8 · Legacy (5), 7 · Diseño (7), 5 · Backend (6), 6 · Build (7), 4 · JVM (8) y 10 · Completa (las 12 de la decisión 21 y el 🐉). En los empates va primero la que acorta más a las demás. Cada ruta cerrada lleva un tag `ruta-N`; una fase B se cierra con su tag cuando están todas sus lecciones, sea cual sea la ruta que las trajo. La revisión del piloto (B2, paso 5) queda abierta y no bloquea: lo que cambie se aplica también a lo ya escrito ([`CHECKLIST.md`](../CHECKLIST.md#producción-por-rutas)) | ✅ 23 dic 2026 |

## Pendientes

Las 9 a 14 se resolvieron en B0; las que surjan se anotan aquí, con su propuesta, hasta resolverse.

| # | Pregunta | Propuesta |
|---|---|---|
| 21 | **Lecciones fuera de las rutas.** Doce lecciones solo aparecen en la ruta completa (revisión del 22 dic 2026, [`CHECKLIST.md`](../CHECKLIST.md#rutas-y-fases)): las seis de `08-jdk-apis` (`imaging`, `sound`, `networking`, `security`, `xmltext`, `platform`), las tres de `10-gui`, `14 · apache`, `annotationprocessing` y `codegen`. ¿Se les da ruta? | Una **ruta 11 · "El JDK a fondo"** con `08-jdk-apis`, `10-gui` y `14 · apache` (B7–B8), y sumar `annotationprocessing` y `codegen` a la ruta 4 o a la 5 como paso opcional. Alternativa: dejarlas solo en la completa y decirlo en `Rutas.md`. Se resuelve en el paso 7 de B0 |
