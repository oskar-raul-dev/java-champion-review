# Ejercicios: el resto de la caja de herramientas

<!-- toc -->
## Índice

- [Ejercicios: el resto de la caja de herramientas](#ejercicios-el-resto-de-la-caja-de-herramientas)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `testingtools` · **Guía:** [`docs/lessons/16-testing/03-testingtools.md`](../../../../../../../../../../../docs/lessons/16-testing/03-testingtools.md) ·
> **Dónde se resuelven:** `junit-modern/src/main/java/.../testingtools/practice/ExNN<Nombre>.java` y su prueba en
> `junit-modern/src/test/java/.../testingtools/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 16-testing/pom.xml -pl junit-modern test -Dtest='**/testingtools/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. Ya están en `junit-modern`:
> jqwik, Awaitility, ArchUnit, WireMock, Testcontainers (PostgreSQL) y H2. Las pruebas con Testcontainers necesitan
> Docker y se saltan sin él (`disabledWithoutDocker`). Una herramienta nueva (REST Assured, Pact, jcstress) se fija en
> `docs/Versions.md` al usarla.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Pirámide o trofeo?** Clasifica las pruebas de `16-testing` en unitarias, de integración y de punta a punta, y
compáralas con la pirámide de Cohn y el trofeo de Dodds.
- En `NOTAS.md`: la tabla y la respuesta de entrevista (qué proporción y por qué depende del sistema).

**02 🟢 Soft assertions.** Reescribe una prueba con cinco `assertThat` seguidos como `SoftAssertions` y compara el reporte
cuando fallan tres.
- Casos: el reporte duro muestra una falla; el suave, las tres.

**03 🟢 Una aserción propia.** Un `OrderAssert extends AbstractAssert<OrderAssert, Order>` con `hasCustomer`,
`hasTotal` y `containsSku`, con mensajes legibles.
- Casos: las aserciones pasan y fallan con el mensaje esperado.

**04 🟢 Hamcrest y Truth.** La misma prueba con AssertJ, Hamcrest (`assertThat(x, is(...))`) y Truth, y sus mensajes de
error.
- En `NOTAS.md`: los tres mensajes de una misma falla; cuál es más legible.

**05 🟢 🎤 ¿Por qué no `Thread.sleep` en una prueba?** Reescribe una prueba con `sleep` usando Awaitility y mide el tiempo de
las dos.
- Casos: la de Awaitility tarda lo que tarda la condición; en `NOTAS.md`, la respuesta (lenta cuando sobra, *flaky*
  cuando falta).

**06 🟢 Test data builder.** Un `OrderBuilder` con valores por defecto válidos y métodos `with...`, y un *object mother*
(`Orders.vipWithTwoLines()`).
- Casos: cada prueba fija solo lo que le importa; en un comentario, cuándo conviene cada patrón.

**07 🟢 Nombres que documentan.** Renombra diez pruebas del curso para que se lean como especificación y agrúpalas con
`@Nested` y `@DisplayName`.
- Casos: el reporte de Surefire se lee como una lista de reglas.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Propiedades de `Money`.** Tres propiedades con jqwik para el `Money` de `unittesting` (suma conmutativa, asociativa y
neutro).
- Casos: las tres pasan; una propiedad mal escrita a propósito muestra el contraejemplo reducido (*shrinking*).

**09 🟡 🎤 Property-based testing.** Escribe una propiedad que falle para `Split.naive` y analiza el contraejemplo mínimo que
reporta jqwik.
- Casos: el contraejemplo reducido (anótalo); en `NOTAS.md`, qué es el *shrinking* y cuándo conviene una propiedad
  frente a un ejemplo.

**10 🟡 Generadores propios.** Un `@Provide Arbitrary<Order>` que genere pedidos válidos (SKU con formato, cantidades
positivas) y una propiedad sobre el total.
- Casos: ningún pedido generado es inválido; la propiedad pasa con 1,000 pedidos.

**11 🟡 WireMock con plantillas.** Respuestas que dependen de la petición (`{{request.path.[2]}}`) y verificación de
cabeceras enviadas.
- Casos: la respuesta repite la moneda pedida; el cliente manda `Accept: text/plain`.

**12 🟡 Testcontainers reutilizable.** Un contenedor de PostgreSQL compartido por varias clases de prueba (patrón singleton)
con migraciones al arrancar.
- Casos: dos clases usan el mismo contenedor (mismo puerto); en un comentario, el costo de arrancarlo por clase.

**13 🟡 🎤 ¿H2 o Testcontainers?** Encuentra tres diferencias más entre H2 (incluso en `MODE=PostgreSQL`) y PostgreSQL real que
rompan código de producción.
- Casos: una prueba por diferencia, en las dos bases. En `NOTAS.md`: la respuesta de entrevista.

**14 🟡 ArchUnit en capas.** Reglas de capas (`layeredArchitecture()`) para la lección `architecture` copiada a `practice/`.
- Casos: las reglas pasan; una dependencia plantada del dominio al adaptador falla con un mensaje claro.

**15 🟡 Pruebas *flaky*.** Escribe tres pruebas intermitentes a propósito (orden de un `HashSet`, tiempo, hilos) y arréglalas.
- Casos: con `@RepeatedTest(100)`, las rotas fallan alguna vez y las arregladas nunca. En `NOTAS.md`: cómo se
  detectan y aíslan en CI.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Pruebas de caracterización.** Fija el comportamiento de un método legado sin documentación (el `OrderService` de
`solid`) con pruebas de *approval*: la salida actual se guarda y se compara.
- Casos: un cambio de comportamiento rompe la prueba; un refactor que lo preserva, no.

**17 🟠 🎤 Pruebas de contrato.** Un contrato consumidor-proveedor para el cliente de tipos de cambio con Pact (o uno escrito a
mano en JSON) verificado contra los dos lados.
- En `NOTAS.md`: qué resuelve (los mocks de los dos lados que se desincronizan) y la respuesta de entrevista.

**18 🟠 REST Assured.** Prueba el adaptador HTTP de la lección `architecture` con REST Assured (fija la versión).
- Casos: 201 con el cuerpo esperado, 422 con el mensaje de dominio, 405 con otro método.

**19 🟠 Testcontainers con un contenedor propio.** Un `GenericContainer` con una imagen hecha por un `Dockerfile` (el servidor
de `sockets`) y una prueba de punta a punta.
- Casos: el contenedor arranca, espera el puerto y responde al cliente.

**20 🟠 Concurrencia con jcstress.** Una prueba de jcstress (lección `jmm`) para un contador sin sincronizar y otra para el
`AtomicLong`.
- Casos: el reporte muestra resultados `ACCEPTABLE_INTERESTING` en el primero y ninguno en el segundo.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 TDD en vivo.** Resuelve con TDD estricto (rojo, verde, refactor) un problema nuevo (tarifas de envío por zona y peso)
y guarda cada paso como un commit.
- En `NOTAS.md`: la secuencia de pruebas, las decisiones de diseño que salieron de ellas y la respuesta de entrevista.

**22 🔴 Kafka con Testcontainers.** Un productor y un consumidor de eventos de pedidos contra Kafka en un contenedor, con
Awaitility para esperar el mensaje.
- Casos: el mensaje llega; un consumidor reiniciado retoma desde el offset confirmado.

**23 🔴 Mutación sin herramienta.** Introduce a mano diez mutantes en `Split` y mide cuántos matan las propiedades y cuántos
las pruebas de ejemplo (la lección `pitest` lo automatiza).
- En `NOTAS.md`: la tabla de mutantes; qué estilo de prueba mató más.

**24 🔴 Pruebas de rendimiento.** Una carga con Gatling (o un generador propio como el de `sockets`) contra el adaptador HTTP,
con aserciones sobre el percentil 99.
- Casos: la prueba falla si el p99 pasa de un umbral; en `NOTAS.md`, por qué no se corre en cada build.

**25 🔴 Snapshot de un reporte.** Pruebas de snapshot para un reporte de texto (el de `Migration.matrix` o uno propio) que se
regeneran con una bandera.
- Casos: el snapshot falla con un diff legible; con `-Dsnapshots.update=true` se reescribe.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Suite completa del `OrderService`.** Propiedades con jqwik, integración con Testcontainers (PostgreSQL), HTTP
simulado con WireMock, asincronía con Awaitility y reglas de capas con ArchUnit.
- Requisitos: un `OrderService` que calcula el total (con descuentos), lo guarda en PostgreSQL, convierte la moneda con
  un servicio HTTP y manda un correo en segundo plano; pruebas unitarias con builders, propiedades para el cálculo,
  repositorio contra PostgreSQL real, cliente HTTP contra WireMock (normal, lento, 500), correo con Awaitility y
  reglas de ArchUnit de capas.
- **Se verifica con:** la suite completa en verde con Docker (y las de integración saltadas sin él), menos de 30
  segundos de corrida, cero `Thread.sleep` y un `NOTAS.md` con la pirámide resultante (cuántas pruebas de cada tipo y
  cuánto tarda cada grupo).

[↑ Volver al índice](#índice)
