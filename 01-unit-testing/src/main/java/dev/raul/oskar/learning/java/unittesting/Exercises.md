# Ejercicios: pruebas unitarias desde el primer día

<!-- toc -->
## Índice

- [Ejercicios: pruebas unitarias desde el primer día](#ejercicios-pruebas-unitarias-desde-el-primer-día)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `unittesting` · **Guía:** [`docs/lessons/01-unit-testing/01-unittesting.md`](../../../../../../../../../../docs/lessons/01-unit-testing/01-unittesting.md) ·
> **Dónde se resuelven:** `unittesting/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../unittesting/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 01-unit-testing/pom.xml test -Dtest='**/unittesting/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. Aquí la prueba es el
> entregable: en cada ejercicio se dice qué probar y, cuando hay código que escribir, se escribe **después** de la
> prueba que falla. Lo avanzado (extensiones, Mockito, PIT, historia de JUnit) está en `16-testing`.

**Entrevista (🎤):** 05, 10, 14, 19, 23.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 Tu primera prueba en rojo.** Copia `ExerciseStub` como `Ex01Shipping` y escribe tres pruebas de
`shippingCents(units)`: 0 unidades da 0, de 1 a 3 cuesta 9,900 y desde 4 es gratis. Córrelas en rojo, implementa,
córrelas en verde.
- Firma: `static int shippingCents(int units)`
- Casos: los tres, más unidades negativas (decide: excepción). En un comentario: qué decía el reporte en rojo.

**02 🟢 Arrange-act-assert.** Reescribe una prueba "todo junto" de 20 líneas (dada en el enunciado del archivo)
separando las tres partes y partiéndola en tres pruebas con un comportamiento cada una.
- Firma: `Ex02CartTest`
- Casos: cada prueba con un nombre que dice el comportamiento; ninguna depende de otra.

**03 🟢 `assertEquals` al revés.** Escribe una prueba que falla con `assertEquals(obtenido, esperado)` (los
argumentos invertidos) y otra con el orden correcto, y compara los mensajes.
- Casos: los dos mensajes copiados en un comentario. Explica por qué AssertJ no tiene ese problema.

**04 🟢 `assertThrows` y el mensaje.** Prueba que `Money.plus` con monedas distintas lanza, con JUnit
(`assertThrows` y el mensaje) y con AssertJ (`assertThatThrownBy`).
- Casos: tipo y mensaje en las dos versiones; que el objeto original no cambió.

**05 🟢 🎤 ¿Qué es una buena prueba?** Escribe cinco pruebas malas del carrito (sin aserción, con lógica
condicional, que dependen del orden, que prueban el getter, con números mágicos) y su versión buena.
- Firma: `Ex05BadTests` (las malas, con `@Disabled("mala a propósito")`) y `Ex05GoodTests`
- Casos: en un comentario por cada una, qué la hace mala. La respuesta de entrevista: rápida, aislada, repetible,
  autoverificable y oportuna (FIRST).

**06 🟢 Nombres que explican.** Renombra diez pruebas `test1`…`test10` con nombres que describen el comportamiento,
y usa `@DisplayName` en español en cinco.
- Casos: el reporte de Surefire (`target/surefire-reports/*.txt`) los muestra; copia el fragmento en un comentario.

**07 🟢 Correr lo justo.** Corre desde la terminal: una clase, un método, un `@Nested` y todas las de un paquete,
con `-Dtest`.
- En `NOTAS.md`: los cuatro comandos y su salida resumida; qué hace `verify` además de `test`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Parametrizar los bordes.** El costo de envío por peso tiene tramos (0–1 kg, 1–5 kg, 5–20 kg, más de 20 kg
prohibido). Escribe una prueba `@CsvSource` con cada borde y uno de cada lado.
- Firma: `static int shippingByWeight(int grams)`
- Casos: al menos 10 filas con un nombre de caso legible (`name = "{0} g → {1}"`); el borde exacto en cada tramo.

**09 🟡 `@MethodSource` con objetos.** Prueba `Cart.total` con una fuente de argumentos que construye carritos
distintos (vacío, una línea, varias, con descuento).
- Firma: `static Stream<Arguments> carts()`
- Casos: cuatro carritos con su total esperado; el nombre de cada caso describe el carrito.

**10 🟡 🎤 Pruebas que dependen del orden.** Escribe dos pruebas que comparten un carrito `static` y pasan o fallan
según el orden; arréglalo con `@BeforeEach`.
- Casos: demuéstralo con `@TestMethodOrder` en dos órdenes. En un comentario: por qué JUnit crea una instancia de la
  clase por cada prueba y qué cambia con `@TestInstance(PER_CLASS)`.

**11 🟡 Colecciones con AssertJ.** Para el resultado de "productos más vendidos", escribe aserciones con
`containsExactly`, `containsExactlyInAnyOrder`, `extracting`, `filteredOn`, `allSatisfy` y `isSortedAccordingTo`.
- Casos: una aserción por método; en un comentario, cuál usarías si el orden no está garantizado.

**12 🟡 Aserciones suaves.** Valida un formulario de alta de cliente (nombre, email, país, código postal) con
`SoftAssertions` y con `assertAll`, y compara qué se reporta cuando fallan tres campos.
- Casos: los dos reportes copiados en un comentario; las dos versiones prueban lo mismo.

**13 🟡 TDD: validar un SKU.** Con TDD estricto (una prueba nueva, rojo, verde, refactor), un validador de SKU
`AAA-0000`.
- Firma: `static boolean isValidSku(String sku)`
- Casos: en `NOTAS.md`, la lista de pruebas en el orden en que las escribiste y qué código hizo pasar cada una
  (mínimo ocho pasos).

**14 🟡 🎤 Probar el tiempo.** Una función "¿llega hoy el pedido?" que depende de la hora (corte a las 14:00). Hazla
probable inyectando un `Clock`.
- Firma: `static boolean shipsToday(Clock clock)`
- Casos: 13:59 sí, 14:00 no, domingo no, con `Clock.fixed` en `America/Mexico_City`. En un comentario: por qué
  `LocalTime.now()` dentro del método hace la prueba frágil.

**15 🟡 Leer un stack trace.** Provoca un fallo dentro de un método profundo (tres llamadas) y lee el reporte:
identifica la línea de la aserción, la del código y la causa.
- En `NOTAS.md`: el stack trace copiado y anotado línea por línea; dónde está el reporte XML y qué trae.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Un `Check` propio.** Sin JUnit, un mini framework: un método por prueba con una anotación propia `@Check`,
descubierto por reflexión, con conteo, tiempos y el primer fallo de cada prueba.
- Firma: `final class MiniRunner { static Report run(Class<?> testClass); }`
- Casos: cuenta las que pasan, fallan y lanzan; una prueba que lanza no detiene a las demás. En un comentario:
  qué hace JUnit además.

**17 🟠 Pruebas de propiedades a mano.** Para `Money.plus`, prueba propiedades con 1,000 valores aleatorios con
semilla fija: conmutativa, asociativa, neutro en cero, y que desborda con `ArithmeticException` en los bordes.
- Firma: `Ex17MoneyPropertiesTest`
- Casos: la semilla en el nombre de la prueba para reproducir un fallo; un fallo encontrado se agrega como caso fijo.

**18 🟠 Cobertura que miente.** Escribe un método con dos `if` y una prueba que da 100 % de cobertura de líneas pero
no detecta un error real.
- Casos: la prueba pasa con el error; otra prueba lo detecta. En un comentario: cobertura de ramas y mutación
  (`17-quality` y `16-testing`).

**19 🟠 🎤 Prueba unitaria frente a integración.** Para un servicio que lee un CSV de productos y calcula precios,
escribe una prueba unitaria (sin disco, con un `Reader` en memoria) y una de integración (con `@TempDir` y un
archivo real), con el sufijo `IT`.
- Firma: `Ex19PriceServiceTest` y `Ex19PriceServiceIT`
- Casos: las dos verdes; en un comentario, qué detecta cada una que la otra no y cuál corre `test` frente a `verify`
  (configura Failsafe si llegas hasta ahí).

**20 🟠 Pruebas que se escriben solas.** Genera con `@TestFactory` (pruebas dinámicas) una prueba por cada fila de
un archivo `casos.csv` de recursos de prueba.
- Firma: `@TestFactory Stream<DynamicTest> fromFile()`
- Casos: una fila mal formada falla con su número de línea; el reporte muestra una prueba por fila.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 Reporte propio.** Usa la JUnit Platform Launcher API para correr las pruebas de la lección desde un `main` y
escribir un resumen en Markdown (pasan, fallan, más lentas).
- Firma: `final class MarkdownReport { static String run(Class<?>... classes); }` (dependencia
  `junit-platform-launcher` de la BOM, en `test`)
- Casos: el resumen cuenta lo mismo que Surefire; las tres más lentas aparecen ordenadas.

**22 🔴 Mutantes a mano.** Toma `Discounts.bulkPercent` y genera diez mutantes (cambiar `>=` por `>`, un número por
otro). ¿Cuántos mata `UnittestingTest`?
- En `NOTAS.md`: la tabla de mutantes; para cada sobreviviente, la prueba nueva que lo mata.

**23 🔴 🎤 "No tenemos tiempo para pruebas".** Escribe la respuesta de entrevista con datos: toma un error real que
metiste en un ejercicio anterior, mide cuánto tardaste en encontrarlo sin pruebas y con pruebas.
- En `NOTAS.md`: el error, los dos tiempos, y la respuesta en cinco frases.

**24 🔴 Pruebas de aprobación.** Una prueba de *approval* (snapshot) para el texto del recibo del carrito: la primera
corrida guarda el archivo esperado, las siguientes comparan y muestran la diferencia.
- Firma: `static void verify(String actual, Path approvedFile)`
- Casos: un cambio en el formato falla con un diff legible; aprobar el cambio actualiza el archivo. En un
  comentario: cuándo sirven y cuándo esconden errores.

**25 🔴 TDD de un parser.** Con TDD, un parser de cantidades con unidad (`"2 kg"`, `"500 g"`, `"1.5 kg"`) a gramos.
- Firma: `static int toGrams(String text)`
- Casos: en `NOTAS.md`, el orden de las pruebas (mínimo diez) y el refactor más grande que hiciste en verde.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Romanos con TDD estricto.** Un conversor entre números romanos y arábigos (1 a 3,999, en los dos sentidos)
hecho con TDD estricto, con un commit por cada paso rojo → verde → refactor.
- Firma: `final class Roman { static String toRoman(int n); static int fromRoman(String roman); }`
- Requisitos: la historia de commits muestra el ciclo (mensajes `rojo: …`, `verde: …`, `refactor: …`); la primera
  prueba es `toRoman(1) == "I"`; las restas (`IV`, `IX`, `XL`, `XC`, `CD`, `CM`) aparecen solo cuando una prueba las
  pide; `fromRoman` rechaza romanos mal formados (`"IIII"`, `"VX"`, `"IC"`) con mensajes claros.
- **Se verifica con:** una prueba de ida y vuelta para los 3,999 números (`fromRoman(toRoman(n)) == n`), una
  parametrizada con al menos 20 casos conocidos y otra con 10 romanos inválidos; en `NOTAS.md`, el `git log
  --oneline` del ejercicio y el paso que más te costó.

[↑ Volver al índice](#índice)
