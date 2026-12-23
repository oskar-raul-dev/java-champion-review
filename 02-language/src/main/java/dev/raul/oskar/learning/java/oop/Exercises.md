# Ejercicios: clases, herencia e inicialización

<!-- toc -->
## Índice

- [Ejercicios: clases, herencia e inicialización](#ejercicios-clases-herencia-e-inicialización)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `oop` · **Guía:** [`docs/lessons/02-language/03-oop.md`](../../../../../../../../../../docs/lessons/02-language/03-oop.md) ·
> **Dónde se resuelven:** `oop/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../oop/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/oop/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección (compartido con `patterns`) · `[17]` = versión de
> Java en que llegó · `EJ-NN` = ítem de *Effective Java*. Cada ejercicio trae firma sugerida y los casos que su prueba
> debe cubrir como mínimo. El dominio es el de la [Tienda](../../../../../../../../../../docs/Casos.md).

**Prioritarios (🎯):** 02, 08, 11, 14, 17, 23. **Entrevista (🎤):** 02, 08, 11, 12, 20, 25.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 Fábricas estáticas.** Una clase `Sku` con constructor privado y tres fábricas: `of(String)` (valida
`AAA-0000`), `parse(String)` (tolera minúsculas y espacios) y `random(RandomGenerator)`. EJ-1.
- Firma: `final class Sku { static Sku of(String text); static Sku parse(String text); static Sku random(RandomGenerator r); }`
- Casos: válido, inválido (lanza con el texto), `parse(" ele-0042 ")`, `random` con semilla fija da siempre el mismo.

**02 🟢 🎯 🎤 Orden de inicialización.** Predice y luego demuestra con una prueba qué se imprime al hacer `new B()`
dos veces, con `A` y `B extends A` que tienen bloque `static`, campo con inicializador, bloque de instancia y
constructor.
- Firma: `Ex02InitOrderTest` (las clases dentro de la prueba, registrando en una lista).
- Casos: la lista completa del primer `new B()` y la del segundo (sin los `static`). Explica en un comentario cuándo
  se inicializa una clase (JLS §12.4.1) y por qué `B.class` no la inicializa pero `B.CONSTANTE_NO_FINAL` sí.

**03 🟢 Clase utilitaria.** `PriceFormat` con constructor privado que lanza `AssertionError`, y sus métodos
estáticos. EJ-4.
- Firma: `final class PriceFormat { static String format(long cents); }`
- Casos: `1250 → "$12.50"`, `5 → "$0.05"`, negativo; una prueba que intenta instanciarla por reflexión y recibe el
  `AssertionError` envuelto.

**04 🟢 `toString` sin datos sensibles.** Un `record Customer(String name, String email, String cardNumber)` cuyo
`toString` enmascara la tarjeta y el email. EJ-12.
- Firma: `record Customer(…)` con `toString` propio.
- Casos: `"Customer[name=Ana, email=a***@correo.mx, card=************4242]"`; email corto; tarjeta `null`.

**05 🟢 Ids tipados.** `OrderId`, `CustomerId` y `PaymentId` como records, y un método que recibe los tres; demuestra
que pasarlos en otro orden no compila (en un comentario, con el error copiado). EJ-62.
- Firma: `static String receipt(OrderId order, CustomerId customer, PaymentId payment)`
- Casos: formato `ORD-00000042`; ids no positivos lanzan; los records como llave de un `HashMap`.

**06 🟢 Enum con datos.** `Category` con nombre visible, prefijo de SKU y tasa de IVA por constante; buscar por
prefijo sin usar `ordinal`. EJ-34, EJ-35.
- Firma: `enum Category { …; static Optional<Category> byPrefix(String prefix); }`
- Casos: `"ELE"` → `ELECTRONICS`; prefijo desconocido; `values()` en orden de declaración.

**07 🟢 `EnumSet` como banderas.** Permisos de un usuario con `EnumSet<Permission>` en lugar de bits en un `int`.
EJ-36.
- Firma: `static boolean canRefund(Set<Permission> permissions)`
- Casos: con y sin el permiso; `EnumSet.allOf`, `complementOf`; explica en un comentario por qué por dentro es un
  `long` (`RegularEnumSet`).

**08 🟢 🎯 🎤 `equals` y `hashCode`.** Escribe `equals` y `hashCode` a mano para `final class Address` (calle,
ciudad, código postal) y demuestra las cinco propiedades del contrato con pruebas. EJ-10, EJ-11.
- Firma: `final class Address`
- Casos: reflexiva, simétrica, transitiva, consistente, `x.equals(null) == false`; dos `Address` iguales en un
  `HashSet` son uno solo; olvidar `hashCode` (comenta tu implementación y muestra que el `HashSet` guarda dos).

[↑ Volver al índice](#índice)

## 🟡 Medios

**09 🟡 El método sobrescrito en el constructor.** Una clase base `Report` cuyo constructor llama a `title()`, y una
subclase `SalesReport` que lo sobrescribe usando un campo propio. Demuestra el `null` y arréglalo de dos formas
(fábrica estática, o `final` y plantilla). EJ-19.
- Firma: `abstract class Report { Report(); abstract String title(); }`
- Casos: el título sale `"Ventas de null"` con la versión rota; las dos versiones arregladas dan el título correcto.

**10 🟡 Clase interna y fuga.** Un `OrderScreen` que registra un listener como clase interna en un `EventBus`
estático; demuestra con una `WeakReference` y `System.gc()` que la pantalla no se libera, y arréglalo con una clase
anidada `static` o quitando el listener. EJ-24.
- Firma: `final class EventBus { static void register(Consumer<String> l); static void clear(); }`
- Casos: la versión rota mantiene viva la pantalla; la arreglada se libera (espera acotada, `@Tag("slow")`).

**11 🟡 🎯 🎤 Simetría con herencia.** `Money` y `DiscountedMoney extends Money` (con un porcentaje): escribe un
`equals` con `instanceof` y otro con `getClass()`, y demuestra qué propiedad rompe cada uno. Luego rediséñalo con
composición. EJ-10, EJ-18.
- Firma: tres versiones en clases anidadas de `Ex11Symmetry`.
- Casos: con `instanceof`, asimetría; con `getClass`, una subclase anónima sin campos nuevos deja de ser igual
  (Liskov); con composición, ninguna.

**12 🟡 🎤 La llave mutable.** Un `Cart` mutable como llave de un `HashMap<Cart, Discount>`: agrega una línea al carrito
después de meterlo y muestra que el descuento "desaparece" y no se puede borrar. Arréglalo con una llave inmutable
(el id del carrito).
- Firma: `final class Cart { void add(String sku, int qty); }` con `equals`/`hashCode` por contenido.
- Casos: `get` da `null` tras mutar; `size()` sigue en 1; `remove` falla; la versión con `CartId` funciona.

**13 🟡 Default methods y el diamante.** Dos interfaces `Taxable` y `Shippable` con un `default String label()`; una
clase que implementa las dos y combina las etiquetas con `X.super.label()`. Una tercera interfaz que extiende las dos
y vuelve a declarar `label()` como abstracto.
- Firma: `final class Product implements Taxable, Shippable`
- Casos: la etiqueta combinada; la regla "las clases ganan" (una superclase con `label()` le gana a los defaults);
  copia en un comentario el error de compilación sin el override.

**14 🟡 🎯 Records con validación.** `record OrderLine(String sku, int quantity, Money unitPrice)` con constructor
compacto que valida y normaliza (SKU en mayúsculas), un constructor adicional y un método derivado. `[16]`
- Firma: `record OrderLine(…)` con `OrderLine(String sku, int quantity, String price)`.
- Casos: normaliza `" ele-0042 "`; cantidad 0 lanza; precio negativo lanza; `equals` entre una línea construida
  con cada constructor; `total()`.

**15 🟡 Lo que genera un record.** Con reflexión y `javap -p`, demuestra qué genera javac para un record: campos
`private final`, accesores sin `get`, el constructor canónico, y `equals`/`hashCode`/`toString` con `invokedynamic` a
`ObjectMethods`.
- Firma: `Ex15RecordAnatomyTest`.
- Casos: `isRecord()`, `getRecordComponents()` en orden, los modificadores de los campos; el bootstrap
  `ObjectMethods.bootstrap` en la salida de `javap -c` (con `ToolProvider.findFirst("javap")`).

**16 🟡 Sealed con `non-sealed`.** Medios de pago `sealed` con `Card`, `Transfer` (records) y `Wallet` como
`non-sealed` para que terceros agreguen billeteras. `[17]`
- Firma: `sealed interface PaymentMethod permits Card, Transfer, Wallet`
- Casos: un `switch` exhaustivo sin `default`; una subclase de `Wallet` en el paquete de pruebas compila; copia en un
  comentario el error de intentar implementar `PaymentMethod` fuera de los permitidos.

**17 🟡 🎯 Tipo algebraico para resultados.** `sealed interface LoadResult<T>` con `Loaded<T>`, `NotFound` y
`Failed`, y un repositorio de productos que lo devuelve en lugar de `null` o excepciones.
- Firma: `LoadResult<Product> findBySku(String sku)` y `static String render(LoadResult<Product> r)` con `switch`.
- Casos: los tres casos; el `switch` con patrones de record (`case Loaded<Product>(var p) ->`); agregar un cuarto
  caso rompe la compilación de `render` (explícalo en un comentario).

**18 🟡 Enum con comportamiento por constante.** `ShippingMethod` (`STANDARD`, `EXPRESS`, `PICKUP`) con un
`abstract Money cost(int grams)` por constante, y la misma lógica con un `switch` sobre el enum. EJ-34.
- Firma: `enum ShippingMethod { abstract long costCents(int grams); }`
- Casos: costos por peso; `PICKUP` siempre 0; `ShippingMethod.EXPRESS.getClass()` frente a
  `getDeclaringClass()` (y por qué importa en un `EnumMap`).

**19 🟡 Singleton.** Tres singletons de un `Clock` de la tienda: campo `public static final`, holder idiom y enum;
rompe los dos primeros con reflexión y con serialización, y muestra que el enum resiste. EJ-3.
- Firma: `enum ShopClock { INSTANCE; Instant now(); }` y las otras dos.
- Casos: reflexión crea una segunda instancia en los dos primeros; serializar y deserializar crea otra (sin
  `readResolve`); el enum da siempre la misma.

**20 🟡 🎤 Herencia o composición.** `InstrumentedSet extends HashSet` que cuenta las inserciones: demuestra que
`addAll` cuenta doble y reescríbelo como envoltorio con composición. EJ-18.
- Firma: `final class InstrumentedSet<E> implements Set<E>` (delegando a un `Set<E>`)
- Casos: con herencia, `addAll(List.of(a, b, c))` cuenta 6; con composición, 3. Explica en un comentario por qué la
  herencia depende de un detalle de implementación de `HashSet`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**21 🟠 Builder que valida.** Un `Order.Builder` fluido que acumula líneas y termina en un constructor que valida
todas las invariantes de `docs/Casos.md` (líneas, cantidades, misma moneda, cliente). EJ-2.
- Firma: `Order.builder().customer(id).line(sku, qty, price).shipping(money).build()`
- Casos: pedido válido; sin líneas; monedas mezcladas; `build()` dos veces da dos pedidos iguales e independientes;
  el builder no deja ver estado a medias (`Order` es inmutable).

**22 🟠 `compareTo` consistente con `equals`.** Un `Comparator<Product>` por categoría, precio y SKU, y un
`compareTo` en `Product` consistente con `equals`; demuestra qué pasa en un `TreeSet` cuando no lo es (con
`BigDecimal` de por medio). EJ-14.
- Firma: `record Product(String sku, Category category, BigDecimal price) implements Comparable<Product>`
- Casos: orden esperado de 6 productos; dos productos con precio `2.0` y `2.00` en un `TreeSet` y en un `HashSet`;
  `Comparator.comparing(...).thenComparing(...)`.

**23 🟠 🎯 Entidad JPA sin JPA.** Una `CustomerEntity` con id generado al "persistir": implementa `equals`/`hashCode`
de tres formas (por id, por llave natural, por id con `hashCode` constante) y demuestra con un `HashSet` qué pasa
antes y después del `persist` en cada una.
- Firma: tres clases anidadas en `Ex23EntityEquals`, y un `FakeEntityManager` con `persist` que asigna ids.
- Casos: por id, la entidad desaparece del `HashSet` al persistir; por llave natural (email), funciona mientras el
  email no cambie; por id con `hashCode` constante, funciona siempre (y explica en un comentario su costo).

**24 🟠 Máquina de estados del pedido.** Las transiciones de `docs/Casos.md` como enum con `EnumMap<Status,
EnumSet<Status>>`, eventos sellados (`OrderPlaced`, `OrderPaid`…) y un historial; una devolución después de
`SHIPPED`.
- Firma: `final class OrderStateMachine { Order apply(Order order, OrderEvent event); List<OrderEvent> history(); }`
- Casos: el camino feliz completo; cancelar después de pagar genera un reembolso; cancelar después de enviar lanza
  con un mensaje claro; las fechas de cada transición son crecientes (con un `Clock` fijo).

**25 🟠 🎤 `final` y los frameworks.** Explica en un comentario, y demuestra con un proxy de `java.lang.reflect.Proxy`
y una subclase "a mano", por qué Hibernate (proxies perezosos) y Mockito (mocks por subclase) tienen problemas con
clases y métodos `final`, y qué hacen hoy (Mockito 5 con *inline mock maker*).
- Firma: `Ex25FinalTest`.
- Casos: un proxy de una interfaz funciona; una "subclase proxy" de una clase `final` no compila; un método `final`
  no se intercepta en la subclase.

**26 🟠 Visitor clásico frente a sealed + switch.** El cálculo de impuestos sobre productos (`Physical`, `Digital`,
`Service`) con el patrón Visitor y con una interfaz sellada y `switch`; agrega una operación nueva y un tipo nuevo
en cada versión y compara cuántos archivos tocaste.
- Firma: las dos versiones en `Ex26VisitorVsSwitch`.
- Casos: mismo resultado en las dos; el conteo de cambios en un comentario (el "expression problem").

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**27 🔴 Value objects con reflexión.** Una utilidad de pruebas que verifica automáticamente el contrato de
`equals`/`hashCode` de cualquier clase (como EqualsVerifier): crea instancias con valores distintos por campo,
prueba las cinco propiedades, que todos los campos participen y que no haya subclases que lo rompan.
- Firma: `static void verifyEqualsContract(Class<?> type)` que lanza `AssertionError` con el motivo.
- Casos: pasa con los records de la lección; falla con `Points.ColorPoint` (simetría), con una clase que olvida un
  campo en `hashCode`, y con `Points.MutableKey` si se le pide inmutabilidad.

**28 🔴 Inicialización circular.** Dos clases con campos `static` que se referencian entre sí (`A.X = B.Y + 1`,
`B.Y = A.X + 1`): predice los valores según cuál se toca primero, demuéstralo, y luego provoca un deadlock de
inicialización de clases con dos hilos (JLS §12.4.2).
- Firma: `Ex28CircularInitTest`.
- Casos: tocar `A` primero da `A.X = 2, B.Y = 1`; tocar `B` primero, al revés; el deadlock se detecta con
  `ThreadMXBean.findDeadlockedThreads()` o con un tiempo límite (`@Tag("slow")`), y se explica con un thread dump.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**29 ⚡ Evaluador de expresiones sin Visitor.** Un AST de expresiones aritméticas y lógicas con records y una
interfaz sellada, evaluado, simplificado e impreso con `switch` y patrones (compartido con `patterns`).
- Firma: `sealed interface Expr permits Num, Var, Add, Mul, Neg, Eq, If` (records), con `static long eval(Expr e,
  Map<String, Long> env)`, `static Expr simplify(Expr e)` y `static String show(Expr e)`.
- `simplify` aplica reglas con patrones anidados: `x + 0 → x`, `x * 1 → x`, `x * 0 → 0`, `-(-x) → x`, constantes
  plegadas, `if (true) a else b → a`.
- **Se verifica con:** 30 casos de `eval` (incluida una variable que falta, que lanza con su nombre, y un overflow
  que lanza con `Math.addExact`); 15 de `simplify` comparando el árbol resultante con `equals` de records; `show` con
  los paréntesis mínimos según la precedencia; una prueba de propiedades que genera 1,000 expresiones aleatorias
  (semilla fija) y comprueba que `eval(simplify(e)) == eval(e)`; y ni un `instanceof` ni un `default` en el código.

[↑ Volver al índice](#índice)
