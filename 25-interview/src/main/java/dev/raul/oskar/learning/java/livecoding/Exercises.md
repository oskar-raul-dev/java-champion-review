# Ejercicios: entrevista de código en vivo

<!-- toc -->
## Índice

- [Ejercicios: entrevista de código en vivo](#ejercicios-entrevista-de-código-en-vivo)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `livecoding` · **Guía:** [`docs/lessons/25-interview/01-livecoding.md`](../../../../../../../../../../docs/lessons/25-interview/01-livecoding.md) ·
> **Dónde se resuelven:** `livecoding/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../livecoding/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 25-interview/pom.xml test -Dtest='**/livecoding/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. **Cómo se practica:** cada
> reto lleva un **tiempo** (⏱) y se resuelve con reloj, en un solo archivo, primero con pruebas de `Check` dentro de
> un `main` (como en la plataforma) y después pasadas a JUnit. Antes de escribir código, anota en el archivo las
> preguntas que harías y los casos borde. Después del tiempo, contesta la **repregunta** en un comentario.

**Entrevista (🎤):** todos; los más frecuentes: 03, 06, 09, 12, 15, 18, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Palíndromo Unicode (⏱ 10 min).** ¿Es palíndromo una frase, ignorando mayúsculas, tildes, espacios y
signos? "Anita lava la tina", "¿Acaso hubo búhos acá?".
- Firma: `static boolean isPalindrome(String text)`
- Casos: las dos frases; cadena vacía; un emoji con modificador de tono. Repregunta: "¿y sin crear cadenas nuevas?"
  (dos índices sobre code points).

**02 🟢 🎤 Anagramas agrupados (⏱ 10 min).** Agrupa palabras que son anagramas entre sí.
- Firma: `static List<List<String>> groupAnagrams(List<String> words)`
- Casos: `["amor", "roma", "mora", "taza"]` da dos grupos; mayúsculas; la clave por conteo de letras frente a ordenar.
  Repregunta: complejidad de cada clave.

**03 🟢 🎤 Paréntesis balanceados (⏱ 10 min).** Valida `()[]{}` en una expresión con texto en medio.
- Firma: `static boolean balanced(String expr)`
- Casos: `"f(a[1]) { }"` sí; `"(]"` no; `")("` no. Con `ArrayDeque`, no con `Stack` (explica por qué en un comentario).

**04 🟢 FizzBuzz con pruebas (⏱ 5 min).** El clásico, pero empieza por `Check` y escribe los casos antes del código.
- Firma: `static String fizzBuzz(int n)`
- Casos: 1, 3, 5, 15, 0 y negativos (decide y anuncia qué haces). Repregunta: "agrega `Bazz` para el 7 sin un `if`
  más" (lista de reglas).

**05 🟢 Dos sumas (⏱ 10 min).** Los índices de dos números que suman un objetivo.
- Firma: `static Optional<int[]> twoSum(int[] values, int target)`
- Casos: con solución, sin solución, con números repetidos, con negativos. Primero O(n²), luego O(n) con un mapa.

**06 🟢 🎤 Métricas sin inicializar en 0 (⏱ 15 min).** Mínimo, máximo, media y mediana de una lista de montos en
centavos que puede estar vacía.
- Firma: `static Optional<Stats> stats(List<Long> cents)`
- Casos: vacía da `Optional.empty()`; todos negativos; mediana con cantidad par; desbordamiento de la suma con
  valores enormes (`Math.addExact`). Repregunta: "¿y en streaming, sin guardar la lista?" (todo menos la mediana).

**07 🟢 Lectura rápida (⏱ 10 min).** Lee N y luego N números de la entrada estándar y responde su suma, con
`FastInput` y con `Scanner`, midiendo con un millón de números.
- Firma: `static long sum(InputStream in)`
- Casos: la suma correcta con las dos; la diferencia de tiempo en un comentario (márgenes amplios).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 LRU cache (⏱ 20 min).** Una caché LRU con capacidad, primero con `LinkedHashMap` y luego con mapa + lista
doblemente enlazada propia.
- Firma: `final class Lru<K, V> { V get(K k); void put(K k, V v); }`
- Casos: expulsa el menos usado; `get` refresca; capacidad 1. Repregunta: "¿y concurrente?" (lección `collections`).

**09 🟡 🎤 Top-k en un stream infinito (⏱ 20 min).** Los k productos más vendidos de un stream de eventos que no
termina, consultables en cualquier momento.
- Firma: `final class TopSellers { void record(String sku); List<String> top(int k); }`
- Casos: empates, `top` mayor que los distintos, un millón de eventos. Repregunta: "¿y si los SKUs distintos no caben
  en memoria?" (Count-Min Sketch más heap, aproximado).

**10 🟡 Intervalos que se solapan (⏱ 20 min).** Fusiona ventanas de entrega `[inicio, fin)` de un día.
- Firma: `static List<Interval> merge(List<Interval> slots)` con `record Interval(LocalTime start, LocalTime end)`
- Casos: solapados, contiguos (`[9,10)` y `[10,11)`: decide), contenidos, desordenados. Repregunta: cuántos
  repartidores hacen falta como mínimo (máximo de intervalos simultáneos).

**11 🟡 Ventana sin repetir (⏱ 15 min).** La subcadena más larga sin caracteres repetidos, y luego la ventana mínima
que contiene todas las letras de otra cadena.
- Firma: `static String minWindow(String text, String letters)`
- Casos: `("ADOBECODEBANC", "ABC")` da `"BANC"`; sin solución da `""`; letras repetidas en `letters`.

**12 🟡 🎤 Tokenizar y contar en una pasada (⏱ 20 min).** De un archivo de reseñas (una por línea), la palabra más
frecuente por producto, sin cargar el archivo en memoria.
- Firma: `static Map<String, String> topWordBySku(Path reviews)` con líneas `sku<TAB>texto`
- Casos: tildes y mayúsculas cuentan igual; empates alfabéticos; líneas mal formadas se cuentan aparte. Repregunta:
  "exponlo como servicio" (qué endpoint, qué devuelve, qué pasa con un archivo de 10 GB).

**13 🟡 Árbol: el ancestro común (⏱ 20 min).** En el árbol de categorías del catálogo, la categoría común más
específica de dos productos.
- Firma: `static Category lowestCommon(Category root, String a, String b)`
- Casos: hermanos, uno ancestro del otro, en ramas distintas, un producto inexistente.

**14 🟡 BFS en una cuadrícula (⏱ 20 min).** El camino más corto de un repartidor en un mapa con bloqueos.
- Firma: `static OptionalInt shortestPath(char[][] grid)`
- Casos: sin camino, inicio igual a fin, cuadrícula de 1,000 × 1,000 (sin recursión). Repregunta: "¿y con calles de
  distinto costo?" (Dijkstra con `PriorityQueue`).

**15 🟡 🎤 Ring buffer de eventos (⏱ 15 min).** Los últimos N eventos de un log, con `snapshot()` en orden del más
viejo al más nuevo.
- Firma: `final class LastN<T> { void add(T e); List<T> snapshot(); }`
- Casos: menos de N, exactamente N, más de N, N = 1. Repregunta: "¿y si escriben varios hilos?" (lección `locks`).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Map-reduce por hash (⏱ 25 min).** Ventas por cliente de un CSV que no cabe en memoria: particiona en P
archivos temporales por hash del cliente, suma cada uno y junta.
- Firma: `static Map<String, Long> salesByCustomer(Path csv, int partitions, Path tmp)`
- Casos: el resultado igual que la versión en memoria; un cliente siempre cae en la misma partición; el hash
  negativo (`"polygenelubricants"`). Repregunta: "¿cómo lo paralelizas?" (una tarea por partición).

**17 🟠 Merge de k listas ordenadas (⏱ 25 min).** Junta k archivos de pedidos ordenados por fecha en uno ordenado,
leyendo de a una línea por archivo.
- Firma: `static void mergeSorted(List<Path> inputs, Path output)`
- Casos: archivos vacíos, fechas iguales (estable por archivo), k = 1. Con `PriorityQueue` de "cabezas".

**18 🟠 🎤 Rate limiter (⏱ 25 min).** Un limitador por cliente: como mucho N peticiones por ventana deslizante de un
minuto, con `Clock` inyectado.
- Firma: `final class RateLimiter { boolean allow(String client); }`
- Casos: N permitidas y la N+1 rechazada; al pasar el minuto vuelve a permitir; dos clientes independientes.
  Repregunta: "¿y con 12 réplicas?" (lección `concurrencyproblems`).

**19 🟠 Calculadora de expresiones (⏱ 30 min).** Evalúa `"2 + 3 * (4 - 1)"` con enteros, precedencia y paréntesis.
- Firma: `static long eval(String expr)`
- Casos: precedencia, paréntesis anidados, espacios, división entera, error de sintaxis con posición.

**20 🟠 Revisión de código en vivo (⏱ 20 min).** Un método de 40 líneas con `double` para dinero, un `HashMap`
compartido entre hilos, una fecha con `new Date()`, una excepción tragada y una prueba sin aserciones.
- Firma: `NOTAS.md` con los hallazgos priorizados (qué rompe en producción primero) y `Ex20ReviewTest`
- Casos: una prueba por hallazgo que lo demuestra. En el `NOTAS.md`, el orden en que los dirías y por qué.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Revisión de un PR generado con IA (⏱ 25 min).** Un PR "listo" que calcula probabilidades de demanda con
Poisson (desborda con factoriales), agrupa ventas por día en la zona del servidor (fechas mal) y procesa un stream
infinito guardando todo en un mapa (memoria).
- Firma: `NOTAS.md` y `Ex21AiReviewTest`
- Casos: tres pruebas que fallan con el código del PR (un λ grande da `NaN` o `Infinity`, un pedido a las 23:30 cae en
  otro día, la memoria crece sin límite) y la versión corregida de cada una.

**22 🔴 Autocompletar (⏱ 30 min).** Sugerencias de productos por prefijo, ordenadas por ventas, con un trie.
- Firma: `final class Autocomplete { void add(String name, long sales); List<String> suggest(String prefix, int k); }`
- Casos: prefijo vacío, sin coincidencias, tildes (`"cafe"` encuentra `"café"`), 100,000 nombres. Repregunta: memoria
  del trie frente a un `TreeMap.subMap`.

**23 🔴 Mediana en streaming (⏱ 25 min).** La mediana de los tiempos de respuesta a medida que llegan, con dos heaps.
- Firma: `final class RunningMedian { void add(long ms); double median(); }`
- Casos: cantidad par e impar, valores repetidos, un millón de valores. Repregunta: "¿y el p99?" (histograma o
  t-digest).

**24 🔴 Planificador de entregas (⏱ 30 min).** Asigna pedidos a repartidores minimizando el retraso máximo:
greedy por fecha límite con un heap de repartidores libres.
- Firma: `static List<Assignment> schedule(List<Delivery> deliveries, int couriers)`
- Casos: más pedidos que repartidores, empates de fecha, un pedido imposible a tiempo. Justifica el greedy en un
  comentario.

**25 🔴 Del reto al servicio (⏱ 35 min).** Toma el ejercicio 12 y exponlo con `com.sun.net.httpserver.HttpServer`:
`POST /reviews` acepta líneas, `GET /top/{sku}` responde la palabra; concurrente y con límite de tamaño.
- Firma: `final class ReviewService implements AutoCloseable { ReviewService(int port); }`
- Casos: dos clientes concurrentes; un cuerpo de más de 1 MB da 413; un SKU desconocido da 404. Con `HttpClient` en
  las pruebas.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Cinco simulacros cronometrados de 35 minutos.** Cinco sesiones completas de entrevista, cada una con un reto,
pruebas sin JUnit y tres repreguntas, hechas con reloj y grabadas en texto.
- Firma: `practice/simulacros/S1.java` … `S5.java` (un archivo cada uno, que corre con `java S1.java`) y
  `NOTAS.md`
- Requisitos: los cinco retos son nuevos (no de esta lista) y cubren texto, colecciones, grafos o árboles, streaming y
  concurrencia; cada archivo empieza con las preguntas aclaratorias y los casos borde, luego la solución ingenua y la
  mejorada, y termina con un `main` que corre al menos ocho `check`; las repreguntas ("exponlo como servicio", "¿y si
  no cabe en memoria?", "¿cómo lo paralelizas?") se responden por escrito al final.
- **Se verifica con:** una prueba que compila y corre los cinco archivos con el *source launcher* (`java S1.java`) y
  exige que todos impriman `✓`; en `NOTAS.md`, una tabla con el tiempo real de cada simulacro, dónde te trabaste y qué
  repasaste después.

[↑ Volver al índice](#índice)
