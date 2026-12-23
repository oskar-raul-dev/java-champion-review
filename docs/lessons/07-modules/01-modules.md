# 01 · `modules` — JPMS

<!-- toc -->
## Índice

- [01 · `modules` — JPMS](#01--modules--jpms)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué resolvió JPMS](#1-qué-resolvió-jpms)
    - [2. Las directivas de `module-info.java`](#2-las-directivas-de-module-infojava)
    - [3. La tienda en tres módulos](#3-la-tienda-en-tres-módulos)
    - [4. Servicios con `ServiceLoader`](#4-servicios-con-serviceloader)
    - [5. Encapsulamiento fuerte](#5-encapsulamiento-fuerte)
    - [6. Classpath frente a module path](#6-classpath-frente-a-module-path)
    - [7. Módulos automáticos, sin nombre y split packages](#7-módulos-automáticos-sin-nombre-y-split-packages)
    - [8. Migrar: 8 → 11 → 17](#8-migrar-8--11--17)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `07-modules` (multi-módulo: `api`, `impl`, `app`) · **Paquete:** `dev.raul.oskar.learning.java.modules.*` ·
**Lección:** 39 de 79
**Enlaces:** [temario](../../Temario.md#07--modules--jpms) · [ejercicios](../../../07-modules/Exercises.md) · [código](../../../07-modules/) · [pruebas](../../../07-modules/app/src/test/java/dev/raul/oskar/learning/java/modules/app/ModulesTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué es un módulo de Java (JPMS, Java 9), qué resolvió y qué rompió: las directivas de `module-info.java`, servicios con
`ServiceLoader`, el encapsulamiento fuerte de lo que no se exporta, la diferencia entre correr en el classpath y en el
module path, y lo que hubo que cambiar al migrar de 8 a 11 y de 11 a 17.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué resolvió JPMS

El classpath es una lista plana de JARs, con tres problemas:

- **Dependencias implícitas**: si falta un JAR, se descubre con un `NoClassDefFoundError` cuando se usa por primera
  vez, a veces en producción.
- **Todo lo `public` es público para todos**: `sun.misc.Unsafe` o el paquete `internal` de una librería, al alcance de
  cualquiera.
- **"JAR hell"**: dos versiones del mismo JAR, y gana la primera del classpath.

Un módulo (JPMS, JEP 261, [9]) declara de qué depende y qué ofrece. La JVM lo comprueba **al arrancar**, y lo que no se
exporta no es accesible desde otros módulos, **ni por reflexión**. El JDK mismo se partió en unos 70 módulos, y eso
hizo posible `jlink` (tutorial `clibuild`).

→ [JEP 261: Module System][jep261]

### 2. Las directivas de `module-info.java`

| Directiva | Qué declara |
|---|---|
| `requires m` | Este módulo lee `m` (lo necesita para compilar y para correr) |
| `requires transitive m` | Y quien lea este módulo lee también `m` (porque mis firmas públicas usan sus tipos) |
| `requires static m` | Lo necesito para compilar; en runtime es opcional |
| `exports p` / `exports p to m` | El paquete `p` es accesible (para todos o solo para `m`) |
| `opens p` / `opens p to m` | El paquete `p` admite reflexión profunda (`setAccessible`) en runtime |
| `uses S` | Este módulo busca implementaciones del servicio `S` |
| `provides S with C` | Este módulo provee `C` como implementación de `S` |

`java --describe-module` muestra las de un módulo (`describeModuleShowsTheDeclarations`).

### 3. La tienda en tres módulos

- **`api`** exporta `PaymentProvider` (el contrato) y **no** exporta su paquete `internal` (`Rounding`), aunque sus
  clases sean `public`.
- **`impl`** declara `requires transitive api` y `provides PaymentProvider with CardProvider, CashProvider`. No exporta
  nada: sus clases solo se alcanzan a través del servicio.
- **`app`** declara `requires api` y `uses PaymentProvider`. No tiene `requires impl`: lo encuentra el
  `ServiceLoader` porque `impl` está en el module path y provee el servicio (*service binding*).

`app` no conoce ninguna clase concreta de `impl`: se puede agregar un medio de pago en otro módulo sin recompilar
`app` (ejercicio 4).

### 4. Servicios con `ServiceLoader`

`ServiceLoader.load(PaymentProvider.class)` devuelve los proveedores declarados con `provides`
(`Checkout.feesFor`). En el module path aparecen los dos medios de pago, con su comisión sobre 1,000.00: efectivo, 0, y
tarjeta, 2,900 centavos (`theServiceLoaderFindsTheProvidersThroughModuleInfo`). Un proveedor se instancia con un
constructor público sin argumentos (`CardProvider`) o con un método estático `provider()` (`CashProvider`, que así
devuelve un singleton). Esto último solo funciona en el module path. En el classpath, `ServiceLoader` usa los archivos
`META-INF/services/…`, que esta lección no tiene a propósito.

### 5. Encapsulamiento fuerte

Lo que un módulo no exporta no se alcanza desde otro, ni con `setAccessible(true)`. `Checkout.peekInternal` intenta leer
una constante privada de `Rounding` y en el module path recibe `InaccessibleObjectException`
(`reflectionCannotReachANonExportedPackage`). La salida explícita es `--add-opens módulo/paquete=quién` en la línea de
comandos (`addOpensIsTheExplicitEscapeHatch`), o `opens` en el `module-info` del dueño. Por eso Spring, Hibernate y
Jackson piden `opens` sobre los paquetes de tus entidades (ejercicio 9).

Lo mismo vale para el JDK. Desde 17, la reflexión profunda sobre `java.lang` falla sin
`--add-opens java.base/java.lang=ALL-UNNAMED` (`deepReflectionIntoJavaBaseNeedsAddOpensSince17`).

### 6. Classpath frente a module path

| | Classpath (`-cp`) | Module path (`-p` y `-m`) |
|---|---|---|
| `module-info` | Se ignora: todo es el **módulo sin nombre** | Se cumple |
| Dependencia que falta | `NoClassDefFoundError` cuando se usa | Error al arrancar ("Module … not found", `aMissingModuleFailsAtStartupNotAtRuntime`) |
| Servicios | Solo `META-INF/services` (`moduleInfoIsIgnoredSoProvidesIsNotSeen`) | `provides`/`uses` |
| Paquetes no exportados | Accesibles (`andNothingIsEncapsulated`) | Inaccesibles |

`exec:java` corre dentro de Maven, en el classpath: por eso el `Main` de `app` muestra una lista de servicios vacía y
lee lo interno, y las pruebas comparan los dos modos en JVMs aparte.

### 7. Módulos automáticos, sin nombre y split packages

- Un JAR sin `module-info` en el module path es un **módulo automático**. Su nombre sale de `Automatic-Module-Name` en
  el manifiesto, o del nombre del archivo. Lee todo y exporta todo: es el puente para librerías no modularizadas
  (ejercicio 8).
- Todo lo del classpath forma el **módulo sin nombre**. Los módulos con nombre no pueden leerlo; los automáticos sí.
- **Split packages**: el mismo paquete en dos módulos es un error de resolución, y en el classpath pasa sin aviso
  (ejercicio 12). Es lo que rompió `javax.annotation` al migrar.

### 8. Migrar: 8 → 11 → 17

- **8 → 11**: JEP 320 removió los módulos de Java EE y CORBA del JDK (JAXB, JAX-WS, `javax.annotation`, `java.corba`).
  Ahora son dependencias externas de Jakarta (`javaEeModulesAreGoneSince11`).
- **9 → 16**: `--illegal-access` permitía la reflexión sobre internos del JDK, con avisos; en 16 pasó a `deny` por
  defecto.
- **17**: JEP 403 lo eliminó, y el encapsulamiento es fuerte sin opción. `--illegal-access` se ignora con un aviso
  (`illegalAccessWasRemovedIn17`), y queda `--add-opens` caso por caso. `sun.misc.Unsafe` sigue disponible en el
  módulo `jdk.unsupported`.

→ [JEP 320: Remove the Java EE and CORBA Modules][jep320] · [JEP 403: Strongly Encapsulate JDK Internals][jep403]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 07-modules/pom.xml verify                                   # compila los tres módulos y corre las pruebas
./mvnw -q -f 07-modules/pom.xml install -DskipTests && ./mvnw -q -f 07-modules/app/pom.xml exec:java   # en el classpath
M=07-modules; java -p $M/api/target/classes:$M/impl/target/classes:$M/app/target/classes \
     -m dev.raul.oskar.learning.java.modules.app/dev.raul.oskar.learning.java.modules.app.Main        # en el module path
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. Los tres `module-info.java`, en orden: `api`, `impl`, `app`.
2. `PaymentProvider.java` y `internal/Rounding.java`.
3. `CardProvider.java` y `CashProvider.java`: las dos formas de proveer.
4. `Checkout.java` y `Main.java` de `app`.
5. `ModulesTest.java`: la misma aplicación en los dos modos.

[↑ Volver al índice](#índice)

## Mapa del código

| Módulo / archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `api/module-info.java`, `PaymentProvider.java`, `internal/Rounding.java` | API exportada y paquete interno | `feeCents`, `halfEven` | `ModulesTest.OnTheModulePath` |
| `impl/module-info.java`, `CardProvider.java`, `CashProvider.java` | `requires transitive` y `provides` (constructor y `provider()`) | `name`, `feeBasisPoints`, `provider` | `ModulesTest.OnTheModulePath` |
| `app/module-info.java`, `Checkout.java` | `uses`, `ServiceLoader`, reflexión bloqueada | `feesFor`, `peekInternal` | `ModulesTest.OnTheModulePath`, `OnTheClasspath` |
| `app/Main.java` | Recorrido en el classpath o en el module path | `main` | `ModulesTest` |
| — | El JDK modular: `--add-opens`, Java EE removido, `--illegal-access` | — | `ModulesTest.TheJdkIsModularToo` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JEP 261: Module System][jep261], [JEP 320][jep320] y [JEP 403][jep403] (openjdk.org).
- [`ServiceLoader`][serviceloader] (docs.oracle.com, Java SE 21): proveedores en el module path y en el classpath.

**Libros**

- Nicolai Parlog, *The Java Module System* (Manning, 2019).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** tres módulos con `module-info` y 10 pruebas (`ModulesTest`, en JVMs aparte); 25 ejercicios (6 🎤) y su ⚡ (la
  tienda modularizada); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep261]: https://openjdk.org/jeps/261
[jep320]: https://openjdk.org/jeps/320
[jep403]: https://openjdk.org/jeps/403
[serviceloader]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ServiceLoader.html
