# Ejercicios: JDBC, JPA y Hibernate por dentro

<!-- toc -->
## Índice

- [Ejercicios: JDBC, JPA y Hibernate por dentro](#ejercicios-jdbc-jpa-y-hibernate-por-dentro)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `persistence` · **Guía:** [`docs/lessons/12-data/01-persistence.md`](../../../../../../../../../../docs/lessons/12-data/01-persistence.md) ·
> **Dónde se resuelven:** `persistence/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../persistence/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 12-data/pom.xml test -Dtest='**/persistence/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección · `EJ-NN` = ítem de *Effective Java*. Cada
> ejercicio trae firma sugerida y los casos que su prueba debe cubrir como mínimo. Usa `Database.inMemory` con un
> nombre único por prueba, `Jpa.start` para Hibernate y `SqlCounter` para contar sentencias: lo que dice un ejercicio
> sobre "cuántas consultas" se prueba contando, no leyendo logs. Los ejercicios con PostgreSQL necesitan Docker; la
> versión de la imagen y de Testcontainers se fija al resolverlos y se anota en `docs/Versions.md`.

**Prioritarios (🎯):** 03, 06, 09, 13, 16, 20. **Entrevista (🎤):** 03, 06, 09, 13, 16, 20, 23.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 CRUD con JDBC.** Un repositorio de productos con `PreparedStatement`: alta, búsqueda por SKU, cambio de
precio y baja, cerrando todo con try-with-resources.
- Firma: `final class JdbcProductRepository { void save(Product p); Optional<Product> findBySku(String sku); boolean updatePrice(String sku, BigDecimal price); boolean delete(String sku); }`
- Casos: el ciclo completo; `findBySku` de algo que no existe da `Optional.empty()`; un SKU con comilla simple
  (`CAF-'01`) no rompe nada. En un comentario: por qué concatenar el SKU en el SQL es inyección SQL.

**02 🟢 Batch frente a fila por fila.** Inserta 10,000 líneas de pedido de tres formas: una sentencia por fila con
autocommit, una por fila en una transacción y con batch de 500.
- Firma: `static Map<String, Duration> compare(DataSource ds, int rows)`
- Casos: las tres insertan 10,000; el batch en transacción es el más rápido (márgenes amplios, `@Tag("slow")`). En un
  comentario: `rewriteBatchedStatements` del driver de MySQL y `reWriteBatchedInserts` del de PostgreSQL.

**03 🟢 🎯 🎤 Los niveles de aislamiento.** Con `IsolationAnomalies` como modelo, reproduce las cuatro anomalías
(dirty read, non-repeatable read, phantom, lost update) y arma la tabla de qué nivel permite cada una en H2.
- Firma: `static Map<Integer, Set<Anomaly>> matrix(DataSource ds)` con `enum Anomaly`
- Casos: READ UNCOMMITTED permite las cuatro; READ COMMITTED, todas menos dirty read; REPEATABLE READ en H2 rechaza
  el lost update con 40001; SERIALIZABLE no permite ninguna. En un comentario: qué nivel usan por defecto
  PostgreSQL, MySQL y Oracle, y por qué el phantom de MySQL es distinto.

**04 🟢 La conexión vuelve sucia al pool.** Demuestra qué pasa si un método apaga el autocommit y no lo restaura
antes de devolver la conexión a un pool de una conexión.
- Firma: `static boolean nextUserSeesAutocommitOff(JdbcConnectionPool pool)`
- Casos: el siguiente que pide la conexión la recibe con autocommit apagado y sus cambios no se ven desde otra
  conexión; con el `finally` de `JdbcTransactions.transfer`, no pasa. En un comentario: qué resetea HikariCP solo.

**05 🟢 Mapear `Money`.** Persiste `Money(BigDecimal amount, Currency currency)` en una entidad con un
`AttributeConverter` para `Currency` y un `@Embeddable` para el monto.
- Firma: `@Embeddable record MoneyEmbeddable(...)` o una clase, más `CurrencyConverter`
- Casos: `NUMERIC(19,4)` en el esquema generado; `12.50 MXN` vuelve como `12.50` y no como `12.5000` si normalizas
  la escala al leer; una moneda inválida en la base falla al cargar.

**06 🟢 🎯 🎤 ¿Qué hace `@Transactional`?** Con `TxProxy` y `TxManager`, explica con pruebas las cuatro trampas: método
privado, self-invocation, excepción checked y otro hilo.
- Firma: `interface Ex06Service` y su implementación, con un método por trampa
- Casos: cada trampa con su prueba que cuenta filas al final; en un comentario por trampa, cómo se arregla en Spring
  (`rollbackFor`, inyectar el propio bean, no usar `@Async` dentro de la transacción).

**07 🟢 `@Data` en una entidad.** Escribe una entidad con `equals`, `hashCode` y `toString` "a lo Lombok" (todos los
campos, incluida la colección LAZY) y muestra los tres problemas.
- Firma: `class LombokishOrder` con su `@OneToMany`
- Casos: el `hashCode` cambia al persistir y el objeto se pierde en un `HashSet`; `toString` fuera de la transacción
  lanza `LazyInitializationException`; con una relación bidireccional, `toString` y `hashCode` entran en recursión
  (`StackOverflowError`). En un comentario: `EJ-10` y `EJ-11`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Flush y orden de las sentencias.** Con `SqlCounter`, muestra cuándo sale cada sentencia: persist con
`SEQUENCE`, persist con `IDENTITY`, una consulta JPQL sobre la misma tabla (flush automático) y el commit.
- Firma: `static List<String> sqlTimeline(Jpa.Unit unit)`
- Casos: el `INSERT` de `SEQUENCE` sale en el flush; una consulta `select o from ShopOrder o` antes del commit fuerza
  el flush (`FlushModeType.AUTO`); con `FlushModeType.COMMIT` no; `IDENTITY` inserta en el persist.

**09 🟡 🎯 🎤 N+1 en tres formas.** Además de `join fetch` y entity graph, arregla el N+1 con
`@BatchSize`/`hibernate.default_batch_fetch_size` y con una proyección a DTO (`select new ...`).
- Firma: `static List<OrderSummary> summaries(EntityManager em)` y la configuración del batch
- Casos: 100 pedidos: LAZY hace 101 SELECT, `join fetch` 1, batch de 25 hace 1 + 4, la proyección 1. En un comentario:
  por qué `join fetch` con paginación (`setMaxResults`) avisa `HHH90003004` y pagina en memoria.

**10 🟡 `LazyInitializationException` y sus arreglos.** Reproduce la excepción al devolver una entidad desde un
servicio y arréglala de tres formas.
- Firma: `interface Ex10Service { OrderView find(long id); }`
- Casos: la versión rota lanza la excepción en el "controlador"; las tres versiones arregladas (fetch en la consulta,
  DTO, `Hibernate.initialize`) no. En un comentario: por qué `open-in-view` de Spring lo esconde y qué cuesta.

**11 🟡 Locking optimista con reintento.** Un servicio que reserva stock con `StockItem` (`@Version`) y reintenta
cuando recibe `OptimisticLockException`, con un máximo de intentos y espera con jitter.
- Firma: `static boolean reserveWithRetry(EntityManagerFactory emf, String sku, int quantity, int maxAttempts)`
- Casos: 8 hilos sobre 20 unidades reservan exactamente 20; con `maxAttempts = 1` algunos fallan con
  `OptimisticLockException`; el reintento abre una transacción **nueva** (reintentar en la misma no sirve).

**12 🟡 Locking pesimista en JPA.** La misma reserva con `em.find(StockItem.class, sku, LockModeType.PESSIMISTIC_WRITE)`
y un timeout de lock.
- Firma: `static boolean reservePessimistic(EntityManagerFactory emf, String sku, int quantity, Duration lockTimeout)`
- Casos: `SqlCounter` muestra el `FOR UPDATE`; dos transacciones: la segunda espera; con un timeout corto la segunda
  falla con `LockTimeoutException` o `PessimisticLockException`. En un comentario: `SKIP LOCKED` para colas de trabajo.

**13 🟡 🎯 🎤 Una transferencia bancaria con cada estrategia.** Transferencias concurrentes entre 10 cuentas con
cuatro versiones: ingenua, `UPDATE` atómico, optimista y pesimista con orden de locks.
- Firma: `static long totalAfter(Strategy s, int threads, int transfersPerThread)`
- Casos: la ingenua pierde o crea dinero (el total cambia); las otras tres conservan el total; la pesimista sin
  ordenar los locks (por id) termina en un deadlock que la base corta (o en un timeout de lock: anota qué
  error da H2) y con orden no.

**14 🟡 Violación de restricción y transacción nueva.** El patrón "insertar y, si ya existe, leer" con un
`UNIQUE`, con `payIdempotently` como modelo, pero para un alta de cliente por email.
- Firma: `static long registerOrGet(TxManager tx, String email)`
- Casos: 20 hilos con el mismo email terminan con un solo cliente y todos reciben el mismo id; atrapar la excepción
  dentro de la misma transacción termina en `UnexpectedRollbackException`.

**15 🟡 Outbox con relay.** Completa el outbox: un relay que lee los `OutboxEvent` no publicados en lotes, los
"publica" en una cola en memoria y los marca, en una transacción por lote.
- Firma: `final class OutboxRelay { int relayOnce(int batchSize); }`
- Casos: tras 10 pedidos, `relayOnce(4)` tres veces publica 10 y marca 10; si la publicación falla a la mitad, el lote
  no se marca y se republica (al menos una vez); el consumidor deduplica por id de evento.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎯 🎤 `REQUIRED` frente a `REQUIRES_NEW` y rollback-only.** Tres servicios que se llaman entre sí, con
combinaciones de propagación y excepciones atrapadas.
- Firma: `interface Ex16Outer`, `Ex16Inner` y sus implementaciones con `@Tx`
- Casos: interno `REQUIRED` que falla y externo que atrapa → `UnexpectedRollbackException` y nada guardado; interno
  `REQUIRES_NEW` que falla y externo que atrapa → lo del externo se guarda; interno `REQUIRES_NEW` que se confirma y
  externo que falla después → lo del interno queda. En un comentario: por qué `REQUIRES_NEW` usa otra conexión del
  pool y qué pasa con un pool de una sola conexión.

**17 🟠 H2 frente a PostgreSQL.** Corre las pruebas de aislamiento y de locking contra PostgreSQL con Testcontainers
y encuentra lo que H2 no detecta.
- Firma: `PostgresIT` con `@Testcontainers`, saltada si no hay Docker
- Casos: al menos tres diferencias reales (el nivel REPEATABLE READ de PostgreSQL con su error 40001, `SKIP LOCKED`,
  tipos como `jsonb` o `timestamptz`, mayúsculas en identificadores). En un comentario: por qué las pruebas de
  persistencia van contra la base real.

**18 🟠 El pool por dentro.** Un pool de conexiones mínimo: tamaño máximo, espera con timeout, validación al prestar y
reseteo del estado al devolver (autocommit, aislamiento, solo lectura).
- Firma: `final class MiniPool implements DataSource, AutoCloseable { MiniPool(String url, int max, Duration timeout); }`
- Casos: con `max = 2`, la tercera petición espera y falla tras el timeout; una conexión devuelta con autocommit
  apagado se resetea; una conexión cerrada por la base se descarta al validar. En un comentario: qué agrega HikariCP
  (detección de fugas, `maxLifetime`, métricas).

**19 🟠 Dirty checking a mano.** Implementa la idea de Hibernate: un "contexto de persistencia" que guarda una copia
de cada entidad cargada y, en el flush, compara campo por campo y genera solo los `UPDATE` necesarios.
- Firma: `final class MiniUnitOfWork { <T> T find(Class<T> type, Object id); void flush(); }` (con reflexión y JDBC)
- Casos: cargar y no tocar no genera `UPDATE`; cambiar un campo genera un `UPDATE` con ese campo; `find` dos veces
  devuelve la misma instancia (identity map).

**20 🟠 🎯 🎤 Revisión del `OrderService`.** Un `OrderService` de 80 líneas, escrito como en muchos proyectos (con un
`@Transactional` casero, entidades devueltas al "controlador", un `if (!repo.existsByKey)` antes de cobrar, el evento
publicado antes del commit y precios en `double`). Encuentra y prueba cada problema.
- Firma: `NOTAS.md` con la revisión y `Ex20ReviewTest` con una prueba por problema
- Casos: al menos seis problemas, cada uno con una prueba que falla con el código original y pasa con el arreglo.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 Proxies de Hibernate.** Muestra qué es un proxy de Hibernate: `getReference` frente a `find`, `getClass()`
de un proxy, `instanceof` con herencia y `Hibernate.unproxy`.
- Firma: `static ProxyFacts facts(Jpa.Unit unit)`
- Casos: `getReference` no hace SELECT hasta tocar un campo que no sea el id; el `getClass()` de un proxy es una
  subclase generada; un `equals` con `getClass() != o.getClass()` falla con un proxy y el de `ShopOrder` no. En un
  comentario: por qué las entidades no pueden ser `final`.

**22 🔴 Segundo nivel de caché.** Activa la caché de segundo nivel para `Product` (con la caché en memoria de
Hibernate o una de JCache) y mide cuándo ayuda y cuándo da datos viejos.
- Firma: `static CacheReport report(EntityManagerFactory emf)`
- Casos: el segundo `find` en otra transacción no hace SELECT; un `UPDATE` por JPQL masivo invalida la región; un
  `UPDATE` directo por JDBC deja datos viejos en la caché.

**23 🔴 🎤 "¿Por qué está lento este endpoint?"** Un endpoint simulado que lista 50 pedidos con cliente, líneas y
productos tarda segundos. Diagnostícalo solo con `SqlCounter` y el plan de ejecución (`EXPLAIN` de H2).
- Firma: `NOTAS.md` y `Ex23SlowEndpointTest`
- Casos: encuentra el N+1 anidado (pedidos → líneas → productos), un índice faltante en `order_id` y un `EAGER` que
  carga lo que no se usa; la versión arreglada hace a lo sumo 3 consultas.

**24 🔴 Transacciones distribuidas no.** Un pedido que escribe en dos bases distintas (dos H2). Demuestra la
inconsistencia sin coordinación y arréglala con outbox en lugar de XA.
- Firma: `final class TwoDatabases { void place(...); }`
- Casos: si la segunda escritura falla, la primera quedó (inconsistencia); con outbox en la primera base y un relay
  idempotente hacia la segunda, eventualmente coinciden. En un comentario: 2PC y por qué casi nadie lo usa.

**25 🔴 Migraciones de esquema.** Un mini Flyway: scripts `V1__crear.sql`, `V2__...` en el classpath, una tabla de
historial con checksum y aplicación en orden, en una transacción por script.
- Firma: `final class MiniMigrator { int migrate(DataSource ds); }`
- Casos: correr dos veces no reaplica nada; un script modificado después de aplicado falla por checksum; un script
  que falla deja el historial sin su fila (y en H2 el DDL se deshace).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Reproducir y arreglar los bugs del `OrderService`.** Un `OrderService` con cuatro bugs de producción, cada
uno con una prueba que lo reproduce y su arreglo:
- Firma: `final class BuggyOrderService` (con `TxManager`/`TxProxy` o con JPA a mano) y `final class FixedOrderService`,
  ambos detrás de la misma interfaz.
- Requisitos: (1) **pedidos duplicados por check-then-act**: dos peticiones con la misma clave de idempotencia
  crean dos pedidos (arreglo: `UNIQUE` y releer en una transacción nueva); (2) **publicar antes del commit**: el
  evento sale y luego la transacción falla (arreglo: outbox o publicar después del commit); (3) **`@Data` en las
  entidades**: el pedido se pierde en un `HashSet` y `toString` dispara consultas o una
  `LazyInitializationException` (arreglo: `equals`/`hashCode` por id y `toString` sin colecciones); (4) **N+1** al
  listar pedidos con sus líneas (arreglo: `join fetch` o DTO).
- **Se verifica con:** las mismas pruebas corren contra las dos implementaciones (pruebas parametrizadas); con
  `BuggyOrderService` fallan las cuatro y con `FixedOrderService` pasan. Las de concurrencia usan 16 hilos con la
  misma clave y se repiten hasta 20 veces; las de N+1 cuentan sentencias con `SqlCounter`.

[↑ Volver al índice](#índice)
