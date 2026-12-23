# 03 · `peaa` — Patrones de aplicaciones empresariales (Fowler)

<!-- toc -->
## Índice

- [03 · `peaa` — Patrones de aplicaciones empresariales (Fowler)](#03--peaa--patrones-de-aplicaciones-empresariales-fowler)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Lógica de dominio: Transaction Script o Domain Model](#1-lógica-de-dominio-transaction-script-o-domain-model)
    - [2. Acceso a datos: Gateway, Active Record, Data Mapper](#2-acceso-a-datos-gateway-active-record-data-mapper)
    - [3. Identity Map](#3-identity-map)
    - [4. Unit of Work](#4-unit-of-work)
    - [5. Lazy Load](#5-lazy-load)
    - [6. Optimistic Offline Lock](#6-optimistic-offline-lock)
    - [7. Value Object, Money y Special Case](#7-value-object-money-y-special-case)
    - [8. El resto del catálogo](#8-el-resto-del-catálogo)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `15-design` · **Paquete:** `dev.raul.oskar.learning.java.peaa` · **Lección:** 58 de 79
**Enlaces:** [temario](../../Temario.md#15--peaa--patrones-de-aplicaciones-empresariales-fowler) · [ejercicios](../../../15-design/src/main/java/dev/raul/oskar/learning/java/peaa/Exercises.md) · [código](../../../15-design/src/main/java/dev/raul/oskar/learning/java/peaa/) · [pruebas](../../../15-design/src/test/java/dev/raul/oskar/learning/java/peaa/PeaaTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Los patrones de *Patterns of Enterprise Application Architecture* (Fowler, 2002) que están debajo de JPA, Hibernate y
Spring Data, implementados sobre JDBC puro con H2: cómo organizar la lógica, cómo hablar con la base, y los cuatro que
hacen funcionar a un ORM (Identity Map, Unit of Work, Lazy Load y Optimistic Lock). Cada uno se compara por cuántas
consultas hace. La lección `persistence` muestra los mismos patrones dentro de Hibernate.

[↑ Volver al índice](#índice)

## Teoría

### 1. Lógica de dominio: Transaction Script o Domain Model

- **Transaction Script** (`TransactionScript.applyDiscount`): un procedimiento por caso de uso, con la regla adentro
  del SQL. Simple y suficiente con poca lógica (`aTransactionScriptIsOneProcedurePerUseCase`). Cuando las reglas
  crecen, se repiten entre scripts.
- **Domain Model** (`Product`): las reglas viven en objetos que no saben nada de la base. `Product.discount` rechaza
  más del 50 % sin una línea de SQL (`theDomainModelEnforcesItsRulesWithoutSql`), y se prueba sin base.
- **Service Layer**: una capa delgada que abre la transacción y orquesta, sin reglas propias (ejercicio 7). Es el
  `@Service` de Spring.

### 2. Acceso a datos: Gateway, Active Record, Data Mapper

| Patrón | Qué es | En la lección | Hoy |
|---|---|---|---|
| **Table Data Gateway** | Un objeto por tabla con todo su SQL; devuelve filas | `ProductGateway` | Los DAO, `JdbcTemplate` |
| **Active Record** | El objeto de dominio se guarda y se busca a sí mismo | `ActiveProduct` | Rails, Panache |
| **Data Mapper** | Un objeto aparte traduce entre filas y dominio, que no conoce la base | `ProductMapper` | JPA, Hibernate |

Active Record es cómodo cuando las clases se parecen a las tablas
(`activeRecordSavesItselfWithItsRulesAndSqlTogether`). Data Mapper separa el dominio de la base, a cambio de una capa
más. Es la pregunta 🎤 de la lección.

### 3. Identity Map

Dentro de una sesión, **el mismo id es el mismo objeto**. `ProductMapper` guarda lo que cargó en un mapa: el segundo
`find` devuelve la misma instancia sin consultar (`theIdentityMapReturnsTheSameInstanceWithOneQuery`, una sola
consulta). Sin él, dos lecturas dan dos objetos, y un cambio en uno no se ve en el otro. Es el contexto de persistencia
de Hibernate. Otra sesión tiene otro mapa y otra instancia.

### 4. Unit of Work

`UnitOfWork` anota lo nuevo (`registerNew`) y lo modificado (`registerDirty`) durante el caso de uso, y lo escribe
todo junto en `commit`, en una transacción: un `INSERT` y un `UPDATE` al final
(`theUnitOfWorkWritesEverythingInOneTransaction`). Si algo falla, se deshace todo
(`aVersionConflictRollsBackTheWholeUnitOfWork`: el `INSERT` de otro producto tampoco queda). Hibernate hace lo mismo en
el `flush`, y además detecta los cambios solo, comparando con una copia del estado cargado (*dirty checking*,
ejercicio 8).

### 5. Lazy Load

`LazyLines.Order` carga sus líneas la primera vez que alguien las pide (un *value holder*). Cargar cinco pedidos no
consulta las líneas; recorrer las líneas de los cinco hace **cinco** consultas, y la segunda vez ya están en memoria
(`lazyLoadingQueriesOnFirstUseAndCausesNPlusOne`). Es exactamente el **N+1** de las colecciones LAZY de Hibernate y la
`LazyInitializationException` cuando la sesión ya cerró. Las otras formas son *virtual proxy* y *ghost*
(ejercicio 9).

### 6. Optimistic Offline Lock

Cada fila lleva una versión. `ProductGateway.updatePrice` actualiza `WHERE id = ? AND version = ?`, y si otro usuario
cambió la fila antes, no toca nada y devuelve `false`. `ActiveProduct.save` lo convierte en un error
(`activeRecordAlsoDetectsTheConflict`), y `UnitOfWork` deshace toda la transacción. Es el `@Version` de JPA. La
alternativa pesimista (un candado explícito) es el ejercicio 12.

### 7. Value Object, Money y Special Case

- **Value Object** y **Money** (`Money`): sin identidad, inmutable, igual por contenido. Dos precios de 8,000 son el
  mismo valor; dos productos con ese precio siguen siendo dos productos.
- **Special Case** (`Customers.Unknown`): en lugar de `null`, un objeto que se comporta como "cliente desconocido", con
  saludo genérico y sin descuento (`aSpecialCaseReplacesNullChecks`). El código que lo usa no pregunta
  `if (customer != null)`.

### 8. El resto del catálogo

| Grupo | Patrones (los de los ejercicios) |
|---|---|
| Estructura objeto-relacional | Identity Field, Foreign Key Mapping, Association Table Mapping (18), Embedded Value (15), Serialized LOB (20), herencia en tablas (16) |
| Metadatos | Metadata Mapping (el ⚡), Query Object (14), Repository (13) |
| Presentación web | MVC, Page Controller y Front Controller (23), Template View |
| Distribución | Remote Facade y DTO (24) |
| Concurrencia offline | Optimistic (11) y Pessimistic Offline Lock (12), Coarse-Grained Lock (25) |
| Base | Gateway, Mapper, Layer Supertype, Separated Interface, Registry (19), Plugin, Service Stub |

→ [Catálogo de PEAA de Martin Fowler][catalog]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 15-design/pom.xml exec:java -Dlesson=peaa            # Identity Map y Special Case
./mvnw -f 15-design/pom.xml test -Dtest='PeaaTest'              # las pruebas de la lección
./mvnw -f 15-design/pom.xml test -Dtest='**/peaa/**/*Test'      # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Db.java`, `ProductGateway.java` y `TransactionScript.java`.
2. `ActiveProduct.java` frente a `Product.java` + `ProductMapper.java`.
3. `UnitOfWork.java` y `LazyLines.java`.
4. `Money.java` y `Customers.java`.
5. `PeaaTest.java`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Patrón | Símbolos | Lo prueba |
|---|---|---|---|
| `Db.java` | H2 en memoria y contador de consultas | `counted`, `queries` | todas |
| `TransactionScript.java` | Transaction Script | `applyDiscount` | `aTransactionScriptIsOneProcedurePerUseCase` |
| `ProductGateway.java` | Table Data Gateway, Optimistic Offline Lock | `insert`, `find`, `updatePrice` | varias |
| `ActiveProduct.java` | Active Record | `find`, `save`, `raisePrice` | `activeRecordSavesItselfWithItsRulesAndSqlTogether`, `activeRecordAlsoDetectsTheConflict` |
| `Product.java`, `ProductMapper.java` | Domain Model, Data Mapper, Identity Map | `discount`, `find`, `update` | `theIdentityMapReturnsTheSameInstanceWithOneQuery`, `theDomainModelEnforcesItsRulesWithoutSql` |
| `UnitOfWork.java` | Unit of Work | `registerNew`, `registerDirty`, `commit` | `theUnitOfWorkWritesEverythingInOneTransaction`, `aVersionConflictRollsBackTheWholeUnitOfWork` |
| `LazyLines.java` | Lazy Load (value holder) | `load`, `Order.lines` | `lazyLoadingQueriesOnFirstUseAndCausesNPlusOne` |
| `Money.java`, `Customers.java` | Value Object, Money, Special Case | `percentOff`, `find`, `Unknown` | `aSpecialCaseReplacesNullChecks` |

[↑ Volver al índice](#índice)

## Para profundizar

**Libros**

- Martin Fowler, *Patterns of Enterprise Application Architecture* (2002): el catálogo, con un capítulo de
  narrativa sobre capas, concurrencia y sesiones.

**Sitios**

- [Catálogo de PEAA][catalog] (martinfowler.com): el resumen de cada patrón.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 9 pruebas (`PeaaTest`, sobre H2); 25 ejercicios (6 🎤) y su ⚡ (mini ORM); 0 resueltos en
  `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[catalog]: https://martinfowler.com/eaaCatalog/
