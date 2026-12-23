# 03 · `oop` — Clases, herencia e inicialización

<!-- toc -->
## Índice

- [03 · `oop` — Clases, herencia e inicialización](#03--oop--clases-herencia-e-inicialización)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. El orden de inicialización](#1-el-orden-de-inicialización)
    - [2. Clases anidadas, internas, locales y anónimas](#2-clases-anidadas-internas-locales-y-anónimas)
    - [3. Interfaces: `default`, `static`, `private` y el diamante](#3-interfaces-default-static-private-y-el-diamante)
    - [4. El contrato de `equals` y `hashCode`](#4-el-contrato-de-equals-y-hashcode)
    - [5. Llaves mutables y entidades con id generado](#5-llaves-mutables-y-entidades-con-id-generado)
    - [6. Records](#6-records)
    - [7. Sealed y tipos algebraicos](#7-sealed-y-tipos-algebraicos)
    - [8. Enums con comportamiento, `EnumSet` y `EnumMap`](#8-enums-con-comportamiento-enumset-y-enummap)
    - [9. Invariantes: constructores, fábricas y builders](#9-invariantes-constructores-fábricas-y-builders)
    - [10. Herencia frente a composición, y `final`](#10-herencia-frente-a-composición-y-final)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.oop` · **Lección:** 10 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#02--oop--clases-herencia-e-inicialización) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/oop/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/oop/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/oop/OopTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

En qué orden se ejecuta todo al crear un objeto, por qué el contrato de `equals` y `hashCode` se rompe tan fácil (con
herencia, con llaves mutables, con entidades JPA), y cómo se modela hoy con records, clases selladas y enums con
comportamiento: tipos que no pueden existir en un estado inválido.

[↑ Volver al índice](#índice)

## Teoría

### 1. El orden de inicialización

Una clase se **inicializa** (sus bloques `static` y sus campos `static`, en orden de aparición) la primera vez que se
crea una instancia, se llama un método estático o se lee un campo estático que no es una constante (JLS §12.4.1);
su superclase se inicializa antes. `Clase.class` no la inicializa.

Cada `new Child()` ejecuta, en este orden:

1. El constructor de `Child` llama a `super(...)` (explícito o implícito) **antes de nada**.
2. En `Parent`: inicializadores de campos y bloques de instancia, en orden de aparición; luego el cuerpo de su
   constructor.
3. En `Child`: sus inicializadores y bloques de instancia; luego el cuerpo de su constructor.

**La trampa**: si el constructor de `Parent` llama a un método que `Child` sobrescribe, se ejecuta la versión de
`Child` **antes** de que sus campos se inicialicen; un `final String name` vale `null` ahí. `InitOrder` lo registra
paso a paso (`"Child describe name=null"`) y `OopTest.Initialization` lo prueba. *Effective Java*, ítem 19: los
constructores no deben llamar a métodos sobrescribibles.

→ [JLS §12.4–12.5: inicialización de clases y creación de instancias][jls12]

### 2. Clases anidadas, internas, locales y anónimas

| Tipo | Referencia a la instancia externa | Uso |
|---|---|---|
| Anidada `static` | Ninguna | Lo normal (EJ-24): builders, nodos, records auxiliares |
| Interna (sin `static`) | Campo sintético `this$0` si la usa | Iteradores que leen el estado de su contenedor |
| Local (dentro de un método) | Como la interna, más las variables capturadas | Rara vez |
| Anónima | Como la local; captura en campos `val$…` | Reemplazada casi siempre por lambdas |

La referencia oculta es una fuente clásica de **fugas de memoria**: un listener interno registrado en un objeto de
vida larga mantiene viva a toda su clase externa. Un detalle de versión: desde **javac 18** el campo `this$0` se
omite si la clase interna no usa la instancia externa (JDK-8271623); compilado con `--release 17`, siempre está.
`Nesting` y `OopTest.NestedClasses` lo demuestran con reflexión.

### 3. Interfaces: `default`, `static`, `private` y el diamante

Java 8 trajo métodos `default` y `static` en interfaces (para poder agregar `stream()` a `Collection` sin romper a
nadie); Java 9, métodos `private` para compartir código entre defaults. Las reglas de resolución:

1. **Las clases ganan**: un método de la superclase le gana a cualquier `default`.
2. **La interfaz más específica gana**: si `B extends A` y las dos dan el método, gana `B`.
3. **Si no, hay conflicto** y la clase está obligada a sobrescribirlo; elige con `A.super.m()`
   (`Defaults.SeasonalDiscount`). Sin el override, javac dice *inherits unrelated defaults*.

*Effective Java*, ítem 21: un `default` nuevo puede romper implementaciones existentes (el caso real de
`Collection.removeIf` y las colecciones sincronizadas).

### 4. El contrato de `equals` y `hashCode`

`equals` debe ser **reflexivo, simétrico, transitivo, consistente** y dar `false` con `null`; y dos objetos iguales
deben tener el mismo `hashCode` (la documentación de `Object`). Romperlo no da un error: da colecciones que se portan
raro.

**Con herencia no hay salida limpia** si la subclase agrega un campo que participa en la igualdad (EJ-10):

- Con `instanceof`, `point.equals(colorPoint)` es `true` pero `colorPoint.equals(point)` es `false`: asimetría.
  Y `ArrayList.contains(o)` llama `o.equals(elemento)`, así que el resultado depende de cuál es el argumento
  (`OopTest.EqualsContract`).
- Con `getClass() != o.getClass()`, la simetría se salva pero una subclase sin campos nuevos deja de ser igual a su
  padre: se rompe la sustitución de Liskov.
- La solución es **composición** (`ColoredPoint` *tiene* un `PointRecord`) o hacer la clase `final`. Los records son
  `final` y generan un `equals` correcto.

→ [`Object.equals` y `Object.hashCode` (Java SE 21)][object]

### 5. Llaves mutables y entidades con id generado

Un `HashSet` guarda cada elemento en el cubo que dicta su `hashCode` **al insertarlo**. Si el objeto cambia después,
queda en el cubo equivocado: `contains` da `false`, `remove` no lo encuentra y el elemento se queda ahí para siempre,
una fuga (`Points.MutableKey`).

El caso de la vida real es la **entidad JPA con id generado** y `equals` por id: antes del `persist` el id es `null`
(y todas las entidades nuevas son "iguales" entre sí), después tiene valor y el `hashCode` cambia. Una entidad nueva
metida en un `Set` desaparece al guardarse (`Points.CustomerEntity`). Las salidas: igualdad por **llave natural**
inmutable (el email, un SKU), o por id con un `hashCode` constante por clase. La lección `persistence` vuelve sobre
esto con Hibernate.

→ [*The best way to implement equals, hashCode, and toString with JPA and Hibernate*][mihalcea] (Vlad Mihalcea)

### 6. Records

Un `record` [16] es una clase `final` con campos `private final`, accesores sin `get` (`id()`), un constructor canónico
y `equals`, `hashCode` y `toString` generados. Esos tres métodos no están escritos en el bytecode: son un
`invokedynamic` a `ObjectMethods.bootstrap` que los arma en el primer uso (se ve con `javap -c`).

- El **constructor compacto** valida y normaliza sin repetir las asignaciones: `lines = List.copyOf(lines)` hace una
  copia defensiva (`Shop.Order`).
- El constructor canónico es **siempre público** en un record público: una fábrica como `Order.place` no lo esconde,
  así que la validación tiene que vivir en el constructor.
- Los records son ideales como ids tipados (`OrderId`), DTOs, llaves de mapa y resultados de un método.
- Frente a `@Value` de Lombok: el record es del lenguaje (patrones, serialización segura, reflexión con
  `getRecordComponents`); Lombok da builders y `with…` sin escribirlos (lección `mapping`).

→ [JEP 395: Records][jep395] · [Guía de records (Java SE 21)][records-guide] · [`ObjectMethods`][objectmethods]

### 7. Sealed y tipos algebraicos

`sealed interface PaymentMethod permits Card, Transfer, Cash` [17] cierra la jerarquía: nadie fuera de la lista puede
implementarla. Cada permitido es `final` (los records lo son), `sealed` o `non-sealed` (reabre esa rama).

Combinado con records da **tipos algebraicos**: "un `PaymentMethod` es una `Card` **o** una `Transfer` **o** `Cash`".
Un `switch` con patrones [21] sobre una jerarquía sellada es **exhaustivo sin `default`**: si alguien agrega un medio de
pago, cada `switch` que no lo trate deja de compilar (`Shop.feeCents`). Es lo que reemplaza al patrón Visitor en el ⚡
de esta lección. El mismo modelo sirve para resultados: `sealed interface LoadResult` con `Loaded | NotFound |
Failed` en lugar de `null` o excepciones (ejercicio 17).

→ [JEP 409: Sealed Classes][jep409] · [JEP 441: Pattern Matching for switch][jep441] · [Guía de sealed (Java SE 21)][sealed-guide]

### 8. Enums con comportamiento, `EnumSet` y `EnumMap`

- Un enum es una clase con instancias fijas; cada constante puede tener **cuerpo propio** (`Shop.OrderStatus`, donde
  cada estado declara sus transiciones). Entonces `PLACED.getClass()` es una subclase anónima;
  `getDeclaringClass()` da el enum.
- El **singleton por enum** es el que resiste reflexión y serialización (EJ-3).
- `EnumSet` es un vector de bits (un `long` hasta 64 constantes): el reemplazo de las banderas en un `int` (EJ-36).
- `EnumMap` es un arreglo indexado por `ordinal`, con el orden de declaración: el reemplazo de indexar a mano por
  `ordinal()` (EJ-37).
- Enum o sealed **en lugar de `String` sueltos** para estados y tipos: el compilador ayuda.

→ [`EnumMap` (Java SE 21)][enummap]

### 9. Invariantes: constructores, fábricas y builders

Un objeto no debería poder existir en un estado inválido. `Shop.Order.place` valida las invariantes 1 y 2 de
[`Casos.md`](../../Casos.md#invariantes) (al menos una línea, cantidades positivas), y `moveTo` solo permite las
transiciones del flujo. Las reglas:

- Valida en el constructor (o en el compacto del record): es el único camino que nadie se salta.
- Las **fábricas estáticas** (EJ-1) dan nombre a la intención (`place`, `of`, `parse`) y pueden devolver instancias
  cacheadas o subtipos.
- Un **builder** (EJ-2) es para muchos parámetros opcionales, y debe terminar en un constructor que valida todo; un
  builder que deja objetos a medias no es un builder, es un saco de setters.

### 10. Herencia frente a composición, y `final`

La herencia acopla a la subclase con **detalles de implementación** de la superclase: el `InstrumentedSet extends
HashSet` que cuenta doble porque `addAll` llama a `add` por dentro (ejercicio 20, EJ-18). Diseña para la herencia o
prohíbela (EJ-19): `final`, o `sealed` para herencia controlada.

`final` choca con los frameworks que generan subclases en tiempo de ejecución: Hibernate (proxies perezosos de
entidades) y las versiones viejas de Mockito (mocks por subclase). Hibernate pide entidades no `final`; Mockito 5 usa
por defecto el *inline mock maker*, que instrumenta el bytecode y sí puede con `final`.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=oop            # el recorrido de Main
./mvnw -f 02-language/pom.xml test -Dtest='OopTest'              # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/oop/**/*Test'      # la lección y tus ejercicios de practice/
```

Para ver lo que genera un record y el campo `this$0`:

```bash
./mvnw -q -f 02-language/pom.xml compile
javap -p -c -cp 02-language/target/classes 'dev.raul.oskar.learning.java.oop.Shop$OrderId' | grep -A3 'equals'
javap -p -cp 02-language/target/classes 'dev.raul.oskar.learning.java.oop.Nesting$UsesOuter'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `InitOrder.java`: predice la bitácora de `createChild` antes de correr la prueba.
2. `Nesting.java`: `UsesOuter` frente a `IgnoresOuter` frente a `Nested`, y el `val$` de la anónima.
3. `Defaults.java`: el diamante resuelto con `X.super`.
4. `Points.java`: la asimetría de `ColorPoint`, la composición con records, la llave mutable y la entidad.
5. `Shop.java`: ids tipados, `Order.place`, `OrderStatus` con transiciones, `PaymentMethod` sellado y `EnumMap`.
6. `OopTest.java`: una clase `@Nested` por tema.
7. `Main.java`: el recorrido corto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `InitOrder.java` | Orden de inicialización y el método sobrescrito en el constructor | `createChild`, `reset`, `Parent`, `Child`, `describe` | `OopTest.Initialization` |
| `Nesting.java` | `this$0`, clases anidadas `static`, captura en anónimas | `UsesOuter`, `IgnoresOuter`, `Nested`, `syntheticFields`, `anonymousCapturing` | `OopTest.NestedClasses` |
| `Defaults.java` | `default`, `static` y `private` en interfaces; el diamante | `Discount`, `Promotion`, `SeasonalDiscount` | `OopTest.InterfaceDefaults` |
| `Points.java` | Contrato de `equals` con herencia, composición, llave mutable, entidad con id generado | `Point`, `ColorPoint`, `ColoredPoint`, `PointRecord`, `MutableKey`, `CustomerEntity` | `OopTest.EqualsContract` |
| `Shop.java` | Ids tipados, invariantes, enum con transiciones, sealed + switch, `EnumMap` | `OrderId`, `OrderLine`, `Order`, `place`, `moveTo`, `OrderStatus`, `PaymentMethod`, `feeCents`, `countByStatus` | `OopTest.ModernModeling` |
| `Main.java` | Recorrido corto | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JLS §12 (ejecución: carga, enlace e inicialización)][jls12] y [§8 (clases, records en §8.10)][jls8].
- [`Object`][object] (docs.oracle.com, Java SE 21): el contrato de `equals` y `hashCode`, palabra por palabra.
- [Guía de records][records-guide] y [guía de sealed][sealed-guide] (docs.oracle.com, Java SE 21).
- [JEP 395: Records][jep395], [JEP 409: Sealed Classes][jep409] y [JEP 441: Pattern Matching for switch][jep441]
  (openjdk.org): la motivación y los casos borde.

**Lecturas**

- [*Data Oriented Programming in Java*][dop] (Brian Goetz, InfoQ): records, sealed y patrones como forma de modelar.
- [*The best way to implement equals, hashCode, and toString with JPA and Hibernate*][mihalcea] (Vlad Mihalcea): el
  problema de las entidades del apartado 5 y sus soluciones.
- [EqualsVerifier][equalsverifier]: la librería que verifica el contrato automáticamente; el ejercicio 27 construye
  una versión mínima.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 19 pruebas (`OopTest`); 28 ejercicios (6 🎯, 6 🎤) y su ⚡ (compartido con `patterns`); 0
  resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jls8]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-8.html
[jls12]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-12.html
[object]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Object.html
[objectmethods]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/runtime/ObjectMethods.html
[enummap]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/EnumMap.html
[records-guide]: https://docs.oracle.com/en/java/javase/21/language/records.html
[sealed-guide]: https://docs.oracle.com/en/java/javase/21/language/sealed-classes-and-interfaces.html
[jep395]: https://openjdk.org/jeps/395
[jep409]: https://openjdk.org/jeps/409
[jep441]: https://openjdk.org/jeps/441
[mihalcea]: https://vladmihalcea.com/the-best-way-to-implement-equals-hashcode-and-tostring-with-jpa-and-hibernate/
[equalsverifier]: https://jqno.nl/equalsverifier/
[dop]: https://www.infoq.com/articles/data-oriented-programming-java/
