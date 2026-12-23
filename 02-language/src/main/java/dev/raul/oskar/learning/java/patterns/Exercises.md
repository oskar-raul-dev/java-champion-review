# Ejercicios: pattern matching y la sintaxis moderna

<!-- toc -->
## Índice

- [Ejercicios: pattern matching y la sintaxis moderna](#ejercicios-pattern-matching-y-la-sintaxis-moderna)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `patterns` · **Guía:** [`docs/lessons/02-language/05-patterns.md`](../../../../../../../../../../docs/lessons/02-language/05-patterns.md) ·
> **Dónde se resuelven:** `patterns/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../patterns/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/patterns/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[14]`/`[16]`/`[17]`/`[21]` = versión de Java · `[pv N]` = preview. Esta
> lección no es de la ruta corta: no tiene 🎯. Lo posterior a 21 (`_`, patrones primitivos) va en `26-java25` ·
> `language25`. Para probar que algo **no compila**, usa el helper `PatternsTest.compile` (javac en memoria). El ⚡ es
> la segunda parte del evaluador del ⚡ de `oop`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Switch expresión frente a sentencia.** Reescribe tres `switch` viejos (uno con caída a propósito, uno con
`default` que esconde un caso olvidado y uno que asigna una variable en cada rama) como expresiones.
- Firma: tres métodos y sus versiones nuevas
- Casos: los mismos resultados para todos los valores; el del caso olvidado ahora no compila sin él (pruébalo con
  `compile`). En un comentario: por qué la expresión elimina una clase entera de errores.

**02 🟢 Varios valores y `yield`.** Un `switch` que clasifica códigos HTTP (2xx, 3xx, 4xx, 5xx) con `yield` en los
casos que necesitan cálculo.
- Firma: `static String classify(int status)`
- Casos: un valor de cada grupo, los bordes (199, 200, 599, 600) y uno inválido que lanza.

**03 🟢 `instanceof` con patrón.** Reescribe un `equals` clásico (con cast) usando `instanceof` con patrón [16].
- Firma: `equals` de una clase `Sku`
- Casos: simetría con `null`, con otro tipo y con sí mismo; el patrón no existe fuera del `&&` donde coincidió.

**04 🟢 Alcance del patrón.** Escribe un método que use `if (!(o instanceof Card c)) return …;` y luego `c`, y
explica en un comentario por qué `c` está en alcance después del `if`.
- Casos: los dos caminos; uno que no compila si se usa `c` en el lugar equivocado (con `compile`).

**05 🟢 🎤 Sealed y exhaustividad.** Una jerarquía sellada `Shipment` (`Standard`, `Express`, `Pickup`) y un costo con
`switch` sin `default`. Agrega `Drone` y muestra qué se rompe.
- Casos: `compile` del `switch` con `Drone` agregado da el error de exhaustividad; el arreglo agrega el caso.

**06 🟢 Patrones de record.** Deconstruye un `record Line(String sku, int quantity, long unitCents)` en un `switch`
que calcula el subtotal con descuento por volumen usando guardas.
- Casos: los bordes de cada tramo, con `when`.

**07 🟢 `case null`.** Un `switch` sobre un `String` que puede ser `null`, con `case null` y con `case null, default`.
- Casos: `null` no lanza en ninguno; sin `case null`, lanza `NullPointerException` (prueba las tres variantes).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Dominancia.** Escribe cuatro `switch` con casos dominados (un tipo más general antes que uno específico, una
guarda que nunca se alcanza, `default` antes de un patrón) y anota qué dice javac.
- Casos: los cuatro mensajes con `compile`, copiados en comentarios; el arreglo de cada uno.

**09 🟡 🎤 Patrones anidados.** Para `Order(Customer(Address(...)))` de la lección, agrega reglas de envío por ciudad y
por peso, y compáralas con la versión con getters.
- Casos: una tabla de 10 pedidos con el resultado esperado; las dos versiones coinciden. En un comentario: cuándo la
  versión con patrones es más legible y cuándo no.

**10 🟡 Resultados como tipos.** Reemplaza excepciones por un `sealed interface Result<T> permits Ok, Err` en un
validador de pedidos, y consume el resultado con `switch`.
- Firma: `static Result<Order> validate(Draft draft)`
- Casos: cada error es un record con sus datos (`MissingField(name)`, `InvalidSku(sku)`); el consumidor no compila
  si olvida un caso.

**11 🟡 Máquina de estados con sealed.** Estados de un pedido como records con datos (`Paid(paymentId)`,
`Shipped(tracking)`) y las transiciones como `switch` sobre el par `(estado, evento)`.
- Firma: `static State next(State s, Event e)` con un record `Transition(State s, Event e)` y `switch` sobre él
- Casos: todas las transiciones válidas; las inválidas lanzan con un mensaje claro.

**12 🟡 JSON a mano.** Un tipo sellado para JSON (`JNull`, `JBool`, `JNum`, `JStr`, `JArr`, `JObj`) y un `toString`
compacto con `switch`.
- Firma: `sealed interface Json` y `static String render(Json j)`
- Casos: cadenas con comillas y saltos escapados; anidado de tres niveles; objeto vacío.

**13 🟡 🎤 El Visitor y su reemplazo.** Implementa el mismo cálculo (área y perímetro de figuras) con Visitor clásico y
con sealed + switch, y cuenta líneas y archivos.
- Casos: los mismos resultados; en un comentario, qué cambia al agregar una figura y al agregar una operación en cada
  versión (expression problem, lección `solid`).

**14 🟡 Records genéricos en patrones.** Un `record Pair<A, B>(A first, B second)` y un `switch` que deconstruye pares
de tipos distintos con inferencia (`case Pair(String s, Integer i)`).
- Casos: los tipos se infieren; un caso con tipos incompatibles da error de compilación.

**15 🟡 Enums y sealed juntos.** Un `sealed interface Discount permits Percent, Fixed, None` donde `None` es un
`enum` de un valor, y un `switch` que los combina.
- Casos: el `switch` cubre las tres sin `default`. En un comentario: cuándo un `enum` basta y cuándo hace falta sealed.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Qué genera javac.** Compila un `switch` sobre `String`, uno sobre `enum` y uno con patrones, y mira el bytecode
con `javap -c`.
- En `NOTAS.md`: `lookupswitch`/`tableswitch` con `hashCode` para `String`, el arreglo de `ordinal` para `enum` y la
  llamada a `SwitchBootstraps.typeSwitch` (con `invokedynamic`) para patrones [21].

**17 🟠 🎤 Data-oriented frente a OOP.** Implementa un cálculo de impuestos de una tienda con las dos filosofías
(polimorfismo en clases y datos + funciones) y defiende una en la entrevista.
- Firma: dos paquetes, `oop` y `dop`, en `practice`
- Casos: los mismos resultados; en `NOTAS.md`, la respuesta de dos minutos con pros y contras.

**18 🟠 Simplificador con más reglas.** Extiende `Expr.simplify` con plegado de constantes (`Num + Num → Num`),
conmutatividad para juntar constantes y `x - x → 0`.
- Casos: 15 expresiones con su forma simplificada; `eval(simplify(e)) == eval(e)` para 1,000 expresiones aleatorias
  con semilla fija.

**19 🟠 Pattern matching sobre una API vieja.** Una API legada que devuelve `Object` (un `Map<String, Object>` de un
JSON). Consúmela con `instanceof` y `switch` con patrones para extraer un pedido tipado.
- Firma: `static Order fromMap(Map<String, Object> raw)`
- Casos: tipos correctos; un número que llega como `Integer` o `Long`; un campo que falta lanza con su nombre.

**20 🟠 Exhaustividad entre compilaciones.** Compila un `switch` exhaustivo contra una jerarquía sellada, agrega un
subtipo y recompila **solo la jerarquía**. ¿Qué pasa en runtime?
- En `NOTAS.md`: el `MatchException` [21] (o `IncompatibleClassChangeError` con `enum`) al ejecutar el `switch`
  viejo; por qué el compilador agrega un caso implícito que lanza.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 "¿Qué cambió en switch e instanceof de 14 a 25?"** Escribe la respuesta de entrevista con un ejemplo
ejecutable por versión: 14 (expresión), 16 (`instanceof`), 17 (sealed), 21 (patrones en `switch` y de record), 22
(`_`), 23–25 (patrones primitivos, en preview).
- Firma: `NOTAS.md` y `Ex21TimelineTest` (lo posterior a 21, como texto en la prueba o en `26-java25`)
- Casos: cada ejemplo de 21 o anterior compila y se prueba aquí.

**22 🔴 Desugar a mano.** Reescribe un `switch` con patrones de record anidados y guardas como una cadena de
`instanceof` y `if` equivalente, exactamente con la misma semántica (orden, `null`, excepciones).
- Casos: 20 entradas con el mismo resultado en las dos versiones, incluido `null`.

**23 🔴 Mini lenguaje de reglas de envío.** Un AST de reglas (`If(cond, then, else)`, `Cond` con `And/Or/Not`,
comparaciones de peso, país y total) evaluado sobre un pedido con `switch`.
- Casos: 10 reglas sobre 10 pedidos; un pretty printer que reproduce la regla.

**24 🔴 Comparar con Kotlin `when`.** Escribe el evaluador de la lección en Kotlin (en `NOTAS.md` o con `kotlinc` si
lo tienes) y compara: `sealed class`, `when` exhaustivo, smart casts, deconstrucción.
- En `NOTAS.md`: la tabla de equivalencias y qué tiene cada lenguaje que el otro no.

**25 🔴 Rendimiento del `switch` con patrones.** Mide con un bucle cuidadoso (o JMH si ya lo tienes) un `switch` con
patrones sobre 5 tipos frente a una cadena de `instanceof` y frente a polimorfismo.
- Casos: los números en `NOTAS.md`; la conclusión (en general, da igual para el diseño).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Evaluador, parte 2: parser y verificador de tipos.** Sobre el evaluador del ⚡ de `oop` (números, variables,
`+`, `*`, `-`, `==`, `if`), agrega un parser de texto a AST y un verificador de tipos que rechaza `1 + (2 == 3)` antes
de evaluar.
- Firma: `static Expr parse(String text)`, `sealed interface Type permits LongType, BoolType` y
  `static Type typeOf(Expr e, Map<String, Type> env)`
- Requisitos: parser recursivo descendente con precedencia y paréntesis, que da la posición del error; el verificador
  y el evaluador son funciones con `switch` exhaustivo sobre los records, sin `instanceof`, sin `default` y sin
  Visitor; los errores de tipos son records sellados (`Mismatch(expected, found, at)`, `UnknownVariable(name)`).
- **Se verifica con:** 20 casos de `parse` (con `show(parse(s))` igual a la forma canónica), 15 de `typeOf` (10 bien
  tipados y 5 errores con su record exacto), y una prueba de propiedades: para 1,000 expresiones aleatorias bien
  tipadas, `eval(parse(show(e))) == eval(e)`.

[↑ Volver al índice](#índice)
