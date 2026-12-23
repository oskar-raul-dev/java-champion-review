# 01 · `solid` — Principios y código limpio

<!-- toc -->
## Índice

- [01 · `solid` — Principios y código limpio](#01--solid--principios-y-código-limpio)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. El punto de partida: un `OrderService` legado](#1-el-punto-de-partida-un-orderservice-legado)
    - [2. Primero, pruebas de caracterización](#2-primero-pruebas-de-caracterización)
    - [3. SRP: una razón para cambiar](#3-srp-una-razón-para-cambiar)
    - [4. OCP: abierto o cerrado según quién agrega casos](#4-ocp-abierto-o-cerrado-según-quién-agrega-casos)
    - [5. LSP: los subtipos no pueden romper el contrato](#5-lsp-los-subtipos-no-pueden-romper-el-contrato)
    - [6. ISP: interfaces de rol](#6-isp-interfaces-de-rol)
    - [7. DIP: dependencias por constructor y composition root](#7-dip-dependencias-por-constructor-y-composition-root)
    - [8. Más allá de SOLID](#8-más-allá-de-solid)
    - [9. Code smells y refactors con nombre](#9-code-smells-y-refactors-con-nombre)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `15-design` · **Paquete:** `dev.raul.oskar.learning.java.solid` · **Lección:** 56 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#15--solid--principios-y-código-limpio) · [ejercicios](../../../15-design/src/main/java/dev/raul/oskar/learning/java/solid/Exercises.md) · [código](../../../15-design/src/main/java/dev/raul/oskar/learning/java/solid/) · [pruebas](../../../15-design/src/test/java/dev/raul/oskar/learning/java/solid/SolidTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Los cinco principios aplicados a lo que se pregunta en una entrevista senior: la **revisión de un `OrderService`**.
Primero se fija el comportamiento del código legado con pruebas de caracterización, luego se refactoriza principio
por principio, y las mismas pruebas confirman que no cambió nada (salvo un error, corregido a propósito y
documentado). También: LSP en el propio JDK, OCP con tipos sellados y cuándo SOLID sobra.

[↑ Volver al índice](#índice)

## Teoría

### 1. El punto de partida: un `OrderService` legado

`LegacyOrderService.place` valida, calcula el precio con un `if/else` por tipo de cliente, aplica una promoción de los
martes con `LocalDate.now()`, suma el envío, guarda en un mapa estático, "manda un correo" a otra lista estática e
imprime un log. Funciona, y viola los cinco principios:

| Principio | Síntoma en el legado | Cambio que lo hace doler |
|---|---|---|
| SRP | Valida, calcula, guarda, notifica y registra | Cambiar el texto del correo obliga a tocar el cálculo de precios |
| OCP | `if (customerType.equals("VIP")) … else if …` | Un tipo de cliente nuevo edita el método central |
| LSP | Estado compartido (`ORDERS`) que cualquiera modifica | Nadie puede suponer qué hay en el mapa |
| ISP | Para calcular un total hay que crear el servicio entero | Una prueba de precios necesita "base" y "correo" |
| DIP | Crea sus dependencias: `LocalDate.now()`, mapas estáticos, `System.out` | No se puede probar un martes sin esperar al martes |

Además tiene un **error**: el 5 % de los martes se aplica también a los empleados, que ya tienen el 30 %.

### 2. Primero, pruebas de caracterización

Antes de tocar código legado, se fija lo que hace **hoy**: no lo que debería hacer, sino lo que hace, incluido el
error. Así lo plantea Michael Feathers en *Working Effectively with Legacy Code*. `SolidTest.Characterization` lo hace
en tres pasos:

1. **Seams**: los únicos cambios previos son dos métodos `protected`, `today()` y `log()`, que una subclase de prueba
   (`LegacyAt`) sobrescribe para fijar la fecha y callar el log (*subclass and override method*). No cambian el
   comportamiento.
2. **Fijar el comportamiento**: `theLegacyTotalsAsTheyAreToday` es una tabla de casos, el error incluido (empleado en
   martes: 498 pesos). El estado estático obliga a limpiar entre pruebas (`LegacyOrderService.reset`), otro síntoma.
3. **Comparar**: `theRefactorMatchesTheLegacyOutsideTheKnownBug` corre los mismos casos contra el legado y contra el
   refactor, y exige los mismos totales y los mismos correos. El caso del error se excluye y tiene su propia prueba
   con el comportamiento corregido.

Corregir el error es una **decisión de negocio**, no un efecto del refactor: se hace después, a la vista y con su
prueba.

→ [Michael Feathers: *Working Effectively with Legacy Code*][feathers]

### 3. SRP: una razón para cambiar

SRP no es "una clase hace una sola cosa", sino "**un solo actor** pide sus cambios" (Robert Martin). En el refactor:
`OrderPlacement.OrderRequest` valida (el record rechaza datos inválidos en su constructor compacto), `Pricing` calcula,
`OrderPlacement.OrderRepository` guarda, `OrderPlacement.Notifier` avisa, y `OrderPlacement` solo orquesta. Cambiar el
correo ya no toca los precios.

### 4. OCP: abierto o cerrado según quién agrega casos

`Pricing` es una interfaz **sellada** con un record por tipo de cliente (`Pricing.Regular`, `Pricing.Vip`,
`Pricing.Employee`), cada uno con su regla. Agregar un tipo es agregar un record. Además, cada `switch` exhaustivo
sobre `Pricing` (como `Pricing.label`) deja de compilar hasta que lo maneja: el compilador encuentra lo que habría
que editar (`aSealedHierarchyMakesTheSwitchExhaustive`).

Quién agrega casos decide la forma. Si los agrega el propio equipo, `sealed` con `switch` exhaustivo. Si los agrega un
tercero (plugins), una interfaz abierta con polimorfismo y `ServiceLoader` (ejercicio 21). Es el ***expression
problem***: con tipos sellados es fácil agregar operaciones; con polimorfismo, agregar tipos.

### 5. LSP: los subtipos no pueden romper el contrato

Un subtipo debe poder usarse donde se espera el padre sin que el cliente lo note: **no puede pedir más ni prometer
menos**. El ejemplo clásico es `Shapes`. Un `MutableSquare` que extiende `MutableRectangle` tiene que cambiar los dos
lados en cada setter, y el cliente que estira un rectángulo a 5 × 4 recibe área 16 en lugar de 20
(`aMutableSquareBreaksTheRectangleContract`). La solución moderna es la **inmutabilidad**. Con los records
`Shapes.Rectangle` y `Shapes.Square` no hay setters ni contrato que romper; "cambiar el ancho" de un cuadrado
devuelve un `Rectangle`, y el tipo lo dice.

El JDK tiene sus propias violaciones (`theJdkItselfHasSubtypesThatBreakTheirParent`):

- `List.of(...).add(...)` lanza `UnsupportedOperationException`: la interfaz `List` promete `add`.
- `Stack extends Vector`: una pila que deja insertar en medio (`insertElementAt`).
- `java.sql.Timestamp extends Date`: `date.equals(timestamp)` es `true` y `timestamp.equals(date)` es `false`. El
  `equals` deja de ser simétrico (EJ-10).

### 6. ISP: interfaces de rol

Una interfaz "gorda" (`Warehouse.FatWarehouse`: reservar, enviar y reportar) obliga a quien solo reserva a depender de
todo. También obliga a cada doble de prueba a implementar métodos que no usa, con `throw new
UnsupportedOperationException()`, un olor que avisa. Las **interfaces de rol** (`Warehouse.StockReservation`,
`Warehouse.Shipping`, `Warehouse.Reporting`) dejan que cada cliente pida solo la suya. Una implementación real puede
cumplir las tres, y en una prueba basta una lambda (`aClientOfARoleInterfaceNeedsOnlyThatRole`).

### 7. DIP: dependencias por constructor y composition root

Los módulos de alto nivel (el caso de uso) no dependen de los de bajo nivel (la base, el correo); ambos dependen de
abstracciones. `OrderPlacement` recibe por constructor un `OrderRepository`, un `Notifier` y un **`Clock`**. Por eso
`theRefactoredServiceIsTestedWithFakesAndAFixedClock` prueba un martes sin esperar al martes, con dobles en memoria y
sin estado global.

`ShopWiring` es el **composition root**: el único lugar que conoce las implementaciones concretas y las conecta, a
mano. Es lo que hace un contenedor de inyección (Spring, Guice, Dagger) al arrancar. Inversión de dependencias (el
principio), inyección de dependencias (la técnica: pasarlas desde afuera) y contenedor de IoC (la herramienta) son
tres cosas distintas.

### 8. Más allá de SOLID

- **Ley de Demeter y Tell, Don't Ask** (`Demeter`): `order.customer().address().country()` acopla a quien llama con
  tres clases. `order.shipsTo("MX")` lo acopla con una, y la pregunta vive donde están los datos (el *experto en
  información* de GRASP).
- **GRASP**: experto en información, creador (quien contiene o agrega crea: `ShopOrder.addLine` en `persistence`),
  bajo acoplamiento, alta cohesión.
- **Composición frente a herencia** (EJ-18): heredar de una clase concreta para reusar código ata al hijo a sus
  detalles de implementación (ejercicio 13).
- **DRY, KISS, YAGNI**: DRY es sobre **conocimiento** duplicado, no sobre texto parecido. Unificar dos validaciones
  que solo se parecen hoy crea acoplamiento (ejercicio 15).

### 9. Code smells y refactors con nombre

El catálogo de *Refactoring* (Fowler, 2.ª edición) da nombre a cada olor y a cada cambio. Usarlos en una revisión
hace la conversación precisa. Los del refactor de esta lección:

| Smell | Refactor |
|---|---|
| Método largo con secciones comentadas (`// validación`, `// precios`…) | *Extract Function*, *Extract Class* |
| Condicional por tipo (`if customerType.equals(...)`) | *Replace Conditional with Polymorphism* (aquí, con sealed) |
| Obsesión por primitivos (`String customerType`) | *Replace Primitive with Object* (`Pricing`, records) |
| Lista larga de parámetros | *Introduce Parameter Object* (`OrderRequest`) |
| Datos globales mutables (`ORDERS`) | *Encapsulate Variable*, inyectar un repositorio |

→ [Refactoring, catálogo en línea][refactoring]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 15-design/pom.xml exec:java -Dlesson=solid           # el recorrido de Main
./mvnw -f 15-design/pom.xml test -Dtest='SolidTest'             # las pruebas de la lección
./mvnw -f 15-design/pom.xml test -Dtest='**/solid/**/*Test'     # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `LegacyOrderService.java`: léelo buscando las cinco violaciones antes de seguir.
2. `SolidTest.Characterization`: cómo se fija el comportamiento, error incluido.
3. `Pricing.java`, `OrderPlacement.java` y `ShopWiring.java`: el refactor.
4. `Shapes.java`, `Warehouse.java` y `Demeter.java`: LSP, ISP y Demeter por separado.
5. El resto de `SolidTest.java`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `LegacyOrderService.java` | El legado que viola los cinco principios, con dos seams | `place`, `today`, `log`, `reset` | `SolidTest.Characterization` |
| `Pricing.java` | OCP con sealed, expression problem | `Regular`, `Vip`, `Employee`, `total`, `of`, `label` | `SolidTest.OpenClosed` |
| `OrderPlacement.java` | SRP y DIP: orquestación con dependencias por constructor | `OrderRequest`, `OrderRepository`, `Notifier`, `place` | `SolidTest.SingleResponsibilityAndDependencyInversion` |
| `ShopWiring.java` | Composition root y dobles en memoria | `InMemoryOrders`, `RecordingNotifier`, `production` | `SolidTest.Characterization` |
| `Shapes.java` | LSP: cuadrado mutable frente a records | `MutableRectangle`, `MutableSquare`, `stretch`, `Rectangle`, `Square` | `SolidTest.LiskovSubstitution` |
| `Warehouse.java` | ISP: interfaz gorda frente a interfaces de rol | `FatWarehouse`, `StockReservation`, `InMemoryWarehouse`, `reserveAll` | `SolidTest.InterfaceSegregationAndDemeter` |
| `Demeter.java` | Ley de Demeter y Tell, Don't Ask | `Order.shipsTo`, `totalShippedToAsking`, `totalShippedToTelling` | `SolidTest.InterfaceSegregationAndDemeter` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Libros**

- Robert C. Martin, *Clean Architecture* (2017): los cinco principios con la definición de SRP por actores.
- Michael Feathers, [*Working Effectively with Legacy Code*][feathers] (2004): seams, caracterización, sprout y wrap.
- Martin Fowler, [*Refactoring*][refactoring] (2.ª ed., 2018): el catálogo de smells y refactors.
- Joshua Bloch, *Effective Java* (3.ª ed.): EJ-10 (`equals`), EJ-17 (inmutabilidad), EJ-18 (composición).

**Artículos**

- [Barbara Liskov y Jeannette Wing, *A Behavioral Notion of Subtyping*][liskov] (1994): la definición formal de LSP.
- [Martin Fowler, *Tell Don't Ask*][tda] (martinfowler.com).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 23 pruebas (`SolidTest`); 25 ejercicios (6 🎯, 7 🎤) y su ⚡ (parte 1 del rescate de legado; la
  parte 2 es el ⚡ de `gof`); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[feathers]: https://www.oreilly.com/library/view/working-effectively-with/0131177052/
[refactoring]: https://refactoring.com/catalog/
[liskov]: https://dl.acm.org/doi/10.1145/197320.197383
[tda]: https://martinfowler.com/bliki/TellDontAsk.html
