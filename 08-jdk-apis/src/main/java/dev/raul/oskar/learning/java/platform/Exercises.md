# Ejercicios: El resto del JDK

<!-- toc -->
## Índice

- [Ejercicios: El resto del JDK](#ejercicios-el-resto-del-jdk)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `platform` · **Guía:** [`docs/lessons/08-jdk-apis/06-platform.md`](../../../../../../../../../../docs/lessons/08-jdk-apis/06-platform.md) ·
> **Dónde se resuelven:** `08-jdk-apis/src/main/java/.../platform/practice/` y sus pruebas en
> `08-jdk-apis/src/test/java/.../platform/practice/` · **Correr:**
> `./mvnw -f 08-jdk-apis/pom.xml test -Dtest='**/platform/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[11]`/`[17]`/`[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es
> de la ruta corta: no tiene 🎯. Todo se resuelve con el JDK, sin dependencias.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué se fue del JDK en Java 11?** Escribe una prueba por cada módulo de `JdkModules.REMOVED` que tenga reemplazo.
- Casos: la clase vieja no está. En `NOTAS.md`: qué dependencia se agrega y por qué cambió de `javax` a `jakarta`.

**02 🟢 De qué módulo es.** `Modules.of(String className)` dice el módulo de una clase del JDK y quién más lo necesita.
- Casos: `java.sql.Connection` está en `java.sql`; una clase tuya, en el módulo sin nombre.

**03 🟢 Un MBean sencillo.** Publica la hora de arranque y el número de visitas de una app, y míralo con `jconsole`.
- Casos: la prueba lo lee con `getAttribute`; al cerrar, se desregistra (`EJ-08`).

**04 🟢 La versión de Git.** Con `Commands.run`, `Git.version()` devuelve la versión instalada.
- Casos: `git` no existe: `IOException`, que pasa a un `Optional` vacío; un código de salida distinto de 0.

**05 🟢 🎤 ¿Por qué `Runtime.exec("rm " + name)` es un problema?** Demuéstralo con un nombre con espacios.
- Casos: usa `echo` en lugar de `rm`. En `NOTAS.md`: qué cambia si además pasa por `sh -c`.

**06 🟢 Dados justos.** `Dice.roll(RandomGenerator, int faces)` y una prueba con semilla.
- Casos: 60,000 tiradas reparten cada cara cerca de 10,000; `Math.abs(nextInt()) % 6` tiene dos fallos: encuéntralos (`EJ-59`).

**07 🟢 Ver los procesos.** Lista los cinco procesos con más tiempo de CPU con `ProcessHandle.allProcesses()`.
- Casos: los datos son `Optional`; ¿de cuáles no puedes ver el comando, y por qué?

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Entradas y salidas separadas.** Una variante de `Commands.run` que entrega `stdout` y `stderr` por separado y acepta entrada.
- Casos: el hijo escribe 1 MB en cada una: sin leer las dos a la vez se atasca.

**09 🟡 🎤 ¿`Random`, `ThreadLocalRandom`, `SplittableRandom` o `SecureRandom`?** Mide los cuatro con 1 y con 8 hilos.
- Casos: el mismo `Random` compartido entre hilos. En `NOTAS.md`: cuál para una simulación, un token, una prueba y un sorteo.

**10 🟡 Tuberías entre procesos.** Con `ProcessBuilder.startPipeline` `[9]`, cuenta las líneas únicas de un archivo.
- Casos: el mismo resultado que en Java puro; un paso intermedio que falla: ¿quién se entera?

**11 🟡 Alarmas de memoria.** Avisa cuando el heap pase del 80 % **después** de un GC (`MemoryPoolMXBean`).
- Casos: en una JVM hija con `-Xmx64m` que retiene memoria, llega la notificación antes que el `OutOfMemoryError`.

**12 🟡 Un MBean sin interfaz.** Con `DynamicMBean`, publica un `Properties` cuyas claves son los atributos.
- Casos: agregar una clave la hace visible; un atributo que no existe da `AttributeNotFoundException`.

**13 🟡 🎤 ¿Qué es JNDI y qué tuvo que ver con Log4Shell?** Escribe un `InitialContextFactory` en memoria para la prueba.
- Casos: `lookup("jdbc/tienda")` devuelve un `DataSource` falso. En `NOTAS.md`: qué hacía `ldap://` en un `lookup`.

**14 🟡 Preferencias.** Guarda la última ventana abierta con `java.util.prefs`, detrás de una interfaz tuya.
- Casos: la prueba usa un `AbstractPreferences` en memoria y **no** toca las del usuario. ¿Dónde las guarda tu sistema?

**15 🟡 Scripts con reglas.** Escribe un `ScriptEngineFactory` mínimo que evalúe sumas y comparaciones, y regístralo por
`ServiceLoader`.
- Casos: `getEngineByName("mini").eval("total > 100")` con `Bindings`. En `NOTAS.md`: con qué se sustituyó Nashorn.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Pruebas que se reproducen.** Una extensión de JUnit que inyecta un `RandomGenerator` y, si la prueba falla, imprime la semilla.
- Casos: `-Dseed=…` repite la misma serie; en paralelo, cada prueba tiene la suya.

**17 🟠 🎤 ¿Cómo miras una JVM de producción sin reiniciarla?** Conéctate a otra JVM por Attach y JMX, y saca hilos, heap y nivel de
log.
- Casos: cambia el nivel de un logger de la otra JVM. En `NOTAS.md`: qué riesgos tiene dejar abierto el puerto de JMX.

**18 🟠 JMX con TLS.** Agrega a `JmxLink` cifrado y un rol de solo lectura.
- Casos: el operador puede vaciar la caché; el observador, no; sin confianza en el certificado no se conecta.

**19 🟠 Vigilar un proceso.** `Supervisor` arranca un programa y lo reinicia si muere, con espera creciente.
- Casos: cinco caídas seguidas y se rinde; al cerrar el supervisor no quedan procesos vivos.

**20 🟠 Catálogo sin conexión.** Con `CachedRowSet` y H2 (en `12-data`), edita sin conexión y sincroniza después.
- Casos: otra transacción cambió la misma fila: `SyncProviderException`, y cómo se resuelve.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Por qué RMI no se usa hoy?** Haz el mismo servicio con RMI y con HTTP, y compáralos.
- Casos: agrega un campo a la clase que viaja, solo en un lado. En `NOTAS.md`: serialización, versiones, cortafuegos y otros
  lenguajes.

**22 🔴 Tu propio generador.** Implementa Xoshiro256++ como `RandomGenerator` y compáralo con el del JDK.
- Casos: la misma serie que `RandomGeneratorFactory` a partir del mismo estado; `jump()` avanza lo mismo que 2¹²⁸ pasos (¿cómo lo
  compruebas?).

**23 🔴 MXBean con historia.** Un MBean que guarda los últimos cinco minutos de cada atributo numérico de los demás.
- Casos: `TabularData` con los valores; memoria acotada; un MBean que tarda en responder no retrasa a los otros.

**24 🔴 Ejecutar código ajeno.** Una caja para correr un `.java` de un usuario en otra JVM, con límites de tiempo, memoria, salida y
directorio.
- Casos: bucle infinito, salida sin fin, `OutOfMemoryError`, y un programa que lanza hijos. En `NOTAS.md`: qué **no** impide y qué
  harías con contenedores.

**25 🔴 Un JDK a la medida.** `Slim.modules(Path jar)` calcula con `jdeps` los módulos que usa un JAR y arma un runtime con `jlink`.
- Casos: el runtime corre la app y pesa menos de la mitad; una clase cargada por reflexión no aparece en `jdeps`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Consola de operación de la tienda por JMX.**
- Requisitos: la tienda corre en una JVM y publica MXBeans de pedidos, caché y configuración. Una consola de texto en **otra** JVM se
  conecta por JMX con usuario y contraseña y acepta `status`, `cache clear`, `log <logger> <nivel>`, `set <atributo> <valor>` y
  `watch`, que muestra las notificaciones según llegan.
- `watch` avisa de pedidos rechazados y de memoria alta. Si la tienda se reinicia, la consola se vuelve a conectar sola.
- Dos roles: operador y observador.
- **Se verifica con:** dos JVM en la prueba: leer, cambiar, vaciar y recibir una notificación; contraseña incorrecta; el observador no
  puede cambiar nada; la tienda se cae y vuelve; un valor inválido llega como un mensaje claro y no como una traza.

[↑ Volver al índice](#índice)
