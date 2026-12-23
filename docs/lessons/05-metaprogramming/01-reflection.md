# 01 · `reflection` — Reflexión en runtime

<!-- toc -->
## Índice

- [01 · `reflection` — Reflexión en runtime](#01--reflection--reflexión-en-runtime)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. `Class` y sus miembros](#1-class-y-sus-miembros)
    - [2. `setAccessible` y el encapsulamiento fuerte](#2-setaccessible-y-el-encapsulamiento-fuerte)
    - [3. Genéricos en runtime](#3-genéricos-en-runtime)
    - [4. Records y sellados](#4-records-y-sellados)
    - [5. `MethodHandles`](#5-methodhandles)
    - [6. Proxies y cómo funciona `@Transactional`](#6-proxies-y-cómo-funciona-transactional)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `05-metaprogramming` · **Paquete:** `dev.raul.oskar.learning.java.reflection` (módulo `core`) · **Lección:** 32 de 79
**Enlaces:** [temario](../../Temario.md#05--reflection--reflexión-en-runtime) · [ejercicios](../../../05-metaprogramming/core/src/main/java/dev/raul/oskar/learning/java/reflection/Exercises.md) · [código](../../../05-metaprogramming/core/src/main/java/dev/raul/oskar/learning/java/reflection/) · [pruebas](../../../05-metaprogramming/core/src/test/java/dev/raul/oskar/learning/java/reflection/ReflectionTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué se puede inspeccionar y cambiar en runtime y dónde está el límite: `Class` y sus miembros, `setAccessible` frente
al encapsulamiento fuerte, los genéricos que sobreviven al borrado, records y sellados por reflexión, `MethodHandles`
y los proxies dinámicos. Con todo eso, un `@Transactional` casero muestra cómo funciona el de Spring, y por qué una
`IOException` hace commit o la autoinvocación se salta la transacción.

[↑ Volver al índice](#índice)

## Teoría

### 1. `Class` y sus miembros

Hay cuatro formas de llegar a un `Class`: el literal `Product.class`, `obj.getClass()`, `Class.forName` (que inicializa
la clase) y `classLoader.loadClass` (que no la inicializa). Las cuatro dan **la misma instancia**
(`fourWaysGiveTheSameClassObject`). `getDeclaredFields`, `getDeclaredMethods` y `getDeclaredConstructors` dan los
miembros declarados en la clase, incluidos los privados; `getFields` y `getMethods` dan los públicos, incluidos los
heredados. `Modifier` traduce los bits de modificadores (`membersAndModifiers`). Una excepción dentro de
`Method.invoke` llega envuelta en `InvocationTargetException`
(`exceptionsInsideAReflectiveCallComeWrapped`).

### 2. `setAccessible` y el encapsulamiento fuerte

- En **tu propio código**, `setAccessible(true)` abre constructores y campos privados, y hasta cambia un campo
  `final` de una clase normal (`privateMembersOfYourOwnCodeAreReachable`).
- Los campos de un **record** son finales de verdad: ni con `setAccessible` se cambian
  (`recordFieldsAreTrulyFinal`). Lo mismo pasa con las clases ocultas.
- Los **internos del JDK** están cerrados: desde 16 se rechaza por defecto (JEP 396), y desde 17 no hay bandera global
  para abrirlos (JEP 403). `String.value` lanza `InaccessibleObjectException` y `trySetAccessible` devuelve `false`
  (`theJdkInternalsAreClosed`). La salida es `--add-opens` paquete por paquete; la historia completa está en
  `versions`.

### 3. Genéricos en runtime

El borrado quita el argumento de tipo de los **objetos**: `ArrayList<String>` y `ArrayList<Integer>` son la misma
clase. Pero las **declaraciones** (campos, firmas, superclases) lo guardan en el `.class`
(`declarationsKeepTheirTypeArguments`):

- `ParameterizedType`: `Map<String, List<Integer>>`, con su tipo crudo y sus argumentos.
- `WildcardType`: `? extends Number`, con sus límites.
- `TypeVariable`: la `T` de `Catalog<T extends Comparable<T>>`.

El **super type token** aprovecha esto: una subclase anónima `new TypeRef<List<Map<String, Long>>>() {}` fija el
argumento en su superclase, donde el borrado no llega (`objectsLoseThemButASuperTypeTokenKeepsThem`). Así lo hacen el
`TypeReference` de Jackson y el `TypeLiteral` de Guice.

### 4. Records y sellados

`getRecordComponents` [16] da los componentes en orden, con su tipo y su accesor. Con esos tipos se encuentra el
**constructor canónico** (`recordComponentsAndTheCanonicalConstructor`): así serializan records Jackson y la
serialización de Java. `isSealed` y `getPermittedSubclasses` [17] dan la jerarquía cerrada
(`sealedTypesListTheirPermittedSubclasses`).

### 5. `MethodHandles`

Un `MethodHandle` [7] es una referencia tipada a un método. Un `VarHandle` [9] lo es a un campo. Los permisos se
revisan **una vez**, al crearlo con un `Lookup`, y no en cada llamada. En un `static final`, la JVM puede optimizarlo
como una llamada directa (`Handles.DISCOUNT`, `Handles.PRICE` con `privateLookupIn`, `methodAndVarHandles`).
`invokeExact` exige que la firma del sitio de llamada coincida exactamente. Desde Java 18 (JEP 416), la reflexión
clásica está **implementada sobre method handles**: en la pila de una excepción lanzada por `Method.invoke` aparece
`DirectMethodHandleAccessor` (`reflectionRunsOnMethodHandlesSinceJava18`).

→ [JEP 416: reflexión sobre method handles][jep416]

### 6. Proxies y cómo funciona `@Transactional`

`Proxy.newProxyInstance` crea en runtime una clase que **implementa interfaces** y manda cada llamada a un
`InvocationHandler`. No puede extender clases (`jdkProxiesOnlyImplementInterfaces`). Para eso hacen falta proxies por
subclase (CGLIB, ByteBuddy), que no pueden con clases ni métodos `final`. `Transactions.proxy` es un `@Transactional`
casero que se comporta como el de Spring:

- **Commit al salir** del método, no al entrar (`aTransactionCommitsWhenTheMethodReturns`).
- **Rollback solo con no comprobadas** (`RuntimeException`, `Error`). Una `IOException` hace **commit**, salvo con
  `rollbackFor` (`uncheckedExceptionsRollBackCheckedOnesCommit`). Es la sorpresa más común en producción.
- **La autoinvocación se salta el proxy**: `placeAll` llama a `this.place`, y esas llamadas van directo al objeto, sin
  transacción propia (`selfInvocationSkipsTheProxy`).
- El proxy **no es** de la clase del objeto: un proxy JDK implementa la interfaz. Por eso Spring usa CGLIB cuando
  inyectas la clase concreta.
- Un **singleton que depende de un prototype** recibe uno solo, al crearse. Con un proveedor (`Supplier`,
  `ObjectProvider` en Spring), obtiene uno nuevo cada vez (`aSingletonThatDependsOnAPrototypeNeedsAProvider`).

En Spring, un `BeanPostProcessor` es quien cambia el bean por su proxy al crearlo (ejercicio 14).

→ [Spring: semántica de rollback][spring-rollback] · [Spring: proxies AOP][spring-proxies]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 05-metaprogramming/pom.xml -pl core exec:java -Dlesson=reflection       # inspección y el proxy transaccional
./mvnw -f 05-metaprogramming/pom.xml -pl core test -Dtest='ReflectionTest'         # las pruebas de la lección
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Product.java` e `Inspector.java`.
2. `Generics.java`, con el `TypeRef`.
3. `Handles.java`.
4. `Transactions.java`, `Orders.java` y `OrderApi.java`.
5. `ReflectionTest.java`, por grupos; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Product.java`, `Inspector.java` | Las cuatro formas de `Class` y los miembros | `fourWays`, `fields`, `publicMethods` | `ReflectionTest.Basics` |
| `Generics.java` | Genéricos en declaraciones y el super type token | `Catalog`, `TypeRef` | `ReflectionTest.GenericsAtRuntime` |
| `Handles.java` | `MethodHandle` y `VarHandle` en `static final` | `DISCOUNT`, `PRICE`, `discount` | `ReflectionTest.MethodHandlesAndReflection` |
| `Transactions.java` | `@Transactional` casero con `Proxy` | `proxy`, `Transactional`, `Log` | `ReflectionTest.Proxies` |
| `Orders.java`, `OrderApi.java` | Servicio transaccional y su interfaz | `place`, `placeAll`, `importFile`, `importStrict` | `ReflectionTest.Proxies` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Paquete `java.lang.reflect`][reflect] y [`MethodHandles.Lookup`][lookup] (docs.oracle.com, Java SE 21).
- [JEP 416][jep416] (openjdk.org).
- [Spring: semántica de rollback][spring-rollback] y [proxies AOP][spring-proxies] (docs.spring.io).

**Libros**

- Joshua Bloch, *Effective Java*, 3.ª ed.: EJ-65 (prefiere interfaces a la reflexión).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 17 pruebas (`ReflectionTest`); 25 ejercicios (6 🎤) y su ⚡ (mini contenedor de DI); 0 resueltos en
  `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep416]: https://openjdk.org/jeps/416
[reflect]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/reflect/package-summary.html
[lookup]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/invoke/MethodHandles.Lookup.html
[spring-rollback]: https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html
[spring-proxies]: https://docs.spring.io/spring-framework/reference/core/aop/proxying.html
