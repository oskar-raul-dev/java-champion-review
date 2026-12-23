# Ejercicios: patrones de aplicaciones empresariales (Fowler)

<!-- toc -->
## Índice

- [Ejercicios: patrones de aplicaciones empresariales (Fowler)](#ejercicios-patrones-de-aplicaciones-empresariales-fowler)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `peaa` · **Guía:** [`docs/lessons/15-design/03-peaa.md`](../../../../../../../../../../docs/lessons/15-design/03-peaa.md) ·
> **Dónde se resuelven:** `peaa/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../peaa/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 15-design/pom.xml test -Dtest='**/peaa/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. Usa `Db` (H2 en memoria con
> contador de consultas): cada patrón se compara por cuántas veces va a la base. JPA y Hibernate están en la lección
> `persistence`; aquí se construye a mano lo que hacen por dentro.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Active Record frente a Data Mapper.** El mismo "subir el precio" con `ActiveProduct` y con `Product` +
`ProductMapper`, y cuándo elegir cada uno.
- Casos: los dos dejan el mismo precio en la base; en `NOTAS.md`, la respuesta de entrevista (dónde vive el SQL,
  qué tan parecido es el dominio a las tablas, qué se prueba sin base).

**02 🟢 Row Data Gateway.** Un objeto por **fila** (no por tabla) con `insert`, `update` y `delete`, y la diferencia con
Table Data Gateway.
- Firma: `final class ProductRowGateway`
- Casos: el ciclo completo; un `update` sobre una fila borrada no toca nada.

**03 🟢 Value Objects.** Agrega `Sku` y `Quantity` como value objects con validación, y úsalos en `Product`.
- Casos: un SKU inválido no se puede construir; dos `Sku` iguales son `equals`.

**04 🟢 Special Case para el stock.** Un `Stock` que devuelve "sin existencias" como caso especial en lugar de `null` o `0`
ambiguo.
- Casos: un SKU desconocido devuelve el caso especial; el código que lo usa no tiene un solo `if (x == null)`.

**05 🟢 🎤 ¿Qué es el Identity Map?** Muestra el problema que resuelve: sin él, dos lecturas del mismo producto dan dos
objetos y un cambio en uno no se ve en el otro.
- Casos: sin mapa, dos instancias con datos distintos tras modificar una; con mapa, una sola. En un comentario: el
  contexto de persistencia de Hibernate.

**06 🟢 Transaction Script que crece.** Escribe tres scripts que comparten una regla (el descuento máximo) y muestra la
duplicación; luego lleva la regla a un Domain Model.
- Casos: un cambio en la regla toca tres lugares en la versión de scripts y uno en la de dominio.

**07 🟢 Service Layer.** Una capa de servicio delgada (`ProductService`) que abre la transacción, usa el mapper y el
dominio, y no tiene reglas propias.
- Casos: el servicio orquesta; las reglas están en `Product`; una prueba del servicio con un mapper en memoria.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Dirty checking.** Un Unit of Work que detecta solo los objetos modificados (comparando con una copia del estado
cargado) en lugar de exigir `registerDirty`.
- Casos: cargar sin modificar no genera `UPDATE`; modificar uno de tres genera uno solo.

**09 🟡 🎤 Lazy Load en sus tres formas.** Implementa *virtual proxy*, *value holder* y *ghost* para las líneas de un
pedido.
- Casos: los tres cargan en el primer uso (cuenta consultas); en `NOTAS.md`, cuál usa Hibernate y qué es una
  `LazyInitializationException`.

**10 🟡 N+1 y su arreglo.** Arregla el N+1 de `LazyLines` cargando las líneas de varios pedidos en una consulta (`WHERE
order_id IN (...)`).
- Casos: 5 pedidos con el arreglo hacen 1 consulta de líneas; sin él, 5.

**11 🟡 Optimistic Offline Lock en una edición larga.** Un usuario abre un producto para editarlo, otro lo cambia, y el
primero guarda: detecta el conflicto y ofrece recargar.
- Casos: el conflicto se detecta con la versión; recargar y reaplicar el cambio funciona.

**12 🟡 Pessimistic Offline Lock.** Un "candado" de edición en una tabla (`product_lock` con dueño y vencimiento) para que
solo un usuario edite a la vez.
- Casos: un segundo usuario no consigue el candado; el candado vence solo.

**13 🟡 🎤 Repository frente a DAO.** Un `ProductRepository` con una interfaz de colección (`add`, `byId`, `matching(Spec)`)
sobre el mapper, y la diferencia con un DAO.
- Casos: las pruebas del dominio usan un repositorio en memoria; el de H2 pasa las mismas pruebas.

**14 🟡 Query Object.** Un objeto que arma una consulta de productos con criterios (`priceBelow`, `skuStartsWith`) y genera el
SQL con parámetros.
- Casos: combinaciones de criterios; un criterio con comilla no rompe (parámetros, no concatenación).

**15 🟡 Embedded Value.** Guarda `Money` como dos columnas (`price_cents`, `price_currency`) en la tabla de productos y
mapéalo de ida y vuelta.
- Casos: ida y vuelta correcta; una moneda nula en la base falla al cargar.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Herencia en tablas.** Mapea `Product` con dos subtipos (`Physical` con peso, `Digital` con tamaño de descarga) en las
tres estrategias: una tabla, una por clase y una por clase concreta.
- Casos: las tres cargan y guardan los dos subtipos; en `NOTAS.md`, el SQL de una consulta polimórfica en cada una.

**17 🟠 🎤 ¿Qué hace un ORM por debajo?** Escribe la respuesta de entrevista recorriendo los patrones de la lección con el
nombre que tienen en JPA (`EntityManager`, `persist`, `flush`, `@Version`, `FetchType.LAZY`).
- En `NOTAS.md`: la tabla patrón → JPA, y una prueba que muestre cada uno en H2.

**18 🟠 Association Table Mapping.** Productos con etiquetas (muchos a muchos) en una tabla intermedia, con carga y
actualización de la colección.
- Casos: agregar y quitar etiquetas genera los `INSERT` y `DELETE` mínimos.

**19 🟠 Registry.** Un registro para encontrar mappers por tipo sin pasarlos por todos lados, y por qué se prefiere la
inyección (lección `solid`).
- Casos: el registro funciona; una prueba muestra el problema de estado global que trae.

**20 🟠 Serialized LOB.** Guarda el carrito como un JSON en una columna `CLOB` y compáralo con tablas normalizadas para
consultas.
- Casos: ida y vuelta del carrito; una consulta "carritos con el SKU X" es fácil en las tablas y difícil en el LOB.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Domain Model anémico.** Toma un dominio con solo getters y setters y toda la lógica en servicios, y refactorízalo a
un Domain Model rico.
- En `NOTAS.md`: el antes y el después, y la respuesta de entrevista sobre el antipatrón.

**22 🔴 Unit of Work con orden de inserción.** Un Unit of Work que inserta padres antes que hijos (pedido antes que líneas)
aunque se registren al revés, ordenando por dependencias.
- Casos: registrar líneas antes que el pedido no viola la clave foránea.

**23 🔴 Front Controller y Page Controller.** Con `HttpServer` del JDK, implementa los dos estilos de despacho web (lección
`servlets`).
- Casos: el mismo sitio de tres páginas con cada estilo; en `NOTAS.md`, cuál es el `DispatcherServlet` de Spring.

**24 🔴 Remote Facade y DTO.** Una fachada remota de grano grueso (`OrderFacade.placeOrder(OrderDto)`) sobre el dominio de
grano fino, con DTOs (lección `mapping`).
- Casos: una llamada a la fachada hace todo; el dominio no sale de la fachada.

**25 🔴 Coarse-Grained Lock.** Un solo número de versión para un agregado (pedido con sus líneas): cambiar una línea
incrementa la versión del pedido.
- Casos: dos usuarios que cambian líneas distintas del mismo pedido chocan; el segundo recibe el conflicto.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Mini ORM sobre JDBC.** Data Mapper + Unit of Work + Identity Map + Lazy Load + Optimistic Lock, configurado con
anotaciones.
- Firma: anotaciones `@Entity`, `@Id`, `@Column`, `@Version`, `@OneToMany(lazy = true)`; y
  `final class Session implements AutoCloseable { <T> T find(Class<T> type, Object id); void persist(Object o); void flush(); }`
- Requisitos: el mapeo se lee por reflexión de las anotaciones; `find` usa el Identity Map de la sesión; `flush`
  escribe lo nuevo y lo modificado (dirty checking por comparación) en una transacción; las colecciones `lazy` cargan
  en el primer acceso; `@Version` detecta conflictos.
- **Se verifica con:** pruebas sobre H2 que cuentan consultas (un `find` repetido hace una; un `flush` sin cambios, cero;
  una colección lazy no consultada, cero) y que provocan un conflicto de versión; y una comparación en `NOTAS.md` con
  lo que hace Hibernate en la lección `persistence`.

[↑ Volver al índice](#índice)
