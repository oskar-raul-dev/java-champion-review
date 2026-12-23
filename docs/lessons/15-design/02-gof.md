# 02 · `gof` — Patrones de diseño (los 23 del GoF)

<!-- toc -->
## Índice

- [02 · `gof` — Patrones de diseño (los 23 del GoF)](#02--gof--patrones-de-diseño-los-23-del-gof)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué es un patrón y qué no](#1-qué-es-un-patrón-y-qué-no)
    - [2. Creacionales: Singleton, Factory Method, Builder](#2-creacionales-singleton-factory-method-builder)
    - [3. Estructurales: Adapter, Decorator, Proxy, Composite](#3-estructurales-adapter-decorator-proxy-composite)
    - [4. De comportamiento: Strategy, Observer, Template Method](#4-de-comportamiento-strategy-observer-template-method)
    - [5. Command, State, Chain of Responsibility y Visitor](#5-command-state-chain-of-responsibility-y-visitor)
    - [6. Los 23 en el JDK](#6-los-23-en-el-jdk)
    - [7. Antipatrones y cuándo no usar un patrón](#7-antipatrones-y-cuándo-no-usar-un-patrón)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `15-design` · **Paquete:** `dev.raul.oskar.learning.java.gof` · **Lección:** 57 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#15--gof--patrones-de-diseño-los-23-del-gof) · [ejercicios](../../../15-design/src/main/java/dev/raul/oskar/learning/java/gof/Exercises.md) · [código](../../../15-design/src/main/java/dev/raul/oskar/learning/java/gof/) · [pruebas](../../../15-design/src/test/java/dev/raul/oskar/learning/java/gof/GofTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Los **nueve patrones más preguntados** (Singleton, Factory Method, Builder, Adapter, Decorator, Proxy, Strategy,
Observer y Template Method) con el problema que resuelven, cómo se ven en Java 21 y dónde están en el JDK. También
Composite, Command, State, Chain of Responsibility y Visitor frente a `sealed` + `switch`, y lo más importante en una
entrevista senior: **cuándo un patrón sobra**.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué es un patrón y qué no

Un patrón es una **solución con nombre a un problema que se repite**, con sus consecuencias. El libro de Gamma, Helm,
Johnson y Vlissides (1994, "Gang of Four") cataloga 23, escritos para C++ y Smalltalk antes de que Java tuviera
lambdas, records, `sealed` o `switch` con patrones. Varios se reducen hoy a una línea. La idea sigue (separar la
estrategia del contexto, envolver para agregar comportamiento), pero la ceremonia desaparece.

El valor del nombre es la conversación. "Esto es un decorator" dice en tres palabras qué hace la clase, cómo se
compone y qué esperar de ella. Usar un patrón para algo que no tiene el problema que resuelve es sobrediseño.

### 2. Creacionales: Singleton, Factory Method, Builder

- **Singleton** (`Creational.OrderIds`): una sola instancia. La forma recomendada es un `enum` (EJ-3): la JVM
  garantiza la instancia única, a prueba de reflexión y serialización. El problema no es el patrón sino el **estado
  global**. `anEnumSingletonSharesStateAcrossEveryCaller` no puede afirmar que el primer id es `ORD-00000001`, porque
  depende de cuántas pruebas lo usaron antes. La alternativa que se prueba bien es un objeto normal, creado una vez
  en el composition root e inyectado (`Creational.OrderIdGenerator`).
- **Factory Method** como **fábrica estática con nombre** (EJ-1, `Creational.PaymentMethod.parse`): tiene nombre,
  decide el subtipo y puede reusar instancias (`Cash.INSTANCE`). Es el patrón de `List.of`, `Optional.of`, `Path.of`
  e `Integer.valueOf`. El Factory Method original del libro (un método que las subclases sobrescriben) se ve menos.
- **Builder** (`Creational.Order.Builder`, EJ-2): para un objeto inmutable con varios opcionales, sin un constructor
  de siete parámetros ni setters. Valida las reglas entre campos al final, en `build()`
  (`theBuilderValidatesRulesBetweenFieldsAtBuildTime`: un regalo necesita nota). Si todos los campos son
  obligatorios, un **record** con constructor compacto basta.

### 3. Estructurales: Adapter, Decorator, Proxy, Composite

Los cuatro envuelven un objeto. Cambia la intención:

| Patrón | Interfaz | Intención | En la lección | En el JDK |
|---|---|---|---|---|
| **Adapter** | Otra distinta | Traducir una API a la que se espera | `BankGatewayAdapter` (centavos → pesos `double`) | `InputStreamReader`, `Arrays.asList` |
| **Decorator** | La misma | Agregar comportamiento, apilable | `PriceCalculator.then` (descuento, IVA) | `BufferedReader`, `Collections.synchronizedList` |
| **Proxy** | La misma | Controlar el acceso (caché, permisos, transacción) | `CachingCatalog` | `java.lang.reflect.Proxy`, `Collections.unmodifiableList` |
| **Composite** | La misma para hoja y grupo | Tratar un árbol como un elemento | `Bundle` de `Product` y `Bundle` | `Container` de AWT |

Con funciones, el Decorator ya no necesita una jerarquía de clases: `PriceCalculator.then` compone lambdas. El orden
importa: dos descuentos del 10 % no son uno del 20 % (`decoratorsComposeInOrder`). El Proxy de caché llama al
catálogo real una vez por SKU (`theCachingProxyCallsTheRealCatalogOncePerSku`). El `@Transactional` de la lección
`persistence` es otro proxy.

### 4. De comportamiento: Strategy, Observer, Template Method

- **Strategy** (`Behavioral.FLAT`, `PER_ITEM`, `FREE_OVER_500`): cada forma de calcular el envío es una
  `ToLongFunction<Order>`. Antes de Java 8 era una interfaz con una clase por estrategia; hoy es una lambda, y una
  estrategia nueva se escribe en línea (`strategiesAreJustFunctions`). `Comparator` es la estrategia del JDK. Merece
  clase propia cuando tiene estado, varios métodos o un nombre que debe verse en el log.
- **Observer** (`Behavioral.OrderEvents`): el pedido avisa sin conocer a quien escucha. Dos detalles que separan una
  implementación buena de una mala. Primero, `subscribe` devuelve cómo desuscribirse, para no dejar la fuga de
  listeners de la lección `memory`. Segundo, la lista es `CopyOnWriteArrayList`, para que un oyente pueda irse
  mientras se notifica. Con contrapresión, el JDK trae la Flow API [9] (`SubmissionPublisher`,
  `observerWithTheFlowApi`).
- **Template Method** (`Behavioral.Report`): el algoritmo fijo en la clase base (`render`, `final`) y los pasos en
  subclases (`CsvReport`), con un gancho opcional (`footer`). Es el patrón de `AbstractList`: implementas `get` y
  `size` y recibes `contains`, `indexOf` e `iterator` (`strategyAndTemplateMethod`). La alternativa por composición
  pasa los pasos como funciones (`Behavioral.renderWith`) y evita la herencia.

### 5. Command, State, Chain of Responsibility y Visitor

- **Command** (`Behavioral.AddItem`, `Cart`): una operación como objeto, que se puede guardar, encolar, reintentar o
  deshacer (`commandsCanBeUndone`). `Runnable` y `Callable` son comandos sin deshacer.
- **State** (`Behavioral.OrderState`): cada estado sabe a cuáles puede pasar. Una transición inválida, como cancelar
  un pedido enviado, falla en un solo lugar (`theStateMachineRejectsInvalidTransitions`), no en `if` repartidos por
  el código. Con datos propios por estado, una interfaz `sealed` de records (ejercicio 12).
- **Chain of Responsibility** (`Behavioral.firstFailure`): una lista de validadores que se detiene en el primero que
  falla (`theChainStopsAtTheFirstFailure`: el tercero no corre). Son los filtros de servlets y los `Handler` de JUL.
- **Visitor frente a `sealed` + `switch`**: el Visitor existía para agregar operaciones a una jerarquía sin tocar sus
  clases, con doble despacho (`accept`/`visit`). Con una jerarquía sellada, un `switch` exhaustivo hace el despacho, y
  una operación nueva es una función (`Behavioral.countProducts`). `aSealedSwitchReplacesTheVisitor` muestra las dos.
  El Visitor sigue teniendo sentido cuando la jerarquía es abierta o no es tuya (`FileVisitor`, `ElementVisitor`).

### 6. Los 23 en el JDK

| Grupo | Patrón → dónde vive en el JDK |
|---|---|
| Creacionales | Factory Method (`List.of`, `Calendar.getInstance`), Abstract Factory (`DocumentBuilderFactory`), Builder (`HttpClient.newBuilder`, `StringBuilder`), Prototype (`clone`), Singleton (`Runtime.getRuntime`) |
| Estructurales | Adapter (`Arrays.asList`, `InputStreamReader`), Bridge (JDBC `Driver`), Composite (AWT `Container`), Decorator (`java.io`, `Collections.synchronizedList`), Facade (`java.net.http.HttpClient`), Flyweight (caché de `Integer`, pool de `String`), Proxy (`java.lang.reflect.Proxy`) |
| De comportamiento | Chain of Responsibility (filtros de servlets, `Handler` de JUL), Command (`Runnable`), Interpreter (`Pattern`), Iterator, Mediator (`ExecutorService`), Memento (serialización), Observer (`PropertyChangeListener`, Flow), State, Strategy (`Comparator`), Template Method (`AbstractList`, `HttpServlet.service`), Visitor (`FileVisitor`) |

`GofTest.InTheJdk` prueba los más comunes: el **Flyweight** de `Integer.valueOf` (misma instancia hasta 127, otra
en 128), el **Adapter** de `Arrays.asList`, que escribe en el arreglo de abajo, la cadena **Adapter + Decorator** de
`BufferedReader(new InputStreamReader(...))`, el **Proxy** de solo lectura de `Collections.unmodifiableList` y un
proxy dinámico.

### 7. Antipatrones y cuándo no usar un patrón

- **Singleton como estado global** y **Service Locator** (`Locator.get(PaymentService.class)`): dependencias
  ocultas que no aparecen en el constructor y pruebas que se afectan entre sí.
- **God Object**: una clase que lo sabe y lo hace todo (el `OrderManager` del ⚡).
- **Anemic Domain Model**: entidades con solo getters y setters, y toda la lógica en servicios (Tell, Don't Ask de
  `solid`).
- **Herencia para reutilizar código**: el hijo queda atado a los detalles del padre (EJ-18).
- **Sobrediseño**: una `Factory` para un solo tipo, un Visitor para dos casos, una interfaz con una sola
  implementación "por si acaso". La pregunta de entrevista "¿cuándo no usarías este patrón?" vale tanto como "¿qué
  es?" (ejercicio 16).

→ [Refactoring.Guru: patrones][guru] · [Martin Fowler: *Is Design Dead?*][fowler-design]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 15-design/pom.xml exec:java -Dlesson=gof            # el recorrido de Main
./mvnw -f 15-design/pom.xml test -Dtest='GofTest'              # las pruebas de la lección
./mvnw -f 15-design/pom.xml test -Dtest='**/gof/**/*Test'      # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Creational.java`: el singleton y su alternativa inyectada, la fábrica estática y el builder.
2. `Structural.java`: los cuatro envoltorios y en qué se diferencian.
3. `Behavioral.java`: Strategy, Observer y Template Method primero; luego Command, State, Chain y Visitor.
4. `GofTest.java`: las cuatro clases `@Nested`, `InTheJdk` al final.
5. `Main.java`: un patrón de cada grupo.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Creational.java` | Singleton con `enum` y su alternativa, fábrica estática, Builder | `OrderIds`, `OrderIdGenerator`, `PaymentMethod.parse`, `Order.Builder` | `GofTest.Creational_` |
| `Structural.java` | Adapter, Decorator con funciones, Proxy de caché, Composite | `BankGatewayAdapter`, `PriceCalculator`, `CachingCatalog`, `Bundle` | `GofTest.Structural_` |
| `Behavioral.java` | Strategy, Observer, Template Method, Command, State, Chain, Visitor frente a sealed | `FLAT`, `OrderEvents`, `Report`, `Cart`, `OrderState`, `firstFailure`, `accept`, `countProducts` | `GofTest.Behavioral_` |
| — | Los patrones en el JDK | — | `GofTest.InTheJdk` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Libros**

- Gamma, Helm, Johnson y Vlissides, *Design Patterns: Elements of Reusable Object-Oriented Software* (1994): el
  catálogo original.
- Joshua Bloch, *Effective Java* (3.ª ed.): EJ-1 (fábricas estáticas), EJ-2 (Builder), EJ-3 (Singleton), EJ-18
  (composición).
- Eric Freeman y Elisabeth Robson, *Head First Design Patterns* (2.ª ed., 2020): los patrones en Java, con lambdas.

**Sitios**

- [Refactoring.Guru][guru]: cada patrón con su problema, su estructura y ejemplos en Java.
- [Martin Fowler, *Is Design Dead?*][fowler-design] (martinfowler.com): diseño evolutivo frente a patrones
  anticipados.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 19 pruebas (`GofTest`); 25 ejercicios (6 🎯, 7 🎤) y su ⚡ (parte 2 del rescate de legado de
  `solid`); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[guru]: https://refactoring.guru/design-patterns
[fowler-design]: https://martinfowler.com/articles/designDead.html
