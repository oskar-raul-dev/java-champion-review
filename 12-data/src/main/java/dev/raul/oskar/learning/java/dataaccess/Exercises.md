# Ejercicios: más allá de JPA

<!-- toc -->
## Índice

- [Ejercicios: más allá de JPA](#ejercicios-más-allá-de-jpa)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `dataaccess` · **Guía:** [`docs/lessons/12-data/02-dataaccess.md`](../../../../../../../../../../docs/lessons/12-data/02-dataaccess.md) ·
> **Dónde se resuelven:** `dataaccess/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../dataaccess/practice/ExNN<Nombre>Test.java`; las migraciones nuevas, en
> `src/main/resources/db/migration/` (V3 en adelante) · **Correr:**
> `./mvnw -f 12-data/pom.xml test -Dtest='**/dataaccess/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[21]` = versión. Esta lección no es de la ruta corta: no tiene 🎯. Ya están en
> `12-data`: JDBI 3.56.0, MyBatis 3.6.0, jOOQ 3.21.10 (open source), HikariCP 7.1.0, Flyway 13.15.0 y H2. Lo demás
> (Spring `JdbcClient`, Commons DbUtils, Querydsl, EclipseLink, DataNucleus/JDO, Liquibase, PostgreSQL con
> Testcontainers) se fija en `docs/Versions.md` al usarlo. La tabla de estado de cada librería está en el temario.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿JPA, jOOQ, MyBatis o JDBC?** Elige para tres escenarios (CRUD con mucho dominio, reportes con SQL complejo, un
microservicio pequeño) y justifica.
- En `NOTAS.md`: la respuesta de entrevista, con el código de `Catalog` como ejemplo de cada una.

**02 🟢 Una operación más.** Agrega `insert(Product)` a `Catalog` en las cuatro implementaciones, devolviendo el id generado.
- Casos: la prueba de contrato de las cuatro; un SKU repetido da un error de unicidad en las cuatro.

**03 🟢 Una migración nueva.** Agrega `V3__stock.sql` con una tabla de existencias y sus datos, y una consulta que la una con
`product`.
- Casos: Flyway aplica tres migraciones; la consulta con JOIN funciona en las cuatro implementaciones.

**04 🟢 Commons DbUtils.** Implementa `Catalog` con `QueryRunner` y un `ResultSetHandler` (fija la versión).
- Casos: la prueba de contrato pasa; en un comentario, qué ahorra frente a JDBC puro.

**05 🟢 🎤 ¿Por qué un pool de conexiones?** Mide el costo de abrir una conexión nueva frente a pedirla al pool, y explica los
parámetros de Hikari (`maximumPoolSize`, `connectionTimeout`, `maxLifetime`).
- Casos: la medición con H2 en archivo; `aFullPoolMakesTheNextCallerWaitThenFail` explicada. En `NOTAS.md`: la
  respuesta.

**06 🟢 Transacciones con JDBI.** Una transferencia de stock entre dos productos con `jdbi.inTransaction`, que se deshace si
falla a la mitad.
- Casos: un fallo después de la primera actualización deja los dos valores como estaban.

**07 🟢 Mappers XML de MyBatis.** Pasa el mapper de anotaciones a XML con un `<resultMap>` y SQL dinámico con `<foreach>`.
- Casos: `bySkus(List<String>)` con `IN` generado; la prueba de contrato pasa.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Spring `JdbcClient` sin Spring.** Implementa `Catalog` con `JdbcClient` usado como librería (sin contenedor).
- Casos: la prueba de contrato pasa; en un comentario, el parecido con JDBI.

**09 🟡 🎤 ¿Cómo evitas la inyección SQL con SQL dinámico?** Muestra el error de concatenar un valor y cómo lo evita cada librería
(parámetros, `#{}` frente a `${}` en MyBatis, el DSL de jOOQ).
- Casos: una entrada maliciosa (`' OR '1'='1`) no devuelve todo en ninguna implementación; con `${}` de MyBatis, sí.
  En `NOTAS.md`: la respuesta.

**10 🟡 jOOQ con generación de código.** Genera las clases de jOOQ desde las migraciones de Flyway (con el plugin y H2 o
`DDLDatabase`) y reescribe `JooqCatalog` con ellas.
- Casos: renombrar una columna en una migración rompe la compilación de `JooqCatalog`.

**11 🟡 Paginación.** Paginación por `OFFSET` y por *keyset* (`WHERE id > ? ORDER BY id LIMIT ?`) en dos implementaciones, con
10,000 filas.
- Casos: las dos devuelven las mismas páginas; en `NOTAS.md`, por qué *keyset* no se degrada en las últimas páginas.

**12 🟡 Caché de MyBatis.** Muestra la caché de primer nivel (por sesión) y activa la de segundo nivel (por mapper), contando
consultas.
- Casos: dos consultas iguales en una sesión hacen una sola sentencia; en sesiones distintas, dos (o una con la de
  segundo nivel).

**13 🟡 🎤 ¿Qué hace un ORM que un SQL mapper no?** Compara con el catálogo en JPA (lección `persistence`): dirty checking,
caché, lazy loading, cascadas. Qué ganas y qué pierdes.
- En `NOTAS.md`: la respuesta con un ejemplo de N+1 que el SQL mapper no tiene (porque escribes el JOIN).

**14 🟡 Liquibase frente a Flyway.** Las mismas dos migraciones en Liquibase (changelog en YAML) y la comparación.
- En `NOTAS.md`: diferencias (SQL frente a changesets, rollback, contextos) y cuándo elegir cada una.

**15 🟡 Interceptores.** Un plugin de MyBatis que mide el tiempo de cada sentencia y un `StatementCustomizer` de JDBI que hace lo
mismo.
- Casos: los dos registran la sentencia y su duración.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 JDO con DataNucleus.** Implementa `Catalog` con JDO (DataNucleus): enhancement de bytecode, `PersistenceManager` y
JDOQL.
- Casos: la prueba de contrato pasa; en `NOTAS.md`, qué hace el enhancement y por qué JPA ganó la guerra de estándares.

**17 🟠 🎤 ¿Por qué HikariCP es rápido?** Lee el código de `ConcurrentBag` y `FastList` y explica las decisiones.
- En `NOTAS.md`: la respuesta; una prueba de carga con 50 hilos virtuales y un pool de 4.

**18 🟠 EclipseLink o Ebean.** Implementa `Catalog` con EclipseLink (weaving) o Ebean (query beans) y compáralo con Hibernate.
- En `NOTAS.md`: diferencias de configuración, SQL generado y cómo meten su "magia".

**19 🟠 Contra PostgreSQL real.** Corre la prueba de contrato contra PostgreSQL con Testcontainers (lección `testingtools`) y
arregla lo que se rompa.
- Casos: las cuatro implementaciones pasan en H2 y en PostgreSQL; en un comentario, cada diferencia de dialecto
  encontrada.

**20 🟠 Repositorios declarativos.** Un repositorio de Jakarta Data o de Micronaut Data (consultas generadas al compilar) sobre el
mismo esquema.
- En `NOTAS.md`: qué se genera, cuándo y cómo se compara con Spring Data.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Reactivo o hilos virtuales?** Compara R2DBC (o Vert.x SQL client) con JDBC sobre hilos virtuales [21] para 1,000
consultas concurrentes.
- En `NOTAS.md`: la medición y la respuesta ("¿sigue valiendo la pena el acceso reactivo con Loom?").

**22 🔴 Querydsl o Blaze-Persistence.** Consultas con tipos sobre JPA con Querydsl (fork de OpenFeign) o Blaze-Persistence (CTEs,
*keyset*), sobre las entidades de `persistence`.
- Casos: la misma búsqueda dinámica que `search`, con tipos y sin concatenar.

**23 🔴 Un mini SQL mapper.** Tu propio "MyBatis de bolsillo": SQL en anotaciones con parámetros por nombre (`:sku`), mapeo a
records por constructor y un proxy para la interfaz (lección `reflection`).
- Casos: la prueba de contrato pasa con tu mapper.

**24 🔴 Migraciones sin tiempo fuera de servicio.** Renombra una columna en tres migraciones compatibles (agregar, copiar,
quitar) mientras dos versiones de la app conviven.
- Casos: las dos versiones funcionan contra el esquema intermedio.

**25 🔴 Multi-tenant.** Un esquema por cliente con Flyway (`schemas`) y un `DataSource` que elige el esquema por petición.
- Casos: dos clientes no ven los datos del otro; una migración se aplica a todos los esquemas.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ La misma app con JDBC, JDBI, MyBatis, jOOQ, JPA y JDO.** SQL generado, consultas por petición y benchmark.
- Requisitos: el catálogo y los pedidos (con líneas) en las seis tecnologías detrás del mismo contrato; una petición
  típica ("pedidos de un cliente con sus líneas") en cada una; el SQL de cada una anotado con
  `Databases.recording`; un benchmark JMH con las seis.
- **Se verifica con:** la misma prueba de contrato en verde para las seis, el número de sentencias por petición de cada
  una (y el N+1 donde aparezca), y un `NOTAS.md` con la tabla de SQL, sentencias, tiempos y cuándo elegir cada una.

[↑ Volver al índice](#índice)
