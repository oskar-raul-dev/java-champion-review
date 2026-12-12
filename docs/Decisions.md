# Decisiones del curso

Las decisiones de diseño del curso, con su estado y fecha. Las 1 a 8 salieron de armar el temario y la estructura
del repo (10 de noviembre de 2026) y antes vivían al final de `docs/Temario.md`. Las de 15 en adelante salieron de
alinear los documentos con `kotlin-for-java-devs` (12 de diciembre de 2026). El avance y el orden de lo que falta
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
| 15 | **Documentos con el formato de `kotlin-for-java-devs`**: `docs/` con `Temario.md`, `Decisions.md`, `Versions.md`, `Rutas.md`, `LegacyJdks.md` (el equivalente de `LegacyKotlin.md`), `EffectiveJava.md` y `lessons/`; `CHECKLIST.md` con el plan por fases (A: estructura, B: contenido), y bitácora en viñetas con fecha | ✅ 12 dic 2026 |
| 16 | **Tutoriales numerados en orden de lectura**: `tutorials/01-jshell/` … `06-climisc/`, cada uno con `README.md`, `Exercises.md` y `check.sh`, como en el curso de Kotlin. El nombre sigue al de la lección, sin guiones (`clibuild`, no `cli-build`). Los paquetes Java de los ejemplos no llevan el número (`…tutorials.jshell`), porque un paquete no puede empezar con un dígito | ✅ 12 dic 2026 |
| 17 | **Guías de estudio en `docs/lessons/<sección>/NN-<lección>.md`**: teoría, comparación entre versiones de Java, mapa del código y fuentes verificadas (inglés primero, español marcado *(es)*). Nacen con el código de la lección, nunca antes; los tutoriales no tienen guía. Sus enlaces externos se comprueban con `scripts/check-guide-links.sh` (el mismo del curso de Kotlin). Reglas y plantilla en [`lessons/README.md`](lessons/README.md) | ✅ 12 dic 2026 |
| 18 | **Entradas del temario con el formato de Kotlin**: encabezado ``### SS · `lección` — Título`` (`T` en los tutoriales), seguido de pregunta, número global (**Lección:** N de 79), sección, fase, estado y ⚡. Las secciones se titulan solo con su directorio (`## 02-language`), así que sus anclas son cortas (`Temario.md#02-language`). El mapa general es por sección y el resumen por lección está en la trazabilidad | ✅ 12 dic 2026 |
| 19 | **Rutas de estudio** en [`Rutas.md`](Rutas.md): corta, lenguaje moderno, concurrencia, JVM y diagnóstico, backend sin framework, build y empaquetado, diseño y calidad, legacy y migraciones, entrevista y completa. Las lecciones que todavía no existen se marcan con su fase | ✅ 12 dic 2026 |
| 20 | **Las JDK viejas corren en nativo con SDKMAN**, no en contenedores como los tracks legacy de Kotlin: Java ya trae `--release N` y toolchains, y las cinco LTS están instaladas. Docker queda solo para bases de datos (`12-data`) y Jenkins (`24-ci`). Detalle en [`LegacyJdks.md`](LegacyJdks.md) | ✅ 12 dic 2026 |

Las decisiones 9 a 14 siguen abiertas: están abajo.

## Pendientes

Hay que resolverlas para cerrar la fase B0 ([`CHECKLIST.md`](../CHECKLIST.md#fase-b)).

| # | Pregunta | Propuesta |
|---|---|---|
| 9 | **Orden de construcción** | El plan de fases B0–B12 de [`CHECKLIST.md`](../CHECKLIST.md#fase-b): `tutorials/01-jshell` → `01-unit-testing` → lección piloto `strings` (con el autoboxing de `basics`) para validar el formato → resto de `02-language`, `03-concurrency` y `04-jvm-internals` (con los tutoriales de diagnóstico y `22-cli-labs`) → el resto por bloques. Confirmar el orden de B6 a B11 |
| 10 | **🎯 Prioridades** | Marcar 🎯 a partir de las [preguntas tipo entrevista](Temario.md#preguntas-tipo-entrevista); la [ruta corta](Rutas.md#1--corta) ya usa esas lecciones. ¿Qué temas conviene atacar primero? |
| 11 | **Alcance de Spring** | Queda fuera como framework; se ven sus tripas (servlets, proxies, `@Transactional`, DI, `ServletContainerInitializer`) y JDBC/JPA entran en `12-data` |
| 12 | **Herramientas externas** | Instalar Eclipse MAT, JDK Mission Control, VisualVM, `jextract`, async-profiler y un decompilador (Vineflower o CFR) cuando el tutorial o el lab que las usa se construya |
| 13 | **⚡ que faltan** | 17 entradas no tienen ⚡ en el temario: `clibuild`, `clidiagnostics`, `climisc`, `immutability`, `generics`, `exceptions`, `datetime`, `io`, `serialization`, `concurrentcollections`, `jit`, `codegen`, `modules`, `xmltext`, `platform`, `testingtools` y `versions`. Propuesta: definir cada una al empezar su fase (como se hizo en Kotlin) o compartir la de una lección vecina, como `oop` / `patterns` |
| 14 | **¿Un caso de estudio común?** | El curso de Kotlin usa dos casos ficticios de punta a punta (Banco y Mercado, en su `docs/Casos.md`). Aquí el temario ya usa piezas sueltas de un dominio de pedidos y dinero (`Money`, `OrderService`, `Order.place`). ¿Se adopta un caso común, documentado en un `docs/Casos.md`, antes de B2? |
