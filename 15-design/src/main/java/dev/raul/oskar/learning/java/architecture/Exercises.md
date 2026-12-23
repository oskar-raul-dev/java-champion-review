# Ejercicios: arquitectura dentro de un proceso Java

<!-- toc -->
## Índice

- [Ejercicios: arquitectura dentro de un proceso Java](#ejercicios-arquitectura-dentro-de-un-proceso-java)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `architecture` · **Guía:** [`docs/lessons/15-design/04-architecture.md`](../../../../../../../../../../docs/lessons/15-design/04-architecture.md) ·
> **Dónde se resuelven:** `architecture/practice/` (con subpaquetes `domain`, `application` y `adapters` cuando el
> ejercicio lo pida) y sus pruebas en el espejo de `src/test` · **Correr:**
> `./mvnw -f 15-design/pom.xml test -Dtest='**/architecture/practice/**/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. Sin framework: los adaptadores
> HTTP usan `com.sun.net.httpserver` y los de persistencia, JDBC sobre H2. ArchUnit se fija en `docs/Versions.md` al
> resolver el ejercicio que lo use.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Capas frente a hexagonal.** El mismo caso de uso en capas clásicas (controlador → servicio → DAO) y en
hexagonal (adaptador → caso de uso → puerto), y la diferencia en la dirección de las dependencias.
- En `NOTAS.md`: un diagrama de cada una y la respuesta de entrevista (en hexagonal, la persistencia depende del
  dominio, no al revés).

**02 🟢 Un adaptador de catálogo.** Implementa el puerto `Catalog` leyendo precios de un CSV, sin tocar el dominio ni el caso
de uso.
- Casos: el caso de uso funciona con el catálogo de CSV; un SKU que no está da el mismo error de dominio.

**03 🟢 Otro adaptador de entrada.** Un adaptador que lee pedidos de un archivo (uno por línea) y llama al caso de uso.
- Casos: un archivo de tres pedidos confirma tres; una línea inválida se reporta sin detener el resto.

**04 🟢 Value Objects del dominio.** Reemplaza `String customer` y `String sku` por `CustomerId` y `Sku` con validación.
- Casos: no se puede crear un `Order` con un cliente vacío ni una línea con un SKU mal formado.

**05 🟢 🎤 ¿Qué es un agregado?** Explica con `Order` qué protege la raíz del agregado y por qué las líneas no se modifican desde
afuera.
- Casos: una prueba que intenta modificar la lista de `lines()` y falla; en `NOTAS.md`, la regla "una transacción, un
  agregado".

**06 🟢 Eventos de dominio.** Agrega `OrderCancelled` y un suscriptor que manda un "correo" (lo anota en una lista) por cada
evento.
- Casos: confirmar y cancelar publican los dos eventos en orden; el suscriptor no está en el dominio.

**07 🟢 Composition root.** Arma la aplicación completa (HTTP + JDBC) en un solo lugar y otra configuración para pruebas
(memoria).
- Casos: las dos configuraciones pasan la misma prueba de punta a punta.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Specification.** Un patrón Specification para "pedidos grandes de clientes VIP" combinable con `and`, `or` y `not`, usado
por un repositorio.
- Firma: `interface Specification<T> { boolean isSatisfiedBy(T t); default Specification<T> and(...); }`
- Casos: combinaciones; el repositorio en memoria filtra con la especificación.

**09 🟡 🎤 Domain Service.** Una regla que no pertenece a un solo agregado (transferir stock entre dos almacenes) como servicio de
dominio.
- Casos: la transferencia respeta las invariantes de los dos almacenes; en `NOTAS.md`, cuándo una regla va en un
  servicio de dominio y cuándo en la entidad.

**10 🟡 Regla de dependencias más estricta.** Extiende `DependencyRules` para que los adaptadores no se importen entre sí y
que solo el composition root conozca a todos.
- Casos: una violación plantada (un adaptador HTTP que importa el JDBC) hace fallar la prueba.

**11 🟡 JPMS para las capas.** Lleva `domain`, `application` y `adapters` a tres módulos JPMS (lección `modules`) donde el
dominio exporta solo sus puertos.
- Casos: un adaptador que intenta usar una clase interna del dominio no compila.

**12 🟡 Outbox en el adaptador JDBC.** Guarda los eventos en una tabla `outbox` en la misma transacción que el pedido, y un
relay los publica (lección `persistence`).
- Casos: si la publicación falla, el evento queda en la tabla y se publica después; nunca se publica un pedido que no
  se guardó.

**13 🟡 🎤 CQRS de verdad.** Separa el modelo de escritura (agregados) del de lectura (una tabla o un mapa de "resumen de
pedidos por cliente" actualizado por eventos).
- Casos: confirmar un pedido actualiza la proyección; la consulta no toca el modelo de escritura. En `NOTAS.md`: cuándo
  vale la pena (y cuándo es sobrediseño).

**14 🟡 Event sourcing con instantáneas.** Agrega instantáneas al carrito con event sourcing: cada 100 eventos se guarda el
estado y la reconstrucción parte de la última.
- Casos: el estado con instantánea es igual al reconstruido desde cero; con 10,000 eventos, la reconstrucción es mucho
  más rápida.

**15 🟡 Pipes and filters.** El procesamiento de un pedido como cadena de filtros independientes (validar, calcular precio,
aplicar impuestos, publicar) conectados por colas.
- Casos: cambiar el orden o agregar un filtro no toca los demás; un pedido inválido se desvía a una cola de errores.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Microkernel con plugins.** Medios de pago como plugins cargados con `ServiceLoader` y classloaders aislados desde un
directorio (lección `modules`).
- Casos: un plugin nuevo en el directorio aparece sin recompilar; dos plugins con versiones distintas de una librería
  conviven.

**17 🟠 🎤 "Diseña el backend de una tienda".** La respuesta de entrevista de diseño: capas o hexagonal, agregados, eventos,
consistencia entre servicios, con el código de la lección como ejemplo.
- En `NOTAS.md`: el diseño con diagramas en texto y las decisiones con sus alternativas.

**18 🟠 Monolito modular.** Tres módulos de negocio (pedidos, pagos, inventario) en el mismo proceso que solo se hablan por
eventos y por interfaces públicas.
- Casos: el inventario no importa nada de pedidos; un pedido confirmado reserva stock vía un evento.

**19 🟠 Patrones de integración.** Un enrutador por tipo de mensaje, un agregador que junta las respuestas de dos servicios y un
*idempotent receiver* (EIP).
- Casos: un mensaje duplicado se procesa una sola vez; el agregador espera las dos respuestas o vence.

**20 🟠 Circuit breaker entre componentes.** Pon el circuit breaker de `resilience` delante del catálogo remoto y muestra que el
caso de uso falla rápido cuando el catálogo está caído.
- Casos: tras N fallos, el caso de uso responde con un error de dominio sin esperar al catálogo.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Clean, Onion o hexagonal?** Compara las tres con el mismo ejemplo y escribe la respuesta: qué tienen en común (la
regla de dependencias), qué cambia (los nombres y los círculos) y cuándo sobran.
- En `NOTAS.md`: la comparación y un contraejemplo donde la arquitectura sobra (un CRUD).

**22 🔴 Event sourcing persistente.** El almacén de eventos en H2 con concurrencia optimista por agregado (número de versión
esperado al agregar).
- Casos: dos escrituras concurrentes sobre el mismo carrito: una gana y la otra recibe conflicto y reintenta.

**23 🔴 Sagas.** Un proceso "pedido → pago → envío" con compensaciones (si el pago falla, se libera el stock), orquestado y
coreografiado.
- Casos: los dos estilos dejan el sistema consistente ante una falla en cada paso.

**24 🔴 Proyecciones reconstruibles.** Borra una proyección y reconstrúyela desde todos los eventos; agrega una proyección
nueva sobre eventos viejos.
- Casos: la proyección reconstruida es igual a la original; la nueva tiene datos desde el primer evento.

**25 🔴 ArchUnit.** Reemplaza las pruebas de `DependencyRules` por reglas de ArchUnit (capas, ciclos, nombres) y agrega una regla
de "las entidades no se exponen en los adaptadores".
- Casos: cada regla falla con una violación plantada y pasa sin ella.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Hexagonal + DDD de punta a punta.** El mismo dominio de pedidos con adaptadores CLI, HTTP y JDBC, reglas en ArchUnit y
un circuit breaker propio.
- Requisitos: un dominio rico (agregados `Order` y `Stock`, value objects, eventos, un servicio de dominio, una
  especificación); casos de uso como puertos de entrada; puertos de salida para persistencia, catálogo y notificación;
  adaptadores CLI, HTTP (`httpserver`) y JDBC; el catálogo remoto detrás de un circuit breaker propio; un composition
  root por configuración.
- **Se verifica con:** pruebas del dominio sin infraestructura, pruebas de contrato de cada puerto contra sus
  adaptadores (memoria y JDBC), pruebas de punta a punta por HTTP y CLI, y reglas de ArchUnit (el dominio no depende de
  nada; los adaptadores no se conocen entre sí; sin ciclos).

[↑ Volver al índice](#índice)
