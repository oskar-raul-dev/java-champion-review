# Ejercicios: patrones de diseño (los 23 del GoF)

<!-- toc -->
## Índice

- [Ejercicios: patrones de diseño (los 23 del GoF)](#ejercicios-patrones-de-diseño-los-23-del-gof)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `gof` · **Guía:** [`docs/lessons/15-design/02-gof.md`](../../../../../../../../../../docs/lessons/15-design/02-gof.md) ·
> **Dónde se resuelven:** `gof/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../gof/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 15-design/pom.xml test -Dtest='**/gof/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta: los nueve patrones
> más preguntados y cuándo no usarlos) · **🎤** = pregunta típica de entrevista · **⚡** = miniproyecto que cierra la
> lección (segunda parte del rescate de legado de `solid`) · `[9]` = versión de Java · `EJ-NN` = ítem de *Effective
> Java*. Cada ejercicio trae firma sugerida y los casos que su prueba debe cubrir como mínimo. Para cada patrón, la
> pregunta de fondo es la misma: qué problema resuelve, cómo se ve en Java 21 y cuándo es demasiado.

**Prioritarios (🎯):** 01, 05, 08, 12, 16, 20. **Entrevista (🎤):** 01, 05, 08, 12, 16, 20, 23.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎯 🎤 Singleton de cuatro formas.** Escribe un singleton con campo estático ansioso, inicialización perezosa
con *holder*, *double-checked locking* con `volatile` y `enum`, y rómpelos.
- Firma: cuatro clases `EagerConfig`, `HolderConfig`, `DclConfig`, `EnumConfig`
- Casos: la reflexión (`setAccessible` sobre el constructor privado) crea una segunda instancia en los tres primeros y
  no en el `enum`; la serialización crea otra si no hay `readResolve`. En un comentario: por qué el DCL sin
  `volatile` está roto (lección `jmm`), EJ-3 y por qué el problema real es el estado global.

**02 🟢 Fábricas estáticas con nombre.** Para `Money`, escribe `of`, `ofCents`, `zero` y `parse`, con caché para
`zero` de cada moneda.
- Firma: `record Money(...) { static Money of(String amount, Currency c); static Money zero(Currency c); }`
- Casos: `zero(MXN)` devuelve siempre la misma instancia; `parse("12.50 MXN")` equivale a `of("12.50", MXN)`; un
  constructor no podría tener dos firmas `(String, Currency)` con significados distintos. En un comentario: EJ-1.

**03 🟢 Builder frente a record.** Un `Shipment` con cuatro campos obligatorios y cinco opcionales: escríbelo con un
builder y con un record más métodos `with...`.
- Firma: `final class Shipment` con `Builder`, y `record ShipmentRecord(...)` con `withNote`, `withInsurance`
- Casos: las dos versiones validan lo mismo; el builder valida reglas entre campos en `build()`. En un comentario:
  cuándo elegir cada una, y qué propone JEP 468 (expresiones `with` para records, todavía sin
  fecha).

**04 🟢 Adapter de una API vieja.** Adapta un `java.util.Date` y un `Calendar` de una API legada a `java.time`, y una
`Enumeration` a un `Iterator`.
- Firma: `static Instant toInstant(Date d)`, `static <T> Iterator<T> adapt(Enumeration<T> e)`
- Casos: ida y vuelta sin perder milisegundos; el `Iterator` lanza `NoSuchElementException` al final. En un
  comentario: `Collections.list`, `Enumeration.asIterator` [9] y `Date.toInstant` [8], adaptadores que ya trae el
  JDK.

**05 🟢 🎯 🎤 Strategy con lambdas.** Reescribe tres estrategias de descuento (por porcentaje, por cupón y "3×2")
como clases y como lambdas, y elige en tiempo de ejecución desde la configuración.
- Firma: `interface DiscountStrategy extends ToLongFunction<Cart>` y `static DiscountStrategy from(String config)`
- Casos: las dos versiones dan lo mismo; una estrategia nueva no toca el código que las usa. En un comentario: cuándo
  una estrategia merece clase propia (estado, varios métodos, nombre en el log).

**06 🟢 Decorator de `java.io`.** Arma una cadena de decoradores para leer un CSV comprimido: `FileInputStream` →
`GZIPInputStream` → `InputStreamReader` → `BufferedReader`, y escribe un decorador propio que cuente líneas.
- Firma: `final class CountingReader extends FilterReader`
- Casos: lee un CSV gzip de prueba; el contador da las líneas correctas; cerrar el de afuera cierra toda la cadena.

**07 🟢 Template Method en el JDK.** Implementa una `List` de solo lectura de los días de un pedido (fecha de
creación a entrega) extendiendo `AbstractList`.
- Firma: `final class DateRange extends AbstractList<LocalDate>`
- Casos: solo `get` y `size`; `contains`, `indexOf`, `iterator`, `subList` y `equals` funcionan solos; `add` lanza
  `UnsupportedOperationException`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 🎯 🎤 Observer sin fugas.** Un bus de eventos del pedido con suscripción tipada por clase de evento, orden de
entrega y desuscripción.
- Firma: `final class EventBus { <E> Subscription subscribe(Class<E> type, Consumer<? super E> listener); void publish(Object event); }`
- Casos: un oyente de `OrderEvent` recibe `OrderPlaced` y `OrderPaid` (jerarquía sellada); uno de `OrderPaid` solo
  ese; un oyente que lanza no impide que los demás reciban; tras `close()` de la suscripción, una `WeakReference` al
  oyente se limpia (lección `memory`).

**09 🟡 Proxy dinámico de métricas.** Con `java.lang.reflect.Proxy`, un proxy genérico que mide cuánto tarda cada
método de cualquier interfaz y cuenta excepciones.
- Firma: `static <T> T timed(Class<T> api, T target, Map<String, LongSummaryStatistics> stats)`
- Casos: tras 100 llamadas a `Catalog.priceOf`, las estadísticas tienen 100 muestras; una excepción del objeto real
  llega al llamador sin envolver (no `UndeclaredThrowableException`). En un comentario: por qué no funciona con
  clases (Spring usa CGLIB o ByteBuddy).

**10 🟡 Composite con operaciones.** Extiende `CatalogItem` con peso y con "aplanar" (la lista de productos de un
paquete anidado), con sealed y switch.
- Firma: `static long weightGrams(CatalogItem item)`, `static List<Product> flatten(CatalogItem item)`
- Casos: un paquete con tres niveles; un paquete vacío; un producto repetido en dos subpaquetes aparece dos veces.

**11 🟡 Command con cola y reintento.** Comandos de la Tienda (`ReserveStock`, `ChargePayment`, `SendEmail`) en una
cola que los ejecuta, reintenta los que fallan y guarda los que fallan tres veces en una "cola muerta".
- Firma: `interface ShopCommand { void execute() throws Exception; String id(); }` y `final class CommandQueue`
- Casos: un comando que falla dos veces y luego funciona se ejecuta tres veces; uno que siempre falla termina en la
  cola muerta; los comandos son datos (records) que se pueden serializar.

**12 🟡 🎯 🎤 State con sealed.** Reescribe `OrderState` con una interfaz sellada donde cada estado es un record con
sus datos propios (`Paid(paymentId)`, `Shipped(trackingNumber)`, `Cancelled(reason)`).
- Firma: `sealed interface OrderStatus permits Placed, Paid, Shipped, Delivered, Cancelled`
- Casos: las transiciones válidas devuelven el nuevo estado con sus datos; las inválidas no compilan o fallan con un
  mensaje claro; un `switch` exhaustivo calcula el texto para el cliente. En un comentario: `enum` frente a
  `sealed` para State.

**13 🟡 Chain of Responsibility de filtros.** Una cadena de filtros HTTP simulada (autenticación, límite de peticiones,
log), donde cada filtro puede cortar o pasar al siguiente.
- Firma: `interface Filter { Response handle(Request r, Chain next); }`
- Casos: sin token corta en autenticación (401) y el log lo registra igual; el orden de la cadena cambia el
  resultado. En un comentario: los filtros de servlets (lección `servlets`).

**14 🟡 Facade para el checkout.** Una fachada `Checkout.pay(cartId)` que coordina stock, precios, pago y correo, y
sus pruebas con dobles.
- Firma: `final class Checkout { Receipt pay(String cartId); }`
- Casos: el flujo feliz; sin stock no cobra; si el cobro falla, libera el stock. En un comentario: fachada frente a
  "clase dios" (cuándo una fachada empieza a tener lógica propia).

**15 🟡 Flyweight medido.** Un catálogo de un millón de líneas de pedido que repiten 200 SKUs: compara la memoria con
`String` nuevos por línea y con un flyweight (mapa de SKUs compartidos o `intern`).
- Firma: `static long[] memory(int lines)` (con JOL si lo agregas, o con `Runtime` y márgenes amplios)
- Casos: la versión compartida usa mucha menos memoria para las cadenas. En un comentario: la caché de `Integer` y
  el pool de `String` como flyweights del JDK.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎯 🎤 Cuándo no usar un patrón.** Un código "sobrediseñado" con `AbstractShippingStrategyFactoryBean`, un
singleton para la configuración y un visitor para dos tipos. Simplifícalo.
- Firma: `NOTAS.md` con el antes y el después, y las pruebas que pasan en las dos versiones
- Casos: la versión simple tiene menos de la mitad de las líneas; las pruebas no cambian. En un comentario por
  patrón quitado: qué problema resolvía y por qué aquí no existe.

**17 🟠 Visitor completo frente a sealed.** Un AST de reglas de descuento (`And`, `Or`, `Not`, `MinTotal`,
`HasSku`) con tres operaciones (evaluar, imprimir, simplificar) en dos versiones: Visitor clásico y sealed + switch.
- Firma: `interface RuleVisitor<R>` y `sealed interface Rule`
- Casos: las dos versiones dan lo mismo; `simplify` quita dobles negaciones; agregar `MaxItems` en la sellada rompe
  la compilación de cada switch.

**18 🟠 Abstract Factory.** Una familia de componentes para dos pasarelas de pago (cliente, firmador y parser de
respuestas que deben ir juntos) y la prueba de que no se mezclan.
- Firma: `interface GatewayKit { Client client(); Signer signer(); ResponseParser parser(); }`
- Casos: cada kit produce piezas compatibles; una configuración elige el kit; mezclar piezas de dos kits no compila si
  usas tipos genéricos o falla en una prueba. En un comentario: `DocumentBuilderFactory` en el JDK.

**19 🟠 Mediator.** Un formulario de checkout con campos que dependen entre sí (país → estados, método de envío →
costo, cupón → total), coordinados por un mediador en lugar de referencias cruzadas.
- Firma: `final class CheckoutForm` y `interface Field`
- Casos: cambiar el país reinicia el estado y recalcula el envío; los campos no se conocen entre sí. En un
  comentario: el `ExecutorService` como mediador entre productores y hilos.

**20 🟠 🎯 🎤 Los nueve patrones en una página.** Para los nueve patrones 🎯 de la guía, escribe la respuesta de
entrevista de 30 segundos: problema, forma moderna, ejemplo en el JDK y cuándo no usarlo.
- Firma: `NOTAS.md` y `Ex20NinePatternsTest` con una prueba por patrón que use el ejemplo del JDK
- Casos: nueve pruebas, cada una en menos de 15 líneas.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 Interpreter.** Un mini lenguaje de reglas de promoción (`total > 500 and sku in [CAF-0001, CAF-0002]`) con
tokenizador, parser recursivo descendente y evaluación sobre un pedido.
- Firma: `static Rule parse(String text)` y `boolean Rule.test(Order o)`
- Casos: precedencia de `and` sobre `or`; paréntesis; un error de sintaxis da la posición. En un comentario:
  `java.util.regex.Pattern` como intérprete del JDK.

**22 🔴 Memento.** Deshacer y rehacer ilimitados en el carrito con mementos inmutables (records) en lugar de comandos,
y una comparación de memoria con la versión de comandos.
- Firma: `final class CartHistory { void save(Cart c); Cart undo(); Cart redo(); }`
- Casos: deshacer cinco veces y rehacer tres; un cambio después de deshacer borra el futuro; los mementos no exponen
  el estado mutable.

**23 🔴 🎤 Revisión de patrones en un PR.** Un PR que agrega un `PaymentServiceLocator` estático, un singleton con
estado mutable para las tasas de cambio y herencia para reusar el cálculo de impuestos. Escribe la revisión.
- Firma: `NOTAS.md` (la revisión como comentarios de PR) y `Ex23ReviewTest`
- Casos: una prueba por antipatrón que muestra el problema (pruebas que se afectan entre sí, dependencias ocultas,
  una subclase que rompe al padre) y la versión propuesta.

**24 🔴 Bridge.** Notificaciones con dos dimensiones que cambian por separado (tipo de mensaje: pedido, pago, envío;
canal: correo, SMS, push) sin una clase por combinación.
- Firma: `abstract class Notification { protected final Channel channel; }` y `interface Channel`
- Casos: 3 × 3 combinaciones con 6 clases, no 9; un canal nuevo no toca los mensajes. En un comentario: el `Driver` de
  JDBC como bridge.

**25 🔴 Pipeline con patrones.** El procesamiento de un pedido como pipeline: validación (Chain), precio (Decorator),
pago (Strategy), eventos (Observer) y estados (State), con cada etapa probada por separado.
- Firma: `final class OrderPipeline { Result process(Order o); }`
- Casos: un pedido feliz atraviesa todo; uno inválido se corta en la validación sin cobrar; cambiar la estrategia de
  pago no toca el resto.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Rescate de legado (parte 2: refactor guiado por patrones).** Sobre el `OrderManager` de 1,500 líneas del ⚡ de
`solid`, ya cubierto por pruebas de caracterización y separado por responsabilidades, aplica patrones donde resuelven
un problema que el código muestra, y solo ahí.
- Firma: los paquetes de `practice/rescue/` del ⚡ de `solid`, refactorizados
- Requisitos: al menos cinco patrones aplicados (por ejemplo, Strategy para envíos, State para el pedido, Observer o
  outbox para los correos, Decorator para precios, Factory para medios de pago), cada uno justificado en `NOTAS.md`
  con el olor que quita y la prueba que lo protege; al menos dos patrones que **decidiste no aplicar** y por qué; un
  diagrama de clases (texto o Mermaid) del antes y el después.
- **Se verifica con:** las mismas pruebas de caracterización de la parte 1, en verde; las métricas de acoplamiento del
  ejercicio 25 de `solid` antes y después, en `NOTAS.md`.

[↑ Volver al índice](#índice)
