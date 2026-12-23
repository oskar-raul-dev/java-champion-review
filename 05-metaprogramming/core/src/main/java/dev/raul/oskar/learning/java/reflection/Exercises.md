# Ejercicios: reflexión en runtime

<!-- toc -->
## Índice

- [Ejercicios: reflexión en runtime](#ejercicios-reflexión-en-runtime)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `reflection` · **Guía:** [`docs/lessons/05-metaprogramming/01-reflection.md`](../../../../../../../../../../../docs/lessons/05-metaprogramming/01-reflection.md) ·
> **Dónde se resuelven:** `core/src/main/java/.../reflection/practice/ExNN<Nombre>.java` y su prueba en
> `core/src/test/java/.../reflection/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 05-metaprogramming/pom.xml -pl core test -Dtest='**/reflection/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[7]`/`[16]`/`[17]`/`[18]` = versión · `EJ-NN` = ítem de *Effective Java*.
> Esta lección no es de la ruta corta: no tiene 🎯. Sin librerías: solo `java.lang.reflect` y `java.lang.invoke`
> (ByteBuddy llega con `agents`).

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cómo funciona `@Transactional` de Spring?** Explica con `Transactions` y `Orders` el proxy, el commit al salir, el
rollback por tipo de excepción y la autoinvocación.
- Casos: las tres pruebas de `ReflectionTest.Proxies` sobre transacciones, explicadas en `NOTAS.md` como respuesta de
  entrevista.

**02 🟢 Un `toString` genérico.** Un método que arma el `toString` de cualquier objeto con sus campos (incluidos los privados
y heredados).
- Firma: `static String describe(Object o)`
- Casos: `Product` muestra sus cuatro campos; una subclase incluye los de la superclase; los estáticos se omiten.

**03 🟢 Copia de propiedades.** Copia los campos con el mismo nombre y tipo de un objeto a otro (lo que hace
`BeanUtils.copyProperties`).
- Firma: `static void copy(Object from, Object to)`
- Casos: campos comunes copiados; un campo con otro tipo se ignora; un campo `final` se reporta.

**04 🟢 Invocar por nombre.** Llama a un método por su nombre y argumentos, eligiendo la sobrecarga correcta.
- Firma: `static Object call(Object target, String method, Object... args)`
- Casos: elige `discount(int)`; con un `Integer` en lugar de `int` también; un método inexistente da un error claro.

**05 🟢 🎤 ¿Qué cambió en Java 16 y 17 con `setAccessible`?** Muestra el aviso de 9 a 15, el rechazo por defecto en 16 y el cierre
total en 17, con JVMs hijas (lección `versions`).
- Casos: `String.value` con JDK 11 (aviso), 17 (falla) y con `--add-opens` (funciona). En `NOTAS.md`: la respuesta.

**06 🟢 Records por reflexión.** Un serializador a `Map<String, Object>` para cualquier record usando sus componentes.
- Firma: `static Map<String, Object> toMap(Record r)`
- Casos: un record anidado se convierte en un mapa anidado; el orden es el de los componentes.

**07 🟢 Jerarquía de sellados.** Recorre una jerarquía sellada con `getPermittedSubclasses` y dibuja el árbol.
- Firma: `static String tree(Class<?> sealedRoot)`
- Casos: dos niveles de sellados; una subclase `non-sealed` se marca como hoja abierta.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Un mini JUnit.** Busca métodos anotados con `@Prueba` (tu anotación), créales una instancia nueva a cada uno, córrelos y
reporta los resultados.
- Firma: `static Report run(Class<?> testClass)`
- Casos: pasa, falla y error; un `@AntesDeCada` corre antes de cada uno.

**09 🟡 🎤 ¿JDK Proxy o CGLIB?** Implementa el mismo interceptor de logging con `Proxy` y con una subclase escrita a mano, y explica
por qué Spring usa CGLIB para clases sin interfaz.
- Casos: los dos interceptan; la subclase no puede con un método `final` (anótalo). En `NOTAS.md`: la respuesta.

**10 🟡 Genéricos de un método.** Lee los tipos genéricos de parámetros y retorno de un método
(`getGenericParameterTypes`, `getGenericReturnType`).
- Firma: `static String signature(Method m)`
- Casos: `Map<String, List<Integer>> find(Set<? super Long> ids)` se imprime completa.

**11 🟡 Un `TypeRef` útil.** Usa el super type token para deserializar un `List<Product>` desde un texto simple (una línea por
producto).
- Casos: `new TypeRef<List<Product>>() {}` devuelve una lista de `Product`; sin el token no se sabe el tipo del
  elemento.

**12 🟡 Rendimiento medido.** Mide con JMH (o con un bucle cuidadoso) la llamada directa, `Method.invoke`,
`MethodHandle` en un `static final` y en una variable local.
- En `NOTAS.md`: la tabla y por qué el handle `static final` se acerca a la llamada directa.

**13 🟡 🎤 ¿Por qué la autoinvocación se salta el proxy?** Muestra tres arreglos: inyectarse a sí mismo, separar en otra clase y
`AopContext.currentProxy()` simulado.
- Casos: con cada arreglo, `placeAll` abre una transacción por `place`. En `NOTAS.md`: cuál recomiendas.

**14 🟡 `BeanPostProcessor` casero.** Un registro de objetos que, al registrar cada uno, lo pasa por "post-procesadores" que pueden
devolver un proxy.
- Casos: un post-procesador envuelve en el proxy transaccional solo los objetos con métodos `@Transactional`.

**15 🟡 Validación por anotaciones.** `@NotBlank`, `@Min` y `@Max` propias, leídas por reflexión sobre los campos de un objeto (lo
que hace Bean Validation).
- Firma: `static List<String> validate(Object o)`
- Casos: un objeto con tres violaciones devuelve tres mensajes; uno válido, ninguno.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 `LambdaMetafactory`.** Crea un `Function<Product, String>` para el getter `sku()` con `LambdaMetafactory` y compáralo en
velocidad con `Method.invoke`.
- Casos: la función devuelve el SKU; en `NOTAS.md`, la medición y por qué los frameworks hacen esto.

**17 🟠 🎤 ¿Qué hace un framework al arrancar?** Escanea un paquete del classpath en busca de clases con una anotación (sin
librerías: recorre los recursos del classloader).
- Casos: encuentra las tres clases anotadas de un paquete de prueba. En `NOTAS.md`: por qué el escaneo hace lento el
  arranque y qué hacen Quarkus y Micronaut.

**18 🟠 `Lookup` entre módulos.** Con dos módulos JPMS (lección `modules`), muestra qué puede hacer un `Lookup` con `opens`,
con `exports` y sin nada.
- Casos: `privateLookupIn` falla sin `opens` y funciona con él.

**19 🟠 Proxies por composición.** Encadena tres proxies (logging, métricas y transacción) y muestra el orden de ejecución.
- Casos: el orden de entrada y salida es el de una pila; cambiar el orden de registro cambia la traza.

**20 🟠 Clases ocultas.** Define una clase oculta con `Lookup.defineHiddenClass` desde bytes generados (o copiados) y muestra que
no se puede encontrar por nombre.
- Casos: `Class.forName` no la encuentra; se descarga cuando no hay referencias (lección `classloading`).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Singleton y prototype.** Explica con un contenedor mínimo el problema del singleton que depende de un prototype y sus
tres soluciones (proveedor, *lookup method*, proxy con scope).
- En `NOTAS.md`: la respuesta; una prueba por solución.

**22 🔴 Un mapeador de JDBC.** Convierte un `ResultSet` en objetos por reflexión (columna → campo o componente de record), con
conversiones de tipos.
- Firma: `static <T> List<T> map(ResultSet rs, Class<T> type)`
- Casos: records y clases con setters; una columna sin campo se ignora; un tipo incompatible da un error claro.

**23 🔴 Reflexión sin reflexión.** Reescribe el mapeador del ejercicio 22 con `MethodHandles` cacheados por clase y mide la
diferencia.
- En `NOTAS.md`: la medición con 100,000 filas.

**24 🔴 Un serializador binario.** Serializa grafos de objetos con referencias compartidas y ciclos por reflexión, sin
`Serializable` (lección `serialization`).
- Casos: un ciclo se reconstruye; una referencia compartida sigue siendo la misma instancia.

**25 🔴 Reflexión e imagen nativa.** Explica qué rompe la reflexión en GraalVM Native Image y escribe el `reflect-config.json` que
haría falta para `Transactions`.
- En `NOTAS.md`: la respuesta y el archivo.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Mini contenedor de DI.** Scopes, detección de ciclos y proxies.
- Firma: `final class Container { <T> void register(Class<T> type, Scope scope); <T> T get(Class<T> type); }` con
  `enum Scope { SINGLETON, PROTOTYPE }` y anotaciones propias `@Inject` (constructor) y `@Transactional`.
- Requisitos: inyección por constructor resolviendo dependencias por tipo (interfaz → única implementación
  registrada); singletons creados una vez; prototypes nuevos en cada `get`; un proveedor (`Supplier<T>`) inyectable
  para el caso singleton → prototype; detección de ciclos con el camino completo en el mensaje; los objetos con métodos
  `@Transactional` salen envueltos en el proxy de `Transactions`.
- **Se verifica con:** pruebas de scopes (misma instancia frente a nuevas), un ciclo A → B → A que falla con
  "A → B → A", una interfaz con dos implementaciones que da un error claro, y un servicio transaccional cuyo proxy
  registra begin/commit.

[↑ Volver al índice](#índice)
