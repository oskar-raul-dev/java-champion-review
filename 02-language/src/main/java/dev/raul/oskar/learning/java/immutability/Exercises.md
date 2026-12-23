# Ejercicios: tipos inmutables

<!-- toc -->
## Índice

- [Ejercicios: tipos inmutables](#ejercicios-tipos-inmutables)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `immutability` · **Guía:** [`docs/lessons/02-language/04-immutability.md`](../../../../../../../../../../docs/lessons/02-language/04-immutability.md) ·
> **Dónde se resuelven:** `immutability/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../immutability/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/immutability/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[9]`/`[10]`/`[16]` = versión de Java · `EJ-NN` = ítem de *Effective Java*.
> Esta lección no es de la ruta corta: no tiene 🎯. Cada ejercicio trae firma sugerida y los casos que su prueba debe
> cubrir como mínimo. Para romper un tipo "inmutable" vale todo salvo la reflexión (que lo rompe todo).

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Las cinco reglas.** Escribe un `Product` inmutable siguiendo las cinco reglas de EJ-17 (sin métodos que
cambien estado, clase que no se puede extender, campos `final` y privados, acceso exclusivo a lo mutable) y explica
cada una.
- Firma: `final class Product { … }` (sin record, para ver cada regla)
- Casos: una prueba por regla que muestra qué pasaría sin ella (por ejemplo, una subclase que agrega un setter).

**02 🟢 Romper el falso.** Escribe tres pruebas que cambian un `FakeImmutable` sin reflexión y arréglalo con copias
defensivas.
- Firma: `final class Ex02Order` (el arreglado)
- Casos: las tres pruebas fallan contra el arreglado; la copia de la entrada va antes de validar (EJ-50).

**03 🟢 Record con lista.** Un `record Cart(String customer, List<String> skus)` es inmutable "a medias". Arréglalo
con un constructor compacto.
- Casos: modificar la lista original no cambia el record; `cart.skus().add(…)` lanza; `equals` sigue funcionando
  entre un carrito con `ArrayList` y otro con `List.of` del mismo contenido.

**04 🟢 `Date` frente a `Instant`.** Reemplaza un campo `Date` por `Instant` en una clase y cuenta las copias
defensivas que desaparecen.
- Casos: la versión con `Date` necesita copia en el constructor y en el getter; la de `Instant`, ninguna.

**05 🟢 🎤 Vista frente a copia.** Demuestra con pruebas las diferencias entre `Collections.unmodifiableList`,
`List.copyOf` y `List.of` (cambios de abajo, `null`, identidad).
- Casos: la tabla de la guía, una prueba por celda.

**06 🟢 `toList()` y `null`.** Encuentra con una prueba la diferencia entre `Stream.toList()`,
`Collectors.toList()` y `Collectors.toUnmodifiableList()`.
- Casos: cuál acepta `null`, cuál se puede modificar y cuál falla. En un comentario: cuál usarías por defecto en 21.

**07 🟢 Mapas inmutables.** Lo mismo para `Map.of`, `Map.copyOf`, `Map.ofEntries` y `Collections.unmodifiableMap`.
- Casos: claves duplicadas en `Map.of` lanzan; el orden de iteración de `Map.of` no está garantizado (la prueba no
  debe depender de él).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Objetos "con".** Agrega métodos `withX` a un record de cinco campos sin repetir el constructor cinco veces
(un método privado que copie, o un builder interno).
- Firma: `record Shipment(...) { Shipment withCarrier(String c); … }`
- Casos: cada `with` cambia solo su campo; el original queda igual; la validación corre en cada copia.

**09 🟡 🎤 Fuga de `this`.** Tres formas de dejar escapar `this` en un constructor (registrar un listener, arrancar un
hilo, llamar a un método sobrescribible) y su arreglo.
- Firma: tres clases y sus versiones arregladas
- Casos: cada fuga se observa (un campo en `null` o en su valor por defecto); `javac -Xlint:this-escape` [21] avisa en
  las que aplica (anota cuáles).

**10 🟡 Builder que valida.** Un builder para un `Order` inmutable que valida las reglas entre campos al construir y
no deja el builder reusable en un estado inconsistente.
- Firma: `Order.Builder`
- Casos: `build()` dos veces da dos pedidos iguales e independientes; modificar el builder después de `build()` no
  cambia el pedido ya construido.

**11 🟡 Inmutabilidad profunda.** Un `Catalog` inmutable que contiene `Product`s y un `Map<String, List<String>>` de
etiquetas. Asegura que nada de adentro se pueda cambiar.
- Casos: ni el mapa, ni las listas de adentro, ni los productos se pueden modificar desde afuera; una prueba
  intenta cada camino.

**12 🟡 Inmutable y caro.** Un `Matrix` inmutable de 1,000 × 1,000 con `plus` que devuelve otra. Mide cuánta memoria
asigna una suma y escribe la versión mutable "de trabajo" (EJ-17: la clase compañera, como `String` y
`StringBuilder`).
- Casos: el resultado es el mismo con las dos; la mutable asigna mucho menos en un bucle (márgenes amplios).

**13 🟡 🎤 Value-based.** Demuestra por qué `==` con `Integer`, `Long` u `Optional` es un error y por qué no se
sincroniza sobre ellos.
- Casos: `==` verdadero en 127 y falso en 128; un `synchronized` sobre un `Integer` compartido por dos clases que no se
  conocen bloquea a ambas (pruébalo con dos hilos). En un comentario: el aviso de `javac` y la opción de la JVM.

**14 🟡 Inmutable con `hashCode` caché.** Un `Sku` inmutable que calcula su `hashCode` una vez y lo guarda (como
`String`), sin romper la inmutabilidad observable.
- Casos: el hash se calcula una sola vez (cuéntalo); dos hilos que lo piden a la vez obtienen el mismo valor. En un
  comentario: por qué la carrera es benigna aquí.

**15 🟡 Enum como inmutable.** Un `enum Currency` con datos (decimales, símbolo) y por qué un `enum` con un campo
mutable es un singleton global.
- Casos: el mutable cambia para todo el programa; el arreglado no.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Colecciones persistentes.** Una lista inmutable con "agregar" eficiente que comparte estructura con la
anterior (una lista enlazada inmutable: `cons`).
- Firma: `sealed interface PList<T> permits Cons, Nil` con `prepend`, `head`, `tail`, `size`
- Casos: `prepend` es O(1) y no copia; la lista original no cambia; 1,000,000 de `prepend` no copian nada (mídelo).

**17 🟠 🎤 Inmutabilidad y concurrencia.** Publica un objeto inmutable entre hilos sin `volatile` ni locks y otro
mutable con los mismos campos, y explica la diferencia con la semántica de campos `final` del JMM.
- Casos: el inmutable se lee siempre completo; la explicación en un comentario (la prueba del mutable es
  probabilística: lección `jmm`).

**18 🟠 Serialización y copias.** Un objeto inmutable serializable con `readObject` que valida y copia (EJ-88), y el
ataque que lo rompe si no lo hace.
- Casos: un flujo de bytes manipulado crea un objeto inválido con la versión ingenua y es rechazado con la segura. En
  un comentario: el patrón *serialization proxy* (EJ-90).

**19 🟠 Clonar sin `clone`.** Copias de un objeto con `clone()` (superficial), con constructor de copia y con fábrica
de copia, y los problemas de `clone` (EJ-13).
- Casos: `clone` superficial comparte la lista interna; el constructor de copia no.

**20 🟠 Inmutable que evoluciona.** Un pedido inmutable que pasa por estados (`PLACED` → `PAID` → `SHIPPED`), donde
cada transición devuelve un nuevo objeto y guarda el historial.
- Firma: `record Order(..., List<Event> history)` con `pay()`, `ship()`
- Casos: el historial crece en el nuevo y no en el viejo; una transición inválida lanza; dos hilos que transicionan
  el mismo pedido obtienen dos objetos distintos (y explicas cómo se resuelve en la base).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 "¿Es inmutable `String`?"** Responde con pruebas: qué garantiza, por qué puede cachear su hash, qué pasaba
con `substring` en Java 6, y qué rompe la reflexión sobre `value` (con `--add-opens`, en una JVM aparte).
- Firma: `NOTAS.md` y `Ex21StringTest`
- Casos: la prueba de reflexión corre en una JVM hija con `--add-opens java.base/java.lang=ALL-UNNAMED` y muestra que
  cambia un literal del pool para todo el programa.

**22 🔴 Detector de inmutabilidad.** Con reflexión, un analizador que reporta por qué una clase no es inmutable:
campos no `final`, campos de tipos mutables conocidos, clase no `final`, getters que devuelven colecciones internas
(esto último aproximado).
- Firma: `static List<String> problems(Class<?> type)`
- Casos: `FakeImmutable` da tres problemas; `Order` ninguno; una clase con un `int[]` final da uno.

**23 🔴 Valhalla en el radar.** Lee JEP 401 (value classes) y escribe qué cambiaría en esta lección: identidad, `==`,
`synchronized`, `null`, y el costo en memoria de un `List<Money>`.
- En `NOTAS.md`: la comparación, con el tamaño medido hoy con JOL (lección `memory`) y el esperado.

**24 🔴 Inmutabilidad en una API.** Diseña la API pública de un módulo de precios donde nada mutable entra ni sale:
parámetros, retornos, excepciones y eventos.
- Casos: una prueba por punto de la API intenta modificar algo y falla; un comentario por decisión.

**25 🔴 Medir el costo.** Compara en tiempo y en asignación una simulación de 1,000,000 de operaciones sobre un carrito
mutable y uno inmutable (con `with`).
- Casos: los números en `NOTAS.md` con la máquina; una conclusión sobre cuándo importa (y cuándo no).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ `Money` y `Order` inmutables a prueba de todo.** Las versiones definitivas de `Money` (`BigDecimal` con escala
de la moneda) y `Order` (líneas, totales, estado) para la Tienda, con una batería de pruebas que intenta romperlos.
- Firma: `record Money(BigDecimal amount, Currency currency)`, `record Order(...)` con `Order.Builder`
- Requisitos: copias defensivas al entrar y nada mutable al salir; colecciones no modificables; un builder que
  valida las invariantes 1 y 2 de la Tienda (al menos una línea, todas en la misma moneda; el total exacto al
  centavo); `BigDecimal` con escala normalizada para que `equals` y `compareTo` coincidan.
- **Se verifica con:** al menos 15 pruebas de ataque (modificar la lista de entrada, el resultado de cada accesor, un
  `BigDecimal` con otra escala, un builder reutilizado, subclases donde se pueda), todas sin reflexión; y una prueba
  de publicación segura: un hilo construye pedidos y otro los lee por un campo no `volatile`, un millón de veces, sin
  ver nunca uno incompleto.

[↑ Volver al índice](#índice)
