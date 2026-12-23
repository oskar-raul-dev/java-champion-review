# 04 · `architecture` — Arquitectura dentro de un proceso Java

<!-- toc -->
## Índice

- [04 · `architecture` — Arquitectura dentro de un proceso Java](#04--architecture--arquitectura-dentro-de-un-proceso-java)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Capas y hexagonal](#1-capas-y-hexagonal)
    - [2. La regla de dependencias](#2-la-regla-de-dependencias)
    - [3. DDD táctico](#3-ddd-táctico)
    - [4. Puertos y adaptadores en el código](#4-puertos-y-adaptadores-en-el-código)
    - [5. Event sourcing y CQRS](#5-event-sourcing-y-cqrs)
    - [6. Otros estilos dentro del proceso](#6-otros-estilos-dentro-del-proceso)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `15-design` · **Paquete:** `dev.raul.oskar.learning.java.architecture` · **Lección:** 59 de 79
**Enlaces:** [temario](../../Temario.md#15--architecture--arquitectura-dentro-de-un-proceso-java) · [ejercicios](../../../15-design/src/main/java/dev/raul/oskar/learning/java/architecture/Exercises.md) · [código](../../../15-design/src/main/java/dev/raul/oskar/learning/java/architecture/) · [pruebas](../../../15-design/src/test/java/dev/raul/oskar/learning/java/architecture/ArchitectureTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo organizar un sistema dentro de un proceso Java sin framework: capas frente a hexagonal (puertos y adaptadores),
la regla de dependencias que comparten hexagonal, Clean y Onion, el DDD táctico (agregados, value objects, eventos,
repositorios) y una mirada a event sourcing y CQRS. Con un dominio de pedidos y cuatro adaptadores: memoria, JDBC,
HTTP y CLI.

[↑ Volver al índice](#índice)

## Teoría

### 1. Capas y hexagonal

En la arquitectura **en capas** clásica (presentación → negocio → datos), el negocio depende de la capa de datos: el
servicio llama al DAO concreto. En la **hexagonal** (Alistair Cockburn, 2005), el **dominio** está en el centro y
define **puertos** (interfaces) para lo que necesita (`OrderRepository`, `Catalog`). Los **adaptadores** los
implementan desde afuera (`InMemoryOrders`, `JdbcOrders`). Del otro lado, los adaptadores de entrada (`HttpAdapter`,
`CliAdapter`) llaman al **caso de uso** (`PlaceOrder`). Clean Architecture y Onion son variantes con otros nombres y
más círculos.

→ [Alistair Cockburn: *Hexagonal Architecture*][hexagonal]

### 2. La regla de dependencias

Lo que tienen en común hexagonal, Clean y Onion: **las dependencias apuntan hacia el dominio**. El dominio no importa
nada de los adaptadores, ni de JDBC, ni de HTTP. `DependencyRules` lo comprueba leyendo los `import` de cada capa
(`theDomainDependsOnNothingButTheJdk`, `theApplicationKnowsTheDomainButNoAdapter`). ArchUnit lo hace mejor, con reglas
de capas y de ciclos (ejercicio 25 y el ⚡), y JPMS puede hacerlo cumplir al compilar (ejercicio 11). La consecuencia
práctica: el dominio se prueba sin base ni servidor, y cambiar de base o de framework web no toca las reglas.

### 3. DDD táctico

| Bloque | Qué es | En la lección |
|---|---|---|
| **Entity** | Tiene identidad que dura en el tiempo | `Order` con `OrderId` |
| **Value Object** | Sin identidad, inmutable, igual por contenido | `OrderLine`, `OrderId` (records) |
| **Aggregate** | Grupo con una raíz que protege las invariantes | `Order`: nadie toca las líneas desde afuera |
| **Domain Event** | Un hecho del dominio, en pasado | `DomainEvent.OrderPlaced` |
| **Repository** | Una "colección" de agregados, como puerto | `OrderRepository` |
| **Domain Service** | Una regla que no es de una sola entidad | ejercicio 9 |
| **Specification** | Un criterio combinable | ejercicio 8 |

`Order` rechaza confirmarse sin líneas y modificarse después de confirmado (`itProtectsItsInvariants`). Al
confirmarse deja un evento que el caso de uso publica **después de guardar** (`placingAnOrderRaisesADomainEvent`). Con
una base real, eso es el outbox de la lección `persistence` (ejercicio 12). La regla de oro del agregado: una
transacción modifica un solo agregado.

→ [Martin Fowler: *DDD Aggregate*][aggregate]

### 4. Puertos y adaptadores en el código

- **El caso de uso** (`PlaceOrder`) orquesta el dominio y los puertos de salida, sin reglas propias ni detalles
  técnicos.
- **Dos repositorios, una prueba de contrato**: `theUseCaseWorksWithAnyRepository` corre igual contra `InMemoryOrders`
  y `JdbcOrders` (H2). El dominio no distingue entre los dos.
- **Dos adaptadores de entrada para el mismo caso de uso**: `HttpAdapter` traduce la petición y convierte los errores
  del dominio en **422**, no en 500 (`theHttpAdapterTranslatesRequestsAndDomainErrors`); `CliAdapter` hace lo mismo
  en la terminal (`theCliAdapterUsesTheSameUseCase`).
- **El composition root** (`Main`) conecta los adaptadores, igual que en la lección `solid`.

### 5. Event sourcing y CQRS

- **Event sourcing** (`EventSourcedCart`): no se guarda el estado sino los **eventos**, que solo se agregan. El estado
  se reconstruye aplicándolos en orden, y se puede ver el estado en cualquier momento del pasado
  (`theStateIsRebuiltFromTheEvents`).
- **CQRS**: el modelo que escribe (comandos y eventos) y el que se lee (una **proyección**) son distintos.
  `unitsInCarts` resume los eventos en "unidades por SKU en todos los carritos" sin tocar el modelo de escritura
  (`aProjectionAnswersQueriesWithoutTouchingTheWriteModel`).

Los dos agregan complejidad real: versionado de eventos, proyecciones que hay que reconstruir y consistencia eventual.
Se justifican con auditoría estricta o lecturas muy distintas de las escrituras, no por defecto (ejercicio 13).

### 6. Otros estilos dentro del proceso

- **Monolito modular**: módulos de negocio en el mismo proceso que solo se hablan por interfaces y eventos (ejercicio
  18). Suele ser mejor punto de partida que los microservicios.
- **Microkernel**: un núcleo con plugins por `ServiceLoader` y classloaders aislados (ejercicio 16, lección
  `modules`).
- **Pipes and filters** y **event-driven** dentro del proceso (ejercicio 15).
- **Enterprise Integration Patterns** (mensaje, canal, enrutador, agregador, *idempotent receiver*) en vistazo
  (ejercicio 19). La resiliencia entre componentes está en `resilience`.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 15-design/pom.xml exec:java -Dlesson=architecture            # el caso de uso desde la CLI
./mvnw -f 15-design/pom.xml test -Dtest='ArchitectureTest'              # las pruebas de la lección
./mvnw -f 15-design/pom.xml test -Dtest='**/architecture/**/*Test'      # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `domain/`: `Order`, `OrderLine`, `OrderId`, `DomainEvent` y los puertos `OrderRepository` y `Catalog`.
2. `application/PlaceOrder.java`: el caso de uso.
3. `adapters/`: memoria, JDBC, HTTP y CLI.
4. `cqrs/EventSourcedCart.java`.
5. `ArchitectureTest.java`, con la prueba de contrato y las reglas de dependencias; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `domain/Order.java`, `OrderLine.java`, `OrderId.java`, `DomainEvent.java` | Agregado, value objects, evento de dominio | `add`, `place`, `pullEvents` | `ArchitectureTest.TheAggregate` |
| `domain/OrderRepository.java`, `domain/Catalog.java` | Puertos de salida | `nextId`, `save`, `byId`, `priceOf` | `ArchitectureTest.RepositoryContract` |
| `application/PlaceOrder.java` | Caso de uso (puerto de entrada) | `place` | `ArchitectureTest.RepositoryContract` |
| `adapters/memory/InMemoryOrders.java`, `adapters/jdbc/JdbcOrders.java` | Adaptadores de persistencia | `save`, `byId`, `catalog` | `ArchitectureTest.RepositoryContract` |
| `adapters/http/HttpAdapter.java`, `adapters/cli/CliAdapter.java` | Adaptadores de entrada | `start`, `run` | `ArchitectureTest.InboundAdapters` |
| `cqrs/EventSourcedCart.java` | Event sourcing y una proyección | `EventStore`, `rebuild`, `unitsInCarts` | `ArchitectureTest.EventSourcingAndCqrs` |
| `Main.java` | Composition root | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Artículos**

- [Alistair Cockburn, *Hexagonal Architecture*][hexagonal] (alistair.cockburn.us).
- [Martin Fowler, *DDD Aggregate*][aggregate] y [*CQRS*][cqrs] (martinfowler.com).

**Libros**

- Eric Evans, *Domain-Driven Design* (2003), y Vaughn Vernon, *Implementing Domain-Driven Design* (2013).
- Robert C. Martin, *Clean Architecture* (2017): la regla de dependencias.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código en capas `domain`, `application`, `adapters` y `cqrs`, y 10 pruebas (`ArchitectureTest`); 25
  ejercicios (6 🎤) y su ⚡ (hexagonal + DDD); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[hexagonal]: https://alistair.cockburn.us/hexagonal-architecture/
[aggregate]: https://martinfowler.com/bliki/DDD_Aggregate.html
[cqrs]: https://martinfowler.com/bliki/CQRS.html
