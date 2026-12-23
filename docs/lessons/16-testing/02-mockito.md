# 02 · `mockito` — Dobles de prueba y Mockito por dentro

<!-- toc -->
## Índice

- [02 · `mockito` — Dobles de prueba y Mockito por dentro](#02--mockito--dobles-de-prueba-y-mockito-por-dentro)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Los cinco dobles de Meszaros](#1-los-cinco-dobles-de-meszaros)
    - [2. La API en una página](#2-la-api-en-una-página)
    - [3. Por dentro: el `ThreadLocal` y la pila de matchers](#3-por-dentro-el-threadlocal-y-la-pila-de-matchers)
    - [4. Mock makers: subclase e inline](#4-mock-makers-subclase-e-inline)
    - [5. Mockito por versiones y el agente en JDK 21](#5-mockito-por-versiones-y-el-agente-en-jdk-21)
    - [6. Malas prácticas y el resto del ecosistema](#6-malas-prácticas-y-el-resto-del-ecosistema)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `16-testing` · **Paquete:** `dev.raul.oskar.learning.java.mockito` (módulo `junit-modern`) · **Lección:** 61 de 79
**Enlaces:** [temario](../../Temario.md#16--mockito--dobles-de-prueba-y-mockito-por-dentro) · [ejercicios](../../../16-testing/junit-modern/src/main/java/dev/raul/oskar/learning/java/mockito/Exercises.md) · [código](../../../16-testing/junit-modern/src/main/java/dev/raul/oskar/learning/java/mockito/) · [pruebas](../../../16-testing/junit-modern/src/test/java/dev/raul/oskar/learning/java/mockito/MockitoTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué es cada doble de prueba y cuándo usarlo, la API de Mockito 5 completa y cómo funciona por dentro: por qué
`when(mock.metodo())` puede funcionar, por qué no se mezclan matchers con valores, cómo mockea clases `final`,
estáticos y constructores, y cómo cargarlo como agente para que JDK 21 no avise. Con un `Checkout` de tres
colaboradores y 21 pruebas.

[↑ Volver al índice](#índice)

## Teoría

### 1. Los cinco dobles de Meszaros

`Doubles` los escribe a mano, sin librerías:

| Doble | Qué hace | En la lección |
|---|---|---|
| **Dummy** | Se pasa porque la firma lo pide; nunca se usa | `DummyNotifier` (lanza si lo tocan) |
| **Stub** | Respuestas fijas para empujar al código por un camino | `StubPayments` |
| **Spy** | Un stub que anota cómo lo llamaron | `SpyNotifier` |
| **Mock** | Trae las expectativas y las verifica | `MockPayments.verify` |
| **Fake** | Una implementación que funciona, más simple que la real | `FakeStock` (un mapa) |

Hay dos maneras de verificar: por **estado** (el fake quedó con 3 unidades, `stubSpyAndFakeVerifyByState`) o por
**interacción** (el mock recibió el cargo correcto, `aMockVerifiesItsOwnExpectationsAndADummyMustNotBeUsed`). Son
también las dos escuelas: la **clásica** (Detroit) prefiere objetos reales y fakes, y la **mockista** (Londres) mockea
cada colaborador. Las pruebas de interacción se rompen más al refactorizar (ejercicio 2).

→ [Martin Fowler: *Mocks Aren't Stubs*][fowler]

### 2. La API en una página

- `mock`, `when(...).thenReturn`, `verify` con `times`, `never`, `inOrder` y `verifyNoMoreInteractions`
  (`whenThenReturnAndVerify`, `interactionsAreVerifiedInOrderAndNothingElseHappened`,
  `withoutStockNothingIsChargedNorReserved`). Sin stubbing, un mock devuelve `0`, `false`, `null` o colecciones
  vacías.
- `thenAnswer` calcula la respuesta con los argumentos; `thenThrow(...).thenReturn(...)` encadena respuestas, y la
  última se repite (`consecutiveAnswersAndExceptions`).
- `ArgumentCaptor` captura lo que se pasó (`anArgumentCaptorGrabsWhatWasPassed`).
- **Spies**: `when(spy.get(0))` **llama al método real** antes de stubearlo; con un spy se usa
  `doReturn(...).when(spy).get(0)` (`onASpyWhenCallsTheRealMethodSoUseDoReturn`). `doThrow` y `doNothing` sirven para
  métodos `void`.
- **BDDMockito**: la misma API con nombres de *given/when/then* (`bddMockitoIsTheSameApiWithGivenWhenThenNames`).
- `RETURNS_DEEP_STUBS`: mocks que devuelven mocks (`deepStubsReturnMocksFromMocks`). Si una prueba los necesita, el
  diseño viola la ley de Demeter.
- `@Mock`, `@InjectMocks` y `@Captor` con `MockitoExtension` (`theExtensionCreatesAndInjectsTheMocks`). La extensión
  activa los **strict stubs**: un stubbing que no se usa hace fallar la prueba con `UnnecessaryStubbingException`
  (`strictStubsFailOnUnusedStubbing`).

### 3. Por dentro: el `ThreadLocal` y la pila de matchers

`when(stock.available("CAF-0001"))` parece imposible: `when` recibe un `int`. Funciona así:

1. Llamar a `stock.available(...)` sobre un mock **registra la invocación** como "la última" en un `ThreadLocal`
   (`ThreadSafeMockingProgress`) y devuelve `0`.
2. `when(0)` ignora su argumento, toma la última invocación del `ThreadLocal` y devuelve un objeto para stubearla.

Las consecuencias se ven en las pruebas:

- En un hilo nuevo no hay invocación previa, y `when` falla con `MissingMethodInvocationException`
  (`whenNeedsACallOnAMockInFlight`).
- `hashCode()` no se intercepta, así que `when(stock.hashCode())` toma **otra** invocación que quedó en el
  `ThreadLocal` y la stubea en silencio (`equalsAndHashCodeAreNotStubbable`, ejercicio 21).

Los **matchers** (`any()`, `eq()`) también se guardan en una pila en el `ThreadLocal` y devuelven `null` o `0`. Al
llegar la invocación, Mockito cuenta los matchers: si hay menos que argumentos, no puede saber cuál corresponde a cuál,
y lanza `InvalidUseOfMatchersException: 2 matchers expected, 1 recorded` (`matchersAndRawValuesCannotBeMixed`). Por eso
es todo con matchers o todo con valores.

### 4. Mock makers: subclase e inline

- **Subclase** (`MockMakers.SUBCLASS`, el de Mockito 1 a 4): ByteBuddy genera una subclase (`...$MockitoMock$...`)
  que sobrescribe cada método. No puede con clases `final`, métodos `final` ni `static`.
- **Inline** (el predeterminado desde Mockito 5): un agente **retransforma la clase original** e inserta un gancho en
  cada método. El mock de una clase `final` es de la misma clase
  (`finalClassesAreMockedInPlaceByTheInlineMockMaker`). Así funcionan `MockedStatic`
  (`mockedStaticReplacesAStaticMethodInsideTheBlock`) y `MockedConstruction`, que intercepta el `new`
  (`mockedConstructionInterceptsNew`). Los dos valen solo dentro del bloque `try`.

Necesitar `MockedStatic` o `MockedConstruction` es una señal de diseño: casi siempre es mejor inyectar la dependencia
(un `Clock`, una fábrica).

### 5. Mockito por versiones y el agente en JDK 21

| Versión | Año | Qué trajo |
|---|---|---|
| 1.x | 2008 | CGLIB, `when/thenReturn`, `verify` |
| 2.x | 2016 | ByteBuddy, lambdas en answers y matchers, strict stubs, inline opcional |
| 3.x | 2019 | Java 8 mínimo, `MockedStatic` (3.4) y `MockedConstruction` (3.5) |
| 4.x | 2021 | Limpieza de APIs deprecadas |
| **5.x** | 2023 | **Inline por defecto**, Java 11 mínimo |

El mock maker inline necesita un agente. Si Mockito se adjunta solo en tiempo de ejecución, JDK 21 avisa "A Java agent
has been loaded dynamically" (JEP 451), y Mockito avisa "self-attaching"
(`selfAttachingWarnsOnJdk21UnlessMockitoIsAJavaagent`). En una JDK futura dejará de funcionar sin
`-XX:+EnableDynamicAgentLoading`. La solución es declararlo como agente al arrancar. El `pom.xml` de `junit-modern` lo
hace con la goal `properties` de `maven-dependency-plugin` y
`<argLine>-javaagent:${org.mockito:mockito-core:jar}</argLine>` en Surefire, más `-Xshare:off` para callar el aviso
de CDS que provoca el agente.

→ [Mockito: configuración del agente en JDK 21+][mockito-agent]

### 6. Malas prácticas y el resto del ecosistema

- **Malas prácticas**: mockear lo que no es tuyo (mejor un adaptador propio y una prueba de integración), mocks que
  devuelven mocks, pruebas que solo repiten la implementación, `@InjectMocks` que esconde diez dependencias y spies
  parciales (ejercicio 13).
- **Otras herramientas**: EasyMock (5.x, activo, modelo grabar y reproducir); **PowerMock** (sin releases desde 2020,
  no funciona bien con Java 9+, ejercicio 22); JMockit (inactivo); fakes a mano; WireMock para HTTP (ejercicio 20);
  Testcontainers en lugar de mockear la base (lección `testingtools`).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 16-testing/pom.xml -pl junit-modern exec:java -Dlesson=mockito       # dobles a mano y el proxy
./mvnw -f 16-testing/pom.xml -pl junit-modern test -Dtest='MockitoTest'          # las pruebas de la lección
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Checkout.java`, `TaxRules.java` y `ReceiptPrinter.java`: el código bajo prueba.
2. `Doubles.java` y `Recorder.java`: los dobles a mano y el proxy.
3. `MockitoTest`: `HandWrittenDoubles`, `TheApi`, `Annotations`, `Misuse` e `Inline`, en ese orden.
4. El `pom.xml` de `junit-modern`: el agente en Surefire.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Checkout.java` | El código bajo prueba y sus puertos | `place`, `Stock`, `Payments`, `Notifier` | todas |
| `TaxRules.java`, `ReceiptPrinter.java` | Un estático y un `new` interno | `taxFor`, `print` | `MockitoTest.Inline` |
| `Doubles.java` | Dummy, stub, spy, mock y fake a mano | `DummyNotifier`, `StubPayments`, `SpyNotifier`, `MockPayments`, `FakeStock` | `MockitoTest.HandWrittenDoubles` |
| `Recorder.java` | Un `Proxy` que intercepta y anota | `recording`, `Call` | `aJdkProxyIsTheFirstBrickOfAMockingLibrary` |
| `SelfAttach.java` (pruebas) | Mockito sin agente en una JVM hija | `main` | `selfAttachingWarnsOnJdk21UnlessMockitoIsAJavaagent` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Javadoc de `Mockito`][mockito-javadoc] (javadoc.io): la documentación completa está en la clase.
- [Configuración del agente en JDK 21+][mockito-agent] (javadoc.io, sección 0.3 de `Mockito`).

**Artículos**

- [Martin Fowler, *Mocks Aren't Stubs*][fowler] (martinfowler.com).

**Libros**

- Gerard Meszaros, *xUnit Test Patterns* (2007): la taxonomía de dobles.
- Steve Freeman y Nat Pryce, *Growing Object-Oriented Software, Guided by Tests* (2009): la escuela mockista.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 21 pruebas (`MockitoTest`); Mockito 5.25.0 como agente en Surefire; 25 ejercicios (6 🎤) y su ⚡
  (mini Mockito); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[fowler]: https://martinfowler.com/articles/mocksArentStubs.html
[mockito-javadoc]: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html
[mockito-agent]: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
