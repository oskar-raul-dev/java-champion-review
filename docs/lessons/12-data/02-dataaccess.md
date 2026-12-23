# 02 · `dataaccess` — Más allá de JPA

<!-- toc -->
## Índice

- [02 · `dataaccess` — Más allá de JPA](#02--dataaccess--más-allá-de-jpa)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un contrato, cuatro librerías](#1-un-contrato-cuatro-librerías)
    - [2. JDBC puro y JDBI](#2-jdbc-puro-y-jdbi)
    - [3. MyBatis: el SQL en el mapper](#3-mybatis-el-sql-en-el-mapper)
    - [4. jOOQ: el SQL como código](#4-jooq-el-sql-como-código)
    - [5. El pool: HikariCP](#5-el-pool-hikaricp)
    - [6. Migraciones con Flyway](#6-migraciones-con-flyway)
    - [7. El resto del mapa](#7-el-resto-del-mapa)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `12-data` · **Paquete:** `dev.raul.oskar.learning.java.dataaccess` · **Lección:** 53 de 79
**Enlaces:** [temario](../../Temario.md#12--dataaccess--más-allá-de-jpa-sql-mappers-dsls-jdo-y-otros-orm) · [ejercicios](../../../12-data/src/main/java/dev/raul/oskar/learning/java/dataaccess/Exercises.md) · [código](../../../12-data/src/main/java/dev/raul/oskar/learning/java/dataaccess/) · [pruebas](../../../12-data/src/test/java/dev/raul/oskar/learning/java/dataaccess/DataaccessTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué hay más allá de JPA y cuándo conviene cada opción: el mismo catálogo con JDBC puro, JDBI, MyBatis y jOOQ, sobre
un pool HikariCP y un esquema migrado con Flyway. Se comparan el SQL que cada una escribe o genera, cómo mapea, qué se
descubre al compilar y qué en runtime, y cómo mete su "magia". El resto del ecosistema (otros ORM, JDO, repositorios
declarativos, reactivo) queda en el mapa y en los ejercicios.

[↑ Volver al índice](#índice)

## Teoría

### 1. Un contrato, cuatro librerías

`Catalog` tiene cuatro operaciones: buscar por SKU, un rango, una agregación con `GROUP BY` y una búsqueda con
**filtros opcionales** (SQL dinámico). Las cuatro implementaciones pasan la **misma prueba de contrato**
(`SameAnswers`: `lookupsAndRanges`, `groupBy`, `dynamicSql`), incluido un comodín `%` en la entrada. Lo que cambia es
el SQL. `Databases.recording` envuelve el `DataSource` en un proxy que anota cada `prepareStatement`:

| Librería | SQL de `search("café", null)` |
|---|---|
| JDBC, JDBI | `... FROM product WHERE 1 = 1 AND LOWER(name) LIKE ? ORDER BY sku` (concatenado a mano) |
| MyBatis | `... FROM product WHERE LOWER(name) LIKE ? ORDER BY sku` (`<where>` quita el primer `AND`) |
| jOOQ | `... where (lower(name) like ('%' \|\| replace(... '!%' ...) \|\| '%') escape '!') ...` |

### 2. JDBC puro y JDBI

- **JDBC puro** (`JdbcCatalog`): todo a la vista y todo a mano: conexión, sentencia, parámetros, `ResultSet` y mapeo.
  El SQL dinámico se arma concatenando el texto, pero los **valores siempre van como parámetros** (`?`). Concatenar un
  valor es inyección SQL (ejercicio 9).
- **JDBI 3** (`JdbiCatalog`): el mismo SQL, sin la ceremonia. Tiene una API fluida (`handle.createQuery(...).bind(...)`)
  y **SQL Objects**: interfaces con `@SqlQuery` que JDBI implementa con un **proxy dinámico**
  (`sqlObjectsAndMappersAreDynamicProxies`; la técnica está en `reflection`).

### 3. MyBatis: el SQL en el mapper

MyBatis, sucesor de iBatis, pone el SQL en el **mapper**: anotaciones aquí y XML en proyectos grandes. Mapea el
resultado a records por constructor (`@ConstructorArgs`). El SQL dinámico usa `<script>` con `<where>` e `<if>`, y
`<where>` arregla el `AND` sobrante, sin el truco de `1 = 1`
(`jdbcAndJdbiConcatenateMyBatisUsesWhereAndIf`). El mapper también es un proxy (`MapperProxy`). Cuidado con
`#{valor}` (parámetro) frente a `${valor}` (texto pegado: inyección).

→ [MyBatis: mappers y SQL dinámico][mybatis]

### 4. jOOQ: el SQL como código

jOOQ escribe el SQL como código Java (`db.select(...).from(PRODUCT).where(...)`) y lo **traduce al dialecto** de la
base (`jooqEscapesWildcardsAndRendersPerDialect`): la misma consulta con `limit 2` en MySQL y SQLite, y
`fetch next 2 rows only` en PostgreSQL y H2. El SQL dinámico es componer objetos `Condition` desde `noCondition()`.
`contains()` **escapa los comodines** de la entrada, algo que las versiones a mano no hacen. Aquí las tablas se
declaran a mano; en un proyecto se **generan desde el esquema**, y entonces una columna renombrada rompe la
compilación (ejercicio 10). La licencia es dual: la edición open source cubre las bases open source. jOOQ imprime un
logotipo la primera vez; `JooqCatalog` lo apaga con `org.jooq.no-logo`.

→ [Manual de jOOQ][jooq]

### 5. El pool: HikariCP

Abrir una conexión real cuesta: TCP, autenticación y sesión. Un **pool** las reutiliza. HikariCP es el pool por
defecto de Spring Boot. Con `maximumPoolSize = 2` y dos conexiones en uso, el tercero que pide **espera**
`connectionTimeout` (250 ms, el mínimo) y falla con `SQLTransientConnectionException`
(`aFullPoolMakesTheNextCallerWaitThenFail`). Un pool chico con hilos virtuales hace cola aquí. Por qué Hikari es
rápido (`ConcurrentBag`, `FastList`) es el ejercicio 17.

→ [HikariCP: configuración][hikari]

### 6. Migraciones con Flyway

El esquema vive en `src/main/resources/db/migration/` como scripts versionados: `V1__catalog.sql` y
`V2__orders.sql`. Flyway aplica los pendientes en orden y los registra en `flyway_schema_history`, con su suma de
verificación (`theLessonSchemaHasTwoAppliedMigrations`). Aplicar dos veces no repite nada. **Editar una migración ya
aplicada** hace fallar `validate()` con "checksum mismatch"
(`flywayRecordsEachMigrationAndRefusesAnEditedOne`): los cambios van siempre en una migración nueva. Flyway avisa que
H2 2.6 es más nuevo que la última versión que verificó (2.5). Funciona, y `simplelogger.properties` calla ese aviso.

→ [Flyway: migraciones][flyway]

### 7. El resto del mapa

| Familia | Ejemplos | En los ejercicios |
|---|---|---|
| JDBC con ayudas | Commons DbUtils, Spring `JdbcTemplate` y `JdbcClient`, Sql2o | 4, 8 |
| SQL mappers | MyBatis (XML, caché, plugins), MyBatis Dynamic SQL, Doma 2 | 7, 12, 15 |
| DSLs con tipos | jOOQ (con generación), Querydsl (fork OpenFeign), Blaze-Persistence | 10, 22 |
| Otros ORM | EclipseLink (weaving), OpenJPA, Ebean, Cayenne | 18 |
| JDO | Apache JDO 3.2 y DataNucleus (enhancement, JDOQL) | 16 |
| Repositorios declarativos | Spring Data, Micronaut Data, Panache, Jakarta Data 1.0 | 20 |
| Reactivo | R2DBC, Hibernate Reactive, Vert.x SQL; ¿vale la pena con hilos virtuales? | 21 |

La tabla con el estado de cada librería (última versión y actividad) está en el
[temario](../../Temario.md#12--dataaccess--más-allá-de-jpa-sql-mappers-dsls-jdo-y-otros-orm).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 12-data/pom.xml exec:java -Dlesson=dataaccess            # la misma búsqueda con las cuatro y su SQL
./mvnw -f 12-data/pom.xml test -Dtest='DataaccessTest'              # las pruebas de la lección
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `db/migration/V1__catalog.sql` y `V2__orders.sql`; luego `Databases.java`.
2. `Catalog.java` y `JdbcCatalog.java`.
3. `JdbiCatalog.java`, `MyBatisCatalog.java` y `JooqCatalog.java`, en ese orden.
4. `DataaccessTest.java`; luego `Main` para ver el SQL de cada una.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Catalog.java` | El contrato y sus records | `bySku`, `cheaperThan`, `totalsByCustomer`, `search` | `DataaccessTest.SameAnswers` |
| `Databases.java` | Pool, migraciones y un `DataSource` que anota el SQL | `pool`, `migrate`, `recording` | `DataaccessTest.PoolAndMigrations` |
| `JdbcCatalog.java` | JDBC puro | `query` | `SameAnswers` |
| `JdbiCatalog.java` | API fluida y SQL Objects | `ProductQueries`, `queries` | `SameAnswers`, `sqlObjectsAndMappersAreDynamicProxies` |
| `MyBatisCatalog.java` | Mapper con anotaciones y `<script>` | `ProductMapper`, `sessions` | `SameAnswers`, `TheSqlEachOneSends` |
| `JooqCatalog.java` | DSL de SQL sin generación de código | `PRODUCT`, `SKU`, `search` | `SameAnswers`, `jooqEscapesWildcardsAndRendersPerDialect` |
| `db/migration/*.sql` | Migraciones de Flyway | — | `theLessonSchemaHasTwoAppliedMigrations` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JDBI 3][jdbi], [MyBatis][mybatis], [jOOQ][jooq], [HikariCP][hikari] y [Flyway][flyway].

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 18 pruebas (`DataaccessTest`, 12 de ellas de contrato: 3 × 4 librerías); JDBI, MyBatis, jOOQ, HikariCP y
  Flyway fijados en `12-data`; 25 ejercicios (6 🎤) y su ⚡ (la misma app con seis tecnologías); 0 resueltos en
  `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jdbi]: https://jdbi.org/
[mybatis]: https://mybatis.org/mybatis-3/dynamic-sql.html
[jooq]: https://www.jooq.org/doc/latest/manual/
[hikari]: https://github.com/brettwooldridge/HikariCP
[flyway]: https://documentation.red-gate.com/fd/migrations-271585107.html
