# Ejercicios: de JUnit 3 a JUnit 6

<!-- toc -->
## Índice

- [Ejercicios: de JUnit 3 a JUnit 6](#ejercicios-de-junit-3-a-junit-6)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `junit` (módulos `junit-legacy` y `junit-modern`) · **Guía:** [`docs/lessons/16-testing/01-junit.md`](../../../../../../../../../../../docs/lessons/16-testing/01-junit.md) ·
> **Dónde se resuelven:** lo legado en `junit-legacy/…/junit/legacy/practice/`, lo nuevo en
> `junit-modern/…/junit/practice/`, con sus pruebas en el espejo de `src/test`. **Correr:**
> `./mvnw -f 16-testing/pom.xml verify` o un módulo con `-pl junit-modern`.
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `EJ-NN` = ítem de *Effective Java*. Esta lección no es de la ruta corta: no
> tiene 🎯. `junit-legacy` tiene JUnit 4.13.2 y el motor Vintage; `junit-modern`, solo Jupiter. El `Launcher` está
> en `junit-legacy` (ver `LauncherTest`).

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 JUnit 4 frente a JUnit 5/6.** Una tabla con diez equivalencias (`@Before`, `@BeforeClass`, `@Ignore`,
`@Test(expected)`, `@Test(timeout)`, `@RunWith`, `@Rule`, `@Category`, `Assume`, `Assert`) y una prueba de cada lado.
- En `NOTAS.md`: la tabla y la respuesta de entrevista ("¿qué reemplazó a `@Rule` y a `@RunWith`?").

**02 🟢 JUnit 3 en acción.** Escribe una suite de JUnit 3 con `TestSuite` y un `tearDown`, y muestra cómo un método mal
nombrado no se ejecuta.
- Casos: la suite corre con Vintage; `LauncherTest` (o uno propio) cuenta los descubiertos. En un comentario: EJ-39.

**03 🟢 Migrar una clase.** Migra a mano una clase de JUnit 4 con `@Before`, `@After`, `@Test(expected)` y `@Ignore` a
Jupiter.
- Casos: las dos versiones pasan; el número de pruebas coincide (las ignoradas, como `@Disabled`).

**04 🟢 `@Nested` y `@DisplayName`.** Reorganiza las pruebas de un carrito en clases anidadas por escenario ("vacío",
"con productos", "con descuento").
- Casos: el reporte muestra la jerarquía; cada `@Nested` tiene su `@BeforeEach`.

**05 🟢 🎤 Ciclo de vida.** Muestra con contadores el orden de `@BeforeAll`, `@BeforeEach`, la prueba, `@AfterEach` y
`@AfterAll` en clases anidadas, con `PER_METHOD` y `PER_CLASS`.
- Casos: el orden exacto en una lista; `@BeforeAll` no estático solo con `PER_CLASS`.

**06 🟢 Fuentes de argumentos.** Usa `@EnumSource`, `@CsvFileSource` (un CSV en `src/test/resources`) y `@MethodSource` para
el mismo cálculo.
- Casos: los tres dan los mismos resultados; un CSV con encabezado (`numLinesToSkip`).

**07 🟢 `@TempDir` y `@Timeout`.** Reemplaza `TemporaryFolder` y `@Test(timeout)` de una prueba de JUnit 4.
- Casos: el directorio temporal se limpia; `@Timeout` falla una prueba lenta.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 `ParameterResolver` propio.** Un resolver que inyecta un `Clock` fijo configurable con una anotación
(`@FixedClock("2026-12-23T12:00:00Z")`).
- Casos: dos pruebas con instantes distintos; un parámetro sin la anotación recibe el reloj por defecto.

**09 🟡 🎤 ¿Cómo comparte estado una extensión?** Una extensión que abre una "conexión" una vez por clase y la cierra al final,
guardada en el `Store` (con `CloseableResource` o `AutoCloseable`).
- Casos: se abre una vez por clase y se cierra aunque una prueba falle. En `NOTAS.md`: el `Store`, sus espacios de
  nombres y su jerarquía (motor, clase, método).

**10 🟡 `TestExecutionExceptionHandler`.** Completa `KnownBugExtension` con una prueba que demuestre que otra excepción
(distinta de la declarada) sigue haciendo fallar la prueba.
- Casos: usa el `Launcher` (en `junit-legacy`, o agrega la dependencia) para correr una clase de prueba que falla y
  contar fallos y abortadas.

**11 🟡 Conversores y agregadores.** Un `ArgumentsAggregator` que arma una línea de pedido (`sku, cantidad, precio`) desde
una fila de `@CsvSource`.
- Casos: tres filas; una fila con un precio inválido da un error de conversión con el valor.

**12 🟡 Pruebas dinámicas desde archivos.** Un `@TestFactory` que genera una prueba por archivo de un directorio de casos
(entrada y salida esperada).
- Casos: un archivo nuevo agrega una prueba sin tocar código; el nombre de cada prueba es el del archivo.

**13 🟡 🎤 Ejecución en paralelo.** Activa la ejecución en paralelo con `junit-platform.properties` y protege un recurso
compartido con `@ResourceLock`.
- Casos: la suite tarda menos en paralelo; sin `@ResourceLock`, una prueba que usa un archivo compartido falla a veces
  (pruébalo repitiendo); con él, nunca.

**14 🟡 Condiciones propias.** Una `ExecutionCondition` que desactiva pruebas si falta una variable de entorno o un servicio
(Docker), con el motivo.
- Casos: la prueba aparece como deshabilitada con el motivo; con la variable presente, corre.

**15 🟡 Suites.** Una `@Suite` que junta pruebas por paquete y por tag, y su equivalente con filtros de Surefire.
- Casos: la suite corre solo lo esperado; en `NOTAS.md`, los comandos de Surefire con `-Dgroups`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 `InvocationInterceptor`.** Un interceptor que reintenta una prueba hasta tres veces si falla con una excepción de red
(pruebas inestables), y reporta cuántos intentos hizo.
- Casos: una prueba que falla dos veces y pasa a la tercera termina en verde con el conteo; una que falla siempre,
  en rojo.

**17 🟠 🎤 Runners de JUnit 4 y extensiones.** Explica por qué `@RunWith(SpringRunner.class)` y `@RunWith(MockitoJUnitRunner.class)`
no se podían combinar y cómo lo resuelven `@ExtendWith(SpringExtension.class)` y `@ExtendWith(MockitoExtension.class)`.
- En `NOTAS.md`: la respuesta; una prueba con dos extensiones propias combinadas en la misma clase.

**18 🟠 Extensiones automáticas.** Registra una extensión global por `ServiceLoader` (`META-INF/services`) con
`junit.jupiter.extensions.autodetection.enabled=true`.
- Casos: la extensión corre en todas las pruebas sin anotarlas; desactivada la propiedad, no corre.

**19 🟠 ConsoleLauncher.** Corre las pruebas de la sección sin Maven con el `ConsoleLauncher` de JUnit (`junit-platform-console-standalone`,
fija la versión), con filtros por tag y reporte XML.
- En `NOTAS.md`: el comando, la salida resumida y el XML.

**20 🟠 De 5 a 6.** Toma una suite escrita para JUnit 5.10 (con APIs deprecadas) y súbela a 6: qué se rompe y cómo se arregla.
- En `NOTAS.md`: la lista de cambios (Java 17, versiones unificadas, APIs eliminadas, JSpecify) con su arreglo.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Un test engine propio.** Un `TestEngine` mínimo que descubre métodos anotados con una anotación propia y los ejecuta
sobre la JUnit Platform (como Vintage o como el motor de Spock).
- Casos: el `Launcher` lo descubre junto a Jupiter; las pruebas fallidas se reportan como tales. En `NOTAS.md`: qué es
  la Platform y por qué separarla de Jupiter fue la idea clave de JUnit 5.

**22 🔴 OpenRewrite.** Migra con la receta de OpenRewrite de JUnit 4 a 5 una copia de `junit-legacy` y revisa el resultado.
- En `NOTAS.md`: qué migró solo, qué tuviste que arreglar a mano (reglas propias, runners).

**23 🔴 TestNG.** La misma suite en TestNG (grupos, dependencias entre pruebas, `@DataProvider`) y la comparación con Jupiter.
- En `NOTAS.md`: qué tiene TestNG que Jupiter no (dependencias entre pruebas) y por qué es mala idea usarlo.

**24 🔴 Reporte propio.** Un `TestExecutionListener` que genera un reporte en Markdown con duración por prueba, las más lentas
y las abortadas con motivo.
- Casos: registrado por `ServiceLoader`, se genera en cada corrida; el contenido cuadra con Surefire.

**25 🔴 Pruebas de mutación de tus extensiones.** Mide con PIT (lección `pitest`) la calidad de las pruebas de tus extensiones.
- En `NOTAS.md`: los mutantes sobrevivientes y las pruebas nuevas que los matan.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Extensión que reemplaza una `@Rule` y migración de una suite legada.** Una extensión propia de Jupiter que reemplaza
una `@Rule` de JUnit 4 (por ejemplo, una regla que arranca un servidor HTTP de juguete y lo inyecta), y la migración de
una suite legada de JUnit 3/4 a 6.
- Firma: la regla original (`HttpServerRule`) en `junit-legacy` y su extensión (`HttpServerExtension`) en
  `junit-modern`, más una suite legada de al menos 20 pruebas (algunas de JUnit 3, otras de JUnit 4 con
  `Parameterized` y reglas) y su versión migrada.
- Requisitos: la extensión guarda el servidor en el `Store` a nivel de clase, inyecta el puerto como parámetro y se
  registra de forma declarativa y programática; la suite migrada no usa Vintage.
- **Se verifica con:** las dos suites corren en el mismo build (la legada con Vintage, la migrada con Jupiter) con el
  mismo número de casos en verde, contado con el `Launcher`; y una tabla en `NOTAS.md` con cada construcción de JUnit 4
  y su reemplazo.

[↑ Volver al índice](#índice)
