# 06 · `platform` — El resto del JDK

<!-- toc -->
## Índice

- [06 · `platform` — El resto del JDK](#06--platform--el-resto-del-jdk)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Los módulos `java.*`](#1-los-módulos-java)
    - [2. Lo que se fue en Java 11](#2-lo-que-se-fue-en-java-11)
    - [3. JMX: operar una app en marcha](#3-jmx-operar-una-app-en-marcha)
    - [4. Procesos](#4-procesos)
    - [5. Azar](#5-azar)
    - [6. RMI, JNDI y RowSet: reconocerlos](#6-rmi-jndi-y-rowset-reconocerlos)
    - [7. Sumas de control](#7-sumas-de-control)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `08-jdk-apis` · **Paquete:** `dev.raul.oskar.learning.java.platform` · **Lección:** 45 de 79
**Enlaces:** [temario](../../Temario.md#08--platform--el-resto-del-jdk) · [ejercicios](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/platform/Exercises.md) · [código](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/platform/) · [pruebas](../../../08-jdk-apis/src/test/java/dev/raul/oskar/learning/java/platform/PlatformTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Los módulos del JDK que nadie repasa y siguen ahí: JMX para operar una app en marcha, procesos externos, generadores de azar, y los
que conviene reconocer en código viejo (RMI, JNDI, scripting, `RowSet`).

[↑ Volver al índice](#índice)

## Teoría

### 1. Los módulos `java.*`

`java --list-modules` enseña todos los de tu JDK. Los estándar son 22 en Java 21, y `JdkModules.visits()` dice dónde se ve cada uno en
el curso (`everyStandardModuleHasAPlaceInTheCourse`). Los `jdk.*` son de la implementación: herramientas y APIs como `HttpServer`.

Estos solo se mencionan aquí:

| Módulo | Qué es |
|---|---|
| `java.prefs` | Preferencias de usuario: el registro en Windows, un `.plist` en macOS. Una prueba que lo use escribe en tu cuenta |
| `java.security.jgss`, `java.security.sasl` | Kerberos y autenticación para LDAP o correo |
| `java.smartcardio` | Tarjetas con chip |
| `java.xml.crypto` | Firmar XML; lo piden algunas facturas electrónicas |
| `javax.print` (en `java.desktop`) | Impresoras e impresión |

→ [Módulos de Java SE 21][modules]

### 2. Lo que se fue en Java 11

JEP 320 quitó seis módulos de Java EE y CORBA (`JdkModules.REMOVED`). Al migrar desde 8, el síntoma es `ClassNotFoundException` o
`package javax.xml.bind does not exist` (`theModulesOfJava11AreGone`). Se arregla con una dependencia, hoy bajo `jakarta.*`. La migración
completa está en [`versions`](../23-legacy-jdks/01-versions.md).

Otros que se fueron: Nashorn en 15 (`thereIsNoJavaScriptEngine`: `javax.script` sigue, pero sin motor) y la activación de RMI en 17.

→ [JEP 320][jep320] · [JEP 372][jep372]

### 3. JMX: operar una app en marcha

Un **MBean** es un objeto que la app registra con un nombre para que otros lo vean: los getters son **atributos**, y los demás métodos,
**operaciones** (`gettersAreAttributesAndMethodsAreOperations`).

- **MXBean, mejor que MBean**: traduce los tipos propios a otros estándar, como `CompositeData`, y así el cliente no necesita tus
  clases (`anMxBeanTravelsAsStandardTypes`). Basta con que la interfaz termine en `MXBean`.
- **Los nombres son únicos**: registrar dos veces falla, algo típico al recargar una app sin desregistrar
  (`namesAreUniqueAndCanBeQueried`).
- **Notificaciones**: el MBean avisa, en lugar de que le pregunten (`aRemoteClientReadsActsAndListens`).
- La propia JVM publica los suyos: memoria, hilos, GC y hasta el nivel de los loggers de JUL (`theJvmPublishesItsOwnBeans`). De ahí
  sacan sus datos `jconsole`, VisualVM y los exportadores de Prometheus.
- **JMX remoto abierto es control total**: `JmxLink` pide contraseña y escucha solo en 127.0.0.1. Su seguridad por propiedades está en
  el tutorial [`04-clidiagnostics`](../../../tutorials/04-clidiagnostics/README.md).

→ [Guía de JMX][jmx]

### 4. Procesos

`Commands.run` evita las cuatro trampas conocidas:

| Trampa | Qué pasa | Prueba |
|---|---|---|
| Un comando en un solo texto | `Runtime.exec(String)` corta en cada espacio y no entiende comillas; en desuso desde 18 | `runtimeExecSplitsAtEverySpace` |
| Nadie lee la salida | La tubería se llena y el hijo se detiene para siempre | `aProcessNobodyReadsGetsStuck` |
| Sin tiempo máximo | `waitFor()` espera sin fin | `aTimeoutKillsTheWholeFamily` |
| Matar solo al hijo | Los nietos siguen vivos | `aTimeoutKillsTheWholeFamily` |

Sin shell no hay `*`, `$HOME` ni `;`: el argumento llega tal cual, y eso evita la inyección (`argumentsAreNotInterpretedByAShell`).
`ProcessHandle` [9] da el pid, los parientes y un `onExit()` que no ocupa un hilo (`aProcessKnowsItsRelatives`).

→ [`ProcessBuilder`][process]

### 5. Azar

Desde 17, `RandomGenerator` es la interfaz común y los algoritmos se piden por nombre (`oneInterfaceManyAlgorithms`).

| Clase | Para qué |
|---|---|
| `Random` | Código viejo. Thread-safe, y lento si lo comparten muchos hilos |
| `ThreadLocalRandom` | Uso general con varios hilos. No admite semilla |
| `L64X128MixRandom` y familia | Simulaciones: mejor calidad, con semilla y divisibles |
| `SecureRandom` | Todo lo que un atacante no deba adivinar ([`security`](04-security.md)) |

Para que una simulación en paralelo dé siempre lo mismo, cada tarea recibe **su propio** generador antes de repartirse
(`splitGivesEachTaskItsOwnGenerator`).

→ [JEP 356][jep356]

### 6. RMI, JNDI y RowSet: reconocerlos

- **RMI** llama a métodos de objetos en otra JVM. Los argumentos **se copian** por serialización, así que lo que el servidor les cambie no
  vuelve (`rmiCopiesItsArguments`). Sigue vivo debajo de JMX; para lo demás se usan HTTP y mensajes.
- **JNDI** busca objetos por nombre. Es solo la API: la implementación la pone el servidor de aplicaciones, y sin él falla
  (`jndiIsAnApiWithoutAnImplementation`). Con una dirección `ldap://` en el nombre fue la mitad de Log4Shell ([`logging`](../13-logging/01-logging.md)).
- **`CachedRowSet`** guarda un resultado y funciona sin conexión (`aCachedRowSetWorksWithoutAConnection`).

→ [`java.rmi`][rmi]

### 7. Sumas de control

`CRC32C` [9] usa otro polinomio que `CRC32`, y muchos procesadores lo calculan por hardware (`crc32cIsAnotherPolynomial`). Un CRC detecta
errores de transmisión, no cambios a propósito: para eso está el HMAC. ZIP y JAR por API están en [`jar`](../06-packaging/01-jar.md).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 08-jdk-apis/pom.xml compile exec:java -Dlesson=platform
./mvnw -f 08-jdk-apis/pom.xml test -Dtest='PlatformTest'
```

Las pruebas de procesos usan `sh`, `echo`, `head`, `tr` y `sleep`: necesitan macOS o Linux.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `JdkModules.java`, junto a la salida de `java --list-modules`.
2. `ShopMonitorMXBean.java` y `ShopMonitor.java`; después, `JmxLink.java`.
3. `Commands.java` y `PlatformTest.Processes`.
4. `PlatformTest.RandomNumbers`.
5. `RemotePrices.java` y `PlatformTest.Corners`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `JdkModules.java` | Módulos estándar y los removidos | `standard`, `visits`, `REMOVED` | `everyStandardModuleHasAPlaceInTheCourse` |
| `ShopMonitorMXBean.java` | La cara pública del MBean | `getTotals`, `setMaxPending`, `clearCache` | `gettersAreAttributesAndMethodsAreOperations` |
| `ShopMonitor.java` | Implementación con notificaciones | `place`, `REJECTED` | `PlatformTest.Jmx` |
| `JmxLink.java` | JMX remoto con contraseña | `url`, `connect` | `aRemoteClientNeedsThePassword` |
| `Commands.java` | Procesos externos | `run`, `killTree` | `PlatformTest.Processes` |
| `RemotePrices.java` | RMI | `price`, `drain`, `Server.export` | `rmiCopiesItsArguments` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Módulos de Java SE 21][modules], [`ProcessBuilder`][process] y [`java.rmi`][rmi] (docs.oracle.com, Java SE 21).
- [Java Management Extensions Guide][jmx] (docs.oracle.com, Java SE 21): MBeans, notificaciones y conectores.
- [JEP 320][jep320] (adiós a Java EE y CORBA), [JEP 356][jep356] (generadores) y [JEP 372][jep372] (adiós a Nashorn) (openjdk.org).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 22 pruebas (`PlatformTest`); 25 ejercicios (6 🎤) y su ⚡ (consola de operación por JMX); 0 resueltos en
  `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[modules]: https://docs.oracle.com/en/java/javase/21/docs/api/index.html
[process]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/ProcessBuilder.html
[rmi]: https://docs.oracle.com/en/java/javase/21/docs/api/java.rmi/java/rmi/package-summary.html
[jmx]: https://docs.oracle.com/en/java/javase/21/jmx/introduction-jmx-technology.html
[jep320]: https://openjdk.org/jeps/320
[jep356]: https://openjdk.org/jeps/356
[jep372]: https://openjdk.org/jeps/372
