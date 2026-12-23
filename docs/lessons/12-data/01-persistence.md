# 01 · `persistence` — JDBC, JPA y Hibernate por dentro

<!-- toc -->
## Índice

- [01 · `persistence` — JDBC, JPA y Hibernate por dentro](#01--persistence--jdbc-jpa-y-hibernate-por-dentro)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Una transacción en JDBC](#1-una-transacción-en-jdbc)
    - [2. Pools de conexiones](#2-pools-de-conexiones)
    - [3. Niveles de aislamiento y sus anomalías](#3-niveles-de-aislamiento-y-sus-anomalías)
    - [4. Sobreventa: locking optimista y pesimista](#4-sobreventa-locking-optimista-y-pesimista)
    - [5. JPA sin Spring](#5-jpa-sin-spring)
    - [6. El contexto de persistencia](#6-el-contexto-de-persistencia)
    - [7. `SEQUENCE` frente a `IDENTITY`](#7-sequence-frente-a-identity)
    - [8. LAZY, N+1 y sus arreglos](#8-lazy-n1-y-sus-arreglos)
    - [9. `@Transactional` por dentro](#9-transactional-por-dentro)
    - [10. Rollback-only](#10-rollback-only)
    - [11. Entidades: `equals`, `hashCode` y Lombok](#11-entidades-equals-hashcode-y-lombok)
    - [12. Outbox](#12-outbox)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `12-data` · **Paquete:** `dev.raul.oskar.learning.java.persistence` · **Lección:** 52 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#12--persistence--jdbc-jpa-y-hibernate-por-dentro) · [ejercicios](../../../12-data/src/main/java/dev/raul/oskar/learning/java/persistence/Exercises.md) · [código](../../../12-data/src/main/java/dev/raul/oskar/learning/java/persistence/) · [pruebas](../../../12-data/src/test/java/dev/raul/oskar/learning/java/persistence/PersistenceTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué hacen JDBC, JPA y `@Transactional` por debajo, sin Spring: una transacción es una conexión con autocommit
apagado; los niveles de aislamiento dejan pasar anomalías concretas; la sobreventa se evita en SQL; Hibernate difiere
los `INSERT` y detecta cambios solo; el N+1 se cuenta y se arregla. `@Transactional` es un proxy con un `ThreadLocal`
y unas reglas de rollback que sorprenden. Todo corre en H2 en memoria; las diferencias con PostgreSQL van en los
ejercicios.

[↑ Volver al índice](#índice)

## Teoría

### 1. Una transacción en JDBC

Una transacción JDBC es una **conexión** con `setAutoCommit(false)`, entre un `commit()` y un `rollback()`. Todo lo
que pasa por esa conexión entra junto o no entra. `JdbcTransactions.transfer` acredita primero y debita después, a
propósito. Si el débito viola el `CHECK (balance_cents >= 0)`, el rollback deshace el crédito ya hecho
(`PersistenceTest.Jdbc.aTransferCommitsBothSidesOrNeither`). Dos detalles que se olvidan:

- El `finally` que vuelve a poner `setAutoCommit(true)`: la conexión regresa al pool, y el siguiente que la pida no
  debe recibirla a medias (ejercicio 4).
- `PreparedStatement` siempre: evita la inyección SQL y permite el **batch** (`addBatch`/`executeBatch`): un viaje a
  la base por lote en lugar de uno por fila (`JdbcTransactions.insertBatch`).

### 2. Pools de conexiones

Abrir una conexión cuesta milisegundos (TCP, TLS, autenticación). Un pool las reusa y **limita cuántas hay**: ese
límite es el cuello de botella real de un servicio con mucha concurrencia (lección `loom`: 5,000 hilos virtuales
esperando 10 conexiones no van más rápido que 10 hilos). La lección usa el pool mínimo de H2
(`JdbcConnectionPool`). En producción se usa **HikariCP** (el de Spring Boot), que además valida conexiones,
resetea su estado al devolverlas, las renueva (`maxLifetime`), detecta las que nadie devolvió
(`leakDetectionThreshold`) y publica métricas. El ejercicio 18 construye uno.

→ [HikariCP][hikari]

### 3. Niveles de aislamiento y sus anomalías

`IsolationAnomalies` intercala dos conexiones a mano (sin hilos: el orden es exacto). Medido en H2 2.6
(`PersistenceTest.Jdbc`):

| Nivel | Dirty read | Non-repeatable read | Lost update | Por defecto en |
|---|---|---|---|---|
| READ UNCOMMITTED | Sí | Sí | Sí | — |
| READ COMMITTED | No | **Sí** | **Sí** | H2, PostgreSQL, Oracle, SQL Server |
| REPEATABLE READ | No | No | Rechazado (40001) | MySQL/InnoDB |
| SERIALIZABLE | No | No | Rechazado | — |

El **lost update** es el que más se ve en producción. Dos transacciones leen el saldo, cada una calcula
`saldo + 10` en Java y lo escribe: se depositaron 20 y el saldo subió 10. READ COMMITTED, el nivel por defecto de
casi todas las bases, lo permite. Con REPEATABLE READ, H2 (y PostgreSQL) rechazan la segunda escritura con
**SQLSTATE 40001** (*serialization failure*) y la aplicación tiene que **reintentar** la transacción entera.

→ [*A Critique of ANSI SQL Isolation Levels*][critique] · [Aislamiento en PostgreSQL][pg-isolation]

### 4. Sobreventa: locking optimista y pesimista

`StockLocking` reserva stock con cuatro estrategias, y `PersistenceTest.Locking` lanza 8 hilos sobre 20 unidades:

| Estrategia | SQL | Resultado |
|---|---|---|
| Ingenua | `SELECT available` y luego `UPDATE ... SET available = ?` | **Sobreventa**: más de 20 reservas |
| `UPDATE` atómico | `UPDATE ... SET available = available - ? WHERE sku = ? AND available >= ?` | 20; la base decide en una sentencia |
| Optimista | `UPDATE ... SET available = ?, version = version + 1 WHERE sku = ? AND version = ?` | 20; si toca 0 filas, otro ganó y se reintenta |
| Pesimista | `SELECT ... FOR UPDATE` y luego `UPDATE` | 20; los demás esperan al commit |

Cuándo usar cada una: el **`UPDATE` atómico** cuando la regla cabe en el `WHERE` (lo más simple y rápido). El
**optimista** cuando los conflictos son raros y la lógica vive en Java (es el `@Version` de JPA,
`PersistenceTest.Hibernate.versionDetectsAConcurrentChange`). El **pesimista** cuando los conflictos son frecuentes
o reintentar es caro, siempre con un orden fijo de locks para no caer en deadlocks. `SKIP LOCKED` convierte una tabla
en una cola de trabajo (ejercicio 12).

### 5. JPA sin Spring

Jakarta Persistence 3.2 trae `PersistenceConfiguration` para arrancar sin `persistence.xml`. `Jpa.start` usa su
variante de Hibernate (`HibernatePersistenceConfiguration`) con las entidades, el pool de H2 como `DataSource`, el
esquema generado (`Action.CREATE_DROP`) y un `StatementInspector` que anota cada SQL (`SqlCounter`). Con eso, las
pruebas **cuentan sentencias** en lugar de leer logs. `Jpa.inTransaction` es lo mínimo de un `@Transactional`: crear
el `EntityManager`, `begin`, el trabajo, `commit` o `rollback`, y cerrar.

→ [Jakarta Persistence 3.2][jpa32] · [Guía de Hibernate ORM 7][hibernate-guide]

### 6. El contexto de persistencia

Cada `EntityManager` tiene un **contexto de persistencia**, que en términos de *Patterns of Enterprise Application
Architecture* es un **Identity Map** más una **Unit of Work**:

- **Identity map**: dentro de un `EntityManager`, el mismo id es la misma instancia, y el segundo `find` no va a la
  base (`thePersistenceContextIsAnIdentityMap`: un solo SELECT).
- **Dirty checking**: al cargar una entidad, Hibernate guarda una copia de su estado. En el flush compara y genera el
  `UPDATE`, sin `save` ni `merge` (`dirtyCheckingUpdatesWithoutCallingSave`: un `UPDATE` por cambiar el estado).
- **Escritura diferida**: los cambios se acumulan y salen en el **flush**, que ocurre en el commit, antes de una
  consulta que los necesite (`FlushModeType.AUTO`) o con `em.flush()`. El `saveAndFlush` de Spring Data es eso.

### 7. `SEQUENCE` frente a `IDENTITY`

| | `SEQUENCE` (`ShopOrder`) | `IDENTITY` (`AuditEntry`) |
|---|---|---|
| De dónde sale el id | `select next value for order_seq`, de a 50 (`allocationSize`) | La base lo asigna al insertar (autoincremental) |
| Cuándo sale el `INSERT` | En el flush | **En el `persist`**: sin insertar no hay id |
| Batch de inserts | Sí | No |

`sequenceDefersTheInsertButIdentityCannot` lo mide. Tras `persist` de un pedido, el id ya existe y no hubo
`INSERT`. Al hacer `persist` de una auditoría con `IDENTITY`, Hibernate tiene que insertarla ya, y antes vacía el
`INSERT` pendiente del pedido para respetar el orden. En el commit no queda nada por insertar. Por eso se recomienda
`SEQUENCE` donde la base la tenga (PostgreSQL, Oracle, H2). MySQL no tiene secuencias y obliga a `IDENTITY`.

### 8. LAZY, N+1 y sus arreglos

`@OneToMany` es **LAZY** por defecto: la colección se carga al tocarla. `@ManyToOne` es **EAGER** por defecto, un
error histórico de la especificación, y por eso `OrderLine` lo declara LAZY. En un bucle, LAZY se vuelve **N+1**: una
consulta por los pedidos y una por las líneas de cada uno (`OrderQueries.totalsLazy`).
`lazyCollectionsCauseNPlusOneQueries` cuenta **11 SELECT para 10 pedidos**. Los arreglos dan 1:

- `join fetch` en JPQL (`OrderQueries.totalsJoinFetch`): pedidos y líneas en un SELECT con JOIN.
- Un **entity graph** (`OrderQueries.totalsEntityGraph`): la consulta de siempre más una pista que dice qué cargar.
- En los ejercicios: `@BatchSize` o `default_batch_fetch_size` (1 + N/25 consultas) y proyecciones a DTO.

Tocar una colección LAZY con la transacción cerrada lanza **`LazyInitializationException`**
(`touchingALazyCollectionAfterTheTransactionFails`). El arreglo es cargar lo necesario dentro de la transacción o
devolver un DTO, no abrir la sesión durante toda la petición (`open-in-view`).

→ [Vlad Mihalcea: N+1][vlad-n1]

### 9. `@Transactional` por dentro

`TxProxy`, `TxManager` y la anotación `Tx` reproducen lo que hace Spring, para ver de dónde salen sus reglas:

- **Un proxy** (`TxProxy.create`, con `java.lang.reflect.Proxy`) envuelve el servicio y abre la transacción
  alrededor de los métodos anotados. Spring hace lo mismo con un proxy de JDK o una subclase generada. Por eso
  **`this.metodo()` no pasa por el proxy**: en `selfInvocationIgnoresRequiresNew`, la auditoría en `REQUIRES_NEW`
  llamada con `this` se deshace con todo lo demás, y llamada a través del proxy (`self.audit`) se confirma.
- **Un `ThreadLocal`** guarda el `EntityManager` de la transacción (`TxManager.em`). Por eso una transacción no cruza
  a otro hilo (`@Async`, `CompletableFuture`), y sin proxy no hay transacción
  (`withoutTheProxyThereIsNoTransaction`).
- **Propagación**: `REQUIRED` se une a la transacción que haya; `REQUIRES_NEW` suspende la de afuera y abre otra, con
  **otra conexión** del pool.
- **Reglas de rollback**: una `RuntimeException` deshace; una excepción **checked confirma**
  (`aCheckedExceptionCommitsWithSpringsDefaultRules`: el pedido queda guardado aunque el método falló). En Spring se
  cambia con `rollbackFor = Exception.class`.

→ [Gestión de transacciones en Spring][spring-tx]

### 10. Rollback-only

Una violación de restricción en el flush marca la transacción como **rollback-only**. Atrapar la excepción dentro de
la misma transacción no la salva (`JpaOrderService.payTwiceSwallowingTheError`):

- Con `TxManager` (como en Spring), el commit lanza `UnexpectedRollbackException`
  (`catchingAConstraintViolationInsideTheTransactionDoesNotSaveIt`).
- Con Hibernate a mano y su configuración por defecto, `commit()` **no lanza nada y no guarda nada**: deshace en
  silencio (`plainHibernateRollsBackARollbackOnlyTransactionSilently`). La especificación pide `RollbackException`,
  y Hibernate solo la lanza con `transactionCompliance(true)`.

El patrón correcto (`JpaOrderService.payIdempotently`): intentar en una transacción propia y, si la clave ya existe,
**releer en una transacción nueva** (`anIdempotentPaymentReReadsInANewTransaction`). Las dos líneas `WARN: HHH000247`
que salen al correr las pruebas son esas violaciones de `UNIQUE` provocadas a propósito.

### 11. Entidades: `equals`, `hashCode` y Lombok

El id generado es `null` hasta el `persist`. Un `hashCode` que depende del id cambia al persistir, y el objeto se
pierde en un `HashSet`. `ShopOrder` usa el patrón recomendado: `equals` por id (y solo si no es `null`), comparando
la clase real con `Hibernate.getClass` porque puede llegar un proxy, y un **`hashCode` constante**
(`equalsAndHashCodeSurviveThePersist`). `@Data` de Lombok en una entidad genera `equals`/`hashCode` con todos los
campos (la colección LAZY incluida) y un `toString` que la recorre: consultas inesperadas,
`LazyInitializationException` y recursión infinita con relaciones bidireccionales (ejercicio 7). Las entidades no
salen del servicio: afuera van DTOs.

→ [Vlad Mihalcea: `equals` y `hashCode` con id generado][vlad-equals]

### 12. Outbox

`JpaOrderService.place` guarda el pedido y un `OutboxEvent` en la **misma transacción**: no hay pedido sin evento ni
evento sin pedido (`theOrderAndItsOutboxEventCommitTogether`). Un relay lee la tabla y publica, por polling o con CDC
(Debezium leyendo el log de la base). Puede publicar dos veces, así que el consumidor tiene que ser idempotente. El
mecanismo con hilos está en `concurrencyproblems` (`Outbox`); aquí está su versión transaccional, y el relay es el
ejercicio 15.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 12-data/pom.xml exec:java -Dlesson=persistence              # el recorrido de Main
./mvnw -f 12-data/pom.xml test -Dtest='PersistenceTest'                # las pruebas de la lección
./mvnw -f 12-data/pom.xml test -Dtest='**/persistence/**/*Test'        # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `JdbcTransactions.java` e `IsolationAnomalies.java`: JDBC a mano y las anomalías.
2. `StockLocking.java`: las cuatro estrategias.
3. `ShopOrder.java`, `OrderLine.java`, `StockItem.java`, `AuditEntry.java`: el mapeo y sus porqués.
4. `Jpa.java` y `SqlCounter.java`: el arranque sin Spring y el contador.
5. `OrderQueries.java`: el N+1.
6. `Tx.java`, `TxManager.java`, `TxProxy.java`, `JpaOrderService.java`: el `@Transactional` casero.
7. `PersistenceTest.java`: las cuatro clases `@Nested`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Database.java` | H2 en memoria con su pool y el esquema JDBC | `inMemory`, `execute`, `createJdbcSchema` | `PersistenceTest.Jdbc` |
| `JdbcTransactions.java` | Transacción a mano, rollback y batch | `transfer`, `insertBatch`, `balance` | `PersistenceTest.Jdbc` |
| `IsolationAnomalies.java` | Dirty read, non-repeatable read y lost update | `Reads`, `LostUpdate`, `reads`, `lostUpdate` | `PersistenceTest.Jdbc` |
| `StockLocking.java` | Sobreventa y las tres estrategias que la evitan | `Strategy`, `reserve` | `PersistenceTest.Locking` |
| `ShopOrder.java`, `OrderLine.java` | Mapeo, LAZY, `SEQUENCE`, `equals`/`hashCode` | `addLine`, `total`, `equals`, `hashCode` | `PersistenceTest.Hibernate` |
| `StockItem.java` | `@Version` | `reserve` | `PersistenceTest.Hibernate` |
| `AuditEntry.java` | `IDENTITY` | — | `PersistenceTest.Hibernate` |
| `Payment.java`, `OutboxEvent.java` | `UNIQUE` de idempotencia y outbox | — | `PersistenceTest.Transactional` |
| `Jpa.java`, `SqlCounter.java` | JPA sin `persistence.xml`, contar SQL | `start`, `inTransaction`, `count` | todas |
| `OrderQueries.java` | N+1, `join fetch`, entity graph | `totalsLazy`, `totalsJoinFetch`, `totalsEntityGraph` | `PersistenceTest.Hibernate` |
| `Tx.java`, `TxManager.java`, `TxProxy.java` | `@Transactional` por dentro | `execute`, `em`, `create`, `UnexpectedRollbackException` | `PersistenceTest.Transactional` |
| `OrderService.java`, `JpaOrderService.java` | Las reglas de `@Transactional` en un servicio | `place`, `placeAndAuditThroughThis`, `payIdempotently` | `PersistenceTest.Transactional` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Jakarta Persistence 3.2][jpa32] (jakarta.ee): la especificación, con `PersistenceConfiguration`.
- [Guía de usuario de Hibernate ORM 7][hibernate-guide] (hibernate.org): flush, fetching, locking y caché.
- [Aislamiento de transacciones en PostgreSQL][pg-isolation] (postgresql.org): qué permite cada nivel en la base
  más usada.
- [Gestión de transacciones de Spring][spring-tx] (docs.spring.io): propagación, reglas de rollback y proxies.

**Artículos**

- [*A Critique of ANSI SQL Isolation Levels*][critique] (Berenson y otros, Microsoft Research, 1995): el artículo que
  definió las anomalías.
- [N+1 query problem][vlad-n1] y [`equals` y `hashCode` con id generado][vlad-equals] (Vlad Mihalcea, vladmihalcea.com).
- [HikariCP][hikari] (GitHub): el pool de referencia y su wiki sobre tamaño de pools.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 24 pruebas (`PersistenceTest`, estables en tres corridas); 25 ejercicios (6 🎯, 7 🎤) y su ⚡;
  0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jpa32]: https://jakarta.ee/specifications/persistence/3.2/
[hibernate-guide]: https://docs.hibernate.org/orm/7.0/userguide/html_single/
[pg-isolation]: https://www.postgresql.org/docs/current/transaction-iso.html
[spring-tx]: https://docs.spring.io/spring-framework/reference/data-access/transaction.html
[critique]: https://www.microsoft.com/en-us/research/publication/a-critique-of-ansi-sql-isolation-levels/
[vlad-n1]: https://vladmihalcea.com/n-plus-1-query-problem/
[vlad-equals]: https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
[hikari]: https://github.com/brettwooldridge/HikariCP
