# Ejercicios: SOLID y código limpio

<!-- toc -->
## Índice

- [Ejercicios: SOLID y código limpio](#ejercicios-solid-y-código-limpio)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `solid` · **Guía:** [`docs/lessons/15-design/01-solid.md`](../../../../../../../../../../docs/lessons/15-design/01-solid.md) ·
> **Dónde se resuelven:** `solid/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../solid/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 15-design/pom.xml test -Dtest='**/solid/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección (lo comparte con `gof`) · `EJ-NN` = ítem de
> *Effective Java*. Cada ejercicio trae firma sugerida y los casos que su prueba debe cubrir como mínimo. Los
> ejercicios de refactor siguen el método de la lección: primero pruebas de caracterización que fijan el
> comportamiento actual, después el cambio, y las mismas pruebas en verde al final.

**Prioritarios (🎯):** 02, 06, 09, 12, 16, 20. **Entrevista (🎤):** 02, 06, 09, 12, 16, 20, 23.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 Encuentra las cinco violaciones.** Lee `LegacyOrderService` y anota, para cada principio, la línea que lo
viola y el cambio de negocio que obligaría a tocarla.
- En `NOTAS.md`: una tabla principio → síntoma → cambio que lo dispara → refactor. Prueba al menos dos de los
  cambios con una prueba que hoy obliga a editar la clase.

**02 🟢 🎯 🎤 SRP: razones para cambiar.** Una clase `InvoicePrinter` que calcula impuestos, formatea en texto y
escribe a un archivo. Sepárala por razones para cambiar.
- Firma: `record Invoice(...)`, `final class TaxCalculator`, `interface InvoiceFormatter`, `interface InvoiceSink`
- Casos: cambiar el formato no toca los impuestos (pruebas que no se mueven); el sink en memoria permite probar sin
  archivos. En un comentario: por qué "una sola cosa" no es la definición de SRP (es "un solo actor").

**03 🟢 OCP con sealed.** Agrega un tipo de cliente `Partner` (15 % y sin promoción de los martes) a `Pricing`.
- Firma: tu copia de `Pricing` con `Partner`
- Casos: el compilador señala `label` hasta que agregas el caso (anota el error); las pruebas de los otros tres no
  cambian. En un comentario: qué habría que editar en `LegacyOrderService` para lo mismo.

**04 🟢 LSP en el JDK.** Escribe una prueba por cada violación de LSP del JDK de la guía y una más que encuentres tú
(`Collections.unmodifiableList`, `Arrays.asList(...).add`, `java.sql.Date`).
- Firma: `Ex04JdkLiskovTest`
- Casos: cada prueba muestra el contrato del padre y cómo lo rompe el hijo. En un comentario por caso, cómo lo
  diseñarías hoy.

**05 🟢 ISP: dobles de prueba.** Escribe un doble de prueba para `Warehouse.FatWarehouse` y otro para
`Warehouse.StockReservation`, y cuenta las líneas.
- Casos: el de la interfaz gorda tiene métodos con `UnsupportedOperationException`; el de rol es una lambda. En un
  comentario: el olor de `UnsupportedOperationException` en una implementación.

**06 🟢 🎯 🎤 DIP sin framework.** Arma un composition root a mano para un servicio con cuatro dependencias (reloj,
repositorio, pasarela de pago y notificador), con una configuración de producción y otra de pruebas.
- Firma: `final class Ex06Wiring { static CheckoutService production(); static CheckoutService forTests(Clock clock); }`
- Casos: la versión de pruebas no toca red ni disco; cambiar la pasarela solo edita el composition root. En un
  comentario: inversión de dependencias frente a inyección de dependencias frente a contenedor de IoC.

**07 🟢 Tell, Don't Ask.** Reescribe cinco cadenas `a.getB().getC().getD()` de un código dado como métodos que
preguntan donde están los datos.
- Firma: tus records con los métodos nuevos
- Casos: las respuestas no cambian; un cambio en la forma de `Address` solo toca un método.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Reemplazar condicional por polimorfismo.** Un cálculo de envío con un `switch` por transportista y otro por
zona. Refactoriza con el catálogo de Fowler, paso a paso, con un commit (o una prueba en verde) por paso.
- Firma: `sealed interface Carrier` y el cálculo
- Casos: 12 combinaciones transportista × zona con caracterización antes y después; anota en `NOTAS.md` cada paso
  con su nombre del catálogo (*Extract Function*, *Replace Conditional with Polymorphism*…).

**09 🟡 🎯 🎤 El cuadrado y el rectángulo.** Resuelve el problema de tres formas: inmutables (como `Shapes`), sin
herencia (composición) y con una jerarquía sellada `Shape` con `withWidth` que devuelve `Shape`.
- Firma: tus tres versiones
- Casos: `stretch` da 20 con cualquier rectángulo en las tres; en ninguna se puede escribir un `Square` que rompa
  el contrato. En un comentario: el principio en una frase ("los subtipos no pueden pedir más ni prometer menos").

**10 🟡 Objeto parámetro y value objects.** Una firma `place(String customerType, String email, long cents, int qty,
String currency, String country, boolean gift)` con validaciones repartidas. Reemplázala por records.
- Firma: `record OrderRequest(...)`, `record Email(String value)`, `record Quantity(int value)`
- Casos: cada value object valida en su constructor compacto; una firma con tipos impide pasar el email donde va el
  país (no compila). En un comentario: *Replace Primitive with Object*.

**11 🟡 Demeter con colecciones.** Un `Cart` que expone `List<Line>` mutable y los clientes calculan totales
afuera. Mueve el comportamiento adentro y devuelve vistas inmutables.
- Firma: `final class Cart { Money total(); void add(Sku sku, int qty); List<Line> lines(); }`
- Casos: modificar la lista devuelta lanza `UnsupportedOperationException`; los totales se calculan en un solo
  lugar. En un comentario: `EJ-50` (copias defensivas).

**12 🟡 🎯 🎤 Revisión SOLID de un `OrderService`.** Un `OrderService` distinto al de la lección (con reintentos de
pago, envío de correo y cálculo de impuestos). Escribe la revisión como en una entrevista y el refactor.
- Firma: `NOTAS.md` con la revisión, `Ex12CharacterizationTest` y el código refactorizado
- Casos: al menos un problema por principio, con la prueba que lo demuestra; las pruebas de caracterización pasan
  antes y después (salvo los errores que decidas corregir, cada uno documentado).

**13 🟡 Composición frente a herencia.** Una `InstrumentedHashSet` que cuenta inserciones heredando de `HashSet`
(el ejemplo de *Effective Java*) y otra por composición.
- Firma: `class InheritedCountingSet<E> extends HashSet<E>`, `class ForwardingCountingSet<E> implements Set<E>`
- Casos: `addAll(List.of(1, 2, 3))` cuenta 6 en la heredada y 3 en la compuesta. En un comentario: `EJ-18` y por
  qué depende de un detalle de implementación de `HashSet`.

**14 🟡 GRASP: experto en información y creador.** Decide quién crea las `OrderLine` y quién calcula el total en un
diseño dado, y justifica con GRASP.
- Firma: tu diseño en records y clases
- Casos: el total no se calcula fuera de `Order`; `Order.place` es el único que crea líneas. En un comentario: alta
  cohesión y bajo acoplamiento en tu diseño.

**15 🟡 DRY mal entendido.** Dos validaciones que hoy se ven iguales (email de cliente y email de proveedor) y
evolucionan distinto. Muestra el costo de haberlas unificado.
- Casos: un cambio en la regla del proveedor rompe la del cliente con la versión "DRY"; con dos funciones no. En un
  comentario: DRY es sobre conocimiento, no sobre texto repetido; KISS y YAGNI.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎯 🎤 Seams en código legado.** Un método legado que usa `System.currentTimeMillis()`, `new Random()`, un
`static` de configuración y `new HttpClient`. Ponle pruebas sin cambiar su comportamiento, con tres tipos de seam
distintos.
- Firma: `class LegacyQuote` y tus pruebas
- Casos: un seam de objeto (*subclass and override*, como `LegacyOrderService.today`), uno de parámetro
  (*parameterize constructor*) y uno de enlace (classpath o `ServiceLoader`). En `NOTAS.md`: por qué cada uno y
  cuál dejarías después del refactor.

**17 🟠 Sprout y wrap.** Agrega una regla nueva (tope de descuento) al legado sin tocar su lógica: una versión con
*sprout method* y otra con *wrap class*.
- Firma: `LegacyOrderService` extendido de dos formas
- Casos: las pruebas de caracterización siguen pasando; la regla nueva tiene sus pruebas aisladas.

**18 🟠 Expression problem.** Una jerarquía de expresiones aritméticas con dos operaciones (evaluar e imprimir).
Implementa las dos variantes (sealed + switch, interfaz con métodos) y agrega un tipo y una operación a cada una.
- Firma: `sealed interface Expr` y `interface ExprObject`
- Casos: en la sellada, agregar una operación es un archivo nuevo y agregar un tipo rompe cada `switch`; en la de
  objetos, al revés. En un comentario: cuándo elegir cada una.

**19 🟠 Arquitectura de dependencias.** Un módulo `domain` que no puede depender de `persistence` ni de `web`.
Escribe una prueba de arquitectura sin librerías (leyendo los imports de los `.java` o los `.class` con
`java.lang.classfile` en 25 o un parser simple en 21).
- Firma: `Ex19ArchitectureTest`
- Casos: una violación plantada hace fallar la prueba con el archivo y el import; sin ella pasa. En un comentario:
  ArchUnit y los módulos de `07-modules` como alternativas.

**20 🟠 🎯 🎤 Code smells en vivo.** Un archivo de 200 líneas con diez *smells* del catálogo de Fowler (método largo,
lista larga de parámetros, obsesión por primitivos, envidia de funcionalidad, cambios divergentes, cirugía de
escopeta, switch repetido, comentarios que explican código, campo temporal, clase de datos).
- Firma: `NOTAS.md` con el smell, dónde está y el refactor del catálogo; el código refactorizado
- Casos: caracterización antes y después; cada smell resuelto con el refactor nombrado.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 Plugins con `ServiceLoader`.** Haz que los tipos de cliente de `Pricing` se carguen como plugins (una interfaz
abierta y `ServiceLoader`), y compara con la versión sellada.
- Firma: `interface PricingPlugin { String type(); long discountedCents(long gross); }` y
  `META-INF/services/...`
- Casos: un plugin nuevo en el classpath de pruebas aparece sin tocar el código; un tipo duplicado se detecta al
  arrancar. En un comentario: qué se pierde respecto de `sealed` (exhaustividad).

**22 🔴 Refactor con mutación.** Mide la calidad de tus pruebas de caracterización con mutaciones hechas a mano (o
con PIT si ya llegaste a `16-testing`): cambia operadores en `LegacyOrderService` y cuenta cuántas sobreviven.
- Firma: `NOTAS.md` con la tabla de mutantes
- Casos: al menos diez mutantes; cada sobreviviente lleva una prueba nueva que lo mata.

**23 🔴 🎤 "¿Usarías SOLID en todo?"** Escribe la respuesta de entrevista con dos ejemplos donde aplicar un principio
empeora el código (sobreabstracción, interfaces de una implementación, OCP prematuro) y demuéstralos.
- Firma: `NOTAS.md` y `Ex23OverEngineeringTest`
- Casos: dos versiones de un mismo requisito simple (con y sin abstracciones), sus pruebas y una métrica (líneas,
  archivos, tiempo para un cambio dado).

**24 🔴 Clean architecture en miniatura.** El caso de uso "pagar pedido" con puertos y adaptadores: dominio puro,
puertos de entrada y salida, adaptadores en memoria y uno con archivos.
- Firma: paquetes `domain`, `application`, `adapters` dentro de `practice`
- Casos: el dominio no importa nada de `adapters` (prueba del ejercicio 19); cambiar el adaptador de archivos por el
  de memoria no toca el dominio.

**25 🔴 Medir el acoplamiento.** Calcula para tus paquetes de la lección las métricas de Robert Martin: acoplamiento
aferente (Ca) y eferente (Ce), inestabilidad (I = Ce / (Ca + Ce)) y abstracción.
- Firma: `static Map<String, Metrics> metrics(Path sources)`
- Casos: un paquete solo de interfaces sale con abstracción 1; un paquete del que nadie depende sale con
  inestabilidad 1; el resultado en `NOTAS.md` con la "secuencia principal".

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Rescate de legado (parte 1: caracterización y SOLID).** Una clase dios de unas 1,500 líneas (la generas tú a
partir de un `OrderManager` que hace catálogo, carrito, pedidos, pagos, envíos, correos y reportes, con estado
estático, `switch` por tipo de texto y fechas del sistema) y su rescate en dos partes. Esta es la primera; la
segunda (patrones) es el ⚡ de `gof`.
- Firma: `class OrderManager` (el legado) y los paquetes del refactor en `practice/rescue/`
- Requisitos: (1) seams mínimos para probar (reloj, aleatorio, estado estático); (2) pruebas de caracterización
  que cubran al menos el 90 % de las líneas del legado (mídelo con JaCoCo si ya llegaste a `17-quality`, o a mano);
  (3) separación por responsabilidades (SRP) y dependencias por constructor (DIP) con un composition root; (4) un
  `NOTAS.md` con el antes y el después: clases, líneas por clase, dependencias entre paquetes y los errores
  encontrados (fijados en la caracterización y corregidos después, cada uno con su prueba).
- **Se verifica con:** las pruebas de caracterización corren contra el legado y contra el refactor (una prueba
  parametrizada por implementación) y pasan en las dos, salvo los errores documentados; ninguna clase del refactor
  pasa de 200 líneas.

[↑ Volver al índice](#índice)
