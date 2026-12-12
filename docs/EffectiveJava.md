# Track: Effective Java llevado a Java 21 y 25

Los 90 ítems de *Effective Java*, 3.ª edición (Joshua Bloch, Addison-Wesley, diciembre de 2017; cubre hasta
Java 9), releídos con lo que trajeron las versiones 10 a 25. Es la última edición publicada que encontramos a
noviembre de 2026: Bloch anticipó una 4.ª para fines de 2025, pero no aparece publicada. Si sale, se revisa este
archivo contra ella.

Cada ítem dice **dónde se practica** (lección del [`Temario.md`](Temario.md)) y **qué cambia** con Java moderno.

> **Estado:** mapa completo de los 90 ítems (10 de noviembre de 2026). Los `EJ-NN` se marcan en el `Exercises.md` de
> cada lección cuando nace (fases de [`CHECKLIST.md`](../CHECKLIST.md#fase-b)); es uno de los tracks transversales del
> [temario](Temario.md#tracks-transversales).

**Salto rápido:** [Leyenda](#leyenda-de-vigencia) · [Cap. 2](#cap-2-crear-y-destruir-objetos) · [Cap. 3](#cap-3-métodos-comunes-a-todos-los-objetos) · [Cap. 4](#cap-4-clases-e-interfaces) · [Cap. 5](#cap-5-genéricos) · [Cap. 6](#cap-6-enums-y-anotaciones) · [Cap. 7](#cap-7-lambdas-y-streams) · [Cap. 8](#cap-8-métodos) · [Cap. 9](#cap-9-programación-general) · [Cap. 10](#cap-10-excepciones) · [Cap. 11](#cap-11-concurrencia) · [Cap. 12](#cap-12-serialización) ·
[Lo que el libro no cubre](#lo-que-el-libro-no-cubre-y-el-repo-sí)

## Leyenda de vigencia

| Marca | Significado |
|---|---|
| ✅ | Sigue igual de vigente |
| 🔄 | Vigente, pero Java moderno da una herramienta mejor o distinta |
| ⚠️ | Hay matiz nuevo o el consejo cambió de peso |
| ☠️ | El problema prácticamente desapareció o la API ya no existe |

**Cómo se usa en el repo:**

- Cada lección lista en su `Exercises.md` los ítems que toca, como `EJ-17`.
- En cada ejercicio marcado `EJ` hay que escribir dos versiones: la del libro (Java 8/9) y la moderna (21/25).
- 🎤 "¿Qué ítem de Effective Java aplica aquí?" es una pregunta frecuente en revisiones de código en vivo.

---

## Cap. 2: Crear y destruir objetos

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 1 | Métodos de fábrica estáticos en lugar de constructores | `oop`, `gof` | ✅ | `List.of`, `Map.of`, `Path.of` [9/11] los volvieron norma; los records admiten fábricas en el companion estático |
| 2 | Builder cuando hay muchos parámetros | `oop`, `gof`, `mapping` | 🔄 | Records + constructores compactos cubren lo simple; `@Builder` de Lombok y builders generados por procesador; *withers* en discusión (Amber) |
| 3 | Singleton con constructor privado o enum | `oop`, `gof`, `serialization` | ✅ | El enum sigue siendo lo más robusto; *holder idiom* frente a DI; `StableValue` [pv 25] (JEP 502) para inicialización perezosa |
| 4 | Clases no instanciables con constructor privado | `oop` | ✅ | Igual; las interfaces con métodos estáticos [8] y `private` [9] cubren parte |
| 5 | Inyección de dependencias en lugar de recursos fijos | `solid`, `architecture` | ✅ | `Supplier<T>` como fábrica; `ServiceLoader` y módulos [9] |
| 6 | Evitar crear objetos innecesarios | `basics`, `strings`, `memory` | ⚠️ | Escape analysis y TLABs abaratan objetos cortos; el boxing en bucles sigue doliendo; `Pattern` compilado una vez |
| 7 | Eliminar referencias obsoletas | `memory`, `clidebug` | ✅ | Diagnóstico con `jcmd GC.class_histogram`, heap dumps y JFR (Old Object Sample) |
| 8 | Evitar finalizers y cleaners | `memory` | 🔄 | `finalize` deprecado para removerse [18] (JEP 421); `Cleaner` [9] solo como red de seguridad |
| 9 | try-with-resources en lugar de try-finally | `exceptions`, `io` | 🔄 | Variables efectivamente finales en el `try` [9]; `_` para recursos que no se usan [22] |

## Cap. 3: Métodos comunes a todos los objetos

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 10 | Respetar el contrato de `equals` | `oop`, `immutability` | 🔄 | Los records lo generan bien (`ObjectMethods`); `instanceof` con patrón [16] simplifica el escrito a mano |
| 11 | Sobrescribir `hashCode` siempre que se sobrescribe `equals` | `oop`, `collections` | 🔄 | Records; `Objects.hash` (cuidado con su costo: varargs + boxing) |
| 12 | Sobrescribir siempre `toString` | `oop` | 🔄 | Records lo generan; cuidado con datos sensibles en logs |
| 13 | Sobrescribir `clone` con cuidado | `oop`, `gof` | ✅ | Sigue roto por diseño; copias por constructor o fábrica, `List.copyOf` [10] |
| 14 | Considerar implementar `Comparable` | `collections`, `functional` | 🔄 | `Comparator.comparing().thenComparing()` [8]; nunca restar enteros para comparar |

## Cap. 4: Clases e interfaces

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 15 | Minimizar la accesibilidad de clases y miembros | `oop`, `modules` | 🔄 | JPMS [9] agrega un nivel: `exports` y `opens`; encapsulamiento fuerte del JDK [16/17] |
| 16 | En clases públicas, métodos de acceso en lugar de campos públicos | `oop` | 🔄 | Los records son la excepción sana: accesores generados, campos `private final` |
| 17 | Minimizar la mutabilidad | `immutability` | 🔄 | Records, `List.of`/`copyOf`, `Stream.toList` [16]; ⚠️ los records son superficialmente inmutables |
| 18 | Composición en lugar de herencia | `oop`, `solid`, `gof` | ✅ | Clases selladas [17] para herencia controlada |
| 19 | Diseñar y documentar para herencia, o prohibirla | `oop` | 🔄 | `sealed`/`non-sealed` [17]; `@implSpec` en Javadoc |
| 20 | Interfaces en lugar de clases abstractas | `oop`, `solid` | ✅ | Métodos `private` en interfaces [9] para compartir código entre defaults |
| 21 | Diseñar interfaces para la posteridad | `oop`, `versions` | ✅ | Ejemplo real: `Collection.removeIf` y sincronizados; `SequencedCollection` [21] y sus conflictos |
| 22 | Interfaces solo para definir tipos | `oop` | ✅ | Nada de "interfaces de constantes"; `import static` |
| 23 | Jerarquías de clases en lugar de clases etiquetadas | `patterns` | 🔄 | **Sealed + records + switch con patrones [21]** es la respuesta moderna |
| 24 | Preferir clases miembro estáticas | `oop`, `memory` | ✅ | Las clases internas retienen `this$0` (fugas); los records anidados son implícitamente estáticos |
| 25 | Un archivo fuente, una clase de primer nivel | `oop` | ✅ | Compact source files [25] para scripts, no para producción |

## Cap. 5: Genéricos

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 26 | No usar tipos crudos | `generics` | ✅ | `var` [10] no los arregla: infiere el tipo crudo si lo recibe |
| 27 | Eliminar advertencias unchecked | `generics`, `clibuild` | ✅ | `-Xlint:all -Werror` en el build |
| 28 | Listas en lugar de arreglos | `generics`, `collections` | ✅ | `toArray(IntFunction)` [11] |
| 29 | Favorecer tipos genéricos | `generics` | ✅ | Records genéricos y patrones de record genéricos [21] |
| 30 | Favorecer métodos genéricos | `generics` | ✅ | Inferencia mejor [8]; diamante con clases anónimas [9] |
| 31 | Comodines acotados para más flexibilidad (PECS) | `generics` | ✅ | Igual |
| 32 | Combinar genéricos y varargs con cuidado | `generics` | 🔄 | `@SafeVarargs` en métodos `private` [9] |
| 33 | Contenedores heterogéneos con tipo seguro | `generics`, `reflection` | ✅ | Super type tokens; `ScopedValue` [25] como contenedor tipado por llave |

## Cap. 6: Enums y anotaciones

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 34 | Enums en lugar de constantes `int` | `oop` | 🔄 | Switch expressions exhaustivas sobre enums [14] |
| 35 | Campos de instancia en lugar de `ordinal` | `oop` | ✅ | Igual |
| 36 | `EnumSet` en lugar de campos de bits | `oop`, `collections` | ✅ | Igual |
| 37 | `EnumMap` en lugar de indexar por ordinal | `oop`, `collections` | ✅ | `Collectors.groupingBy(…, () -> new EnumMap<>(…), …)` |
| 38 | Emular enums extensibles con interfaces | `oop` | 🔄 | Interfaces selladas implementadas por enums [17] |
| 39 | Anotaciones en lugar de patrones de nombres | `annotations` | ✅ | JUnit 3 → JUnit 5 como caso de estudio |
| 40 | Usar siempre `@Override` | `annotations` | ✅ | Igual |
| 41 | Interfaces marcadoras para definir tipos | `annotations`, `oop` | ✅ | Interfaces selladas como marcadoras con jerarquía cerrada |

## Cap. 7: Lambdas y streams

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 42 | Lambdas en lugar de clases anónimas | `functional` | ✅ | `var` en parámetros de lambda [11] para anotarlos |
| 43 | Referencias a métodos en lugar de lambdas | `functional` | ✅ | Igual |
| 44 | Usar las interfaces funcionales estándar | `functional` | ✅ | Igual; `@FunctionalInterface` |
| 45 | Usar streams con criterio | `functional` | 🔄 | `takeWhile`/`dropWhile` [9], `mapMulti` [16], `toList` [16], **Gatherers [24]** amplían lo que se expresa bien |
| 46 | Funciones sin efectos secundarios en streams | `functional` | ✅ | `teeing` [12]; `toUnmodifiable*` [10] |
| 47 | Devolver `Collection` en lugar de `Stream` | `functional`, `collections` | ✅ | `SequencedCollection` [21] como tipo de retorno |
| 48 | Cuidado al paralelizar streams | `functional`, `executors` | ⚠️ | Igual de vigente; con hilos virtuales [21] no se mezclan (el common pool sigue siendo de plataforma) |

## Cap. 8: Métodos

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 49 | Validar parámetros | `exceptions` | 🔄 | `Objects.requireNonNull`, `checkIndex` [9], constructor compacto de record; validar antes de `super(…)` [25] |
| 50 | Copias defensivas cuando hace falta | `immutability` | 🔄 | `List.copyOf` [10] (no copia si ya es inmutable); records con colecciones necesitan copia en el constructor compacto |
| 51 | Diseñar firmas con cuidado | `oop`, `solid` | ✅ | Records como objeto parámetro |
| 52 | Sobrecargar con criterio | `oop` | ✅ | Trampa clásica: `List.remove(int)` frente a `remove(Object)`; sobrecarga con lambdas ambigua |
| 53 | Varargs con criterio | `generics` | ✅ | `List.of` tiene sobrecargas hasta 10 elementos por esto |
| 54 | Devolver colecciones vacías, no `null` | `collections` | ✅ | `List.of()` |
| 55 | Devolver `Optional` con criterio | `functional` | 🔄 | `orElseThrow()` [10], `isEmpty` [11], `or`/`stream` [9]; nunca en campos ni parámetros |
| 56 | Comentarios de documentación en toda API expuesta | `clibuild` | 🔄 | `{@snippet}` [18], doclint, Markdown en Javadoc [23] (JEP 467) |

## Cap. 9: Programación general

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 57 | Minimizar el alcance de las variables locales | `oop` | 🔄 | `var` [10] y su guía de estilo; `_` [22] |
| 58 | for-each en lugar de `for` tradicional | `collections` | ✅ | Igual |
| 59 | Conocer y usar las librerías | `apache`, `platform` | ✅ | `ThreadLocalRandom`, `HexFormat` [17], `RandomGenerator` [17] |
| 60 | Evitar `float` y `double` para respuestas exactas | `basics` | ✅ | `BigDecimal`; `Math.fma` [9] |
| 61 | Primitivos en lugar de wrappers | `basics`, `memory` | ✅ | Valhalla promete cerrar la brecha; hoy sigue igual |
| 62 | Evitar `String` donde otro tipo es más apropiado | `oop` | 🔄 | Records como tipos de valor baratos (`record Email(String value)`) |
| 63 | Cuidado con el rendimiento de la concatenación | `strings` | ⚠️ | `+` fuera de bucles ya es óptimo con indy [9]; en bucles, `StringBuilder` sigue |
| 64 | Referirse a objetos por sus interfaces | `oop`, `solid` | ✅ | Igual |
| 65 | Interfaces en lugar de reflexión | `reflection` | ⚠️ | Encapsulamiento fuerte [16/17] castigan más la reflexión |
| 66 | Métodos nativos con criterio | `ffm` | 🔄 | **FFM API [22]** reemplaza a JNI en casi todo |
| 67 | Optimizar con criterio | `jit` | ✅ | JMH, JFR y async-profiler para medir antes |
| 68 | Seguir las convenciones de nombres | `oop` | ✅ | Accesores de record sin `get` |

## Cap. 10: Excepciones

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 69 | Excepciones solo para casos excepcionales | `exceptions` | ✅ | Igual |
| 70 | Checked para lo recuperable, runtime para errores de programación | `exceptions` | ⚠️ | El ecosistema se movió a unchecked; las lambdas no se llevan con checked |
| 71 | Evitar checked innecesarias | `exceptions` | 🔄 | `Optional` o un resultado sellado (`sealed interface Result`) [17] |
| 72 | Usar las excepciones estándar | `exceptions` | ✅ | Igual |
| 73 | Lanzar excepciones del nivel de abstracción adecuado | `exceptions`, `architecture` | ✅ | Igual |
| 74 | Documentar todas las excepciones de cada método | `exceptions` | ✅ | Igual |
| 75 | Incluir información del fallo en el mensaje | `exceptions` | 🔄 | Helpful NPE [14] |
| 76 | Atomicidad ante fallos | `exceptions`, `immutability` | ✅ | Igual |
| 77 | No ignorar excepciones | `exceptions` | 🔄 | `catch (Exception _)` [22] deja explícito que se ignora |

## Cap. 11: Concurrencia

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 78 | Sincronizar el acceso a datos mutables compartidos | `jmm`, `locks` | ✅ | `VarHandle` [9] con modos de acceso |
| 79 | Evitar la sincronización excesiva | `locks` | ⚠️ | Bloquear dentro de `synchronized` ya no fija hilos virtuales [24] |
| 80 | Executors, tareas y streams en lugar de hilos | `executors`, `loom` | 🔄 | `Executors.newVirtualThreadPerTaskExecutor()` [21], `ExecutorService` es `AutoCloseable` [19], structured concurrency [preview] |
| 81 | Utilidades de concurrencia en lugar de `wait`/`notify` | `locks`, `executors` | ✅ | Igual |
| 82 | Documentar la seguridad ante hilos | `jmm` | ✅ | Igual |
| 83 | Inicialización perezosa con criterio | `jmm`, `oop` | 🔄 | Holder idiom, DCL con `volatile`; `StableValue` [pv 25] |
| 84 | No depender del planificador de hilos | `locks`, `loom` | ⚠️ | Con hilos virtuales `Thread.yield` y las prioridades significan otra cosa |

## Cap. 12: Serialización

| # | Ítem | Lección | Vigencia | Qué cambia con 10–25 |
|---|---|---|---|---|
| 85 | Preferir alternativas a la serialización de Java | `serialization` | ✅ | Filtros de deserialización [9/17] (JEP 290/415) |
| 86 | Implementar `Serializable` con mucho cuidado | `serialization` | ✅ | Igual |
| 87 | Considerar una forma serializada propia | `serialization` | 🔄 | `@Serial` [14] para que el compilador revise las firmas |
| 88 | `readObject` defensivo | `serialization` | 🔄 | Los records se deserializan por su constructor canónico [16] |
| 89 | Para controlar instancias, enums en lugar de `readResolve` | `serialization` | ✅ | Igual |
| 90 | Proxies de serialización en lugar de instancias serializadas | `serialization` | 🔄 | **Un record como proxy** es la forma moderna |

---

## Lo que el libro no cubre y el repo sí

Temas de Java 10–25 que una 4.ª edición tendría que tratar, con su lección:

- Records y diseño orientado a datos (`patterns`, `oop`).
- Clases selladas y pattern matching (`patterns`).
- Hilos virtuales, scoped values y structured concurrency (`loom`).
- Módulos (`modules`).
- `var` y su guía de estilo (`generics`).
- Text blocks (`strings`).
- FFM API (`ffm`).
- Gatherers (`functional`).
- Sequenced Collections (`collections`).
