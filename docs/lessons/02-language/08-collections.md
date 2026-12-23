# 08 · `collections` — Colecciones por dentro

<!-- toc -->
## Índice

- [08 · `collections` — Colecciones por dentro](#08--collections--colecciones-por-dentro)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. `HashMap`: tabla, hash perturbado e índice](#1-hashmap-tabla-hash-perturbado-e-índice)
    - [2. Resize y el error de dimensionar](#2-resize-y-el-error-de-dimensionar)
    - [3. Colisiones y treeify](#3-colisiones-y-treeify)
    - [4. `HashMap` entre hilos](#4-hashmap-entre-hilos)
    - [5. `LinkedHashMap` y la caché LRU](#5-linkedhashmap-y-la-caché-lru)
    - [6. `TreeMap`, `IdentityHashMap` y `WeakHashMap`](#6-treemap-identityhashmap-y-weakhashmap)
    - [7. Listas, colas y pilas](#7-listas-colas-y-pilas)
    - [8. `merge`, `computeIfAbsent` y compañía](#8-merge-computeifabsent-y-compañía)
    - [9. Comparar y ordenar](#9-comparar-y-ordenar)
    - [10. Iteradores fail-fast](#10-iteradores-fail-fast)
    - [11. Sequenced Collections](#11-sequenced-collections)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.collections` · **Lección:** 15 de 79 · 🎯
**Enlaces:** [temario](../../Temario.md#02--collections--colecciones-por-dentro) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/collections/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/collections/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/collections/CollectionsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo está hecho `HashMap` por dentro (la pregunta de entrevista por excelencia), por qué Java 8 le metió árboles,
cómo se arma una caché LRU en diez líneas, qué colección elegir para cada consulta de la tienda, y las trampas de
comparar, ordenar y modificar mientras se itera.

[↑ Volver al índice](#índice)

## Teoría

### 1. `HashMap`: tabla, hash perturbado e índice

Un `HashMap` es un arreglo de **cubos** (`table`); cada cubo es una lista enlazada de nodos (o un árbol, apartado 3).
Para `put(k, v)`:

1. **Hash perturbado**: `h = k.hashCode(); h ^ (h >>> 16)`. Mezcla los 16 bits altos con los bajos porque el índice
   solo usa los bajos, y muchos `hashCode` varían solo en los altos (`HashMapInternals.spread`).
2. **Índice**: `(n - 1) & hash`. Como `n` es siempre **potencia de dos**, la máscara equivale a `hash % n` y es mucho
   más barata (`bucketIndex`).
3. Recorre el cubo comparando hash y luego `equals`; si encuentra la llave, reemplaza el valor; si no, agrega el nodo.

La llave `null` está permitida y va al cubo 0. Por eso `equals` y `hashCode` consistentes (lección `oop`) son la base
de todo: dos llaves iguales con hash distinto caen en cubos distintos y el mapa "pierde" entradas.

→ [`HashMap` (Java SE 21)][hashmap] · [`HashMap.java` en el JDK 21][hashmap-src]

### 2. Resize y el error de dimensionar

Cuando el tamaño pasa del **umbral** (`capacidad × factor de carga`, 0.75 por defecto), la tabla se duplica y cada
nodo se redistribuye. Como la tabla crece al doble, un nodo del cubo `i` va a `i` o a `i + capacidadVieja` según un
solo bit del hash: no hace falta recalcularlo.

El error clásico: `new HashMap<>(1000)` **no** es "un mapa para 1,000 elementos". Crea 1,024 cubos con umbral 768, y
el elemento 769 provoca un resize. Para 1,000 elementos hay que pedir `ceil(1000 / 0.75) = 1334` de capacidad, que es
lo que hace `HashMap.newHashMap(1000)` [19] (`HashMapInternals.tableSizeForExpected`).

### 3. Colisiones y treeify

Si muchas llaves caen en el mismo cubo, la lista se vuelve O(n) por búsqueda. Desde Java 8 (JEP 180), un cubo con
**8 o más nodos** se convierte en un **árbol rojinegro** (si la tabla tiene al menos 64 cubos; si no, se duplica la
tabla) y vuelve a lista al bajar de 6. En el árbol, la búsqueda es O(log n): ordena por hash, luego por `Comparable`
si las llaves lo son, y si no desempata con `System.identityHashCode`, lo que no ayuda a encontrarlas.

El motivo fue de seguridad: **ataques de colisión**. El `hashCode` de `String` es predecible: `"Aa"` y `"BB"` valen
2112, y cualquier concatenación de esos bloques también colisiona (`HashMapInternals.collidingStrings`: 2^k cadenas
con un solo hash). Un atacante que manda miles de parámetros HTTP así convertía cada `HashMap` del servidor en una
lista. `CollectionsTest.HashMapMath.treeifiedBucketsKeepComparableCollisionsFast` mete 20,000 llaves en un mismo cubo
en menos de 2 segundos gracias al árbol.

→ [JEP 180: Handle Frequent HashMap Collisions with Balanced Trees][jep180]

### 4. `HashMap` entre hilos

`HashMap` no es seguro entre hilos. Con escrituras concurrentes se **pierden inserciones** y el estado interno se
corrompe. En Java 7, dos hilos haciendo resize a la vez podían crear un **ciclo** en una lista de cubo, y el siguiente
`get` se quedaba en un bucle infinito con la CPU al 100 %: un incidente famoso. Java 8 cambió la redistribución
(conserva el orden de la lista) y el ciclo ya no ocurre, pero el mapa sigue mal. Para concurrencia:
`ConcurrentHashMap` (lección `concurrentcollections`).

### 5. `LinkedHashMap` y la caché LRU

`LinkedHashMap` agrega una lista doblemente enlazada sobre los nodos, que conserva el **orden de inserción** o, con
`accessOrder = true`, el **orden de acceso**: cada `get` mueve la entrada al final. Con `removeEldestEntry` devolviendo
`size() > capacidad`, la primera (la menos usada) sale sola: una caché LRU completa (`LruCache`). No es segura entre
hilos; para eso, Caffeine o un `ConcurrentHashMap` con otra política.

→ [`LinkedHashMap` (Java SE 21)][linkedhashmap]

### 6. `TreeMap`, `IdentityHashMap` y `WeakHashMap`

- **`TreeMap`** es un árbol rojinegro ordenado por `Comparable` o un `Comparator`: O(log n) por operación y
  navegación (`floorEntry`, `ceilingKey`, `headMap`, `subMap`, `descendingMap`). Las bandas de precio de la tienda son
  un `floorEntry` (`ShopQueries.band`).
- **`IdentityHashMap`** compara llaves con `==` y usa `System.identityHashCode`: para recorrer grafos con ciclos o
  serializar, donde importa el objeto y no su valor.
- **`WeakHashMap`** guarda las llaves con referencias débiles: cuando nadie más las referencia, el GC las limpia y la
  entrada desaparece. Útil para metadatos asociados a objetos de vida ajena (cuidado: el valor no debe referenciar a
  la llave, o nunca se libera).

→ [`TreeMap` (Java SE 21)][treemap]

### 7. Listas, colas y pilas

- **`ArrayList`** gana casi siempre: acceso O(1), datos contiguos en memoria (localidad de caché), y agregar al
  final es O(1) amortizado. **`LinkedList`** solo gana insertando o quitando en medio **con un iterador ya
  posicionado**; cada nodo es un objeto aparte de ~24–32 bytes.
- **`ArrayDeque`** reemplaza a `Stack` y `Vector` (sincronizados sin necesidad) como pila, y a `LinkedList` como
  cola. No admite `null`.
- **`PriorityQueue`** es un min-heap binario en un arreglo: `peek` O(1), `offer` y `poll` O(log n). Su iteración **no**
  está ordenada. El **top-k** se hace con un min-heap de tamaño `k` cuya raíz es "el peor de los mejores": O(n log k)
  en lugar de ordenar todo (`ShopQueries.topK`).

### 8. `merge`, `computeIfAbsent` y compañía

Los métodos de `Map` de Java 8 hacen en una búsqueda lo que antes eran dos o tres:

| Necesidad | Método |
|---|---|
| Contar o sumar | `map.merge(k, 1, Integer::sum)` |
| Agrupar en listas | `map.computeIfAbsent(k, x -> new ArrayList<>()).add(v)` |
| Leer con valor por defecto | `map.getOrDefault(k, 0)` (cuidado: si la llave existe con valor `null`, devuelve `null`) |
| Actualizar solo si existe | `map.computeIfPresent(k, (key, old) -> …)`; devolver `null` borra la entrada |

`ShopQueries.unitsBySku` y `skusByCategory` los usan con las ventas de la tienda.

### 9. Comparar y ordenar

- **El comparador con resta** (`(a, b) -> a - b`) se desborda: `Integer.MIN_VALUE - 1` da un positivo y el orden se
  invierte (`Ordering.BY_SUBTRACTION`). Siempre `Integer.compare` o `Comparator.comparingInt`.
- **Combinadores** [8]: `comparing(…).thenComparing(…, reverseOrder()).thenComparing(…)` dan un orden total legible
  (`Ordering.CATALOG_ORDER`). Constrúyelos una vez, en una constante: crearlos dentro de un bucle cuesta.
- **Algoritmos**: `Arrays.sort(int[])` usa dual-pivot quicksort (no estable: con primitivos no importa);
  `Arrays.sort(Object[])` y `List.sort` usan **TimSort**, que es **estable**: los iguales conservan su orden relativo
  (`Ordering.sortByCategoryOnly`). Con un comparador inconsistente, TimSort puede lanzar `Comparison method violates
  its general contract!`.
- `Arrays.mismatch` y `Arrays.compare` [9] comparan arreglos lexicográficamente.

→ [`Arrays` (Java SE 21)][arrays] · [La descripción de TimSort de Tim Peters][timsort]

### 10. Iteradores fail-fast

Las colecciones de `java.util` llevan un contador de modificaciones (`modCount`). El iterador lo guarda al crearse y
lo revisa en cada `next()`: si cambió por fuera del iterador, lanza `ConcurrentModificationException`. Por eso
`list.remove(x)` dentro de un for-each falla (`FailFast.removeInsideForEach`).

Es un mecanismo **de mejor esfuerzo**: si quitas el **penúltimo** elemento, `hasNext()` (que compara el cursor con el
tamaño) devuelve `false` y el bucle termina sin llamar a `next()`, así que no lanza y el último elemento nunca se
revisa. Las formas correctas: `Iterator.remove` o `removeIf` [8].

### 11. Sequenced Collections

Java 21 (JEP 431) agregó `SequencedCollection`, `SequencedSet` y `SequencedMap`: una interfaz común para las
colecciones con orden de encuentro, con `getFirst`, `getLast`, `addFirst`, `removeLast` y `reversed()` (una vista).
Antes, el último elemento de un `LinkedHashSet` exigía recorrerlo entero. `List`, `Deque`, `LinkedHashSet`,
`SortedSet`, `LinkedHashMap` y `SortedMap` las implementan.

→ [JEP 431: Sequenced Collections][jep431]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=collections        # el recorrido de Main
./mvnw -f 02-language/pom.xml test -Dtest='CollectionsTest'          # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/collections/**/*Test'  # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `HashMapInternals.java`: `spread`, `bucketIndex`, `tableSizeFor` y `tableSizeForExpected`; luego
   `collidingStrings` y `BadKey`.
2. `LruCache.java`: el constructor con `accessOrder` y `removeEldestEntry`.
3. `ShopQueries.java`: `merge`, `computeIfAbsent`, el top-k con heap y las bandas con `TreeMap`.
4. `Ordering.java`: el comparador con resta, los combinadores y la estabilidad.
5. `FailFast.java`: el for-each que lanza, el del penúltimo que no, y las formas correctas.
6. `CollectionsTest.java`: una clase `@Nested` por tema, más las Sequenced Collections.
7. `Main.java`: el recorrido corto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `HashMapInternals.java` | Hash perturbado, índice, tamaño de tabla, umbral, colisiones | `spread`, `bucketIndex`, `tableSizeFor`, `resizeThreshold`, `tableSizeForExpected`, `presized`, `collidingStrings`, `BadKey` | `CollectionsTest.HashMapMath` |
| `LruCache.java` | Caché LRU con `LinkedHashMap` en modo de acceso | `removeEldestEntry` | `CollectionsTest.OtherMaps` |
| `ShopQueries.java` | Frecuencias, agrupaciones, top-k, bandas de precio | `unitsBySku`, `skusByCategory`, `topK`, `PRICE_BANDS`, `band` | `CollectionsTest.Queries`, `CollectionsTest.OtherMaps` |
| `Ordering.java` | Comparador con resta, combinadores, estabilidad de TimSort | `BY_SUBTRACTION`, `BY_COMPARE`, `CATALOG_ORDER`, `sortByCategoryOnly` | `CollectionsTest.Comparing` |
| `FailFast.java` | `ConcurrentModificationException` y cómo evitarla | `removeInsideForEach`, `removeWithIterator`, `removeIf` | `CollectionsTest.Iteration` |
| `Main.java` | Recorrido corto | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`HashMap`][hashmap] (docs.oracle.com, Java SE 21): la nota sobre capacidad inicial y factor de carga.
- [`HashMap.java` en el JDK 21][hashmap-src] (github.com/openjdk): el comentario largo del principio ("Implementation
  notes") explica los cubos, el treeify y sus umbrales.
- [`LinkedHashMap`][linkedhashmap], [`TreeMap`][treemap], [`PriorityQueue`][pq] y [`Arrays`][arrays]
  (docs.oracle.com, Java SE 21).
- [*The Collections Framework*][collections-guide] (docs.oracle.com, Java SE 21): el mapa de interfaces e
  implementaciones.
- [JEP 180][jep180] y [JEP 431][jep431] (openjdk.org): treeify y Sequenced Collections.

**Lecturas**

- [*timsort.txt*][timsort] (Tim Peters, adjunto en bugs.python.org): la descripción original de TimSort, que Java adoptó en 7.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 24 pruebas (`CollectionsTest`); 26 ejercicios (6 🎯, 6 🎤) y su ⚡; 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[hashmap]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html
[hashmap-src]: https://github.com/openjdk/jdk/blob/jdk-21%2B35/src/java.base/share/classes/java/util/HashMap.java
[linkedhashmap]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/LinkedHashMap.html
[treemap]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/TreeMap.html
[pq]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/PriorityQueue.html
[arrays]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html
[collections-guide]: https://docs.oracle.com/en/java/javase/21/core/java-collections-framework.html
[jep180]: https://openjdk.org/jeps/180
[jep431]: https://openjdk.org/jeps/431
[timsort]: https://bugs.python.org/file4451/timsort.txt
