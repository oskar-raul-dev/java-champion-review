# Caso de estudio: la Tienda

El caso común que usan las lecciones y los ejercicios cuando necesitan un dominio: una **tienda en línea ficticia
de pedidos y pagos** (decisión 14 de [`Decisions.md`](Decisions.md)). Recoge las piezas que el temario ya usaba
sueltas (`Money`, `Order.place`, `OrderService`) y les da entidades, invariantes y datos comunes, como Banco y
Mercado en `kotlin-for-java-devs`. Escrito el **12 de diciembre de 2026**, al cerrar B0; lo marcado con ⚠️ se decide
al implementar la primera lección que lo usa.

**Salto rápido:** [Decisiones](#decisiones) · [Convenciones](#convenciones) · [Entidades](#entidades) ·
[Flujo de un pedido](#flujo-de-un-pedido) · [Invariantes](#invariantes) · [Datos](#datos) ·
[Por lección](#qué-usa-cada-lección) · [Ruta 🎯](#la-ruta-prioritaria) · [Fuera](#fuera-de-alcance)

## Decisiones

| # | Decisión |
|---|---|
| 1 | **Un solo caso**, la Tienda: catálogo, inventario, carrito, pedidos, pagos, envíos y eventos. Da dominio (dinero, invariantes), concurrencia (stock, pagos duplicados), datos (transacciones, N+1) y diseño (capas, puertos) |
| 2 | **Es opcional por lección**: una lección lo usa cuando su tema gana con un dominio; los temas de mecanismo puro (`bytecode`, `gc`, `jit`, `classloading`) usan sus propios ejemplos |
| 3 | **Moneda base MXN**, con USD y EUR solo en los ejercicios de multimoneda y tipos de cambio |
| 4 | **Todo es ficticio y sintético**: productos, clientes y datos generados con semilla fija. Los códigos ISO de moneda y país sí son reales |
| 5 | **Java 21 puro en el núcleo**: records, sealed y `java.time`; nada de Spring. Lo que usa Lombok o JPA vive en su lección (`mapping`, `persistence`) |
| 6 | **El código del caso no se comparte entre secciones**: cada sección es un proyecto independiente (decisión 2), así que cada una trae la versión mínima que necesita del modelo, fiel a este documento ⚠️ |

## Convenciones

### `Money`

```java
public record Money(BigDecimal amount, Currency currency) implements Comparable<Money> { … }
```

- **Escala fija** a la de la moneda (`Currency.getDefaultFractionDigits()`: 2 en MXN, USD y EUR). El constructor
  compacto valida la escala; las fábricas `Money.of("12.50", MXN)` y `Money.ofCents(1250, MXN)` la normalizan. Así
  se evita la trampa de `equals` frente a `compareTo` (`2.0` y `2.00`).
- **Nunca desde `double`**: `new BigDecimal(0.1)` frente a `BigDecimal.valueOf(0.1)` es ejercicio de `basics`.
- `plus`, `minus`, `times(int)`, `negate`; operar monedas distintas lanza `IllegalArgumentException`.
- Redondeo **`HALF_EVEN`** por defecto; `HALF_UP` solo para comparar. Repartir un monto (descuentos, envío
  prorrateado) **sin perder centavos**: el residuo va a las primeras partes.
- En la base: `NUMERIC(19,4)` (`persistence`).

### Tiempo

- Instantes en UTC (`Instant`); se muestran en la zona del cliente solo al final.
- El almacén está en **`America/Mexico_City`** (sin horario de verano desde 2022) y los clientes de EE. UU. en
  `America/New_York` (con él): eso da las trampas de DST de `datetime`.
- Corte de envío a las 14:00 hora del almacén, de lunes a sábado, con un calendario de festivos ficticio.
- `Clock` inyectado en todo lo que dependa de "ahora".

### Identificadores

- Pedidos `ORD-` + 8 dígitos, pagos `PAY-…`, envíos `SHP-…`, crecientes.
- Productos por **SKU** `AAA-0000` (tres letras de categoría y cuatro dígitos), validado con regex en `strings`.
- Cada pago lleva una **clave de idempotencia** (UUID) que manda el cliente: cobrar dos veces el mismo pedido es el
  error que los ejercicios de concurrencia y de datos atrapan.
- Tipos de id propios (`record OrderId(long value)`) en lugar de `long` sueltos, desde `oop`.

## Entidades

| Entidad | Qué es | Notas |
|---|---|---|
| `Product` | SKU, nombre, categoría, precio (`Money`), peso | Inmutable (record) |
| `Customer` | Id, nombre, email, país, zona horaria | Datos personales sintéticos |
| `Stock` | Unidades disponibles y reservadas por SKU y almacén | Mutable y compartido: el centro de `concurrentcollections` y `locks` |
| `Cart` | Líneas (`SKU`, cantidad) de un cliente | Mutable, de un solo hilo |
| `Order` | Id, cliente, líneas, totales, estado, fechas | Se crea con `Order.place(...)`, que valida; estado como `enum` o `sealed` |
| `OrderLine` | SKU, cantidad, precio unitario congelado, descuento | El precio se copia al crear el pedido |
| `Payment` | Id, pedido, monto, medio (`Card`, `Transfer`, `Cash` como `sealed`), clave de idempotencia, estado | Los medios de pago llegan por `ServiceLoader` en `modules` |
| `Shipment` | Id, pedido, transportista, promesa y fecha real de entrega | Fechas en `datetime` |
| `OrderEvent` | `OrderPlaced`, `OrderPaid`, `OrderShipped`, `OrderCancelled` (sealed) | Para outbox, colas y logging |

## Flujo de un pedido

```text
Cart ──place──▶ Order(PLACED) ──reserve stock──▶ (RESERVED) ──pay──▶ (PAID) ──ship──▶ (SHIPPED) ──▶ (DELIVERED)
                      │                              │                   │
                      └──────────── cancel ──────────┴──── refund ───────┘──▶ (CANCELLED)
```

- `OrderService.place(cart)` reserva stock, calcula totales y publica `OrderPlaced`.
- El pago es asíncrono: un `PaymentGateway` simulado responde tarde, falla a veces y puede duplicar respuestas
  (`resilience`, `executors`, `loom`).
- **Publicar el evento y guardar en la base** es el problema del outbox (`concurrencyproblems`, `persistence`).

## Invariantes

1. Un pedido tiene al menos una línea, cantidades positivas y todas sus líneas en la misma moneda.
2. `total = Σ(precio × cantidad − descuento) + envío`, exacto al centavo.
3. El stock disponible nunca es negativo: **no hay sobreventa**, ni con 64 hilos reservando a la vez.
4. Un pedido se cobra **a lo sumo una vez** por clave de idempotencia.
5. Las transiciones de estado son solo las del flujo; un pedido `SHIPPED` no se cancela, se devuelve ⚠️.
6. Las fechas de pedido, pago y envío son crecientes.

## Datos

- Generados con semilla fija por una clase `ShopData` en cada sección que la use ⚠️: 200 productos en 8
  categorías, 1,000 clientes de MX y EE. UU., 50,000 pedidos en un año.
- Archivos de ejemplo según la lección: CSV de catálogo (`io`), catálogo XML grande (`xmltext`), logs de acceso
  (`io`, `logging`), esquema SQL con datos para PostgreSQL y MySQL en Docker (`12-data`).
- Datos "sucios" a propósito para los ejercicios de limpieza: precios con coma decimal, SKUs mal formados, nombres
  con NBSP y tildes descompuestas (`strings`).

## Qué usa cada lección

| Lección | Qué del caso |
|---|---|
| `unittesting` | Pruebas de `Money` y de un carrito como primeros ejercicios de TDD |
| `basics` | `Money`, redondeo, reparto sin perder centavos, totales |
| `strings` | Validar SKUs y emails con regex, normalizar nombres, la palabra con mayor puntaje sobre reseñas |
| `oop`, `patterns` | `Order.place`, ids tipados, estados `sealed`, medios de pago con `switch` exhaustivo |
| `immutability` | `Money`, `Order` y `OrderLine` inmutables (su ⚡) |
| `exceptions` | Jerarquía de errores de la tienda y traducción entre capas (su ⚡) |
| `collections`, `functional` | Ventas por categoría, top-k de productos, agrupaciones y estadísticas con streams |
| `datetime` | Promesas de entrega, corte de las 14:00, festivos y DST (su ⚡) |
| `io`, `serialization` | Catálogo CSV, logs grandes, `Order` serializado y migrado a JSON |
| `concurrentcollections`, `locks`, `jmm` | Reservas de stock sin sobreventa (⚡ de `concurrentcollections`) |
| `executors`, `loom`, `resilience` | Pasarela de pago lenta y caprichosa: timeouts, reintentos, idempotencia, límite de concurrencia |
| `concurrencyproblems` | Outbox, pagos duplicados en un worker con réplicas |
| `persistence`, `dataaccess` | Esquema de pedidos, `@Transactional`, N+1 en pedidos con líneas, locking optimista del stock |
| `mapping`, `codegen` | DTOs y mappers de pedidos |
| `modules` | La tienda en módulos `domain`, `persistence`, `app` (su ⚡) |
| `networking` | Existencias por UDP y precios por HTTP |
| `xmltext` | Catálogo XML grande y facturas en tres idiomas (su ⚡) |
| `platform` | Monitor de pedidos y caché por JMX (su ⚡) |
| `httpraw`, `servlets` | API HTTP mínima de catálogo y pedidos |
| `security` | Tarjetas cifradas atadas a su pedido, webhooks de la pasarela firmados con HMAC |
| `logging` | Logs estructurados con el id de pedido en el MDC |
| `solid`, `gof`, `peaa`, `architecture` | Revisión del `OrderService`, patrones en descuentos y pagos, hexagonal |
| `junit`, `mockito`, `testingtools` | La suite del `OrderService` (⚡ de `testingtools`) |
| `versions` | La app de pedidos en Java 8 que se migra a 21 (su ⚡) |
| `livecoding` | Retos cronometrados sobre pedidos y reseñas |

Las demás lecciones usan sus propios ejemplos (decisión 2 de este documento).

## La ruta prioritaria

Los ejercicios 🎯 de las lecciones de la ruta corta (decisión 10) usan el caso cuando la pregunta de entrevista ya
habla de él: el dinero en `basics`, el `equals` de entidades en `oop`, el stock en `locks`, la pasarela en
`executors` y `loom`, el outbox en `concurrencyproblems`, `@Transactional` y N+1 en `persistence`, la revisión del
`OrderService` en `solid` y `gof`. Se listan en orden en la "Ruta prioritaria" del README a medida que nacen.

## Fuera de alcance

- Spring, Spring Boot y cualquier framework web completo (decisión 11).
- Facturación electrónica real, impuestos por país, pasarelas de pago reales y datos personales reales.
- Microservicios: todo es un proceso Java; la mensajería se simula con colas en memoria.
