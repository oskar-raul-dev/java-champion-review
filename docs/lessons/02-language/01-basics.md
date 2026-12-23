# 01 · `basics` — Primitivos, boxing y números

<!-- toc -->
## Índice

- [01 · `basics` — Primitivos, boxing y números](#01--basics--primitivos-boxing-y-números)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Primitivos, literales y conversiones](#1-primitivos-literales-y-conversiones)
    - [2. Overflow silencioso y aritmética exacta](#2-overflow-silencioso-y-aritmética-exacta)
    - [3. División, residuo y bits](#3-división-residuo-y-bits)
    - [4. `double`: lo que IEEE 754 promete y lo que no](#4-double-lo-que-ieee-754-promete-y-lo-que-no)
    - [5. Numérico extremo](#5-numérico-extremo)
    - [6. `BigDecimal`: construir, comparar, dividir, redondear](#6-bigdecimal-construir-comparar-dividir-redondear)
    - [7. `Money`: un value object para el dinero](#7-money-un-value-object-para-el-dinero)
    - [8. Autoboxing por dentro](#8-autoboxing-por-dentro)
    - [9. El ternario y las sobrecargas](#9-el-ternario-y-las-sobrecargas)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.basics` · **Lección:** 8 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#02--basics--primitivos-boxing-y-números) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/basics/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/basics/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/basics/BasicsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué pasa de verdad con los números en Java: dónde se desbordan sin avisar, por qué `0.1 + 0.2` no es `0.3`, cómo se
maneja el dinero (y por qué nunca en `double`), y qué inserta javac cuando mezclas `int` con `Integer`. Son las
preguntas de "parece fácil" que separan a un senior en una revisión de código.

[↑ Volver al índice](#índice)

## Teoría

### 1. Primitivos, literales y conversiones

Ocho primitivos: `byte` (8 bits), `short` (16), `char` (16, sin signo), `int` (32), `long` (64), `float` (32),
`double` (64) y `boolean`. Los literales: `1_000_000` [7], `0b1010` [7], `0x1F`, `017` (**octal**: vale 15), `10L`,
`1f`, `1e3`.

- **Ampliar** (`int` → `long`, `long` → `double`) es implícito y nunca falla… salvo en precisión: `long` → `double`
  pierde dígitos por encima de 2⁵³.
- **Estrechar** exige un cast y **trunca** sin avisar: `(byte) 200` es `-56`; `(int) -3.99` es `-3` (hacia cero);
  `(int) NaN` es `0` y `(int) 1e20` satura en `Integer.MAX_VALUE`.
- **Promoción numérica** (JLS §5.6): en una expresión, `byte`, `short` y `char` se promueven a `int`. Por eso
  `b = b + 1` no compila con un `byte`, pero `b += 1` sí: el operador compuesto esconde un cast. Desde Java 20,
  `-Xlint:lossy-conversions` lo avisa (`Integers.compoundAssignment` lo suprime a propósito).

→ [JLS §5: conversiones y contextos][jls5]

### 2. Overflow silencioso y aritmética exacta

La aritmética entera es módulo 2ⁿ: `Integer.MAX_VALUE + 1` es `Integer.MIN_VALUE`, sin excepción. Tres variantes que
aparecen en revisiones:

- `Math.abs(Integer.MIN_VALUE)` es **negativo**: no hay `int` positivo para 2³¹.
- `(long) x * y` convierte antes de multiplicar; `(long) (x * y)` convierte un resultado que ya se desbordó
  (`100_000 * 100_000` da `1_410_065_408`).
- El promedio `(a + b) / 2` se desborda con valores grandes; `a + (b - a) / 2` o `(a + b) >>> 1` no (el bug histórico
  de la búsqueda binaria).

`Math.addExact`, `multiplyExact`, `toIntExact` [8] y `absExact` [15] lanzan `ArithmeticException` en lugar de
desbordarse. Lo muestra `Integers` y lo prueba `BasicsTest.IntegerArithmetic`.

→ [`Math` (Java SE 21)][math]

### 3. División, residuo y bits

- `%` conserva el **signo del dividendo**: `-7 % 3` es `-1`. Para índices circulares, días de la semana o cubos de un
  hash, `Math.floorMod` [8] da `2`.
- `>>` es desplazamiento aritmético (copia el signo); `>>>`, lógico (mete ceros): `-8 >> 1` es `-4`, `-8 >>> 28` es
  `15`.
- Un `int` como sin signo: `x & 0xFFFFFFFFL` o `Integer.toUnsignedLong` [8]; `Integer.compareUnsigned`,
  `divideUnsigned`.
- `Integer.bitCount`, `numberOfLeadingZeros`, `highestOneBit`, `BitSet` y `BigInteger` para lo que no cabe.

### 4. `double`: lo que IEEE 754 promete y lo que no

`double` es binario de 64 bits (IEEE 754): 53 bits de mantisa, unos 15–17 dígitos decimales. **`0.1` no tiene
representación exacta en binario**, igual que 1/3 no la tiene en decimal: `0.1 + 0.2` es `0.30000000000000004`. Se
compara con tolerancia (relativa, y absoluta cerca de cero), nunca con `==`.

- **`NaN`** no es igual a nada, ni a sí mismo; toda comparación con él es `false`. Una alerta
  `if (value > threshold)` con `value = NaN` **nunca salta** (`Floats.alertFires`): la versión segura pregunta
  `Double.isNaN` primero.
- **`-0.0`**: `0.0 == -0.0` es `true`, pero `Double.equals` los distingue y `1 / -0.0` es `-Infinity`.
- `Double.equals` y `Double.compare` comparan bits: `NaN` es igual a `NaN`. Los records usan esa semántica en su
  `equals` generado.
- `strictfp` ya no hace nada: desde Java 17 toda la aritmética de punto flotante es estricta (JEP 306).

→ [*What Every Computer Scientist Should Know About Floating-Point Arithmetic*][goldberg] (David Goldberg) ·
[JEP 306][jep306]

### 5. Numérico extremo

Los cálculos científicos y de probabilidad chocan con los límites de `double`:

| Qué | Dónde se rompe | Resultado |
|---|---|---|
| `n!` con `long` | 21! | Un negativo (overflow silencioso) |
| `n!` con `double` | 171! | `Infinity` |
| `Math.pow(10, 309)` | Más de ~1.8e308 | `Infinity` |
| `Math.exp(-1500)` | Menos de ~4.9e-324 | `0.0` (underflow) |
| `0 × ∞`, `∞ / ∞` | — | `NaN` |

La salida es **calcular en logaritmos**: `log(n!) = Σ log(i)` nunca se desborda, y el producto de probabilidades se
vuelve una suma. `Floats.poissonNaive(1000, 1000)` da `NaN` (`e^-1000` es `0.0` y `1000^1000` es `Infinity`);
`Floats.poissonLog` da `0.0126`. Es la pregunta de la revisión del PR con IA de las
[preguntas tipo entrevista](../../Temario.md#preguntas-tipo-entrevista).

### 6. `BigDecimal`: construir, comparar, dividir, redondear

`BigDecimal` es un entero sin límite (`unscaledValue`) más una **escala** (cuántos dígitos después del punto). Las
cuatro reglas:

1. **Nunca desde `double`**: `new BigDecimal(0.1)` guarda el binario exacto, `0.1000000000000000055511…`. Usa
   `new BigDecimal("0.1")` o `BigDecimal.valueOf(0.1)` (que pasa por `Double.toString`).
2. **`equals` compara valor y escala**: `2.0` y `2.00` no son `equals` (y un `HashSet` guarda los dos), pero
   `compareTo` da 0 (y un `TreeSet` guarda uno). Para dinero, fija la escala y el problema desaparece.
3. **Dividir sin escala** lanza `ArithmeticException: Non-terminating decimal expansion` si el resultado es
   periódico (1/3). Pasa siempre una escala y un `RoundingMode`, o un `MathContext` (precisión en dígitos
   significativos).
4. **El redondeo es una decisión de negocio**: `HALF_UP` (el escolar, `2.5 → 3`) sesga hacia arriba al sumar muchos
   redondeos; `HALF_EVEN` (bancario, `2.5 → 2`, `3.5 → 4`) no. Se redondea una vez, al final, no por línea.

*Effective Java*, ítem 60: no uses `float` ni `double` cuando necesitas respuestas exactas.

→ [`BigDecimal` (Java SE 21)][bigdecimal]

### 7. `Money`: un value object para el dinero

`Money` es el de la [Tienda](../../Casos.md#money): un record con `BigDecimal` y `Currency`, cuyo constructor compacto
**exige la escala de la moneda** (2 en MXN). Así `equals`, `hashCode` y `compareTo` coinciden, y `2.0` nunca llega a
existir: `Money.of("2.0", MXN)` lo normaliza a `2.00`.

- Operar monedas distintas lanza `IllegalArgumentException`.
- `percent` redondea con `HALF_EVEN` una sola vez.
- `allocate(n)` **reparte sin perder centavos**: trabaja en centavos, da a cada parte el cociente y reparte el residuo
  de uno en uno entre las primeras. `100.00` entre 3 es `[33.34, 33.33, 33.33]`, que suma `100.00`.
- En la base de datos: `NUMERIC(19,4)`, nunca `FLOAT` (lección `persistence`).

### 8. Autoboxing por dentro

Desde Java 5, javac convierte entre primitivos y wrappers: al envolver inserta `Integer.valueOf(int)` y al desenvolver
`intValue()` (se ve con `javap -c`). De ahí salen tres trampas:

- **La caché**: `Integer.valueOf` reusa instancias de `-128` a `127` (la JLS §5.1.7 lo exige; el máximo se amplía con
  `-XX:AutoBoxCacheMax`). Por eso `Integer a = 127, b = 127; a == b` es `true` y con 128 es `false`. Entre wrappers,
  siempre `equals`.
- **NPE sin llamada visible**: desenvolver `null` (`int x = map.get("falta")`) lanza `NullPointerException`.
- **Costo**: un `Long sum` como acumulador crea un objeto en cada vuelta (*Effective Java*, ítems 6 y 61). El
  escape analysis de la JIT a veces lo elimina, pero no se puede contar con ello.

`Long.valueOf(127).equals(127)` es `false`: el `127` se envuelve como `Integer`, y `Long.equals` exige otro `Long`.

→ [Autoboxing y unboxing (tutorial de Java)][autoboxing] · [JLS §5.1.7][jls5]

### 9. El ternario y las sobrecargas

El tipo de `c ? a : b` lo decide la JLS §15.25, y no siempre es el que parece:

| Expresión | Tipo | Resultado |
|---|---|---|
| `true ? 1 : "a"` | `Object` (referencia) | `Integer` 1 |
| `true ? 1 : 2.0` | `double` (promoción numérica) | `1.0` |
| `cond ? integerNull : 0` | `int` | **NPE** al desenvolver, aunque se asigne a un `Integer` |
| `cond ? integerNull : Integer.valueOf(0)` | `Integer` | `null`, sin NPE |

Con las sobrecargas, la resolución prefiere el método que no necesita boxing: en un `List<Integer>`, `remove(1)` llama
a `remove(int index)`, no a `remove(Object)`. Lo muestra `Boxing` y lo prueba `BasicsTest.Autoboxing`.

→ [JLS §15.25: el operador condicional][jls15]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=basics         # el recorrido de Main
./mvnw -f 02-language/pom.xml test -Dtest='BasicsTest'           # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/basics/**/*Test'   # la lección y tus ejercicios de practice/
```

Para ver el boxing que inserta javac:

```bash
./mvnw -q -f 02-language/pom.xml compile
javap -c -p -cp 02-language/target/classes dev.raul.oskar.learning.java.basics.Boxing | grep -E 'valueOf|Value'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Integers.java`: overflow, `addExact`, `abs(MIN_VALUE)`, `floorMod`, desplazamientos y el cast escondido de `+=`.
2. `Floats.java`: `0.1 + 0.2`, la alerta con `NaN`, los factoriales y Poisson ingenuo frente a logarítmico.
3. `Decimals.java`: las cuatro reglas de `BigDecimal`.
4. `Money.java`: la escala en el constructor compacto, `percent` y `allocate`.
5. `Boxing.java`: la caché, el NPE, el ternario y `remove`; míralo también en `javap`.
6. `BasicsTest.java`: una clase `@Nested` por archivo, cada trampa con su prueba.
7. `Main.java`: el recorrido corto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Integers.java` | Overflow, aritmética exacta, residuo, desplazamientos, bits, `+=` | `silentOverflow`, `exactSum`, `abs`, `widenBeforeAndAfter`, `remainderAndFloorMod`, `shifts`, `unsigned`, `bits`, `compoundAssignment` | `BasicsTest.IntegerArithmetic` |
| `Floats.java` | IEEE 754, `NaN`, numérico extremo, logaritmos | `pointOnePlusPointTwo`, `nearlyEqual`, `alertFires`, `alertFiresSafely`, `factorialLong`, `factorialDouble`, `log10Factorial`, `poissonNaive`, `poissonLog` | `BasicsTest.FloatingPoint` |
| `Decimals.java` | Construir, comparar, dividir y redondear `BigDecimal` | `fromDouble`, `equalsVersusCompareTo`, `divideExact`, `divide`, `round` | `BasicsTest.BigDecimals` |
| `Money.java` | Value object de dinero con escala fija y reparto sin perder centavos | `of`, `ofCents`, `plus`, `minus`, `times`, `percent`, `negate`, `allocate`, `compareTo` | `BasicsTest.MoneyValue` |
| `Boxing.java` | Caché de `Integer`, NPE al desenvolver, ternario, sobrecargas, costo | `sameInstance`, `longEqualsInt`, `unbox`, `ternaryUnboxes`, `ternarySafe`, `ternaryPromotes`, `removeOverload`, `sumBoxed`, `sumPrimitive` | `BasicsTest.Autoboxing` |
| `Main.java` | Recorrido corto | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`BigDecimal`][bigdecimal] (docs.oracle.com, Java SE 21): la nota sobre `equals` y escala, y la tabla de
  `RoundingMode`.
- [`Math`][math] (docs.oracle.com, Java SE 21): los métodos `*Exact`, `floorMod`, `fma`, `clamp` [21].
- [`Integer`][integer] y [`Double`][double] (docs.oracle.com, Java SE 21): `valueOf` y su caché, los métodos sin
  signo, `Double.equals` frente a `==`.
- [JLS §4 (tipos y valores)][jls4], [§5 (conversiones)][jls5] y [§15 (expresiones, el ternario en §15.25)][jls15].
- [JEP 306: Restore Always-Strict Floating-Point Semantics][jep306] (openjdk.org): por qué `strictfp` ya no importa.

**Lecturas**

- [*What Every Computer Scientist Should Know About Floating-Point Arithmetic*][goldberg] (David Goldberg): el texto
  clásico de IEEE 754.
- [The Floating-Point Guide][fpgui]: la versión corta y práctica, con cómo comparar.
- [JVM Anatomy Quark #18: Scalar Replacement][shipilev-scalar] (Aleksey Shipilëv): cuándo el escape analysis elimina
  los objetos de boxing (ejercicio 24).
- [Autoboxing y unboxing][autoboxing] (tutorial de Java, Oracle): las reglas básicas.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 36 pruebas (`BasicsTest`); 29 ejercicios (6 🎯, 6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[bigdecimal]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/math/BigDecimal.html
[math]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Math.html
[integer]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Integer.html
[double]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Double.html
[jls4]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-4.html
[jls5]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-5.html
[jls15]: https://docs.oracle.com/javase/specs/jls/se21/html/jls-15.html#jls-15.25
[jep306]: https://openjdk.org/jeps/306
[goldberg]: https://docs.oracle.com/cd/E19957-01/806-3568/ncg_goldberg.html
[fpgui]: https://floating-point-gui.de/
[shipilev-scalar]: https://shipilev.net/jvm/anatomy-quarks/18-scalar-replacement/
[autoboxing]: https://docs.oracle.com/javase/tutorial/java/data/autoboxing.html
