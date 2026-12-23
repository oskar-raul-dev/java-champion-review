# Ejercicios: cadenas, pool, regex y Unicode

<!-- toc -->
## Índice

- [Ejercicios: cadenas, pool, regex y Unicode](#ejercicios-cadenas-pool-regex-y-unicode)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `strings` · **Guía:** [`docs/lessons/02-language/02-strings.md`](../../../../../../../../../../docs/lessons/02-language/02-strings.md) ·
> **Dónde se resuelven:** `strings/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../strings/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/strings/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta corta) · **🎤** = pregunta
> típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[11]` = versión de Java en que llegó ·
> `EJ-NN` = ítem de *Effective Java*. Cada ejercicio trae firma sugerida y los casos que su prueba debe cubrir como
> mínimo. Los datos son los de la [Tienda](../../../../../../../../../../docs/Casos.md).

**Prioritarios (🎯):** 03, 10, 13, 16, 19, 22. **Entrevista (🎤):** 03, 04, 10, 15, 16, 21, 27.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 Iniciales de cliente.** `"ana maría  de la o"` → `"AMDLO"`.
- Firma: `static String initials(String fullName)`
- Casos: espacios múltiples, una sola palabra, cadena vacía (`""`), nombre con tilde inicial (`"Úrsula"` → `"Ú"`).

**02 🟢 Truncar con elipsis.** Si el texto pasa de `max`, cortarlo y terminar en `…` sin superar `max` caracteres.
- Firma: `static String ellipsize(String text, int max)`
- Casos: texto corto (igual), exacto, largo, `max = 1` (solo `…`), `max <= 0` lanza `IllegalArgumentException`.

**03 🟢 🎯 🎤 `==` frente a `equals`.** Escribe una prueba con seis comparaciones y su resultado esperado: dos
literales, literal frente a `new String`, literal frente a concatenación de constantes, literal frente a
concatenación con una variable, lo anterior con `intern()`, y `equals` en todos los casos.
- Firma: sin código de producción; todo en `Ex03IdentityTest`.
- Explica en un comentario por qué `==` "a veces funciona" y por qué eso es peor que si nunca funcionara.

**04 🟢 🎤 ¿Por qué `String` es inmutable?** En un comentario de la prueba, tres razones con un caso de código cada
una: llave de `HashMap` (hash cacheado), seguridad (un nombre de archivo validado que no cambia después) y
compartir sin copias (pool). EJ-17.
- Firma: `Ex04ImmutabilityTest` con una prueba por razón (la primera usa un `StringBuilder` como llave de un
  `HashMap`, lo modifica y demuestra que la entrada ya no se encuentra; con `String` eso no puede pasar).

**05 🟢 Slug de producto.** `"Cafetera Express 2000, ¡Nueva!"` → `"cafetera-express-2000-nueva"`.
- Firma: `static String slug(String name)`
- Casos: tildes (`"Canción"` → `"cancion"`, con `Normalizer`), guiones repetidos, guiones en los bordes, solo
  símbolos (`"!!!"` → `""`).

**06 🟢 `trim`, `strip` y NBSP `[11]`.** Una función que limpia bordes con **todos** los espacios Unicode, NBSP
incluido.
- Firma: `static String cleanEdges(String text)`
- Casos: `"\u2003x\u2003"`, `"\u00A0x\u00A0"`, `"\tx\n"`, `""`; una prueba que muestre que `strip()` solo no basta.

**07 🟢 Contar vocales.** Incluyendo `á é í ó ú ü` y mayúsculas.
- Firma: `static int vowels(String text)`
- Casos: `"Murciélago"` → `5`, `""` → `0`, `"pingüino"` → `4`, texto en NFD (vocal + acento combinante cuenta una).

**08 🟢 Recibo con text block `[15]`.** El recibo de un pedido con sus líneas, alineadas a la derecha en una columna de
10 caracteres, con un text block y `formatted`.
- Firma: `static String receipt(String orderId, List<Line> lines)` con `record Line(String sku, int qty, String price)`
- Casos: cero líneas, una, tres; la prueba compara contra un text block esperado (cuidado con el espacio final de
  cada línea: `\s` en el text block).

**09 🟢 Palíndromo Unicode.** Ignorando mayúsculas, tildes, espacios y signos.
- Firma: `static boolean isPalindrome(String text)`
- Casos: `"Anita lava la tina"`, `"¿Acaso hubo búhos acá?"`, `""` (sí), `"ab"` (no), `"👍x👍"` (sí: por code points,
  no por `char`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**10 🟡 🎯 🎤 Concatenar en un bucle.** Escribe `joinNaive` (con `+=`) y `joinBuilder` (un `StringBuilder` con capacidad
inicial), y una prueba que una 50,000 SKUs con cada una y mida el tiempo con `System.nanoTime` (sin JMH: es un
indicio, no una medición). EJ-63.
- Firma: `static String joinNaive(List<String> parts)`, `static String joinBuilder(List<String> parts)`
- Casos: mismo resultado; la ingenua tarda al menos 10 veces más con 50,000 partes (marca la prueba con
  `@Tag("slow")`).
- Explica en un comentario por qué fuera de un bucle `a + b + c` ya es óptimo desde Java 9 y dentro no.

**11 🟡 Validar email de cliente.** Una regex razonable (no RFC 5322 completo): local con letras, dígitos, `.`, `_`,
`%`, `+`, `-`; dominio con al menos un punto y TLD de 2 o más letras. Patrón compilado una vez.
- Firma: `static boolean isEmail(String text)`
- Casos: 6 válidos (incluido `ana+tienda@correo.mx`), 6 inválidos (`a@b`, `@x.mx`, `a..b@x.mx`, espacios, dos `@`,
  TLD de una letra).

**12 🟡 Parsear precios sucios.** Precios del catálogo como `"$1,250.50"`, `"1.250,50"`, `"MXN 99"`, `" 12.5 "` a
`BigDecimal` con escala 2. Decide por el último separador cuál es el decimal.
- Firma: `static BigDecimal parsePrice(String raw)`
- Casos: los cuatro de arriba, `"1,000"` (mil, no uno), `"abc"` lanza `IllegalArgumentException` con el texto en el
  mensaje.

**13 🟡 🎯 Regex compilada una vez.** Valida 100,000 SKUs con `String.matches` y con un `Pattern` estático; compara los
tiempos. Luego busca en el JDK qué hace `String.matches` por dentro y cítalo en un comentario. EJ-6.
- Firma: `static long countValidWithMatches(List<String> skus)`, `static long countValidWithPattern(List<String> skus)`
- Casos: mismo conteo; la versión con `Pattern` es más rápida (`@Tag("slow")`); 10 % de SKUs inválidos en los datos.

**14 🟡 Grupos con nombre `[7]`.** Parsear una línea de log de la tienda
`2026-12-22T10:15:30Z INFO  [ORD-00000042] pago aprobado PAY-00000007 1250.00 MXN`.
- Firma: `static LogLine parse(String line)` con `record LogLine(Instant at, String level, String orderId, String message)`
- Casos: línea completa, sin id de pedido (`orderId` vacío), nivel de 4 y 5 letras, línea basura lanza
  `IllegalArgumentException`; los grupos se leen por nombre, nunca por índice.

**15 🟡 🎤 Las trampas de `split`.** Una prueba por trampa con el resultado exacto: separador al final, separador al
inicio, límite `-1`, `0` y `2`, `"."` sin escapar, `"|"` sin escapar, cadena vacía (`"".split(",")` da un elemento,
no cero).
- Firma: `Ex15SplitTest`, sin código de producción.
- Explica en un comentario qué cambió en Java 8 con las coincidencias de ancho cero al inicio (`"ab".split("")`).

**16 🟡 🎯 🎤 La palabra con mayor puntaje.** Sobre un texto de reseñas, el puntaje de una palabra es la suma de sus
letras (`a = 1` … `z = 26`, sin tildes; la `ñ` cuenta como `n`). Devolver la palabra de mayor puntaje (en empate, la primera) y
la media, el máximo y el mínimo de puntaje. Es el reto de 35 minutos de las preguntas tipo entrevista.
- Firma: `static Score topWord(String text)` con `record Score(String word, int max, int min, double mean)`
- Casos: texto con tildes y signos, empate, una palabra, texto sin letras (`Optional` o excepción: decide y
  justifícalo), mayúsculas.

**17 🟡 Normalizar nombres de clientes.** Datos sucios: NBSP, tildes descompuestas (NFD), espacios múltiples, todo en
mayúsculas. Salida: NFC, un espacio, "Tipo Título" respetando partículas (`de`, `la`, `del`, `y`).
- Firma: `static String normalize(String raw)`
- Casos: `"  JOSÉ\u00A0DE  LA o "` → `"José de la O"`, nombre en NFD igual (con `equals`) al NFC, una sola palabra.

**18 🟡 Locale.** `"TITLE".toLowerCase()` con el locale por defecto en `tr`: demuéstralo cambiando
`Locale.setDefault` en la prueba (y restaurándolo en `@AfterEach`). Luego busca en el JDK un método que use
`toLowerCase()` sin locale y explica el riesgo.
- Firma: `static String safeLower(String text)` (con `Locale.ROOT`)
- Casos: `"TITLE"` en `tr` y en `en`, `"İSTANBUL"`, `"ß".toUpperCase()` (`"SS"`: cambia la longitud).

**19 🟡 🎯 Code points y emojis.** Invertir una cadena sin romper emojis ni tildes combinantes.
- Firma: `static String reverse(String text)`
- Casos: `"abc"`, `"👍x"` → `"x👍"` (con `StringBuilder.reverse` sí funciona: explica por qué en un comentario),
  `"e\u0301x"` → `"xe\u0301"` (aquí `StringBuilder.reverse` falla: necesitas `BreakIterator` o `\X`), `""`.

**20 🟡 Plantilla con marcadores.** `"Hola {nombre}, tu pedido {pedido} va en camino"` con un `Map`, usando
`Matcher.replaceAll(Function<MatchResult, String>)` `[9]`.
- Firma: `static String render(String template, Map<String, String> values)`
- Casos: todos los marcadores, uno faltante (lanza con el nombre), un valor con `$` y `\` (la trampa de
  `appendReplacement`: `Matcher.quoteReplacement`), plantilla sin marcadores.

**21 🟡 🎤 String Templates `[pv 21]` `[rm 23]`.** En `NOTAS.md` o en un comentario: qué eran, por qué se retiraron
en 23, y cómo se escribe hoy lo mismo con `formatted`, `MessageFormat` y `StringBuilder`. Implementa el ejemplo de
la JEP 430 (`STR."\{x} + \{y} = \{x + y}"`) con las tres alternativas.
- Firma: `static List<String> sumThreeWays(int x, int y)`
- Casos: las tres dan `"10 + 20 = 30"`; `MessageFormat` con un número grande (`1234567` → `"1,234,567"` según el
  locale: fíjalo).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**22 🟠 🎯 Pool e `intern` medidos.** Carga 1,000,000 de nombres de categoría repetidos (solo 8 distintos) en una lista
con y sin `intern()`, y mide la memoria retenida con `Runtime` (después de `System.gc()`, con varias repeticiones).
Luego cuenta las entradas del pool con `jcmd <pid> VM.stringtable`.
- Firma: `static List<String> load(int n, boolean intern)`
- Casos: con `intern` todos los elementos iguales son `==`; la versión con `intern` retiene al menos 5 veces menos
  (`@Tag("slow")`).
- Explica en un comentario por qué hoy (pool en el heap desde 7) `intern` ya no causa `OutOfMemoryError: PermGen`, y
  cuándo la deduplicación de G1 (`-XX:+UseStringDeduplication`) es mejor opción.

**23 🟠 Compact Strings `[9]`.** Demuestra el ahorro de memoria de Compact Strings: arranca la misma prueba con
`-XX:-CompactStrings` y sin la flag (Surefire con `argLine` en un perfil, o un `ProcessBuilder` que lanza otra JVM)
y compara la memoria de un millón de cadenas ASCII frente a un millón con un carácter fuera de Latin-1.
- Firma: `static long retainedBytes(int n, boolean latin1)`
- Casos: ASCII ocupa cerca de la mitad con Compact Strings; con un `"€"` en cada cadena no hay ahorro. Explica el
  campo `coder` en un comentario.

**24 🟠 `javap` de la concatenación.** Compila la misma clase con `--release 8` y `--release 21` (con `javac` desde la
prueba vía `ToolProvider` o `javax.tools`) y verifica en la salida de `javap -c` que una usa `StringBuilder` y la
otra `invokedynamic` a `makeConcatWithConstants`.
- Firma: `static String disassemble(String source, int release)`
- Casos: release 8 contiene `java/lang/StringBuilder`; release 21 contiene `makeConcatWithConstants` y no
  `StringBuilder`; una concatenación de solo constantes no genera ninguno de los dos.

**25 🟠 Tokenizador de expresiones de búsqueda.** El buscador de la tienda acepta
`categoria:ELE precio:<500 "cafetera express" -usado`. Tokenizar en filtros, frases y exclusiones con una sola regex
con alternancia y grupos con nombre.
- Firma: `static List<Token> tokenize(String query)` con `sealed interface Token` (`Filter`, `Phrase`, `Word`,
  `Exclude`)
- Casos: la consulta de arriba, comillas sin cerrar (error con la posición), espacios Unicode, consulta vacía.

**26 🟠 ReDoS.** Demuestra con `find()` y `assertTimeoutPreemptively` que `(a+){1,100}$` contra
`"a".repeat(n) + "!"` crece exponencialmente (mide n = 16, 20, 24) y reescribe el patrón con un posesivo o un grupo
atómico (`(?>...)`) para que no explote.
- Firma: `static Duration timeToReject(String regex, int n)`
- Casos: el patrón malo multiplica su tiempo por más de 5 cada 4 letras (en JDK 21, unos 600 ms con n = 24); el
  arreglado tarda menos de 1 s con n = 10,000.
- Explica en un comentario por qué el clásico `(a+)+$` ya no explota en el JDK 9+ (`java.util.regex` recuerda dónde
  falló un `+` o `*` sobre un grupo) y el cuantificador acotado `{1,100}` sí.

**27 🟠 🎤 `substring` y la fuga de 7u6.** Explica en un comentario cómo `substring` compartía el `char[]` hasta 7u6 y
por qué eso fugaba memoria, y escribe una prueba que demuestre que hoy no: retener mil `substring(0, 1)` de cadenas de
1 MB no retiene 1 GB.
- Firma: `static List<String> firstChars(int count, int size)`
- Casos: memoria retenida menor a 10 MB con count = 1,000 y size = 1 MB (`@Tag("slow")`).

**28 🟠 Comparar con `Collator`.** Ordenar productos por nombre como lo espera un humano en español: sin importar
mayúsculas ni tildes, `ñ` después de `n`, y números naturales (`"Taza 2"` antes que `"Taza 10"`).
- Firma: `static List<String> sortForHumans(List<String> names)`
- Casos: tildes, `ñ`, mayúsculas, números naturales; la prueba muestra que `Comparator.naturalOrder()` falla en cada
  caso.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**29 🔴 Motor de regex mínimo.** Implementar un matcher con backtracking para literales, `.`, `*`, `+`, `?`, `^`, `$`
y clases `[a-z]`, y luego una versión con el algoritmo de Thompson (NFA) que no tiene casos exponenciales.
- Firma: `interface MiniRegex { boolean matches(String text); }` con `static MiniRegex backtracking(String pattern)`
  y `static MiniRegex thompson(String pattern)`
- Casos: una batería de 30 pares (patrón, texto) comparada contra `java.util.regex`; el patrón `a?`ⁿ`a`ⁿ contra `a`ⁿ
  (el ejemplo de Russ Cox) con n = 30 tarda menos de 50 ms con Thompson y explota con backtracking.

**30 🔴 Diff de líneas.** Un `diff` mínimo entre dos textos con el algoritmo LCS (o Myers), con salida unificada
(`+`, `-`, ` `) como `git diff`.
- Firma: `static List<String> diff(String before, String after)`
- Casos: textos iguales, solo inserciones, solo borrados, cambios en medio, fines de línea `\r\n` frente a `\n`
  (normalizados con `lines()`), un texto vacío.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**31 ⚡ Pool de interning propio.** Un `Interner` con referencias débiles, comparado con `String.intern` con JMH.
- Firma: `final class WeakInterner { String intern(String s); int size(); }`, sobre un `WeakHashMap<String,
  WeakReference<String>>` o una tabla propia con `ReferenceQueue`.
- Requisitos: devuelve siempre la instancia canónica (`==`); seguro entre hilos; las cadenas que nadie más retiene
  desaparecen después de un GC (la prueba lo demuestra con `System.gc()` y espera acotada).
- **Se verifica con:** pruebas de identidad, de limpieza tras GC y de concurrencia (64 hilos internando las mismas
  1,000 cadenas: al final hay exactamente 1,000 canónicas); y un benchmark JMH (`intern` del JDK frente al propio,
  con 8, 1,000 y 100,000 cadenas distintas) con sus resultados y su explicación en un comentario. JMH se fija en
  `docs/Versions.md` al resolverlo.

[↑ Volver al índice](#índice)
