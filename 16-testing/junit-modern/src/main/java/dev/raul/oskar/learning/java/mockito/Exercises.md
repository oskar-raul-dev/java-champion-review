# Ejercicios: dobles de prueba y Mockito por dentro

<!-- toc -->
## Índice

- [Ejercicios: dobles de prueba y Mockito por dentro](#ejercicios-dobles-de-prueba-y-mockito-por-dentro)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `mockito` · **Guía:** [`docs/lessons/16-testing/02-mockito.md`](../../../../../../../../../../../docs/lessons/16-testing/02-mockito.md) ·
> **Dónde se resuelven:** `junit-modern/src/main/java/.../mockito/practice/ExNN<Nombre>.java` y su prueba en
> `junit-modern/src/test/java/.../mockito/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 16-testing/pom.xml -pl junit-modern test -Dtest='**/mockito/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. Mockito 5.25.0 ya está en
> `junit-modern`, cargado como `-javaagent` en Surefire. El código bajo prueba es `Checkout`; agrega colaboradores
> nuevos en `practice/` cuando el ejercicio lo pida.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Mock frente a stub frente a spy?** Escribe los cinco dobles de Meszaros para un `Payments` nuevo (con reembolsos) y
la respuesta de entrevista.
- Casos: una prueba por doble que muestre para qué sirve; en `NOTAS.md`, la diferencia entre verificar estado y
  verificar interacción.

**02 🟢 Clásica frente a mockista.** La misma prueba de `Checkout` en estilo Detroit (fakes y estado final) y en estilo
Londres (mocks e interacciones), y qué se rompe en cada una al refactorizar.
- Casos: cambia el orden interno de `place` sin cambiar el resultado: cuál de las dos pruebas se rompe.

**03 🟢 Valores por defecto.** Comprueba qué devuelve un mock sin stubbing para `int`, `boolean`, `String`, `List`,
`Optional` y `Stream`.
- Casos: `0`, `false`, `null`, lista vacía, `Optional.empty()` y stream vacío (`RETURNS_DEFAULTS`).

**04 🟢 `verify` con modos.** Usa `times`, `atLeast`, `atMost`, `never` y `only` sobre `Notifier`.
- Casos: un caso que pasa y otro que falla por cada modo; el mensaje de error del que falla.

**05 🟢 🎤 ¿Por qué no se mezclan `any()` y un literal?** Reproduce `InvalidUseOfMatchersException` y explica la pila de
matchers.
- Casos: `charge(anyString(), 100)` falla; con `eq(100L)` pasa. En un comentario: qué guarda cada matcher y cuándo
  se cuenta.

**06 🟢 BDDMockito.** Reescribe tres pruebas de `MockitoTest` con `given`, `willReturn`, `willThrow` y `then(...).should()`.
- Casos: las mismas tres, en estilo BDD, pasan.

**07 🟢 Métodos `void`.** Haz que `Notifier.send` lance una excepción con `doThrow` y comprueba que `Checkout` no cobra dos
veces.
- Casos: `doThrow(...).when(notifier).send(...)`; el cargo ocurrió una sola vez.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Matchers propios.** Un `ArgumentMatcher<List<Line>>` "contiene el SKU X" y su uso con `argThat`, con un mensaje de
error legible.
- Firma: `static List<Line> containsSku(String sku)`
- Casos: el matcher en `when` y en `verify`; el mensaje de un `verify` fallido nombra el SKU.

**09 🟡 🎤 ¿Cómo mockea Mockito una clase `final` o un estático?** Compara el mock maker *subclass* con el *inline* sobre una
clase `final` y un método `static`.
- Casos: con `MockMakers.SUBCLASS`, mockear `ReceiptPrinter` falla (anota el mensaje); con inline, funciona. En
  `NOTAS.md`: subclase generada frente a retransformación con agente.

**10 🟡 Spies parciales.** Un spy sobre un `ArrayList` y otro sobre una clase propia con un método que llama a otro, y la
trampa de `when` sobre un spy.
- Casos: `when(spy.metodo())` ejecuta el real; `doReturn` no. Un método interno llamado por otro también se intercepta.

**11 🟡 `ArgumentCaptor` frente a `argThat`.** El mismo `verify` con un captor y con un matcher, y cuándo usar cada uno.
- Casos: los dos detectan un mensaje equivocado; en un comentario, cuál da mejor mensaje de error.

**12 🟡 Estrictitud.** Las tres estrictitudes (`LENIENT`, `WARN`, `STRICT_STUBS`) con un stubbing que no se usa y otro con
argumentos distintos.
- Casos: `UnnecessaryStubbingException` y `PotentialStubbingProblem` con STRICT_STUBS; `lenient()` para un caso
  concreto.

**13 🟡 🎤 Malas prácticas.** Escribe cinco pruebas que son malas a propósito (mockear lo que no es tuyo, mock que devuelve mock,
repetir la implementación, `@InjectMocks` con diez dependencias, verificar getters) y su versión corregida.
- En `NOTAS.md`: por qué cada una es mala y la respuesta de entrevista.

**14 🟡 `MockedStatic` con `Clock`.** Una clase que usa `LocalDate.now()` probada con `mockStatic`, y la versión mejor que
inyecta un `Clock` (lección `datetime`).
- Casos: las dos pruebas fijan la fecha; en un comentario, por qué la segunda no necesita Mockito.

**15 🟡 Mockito sin el agente.** Corre `SelfAttach` en una JVM hija con JDK 21 y 25, con y sin `-javaagent`, y con
`-XX:+EnableDynamicAgentLoading`.
- Casos: los avisos en cada combinación; en `NOTAS.md`, cómo configurarlo en Maven y en Gradle.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Mockito por versiones.** Corre la misma prueba con Mockito 1.10, 2.28, 3.12, 4.11 y 5.x (perfiles de Maven o JVMs hijas)
y anota qué compila y qué funciona en cada una.
- En `NOTAS.md`: la tabla versión → mock maker, clases `final`, estáticos, Java mínimo.

**17 🟠 🎤 "Explícame `when(mock.metodo())`".** Rastrea en el código de Mockito (`MockitoCore.when`, `ThreadSafeMockingProgress`)
qué ocurre desde la llamada al mock hasta `thenReturn`.
- En `NOTAS.md`: el recorrido con los nombres de las clases; una prueba que lo demuestre con `mockingDetails`.

**18 🟠 EasyMock frente a Mockito.** La misma prueba en EasyMock (`expect`, `replay`, `verify`) y en Mockito, y qué cambia en
el modelo (grabar y reproducir frente a stubear y verificar).
- Casos: las dos pruebas pasan; en un comentario, por qué el modelo de EasyMock es más estricto.

**19 🟠 Un fake en lugar de un mock.** Reemplaza todos los mocks de `Stock` de `MockitoTest` por un fake con un contrato
probado aparte (lección `architecture`: prueba de contrato).
- Casos: el fake pasa la misma prueba de contrato que tendría la implementación real.

**20 🟠 WireMock.** Prueba un cliente HTTP de pagos contra WireMock en lugar de mockear el cliente, incluyendo retrasos y
errores 500 (fija la versión en `docs/Versions.md`).
- Casos: respuesta normal, 500 con reintento y tiempo de espera vencido.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Por qué `equals` y `hashCode` no se stubean?** Explica con `equalsAndHashCodeAreNotStubbable` qué pasa de verdad (el
stubbing que cae sobre otra invocación) y qué haría falta para que funcionara.
- En `NOTAS.md`: la respuesta; una prueba que muestre el peligro en una colección con mocks como claves.

**22 🔴 PowerMock y JDK 17.** Intenta correr una prueba de PowerMock 2.0.9 en JDK 17 y documenta el error y las banderas
`--add-opens` que harían falta.
- En `NOTAS.md`: el error, por qué ocurre (encapsulamiento fuerte, lección `versions`) y la migración a Mockito inline.

**23 🔴 Mock de una clase con constructor que falla.** Mockea una clase cuyo constructor lanza excepción (con
`mock(..., withSettings().useConstructor())` y sin él) y explica Objenesis.
- Casos: sin `useConstructor`, el mock se crea sin llamar al constructor; con él, falla.

**24 🔴 Concurrencia y mocks.** Una prueba que stubea y usa un mock desde varios hilos y muestra qué es seguro y qué no (el
`ThreadLocal` de la invocación en curso).
- Casos: usar desde varios hilos es seguro; stubear desde varios hilos a la vez da errores intermitentes (anota cuáles).

**25 🔴 Un mock maker propio.** Implementa un `MockMaker` mínimo con `java.lang.reflect.Proxy` (solo interfaces) y regístralo
con `mockito-extensions/org.mockito.plugins.MockMaker`.
- Casos: un `mock(Stock.class)` con tu mock maker funciona; uno de clase falla con un mensaje claro.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Mini Mockito.** Proxies con `Proxy` y ByteBuddy, `when/thenReturn`, `verify` y matchers, para entender el
`ThreadLocal` y la pila de matchers.
- Firma: `final class MiniMockito { static <T> T mock(Class<T> type); static <T> Stubbing<T> when(T call); static <T> T verify(T mock, int times); static <T> T any(); static <T> T eq(T value); }`
- Requisitos: interfaces con `Proxy` (a partir de `Recorder`) y clases no `final` con ByteBuddy (subclase); la
  "invocación en curso" en un `ThreadLocal` que `when` consume; los matchers se apilan en otro `ThreadLocal` y se
  validan contra el número de argumentos; `verify` cambia el mock a modo verificación para la siguiente llamada;
  valores por defecto como Mockito.
- **Se verifica con:** las pruebas de `MockitoTest.TheApi` reescritas contra `MiniMockito` (las que aplican), una prueba
  de matchers mezclados que falla con un mensaje propio, y una prueba que muestra que dos hilos no se pisan la
  invocación en curso.

[↑ Volver al índice](#índice)
