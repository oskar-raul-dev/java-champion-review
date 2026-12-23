# Ejercicios: primitivos, boxing y números

<!-- toc -->
## Índice

- [Ejercicios: primitivos, boxing y números](#ejercicios-primitivos-boxing-y-números)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `basics` · **Guía:** [`docs/lessons/02-language/01-basics.md`](../../../../../../../../../../docs/lessons/02-language/01-basics.md) ·
> **Dónde se resuelven:** `basics/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../basics/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/basics/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[8]` = versión de Java en que llegó ·
> `EJ-NN` = ítem de *Effective Java*. Cada ejercicio trae firma sugerida y los casos que su prueba debe cubrir como
> mínimo. El dinero sigue las convenciones de la [Tienda](../../../../../../../../../../docs/Casos.md#money).

**Prioritarios (🎯):** 01, 04, 10, 12, 15, 22. **Entrevista (🎤):** 01, 04, 10, 15, 21, 26.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎯 🎤 La caché de `Integer`.** Explica con pruebas por qué `Integer a = 127, b = 127; a == b` es `true` y con
128 es `false`. Incluye `-128`, `Integer.valueOf` frente a `new Integer` (deprecado en 9 y marcado para borrar en 16, `[dep 9]`: compílalo y
copia el aviso) y `Long`.
- Firma: sin código de producción; todo en `Ex01IntegerCacheTest`.
- Explica en un comentario qué inserta javac (`javap -c`) y qué cambia con `-XX:AutoBoxCacheMax=1000` (pruébalo
  con un perfil de Surefire o anótalo como experimento).

**02 🟢 Literales.** Una prueba por literal: `1_000_000`, `0b1010`, `0x1F`, `017` (¡octal!), `1e3`, `1f`, `'a' + 1`,
`(char) ('a' + 1)`, `10L`.
- Firma: `Ex02LiteralsTest`.
- Casos: el valor y el tipo de cada uno (`Object o = …; o.getClass()`); el `017` que vale 15.

**03 🟢 Ampliar y estrechar.** Funciones que convierten sin sorpresas: `int` a `byte` que lanza si no cabe, y `long` a
`int` con `Math.toIntExact` `[8]`.
- Firma: `static byte toByteExact(int value)`, `static int toIntExact(long value)`
- Casos: `127`, `128` (lanza), `-128`, `-129` (lanza), `Long.MAX_VALUE` (lanza).

**04 🟢 🎯 🎤 Overflow.** Suma de precios en centavos con `int` que se desborda en silencio, y la versión con
`Math.addExact`.
- Firma: `static int totalCents(int[] cents)`, `static int totalCentsExact(int[] cents)`
- Casos: un arreglo normal; uno cuya suma pasa de `Integer.MAX_VALUE` (la primera da un negativo, la segunda lanza
  `ArithmeticException`); arreglo vacío.

**05 🟢 Residuo con negativos.** Día de la semana a partir de un desplazamiento que puede ser negativo.
- Firma: `static int dayOfWeek(int start, int offset)` (0 = lunes … 6 = domingo)
- Casos: `(0, 8) → 1`, `(0, -1) → 6` (con `%` da `-1`), `(3, -10) → 0`, `offset = Integer.MIN_VALUE`.

**06 🟢 Bits de permisos.** Banderas de permisos de un usuario de la tienda en un `int`: leer, escribir, borrar,
administrar.
- Firma: `static int grant(int flags, int permission)`, `static int revoke(int flags, int permission)`,
  `static boolean has(int flags, int permission)`, `static int count(int flags)` (con `Integer.bitCount`)
- Casos: conceder dos veces es idempotente; revocar lo que no se tiene; los cuatro a la vez.

**07 🟢 `double` para comparar.** `nearlyEqual` con tolerancia absoluta y relativa.
- Firma: `static boolean nearlyEqual(double a, double b, double absTol, double relTol)`
- Casos: `0.1 + 0.2` y `0.3`; números enormes (`1e20` y `1e20 + 1e5`); cerca de cero (`1e-300` y `0`); `NaN`;
  infinitos.

**08 🟢 `-0.0`.** Demuestra con pruebas: `0.0 == -0.0`, `Double.equals`, `Math.min(0.0, -0.0)`, `1 / -0.0`,
`Double.compare`, y qué pasa con una llave `-0.0` en un `HashMap<Double, …>` buscada con `0.0`.
- Firma: `Ex08NegativeZeroTest`.

**09 🟢 `BigDecimal` desde `double`.** `new BigDecimal(0.1)` frente a `BigDecimal.valueOf(0.1)` frente a `new
BigDecimal("0.1")`, y la misma comparación con `0.5` (que sí es exacto en binario). EJ-60.
- Firma: `Ex09BigDecimalFromDoubleTest`.
- Casos: los textos exactos de `toPlainString()`; `0.5` sale igual por los tres caminos.

[↑ Volver al índice](#índice)

## 🟡 Medios

**10 🟡 🎯 🎤 Revisión de código: dinero en `double`.** Te llega este método de un PR:
```java
double total(List<Double> prices, double discountPct) {
    double sum = 0;
    for (Double p : prices) sum += p;
    return sum - sum * discountPct / 100;
}
```
Escribe una prueba que lo haga fallar (redondeo, `null` en la lista, boxing), y reescríbelo con `Money` y
`BigDecimal`. EJ-60, EJ-61.
- Firma: `static Money total(List<Money> prices, BigDecimal discountPct)`
- Casos: `0.10 × 3` da `0.30` exacto; descuento de `33.333 %` redondeado con `HALF_EVEN`; lista vacía; monedas
  mezcladas (lanza). En un comentario, los cuatro problemas que encontraste en el PR.

**11 🟡 Precio con IVA.** Precio neto, IVA del 16 % y precio total, redondeando una sola vez y al final.
- Firma: `static Money withTax(Money net, BigDecimal ratePct)`
- Casos: `100.00 → 116.00`; `0.15 → 0.17` (`0.174` redondeado); `9.99 → 11.59`; demuestra que redondear el IVA por
  línea y luego sumar da distinto que sumar y luego redondear (con 3 líneas de `0.15`).

**12 🟡 🎯 Repartir sin perder centavos.** Reparto proporcional de un descuento entre las líneas de un pedido según su
peso (`ratios`), con los centavos sobrantes asignados a las líneas con mayor residuo (método del resto mayor).
- Firma: `static List<Money> allocate(Money total, int[] ratios)`
- Casos: `100.00` en `[1, 1, 1]` → `[33.34, 33.33, 33.33]`; `0.05` en `[3, 7]`; un ratio `0`; la suma siempre igual
  al total; ratios negativos lanzan.

**13 🟡 `equals` y `compareTo` en `BigDecimal`.** Mete `new BigDecimal("2.0")` y `new BigDecimal("2.00")` en un
`HashSet`, en un `TreeSet` y en un `HashMap` como llaves.
- Firma: `Ex13BigDecimalCollectionsTest`.
- Casos: el `HashSet` tiene 2 elementos y el `TreeSet` 1; `stripTrailingZeros()` como arreglo (y su trampa con
  `100` → `1E+2`).

**14 🟡 Redondeo como decisión de negocio.** Una tabla de 10 montos de empate (`x.xx5`) redondeados con `HALF_UP`,
`HALF_EVEN`, `HALF_DOWN`, `CEILING` y `FLOOR`, y la suma de cada columna frente a la suma exacta.
- Firma: `static Map<RoundingMode, BigDecimal> sumRounded(List<BigDecimal> amounts)`
- Casos: `HALF_EVEN` es la que menos se aleja de la suma exacta con datos de empate; negativos con `CEILING` y
  `FLOOR`.

**15 🟡 🎯 🎤 El ternario que desenvuelve.** Qué imprime cada una, con una prueba por caso: `Object o = true ? 1 : "a";`,
`Object o = true ? 1 : 2.0;`, `Integer x = null; int y = cond ? x : 0;`, `Integer z = cond ? x : 0;` y la versión
con `Integer.valueOf(0)`.
- Firma: `Ex15TernaryTest`.
- Explica en un comentario la regla de la JLS (§15.25) que decide el tipo del ternario.

**16 🟡 NPE silencioso.** Un `Map<String, Integer>` de stock por SKU; `int units = stock.get(sku);` con un SKU que no
existe. Escribe tres arreglos: `getOrDefault`, `Optional`, y un `Map<String, int[]>` o `AtomicInteger` según si hay
que modificarlo.
- Firma: `static int units(Map<String, Integer> stock, String sku)`
- Casos: SKU existente, inexistente (0), con valor `null` explícito en el mapa (¡`getOrDefault` no ayuda!).

**17 🟡 `List.remove` y la sobrecarga.** Quita el valor `1` de un `List<Integer>` con `[10, 1, 20]` de tres formas
correctas y muestra la incorrecta.
- Firma: `static List<Integer> removeValue(List<Integer> list, int value)`
- Casos: `remove(Integer.valueOf(1))`, `removeIf`, `remove((Object) 1)`. La incorrecta, `remove(1)`, parece funcionar
  con esta lista por casualidad (el `1` está en la posición 1): repite con `[10, 20, 1]` y explica en un comentario
  qué pasó.

**18 🟡 Enteros sin signo `[8]`.** Un checksum de 32 bits sin signo (suma de bytes de un mensaje, módulo 2³²)
impreso como número positivo y en hexadecimal.
- Firma: `static long checksum(byte[] data)`, `static String hex(int value)`
- Casos: `"abc"` en UTF-8; un mensaje cuya suma pasa de `Integer.MAX_VALUE`; bytes negativos (`(byte) 200` cuenta
  como 200, no como `-56`); `Integer.toUnsignedString` y `Integer.compareUnsigned`.

**19 🟡 Parsear números.** `Integer.parseInt`, `Integer.valueOf`, `Integer.decode`, `NumberFormat` con `Locale` y
`Double.parseDouble` frente a entradas raras.
- Firma: `static OptionalInt parseQuantity(String text)`
- Casos: `"42"`, `" 42 "` (falla: hay que `strip`), `"+42"`, `"0x2A"` (solo con `decode`), `"4,2"`, `"1e3"`,
  `"2147483648"`, `""`, `null`.

**20 🟡 `Math` que no conocías.** Una prueba por método: `floorDiv`, `ceilDiv` `[18]`, `clamp` `[21]`, `fma` `[9]`,
`hypot`, `nextUp`, `ulp`, `signum`, `multiplyHigh` `[9]`, `absExact` `[15]`.
- Firma: `Ex20MathTest`.
- Casos: el valor de cada uno y un caso límite (por ejemplo, `ceilDiv(-7, 2)` y `clamp(5L, 1, 3)`).

**21 🟡 🎤 ¿`float` o `double`?** En un comentario de la prueba: cuándo usarías `float` hoy (memoria, gráficos, ML), la
pérdida de precisión de `16_777_217` como `float`, y la suma de `0.1f` diez veces.
- Firma: `Ex21FloatTest` con esos tres casos medidos.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**22 🟠 🎯 Numérico extremo: revisión de un PR con IA.** Un PR calcula la probabilidad de recibir exactamente `k`
pedidos en una hora con Poisson (`e^-λ λ^k / k!`) y una alerta `if (p < 1e-6) alert()`. Encuentra con pruebas los
tres bugs (factorial que se desborda, `0 × ∞ = NaN`, alerta que nunca salta con `NaN`) y reescríbelo en logaritmos.
- Firma: `static double poisson(double lambda, int k)`, `static boolean isAnomalous(double lambda, int k)`
- Casos: `λ = 3, k = 2` contra el valor exacto; `λ = 1000, k = 1000` (≈ `0.0126`); `λ = 1000, k = 1500` (anómalo);
  `λ = 0`; `k` negativo lanza.

**23 🟠 `BigInteger` y factoriales.** `n!` exacto con `BigInteger` hasta 1,000, contando sus dígitos y sus ceros
finales (y la fórmula de Legendre para contarlos sin calcular el factorial).
- Firma: `static BigInteger factorial(int n)`, `static int trailingZeros(int n)`
- Casos: `20!` coincide con `long`; `100!` tiene 158 dígitos y 24 ceros; `trailingZeros(1_000_000)` en menos de
  1 ms; `n` negativo lanza.

**24 🟠 Boxing en un bucle caliente.** Mide `sumBoxed` frente a `sumPrimitive` de la lección con 50 millones de
iteraciones, con varias repeticiones y calentamiento, y luego cuenta las asignaciones con `-Xlog:gc` o JFR. EJ-6,
EJ-61.
- Firma: `static Duration time(Runnable task, int warmups, int runs)`
- Casos: la versión con boxing es varias veces más lenta (`@Tag("slow")`). Explica en un comentario por qué a veces
  la diferencia casi desaparece (escape analysis) y cómo comprobarlo con `-XX:-DoEscapeAnalysis`.

**25 🟠 Conversión de monedas.** Convertir entre MXN, USD y EUR con tasas como `BigDecimal`, redondeando una sola vez
al final, y demostrar que ir y volver no siempre devuelve el mismo monto.
- Firma: `static Money convert(Money amount, Currency target, Map<String, BigDecimal> rates)`
- Casos: `100.00 MXN → USD → MXN` (puede perder un centavo: explica por qué); monedas con 0 decimales (`JPY`); tasa
  que falta (lanza con el par en el mensaje).

**26 🟠 🎤 `hashCode` de un `double`.** Implementa un `record Point(double x, double y)` y demuestra que el `equals` que
genera el record trata bien `NaN` y `-0.0` (como `Double.compare`), y que un `equals` escrito a mano con `==` rompe
el contrato.
- Firma: `record Point(double x, double y)` y `final class BadPoint` con `equals` a mano.
- Casos: `new Point(NaN, 0).equals(new Point(NaN, 0))` es `true`; con `BadPoint`, `false` (un `HashSet` acumula
  duplicados); `Point(0.0, 0)` frente a `Point(-0.0, 0)`.

**27 🟠 Promoción numérica.** Un `byte b = 10; b = b + 1;` no compila y `b += 1` sí; `short + short` da `int`; `char +
int`; `int / int` frente a `int / double`. Una prueba por regla y, para cada una, el bytecode (`iadd`, `i2b`) que lo
explica.
- Firma: `Ex27PromotionTest`.
- Casos: el promedio de dos `int` grandes (`(a + b) / 2` se desborda; `a + (b - a) / 2` y `(a + b) >>> 1` no).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**28 🔴 `Money` con varias monedas.** Un `MoneyBag` que acumula montos de varias monedas y solo convierte al pedir el
total en una moneda, con pruebas de propiedades (ciento de casos aleatorios con semilla fija): conmutatividad,
asociatividad, elemento neutro y que el reparto nunca pierde centavos.
- Firma: `final class MoneyBag { MoneyBag plus(Money m); Money total(Currency c, Map<String, BigDecimal> rates); }`
- Casos: las cuatro propiedades con 1,000 casos cada una; una bolsa vacía; montos negativos (reembolsos).

**29 🔴 Suma compensada.** Sumar un millón de `double` con la suma ingenua, con Kahan, con `DoubleStream.sum()` (que
usa compensación) y con `BigDecimal`, sobre datos con magnitudes muy distintas.
- Firma: `static double naive(double[] xs)`, `static double kahan(double[] xs)`, `static BigDecimal exact(double[] xs)`
- Casos: `1e16` seguido de un millón de `1.0`: la ingenua pierde el millón, Kahan no; el error de cada una frente a
  la exacta; un arreglo con `NaN`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**30 ⚡ Calculadora de precisión arbitraria.** Un parser de expresiones (descenso recursivo) que evalúa con
`BigDecimal`.
- Firma: `final class Calculator { Calculator(MathContext context); BigDecimal eval(String expression); }`
- Soporta: `+ - * /`, potencia entera `^` (asociativa a la derecha), paréntesis, menos unario, `sqrt(x)` (Newton con
  la precisión del `MathContext`), variables (`eval("x * 2", Map.of("x", …))`) y porcentajes (`100 + 16%`).
- Errores: `CalculatorException` con la posición del carácter que falla (paréntesis sin cerrar, operador doble,
  división entre cero, función desconocida).
- **Se verifica con:** una batería de 40 expresiones con su resultado exacto (`0.1 + 0.2 = 0.3`, `1 / 3` con 50
  dígitos, `2 ^ 3 ^ 2 = 512`, `sqrt(2)` con 100 dígitos comparado contra `BigDecimal.sqrt(MathContext)` `[9]`, `-2 ^ 2`
  según la precedencia que elijas y documentes); 10 expresiones inválidas con la posición exacta del error; y una
  prueba que muestra que la misma expresión con `double` da otro resultado.

[↑ Volver al índice](#índice)
