# Ejercicios: erasure, comodines y PECS

<!-- toc -->
## Índice

- [Ejercicios: erasure, comodines y PECS](#ejercicios-erasure-comodines-y-pecs)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `generics` · **Guía:** [`docs/lessons/02-language/06-generics.md`](../../../../../../../../../../docs/lessons/02-language/06-generics.md) ·
> **Dónde se resuelven:** `generics/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../generics/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/generics/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[5]`/`[7]`/`[9]`/`[10]`/`[11]` = versión de Java · `EJ-NN` = ítem de *Effective
> Java*. Esta lección no es de la ruta corta: no tiene 🎯. Para probar que algo no compila o da un aviso, usa
> `GenericsTest.compile`. Regla de la lección: ni un cast sin comprobar ni un `@SuppressWarnings` en el código de
> usuario, salvo donde el ejercicio lo pida y lo justifique.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es el erasure?** Demuestra con pruebas tres consecuencias: `List<String>` y `List<Integer>` son la
misma clase, no se puede sobrecargar por argumento de tipo y `instanceof List<String>` no compila.
- Casos: una prueba por consecuencia (las dos últimas con `compile`). En un comentario: por qué Java eligió erasure
  en 5 (compatibilidad con el código y los `.class` anteriores).

**02 🟢 Una clase genérica.** Un `Box<T>` inmutable con `map` que devuelve `Box<R>`.
- Firma: `record Box<T>(T value) { <R> Box<R> map(Function<? super T, ? extends R> f); }`
- Casos: `map` cambia el tipo; la firma de `map` acepta una función de `Object` a `String`.

**03 🟢 Métodos genéricos.** Un `firstOrDefault(List<? extends T> list, T fallback)` y por qué la inferencia elige
`T` según los dos argumentos.
- Casos: lista de `Integer` con default `Integer`; lista de `Integer` con default `Double` (¿qué `T` infiere?).

**04 🟢 Arreglos frente a listas.** Reproduce el `ArrayStoreException` de los arreglos y el error de compilación del
equivalente con listas.
- Casos: los dos; en un comentario, EJ-28 (preferir listas a arreglos).

**05 🟢 🎤 PECS.** Escribe `pushAll(Iterable<? extends E> src)` y `popAll(Collection<? super E> dst)` para una pila
genérica, y muestra con `compile` qué no compila sin los comodines.
- Firma: `final class Stack<E>`
- Casos: `Stack<Number>` acepta un `List<Integer>` en `pushAll`; `popAll` vuelca en un `List<Object>`.

**06 🟢 Tipos crudos.** Encuentra con `-Xlint:rawtypes` los tipos crudos de un fragmento legado dado y corrígelos.
- Casos: el fragmento corregido compila sin avisos (`compile` con `-Xlint:all`).

**07 🟢 Diamante e inferencia.** Muestra el diamante [7], el diamante con clase anónima [9], `var` [10] y `var` en los
parámetros de una lambda [11] (para ponerles anotaciones).
- Casos: uno por versión; un `var` que infiere un tipo distinto del que esperabas (`var list = new ArrayList<>()` da
  `ArrayList<Object>`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Bridge methods con `javap`.** Compila una clase que implementa `Comparable<Sku>` y mira con `javap -c -p` el
método puente.
- En `NOTAS.md`: la salida anotada; qué cast hace el puente y qué pasa si llamas a `compareTo(Object)` con otro tipo.

**09 🟡 🎤 Captura de comodín.** Un `reverse(List<?> list)` que funciona con cualquier lista, con un método auxiliar
que captura el tipo.
- Casos: invierte listas de `String` y de `Integer`; la versión sin auxiliar no compila (anota el `CAP#1`).

**10 🟡 Contenedor heterogéneo.** Extiende `TypeTokens.Settings` con valores por defecto y una forma de listar las
claves sin perder el tipo.
- Firma: `<T> T getOrDefault(Class<T> type, T fallback)`
- Casos: un tipo crudo que intenta guardar un `String` con la clave `Integer.class` falla en el `put`, no en el
  `get`.

**11 🟡 Varargs seguros.** Escribe un `concat(List<? extends T>... lists)` seguro con `@SafeVarargs` y explica por
qué lo es.
- Casos: concatena tres listas; el método no escribe en el arreglo ni lo devuelve. En un comentario: EJ-32 y por qué
  `@SafeVarargs` solo se permite en métodos que no se pueden sobrescribir.

**12 🟡 Super type tokens.** Un `TypedCache` donde la clave es un `TypeRef<T>` y puede guardar `List<Order>` y
`List<Product>` sin confundirlos.
- Firma: `<T> void put(TypeRef<T> key, T value)` y `<T> T get(TypeRef<T> key)`
- Casos: dos listas de tipos distintos no se pisan; un `TypeRef` creado sin subclase anónima se rechaza.

**13 🟡 🎤 `Comparable<? super T>`.** Implementa `max` con la cota ingenua y con la de `Collections.max`, y encuentra
dos tipos del JDK que solo funcionan con la segunda.
- Casos: `LocalDate` (Comparable de `ChronoLocalDate`) y una subclase propia de una clase comparable. En un comentario:
  por qué la firma real de `Collections.max` es `<T extends Object & Comparable<? super T>>`.

**14 🟡 Builder con cota recursiva.** Una jerarquía de builders (`PizzaBuilder` → `NyPizza.Builder`, como en EJ-2)
donde los métodos de la base devuelven el builder concreto.
- Casos: `new NyPizza.Builder().addTopping(...).size(...)` compila sin casts en cualquier orden.

**15 🟡 `Optional` y genéricos.** Un método que devuelve `Optional<? extends Number>` frente a `Optional<Number>` y lo
que puede hacer quien lo recibe.
- Casos: qué compila y qué no en cada caso (`compile`); la firma que elegirías para una API pública.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Contaminación del heap rastreada.** Escribe un método que contamina una `List<String>` en un lugar y un
consumidor que explota en otro, y luego usa `Collections.checkedList` para que explote en el lugar culpable.
- Casos: sin `checkedList`, el `ClassCastException` sale en el consumidor; con él, en el `add` que contamina.

**17 🟠 🎤 Reificación.** Explica y demuestra qué tipos son reificables (primitivos, crudos, `List<?>`, tipos no
genéricos) y por qué `new List<String>[10]` no compila.
- Casos: un arreglo genérico creado con `Array.newInstance` y su aviso `unchecked` justificado; qué pasaría si se
  permitiera `new List<String>[10]` (el ejemplo de la especificación).

**18 🟠 Leer firmas con reflexión.** Un método que, dado un `Field` o un `Method`, imprime su tipo genérico completo
recorriendo `ParameterizedType`, `WildcardType`, `TypeVariable` y `GenericArrayType`.
- Firma: `static String describe(Type t)`
- Casos: `Map<String, List<? extends Number>>`, `T[]`, `<T extends Comparable<? super T>>`.

**19 🟠 Eventos tipados.** Un bus de eventos donde `subscribe(Class<E> type, Consumer<? super E> handler)` acepta
handlers de supertipos y `publish` entrega a todos los que aplican.
- Casos: un handler de `OrderEvent` recibe `OrderPlaced`; uno de `Object` recibe todo; ningún cast en el código de
  usuario.

**20 🟠 Genéricos y sobrecarga.** Encuentra tres trampas de sobrecarga con genéricos y boxing (`remove(int)` frente
a `remove(Object)` en `List<Integer>`, `Arrays.asList` con un `int[]`, ambigüedad con `null`).
- Casos: una prueba por trampa con el resultado sorprendente.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 "Erasure frente a reificación".** Compara los genéricos de Java con los de C# y Kotlin (`reified` en
funciones inline) con ejemplos, y escribe la respuesta de entrevista.
- En `NOTAS.md`: qué permite cada lenguaje (`new T()`, `is T`, arreglos genéricos) y el costo de cada decisión.

**22 🔴 Un `Either` completo.** `sealed interface Either<L, R>` con `map`, `flatMap`, `fold` y varianza correcta en
todas las firmas.
- Casos: `flatMap` encadena tres validaciones; las firmas aceptan funciones con tipos más generales (pruébalo con
  `compile`).

**23 🔴 Inferencia al límite.** Encuentra un caso donde la inferencia de javac falla y hay que dar el tipo explícito
(`Collections.<String>emptyList()`), y uno donde un `var` y un diamante juntos pierden información.
- Casos: los dos con `compile` y sus arreglos.

**24 🔴 Generics y serialización.** Deserializa un JSON hecho a mano a `List<Order>` usando un super type token para
saber el tipo de los elementos.
- Firma: `static <T> T fromJson(String json, TypeRef<T> type)` (un parser mínimo para objetos planos y listas)
- Casos: `List<Order>` y `Map<String, Order>` desde el mismo parser; un tipo no soportado da un error claro.

**25 🔴 Tipos fantasma.** Usa parámetros de tipo sin datos ("phantom types") para que el compilador impida usar un
pedido no validado donde se espera uno validado.
- Firma: `final class Order<S extends State>` con `Draft` y `Validated`
- Casos: `ship(Order<Validated>)` no acepta un `Order<Draft>` (`compile`); `validate` convierte uno en otro.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Contenedor de dependencias tipado.** Un contenedor de inyección de dependencias mínimo con type tokens y super
type tokens (`TypeRef<List<Order>>`), cotas recursivas y PECS en su API.
- Firma: `final class Container { <T> void bind(Class<T> type, Supplier<? extends T> provider); <T> void bind(TypeRef<T> type, Supplier<? extends T> provider); <T> T get(Class<T> type); <T> T get(TypeRef<T> type); }`
- Requisitos: distingue `List<Order>` de `List<Product>`; singletons y prototipos; detecta dependencias circulares
  con un mensaje que muestra el ciclo; un `Container.Builder<B extends Container.Builder<B>>` extensible; ni un cast
  sin comprobar ni `@SuppressWarnings` en el código de usuario (el contenedor puede tener uno, justificado en un
  comentario).
- **Se verifica con:** pruebas de cada forma de `bind`/`get`; una prueba que intenta hacer trampa con un tipo crudo y
  falla en el `bind`; una prueba de ciclo `A → B → A`; y una que compila con `-Xlint:all -Werror` un archivo de
  ejemplo que usa el contenedor (`compile`).

[↑ Volver al índice](#índice)
