# Ejercicios: agentes e instrumentación

<!-- toc -->
## Índice

- [Ejercicios: agentes e instrumentación](#ejercicios-agentes-e-instrumentación)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `agents` · **Guía:** [`docs/lessons/05-metaprogramming/06-agents.md`](../../../../../../../../../../../docs/lessons/05-metaprogramming/06-agents.md) ·
> **Dónde se resuelven:** `agent/src/main/java/.../agents/practice/` (agentes y transformadores) y sus pruebas en
> `agent/src/test/java/.../agents/practice/`, con los helpers `AgentsTest.agentJar`, `command` y `run` · **Correr:**
> `./mvnw -f 05-metaprogramming/pom.xml -pl agent test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[21]` = versión. Esta lección no es de la ruta corta: no tiene 🎯. ASM 9.11.1 ya
> está en el módulo `agent`; ByteBuddy se fija en `docs/Versions.md` al usarlo. Un agente se prueba siempre en una JVM
> hija: en la del test cambiaría las clases de la propia prueba.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es un agente de Java y cómo lo usan los APM?** Explica `premain`, `agentmain` y `ClassFileTransformer` con
`CountingAgent`, y qué hacen New Relic, Datadog u OpenTelemetry con eso.
- En `NOTAS.md`: la respuesta de entrevista.

**02 🟢 Argumentos del agente.** Pasa varios argumentos (`paquete=…,salida=archivo`) en `-javaagent:agente.jar=…` y escribe el
reporte en un archivo.
- Casos: el archivo de salida tiene los conteos.

**03 🟢 Dos agentes.** Carga dos agentes a la vez y muestra en qué orden corren sus `premain` y sus transformadores.
- Casos: el orden de la línea de comandos.

**04 🟢 `Launcher-Agent-Class`.** Un JAR ejecutable con `Launcher-Agent-Class` en su manifiesto, que arranca el agente con
`java -jar`.
- Casos: el agente corre sin `-javaagent`.

**05 🟢 🎤 ¿Qué cambió con JEP 451?** Explica el aviso de carga dinámica de agentes, por qué existe y cómo se evita
(`-javaagent` o `-XX:+EnableDynamicAgentLoading`).
- Casos: las dos pruebas de `InARunningJvm`. En `NOTAS.md`: la respuesta (integridad por defecto).

**06 🟢 Medir objetos.** Con `getObjectSize`, mide un `String` de 10 caracteres, un `ArrayList` vacío y uno con 10 elementos, y
compáralo con JOL (lección `memory`).
- Casos: los valores coinciden con JOL (tamaño superficial).

**07 🟢 Las clases cargadas.** Lista con `getAllLoadedClasses` cuántas clases hay cargadas al entrar a `main`, por paquete.
- Casos: `java.lang` aparece primero; las de la app, pocas.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Medir tiempos.** Un transformador que mida el tiempo de cada método (con `try/finally` en bytecode) y reporte los más
lentos.
- Casos: un método con `Thread.sleep(50)` aparece arriba.

**09 🟡 🎤 ¿Retransformar o redefinir?** Explica la diferencia con `theAttachApiLoadsAnAgentAndRetransformsLoadedClasses` y
`redefinitionChangesMethodBodiesButNotTheShape`, y qué no se puede cambiar en ninguno de los dos.
- En `NOTAS.md`: la respuesta (bytes originales frente a bytes nuevos; no se agregan ni quitan miembros).

**10 🟡 Un transformador con ByteBuddy.** El mismo conteo de `CountingTransformer` con ByteBuddy (`AgentBuilder`) y la
comparación en líneas de código.
- Casos: los mismos conteos.

**11 🟡 Instrumentar clases del JDK.** Cuenta las llamadas a `HashMap.put` desde la app (cuidado con la recursión del propio
contador).
- Casos: el conteo coincide con los `put` del programa de prueba.

**12 🟡 Quitar la instrumentación.** Un agente cargado en caliente que, al recibir una segunda orden, quita su transformador y
retransforma para volver al código original.
- Casos: después de quitarlo, los conteos dejan de crecer.

**13 🟡 🎤 ¿Cómo mide JaCoCo la cobertura con un agente?** Relaciona `CountingTransformer` con las sondas de JaCoCo (lección
`coverage`).
- En `NOTAS.md`: la respuesta y las diferencias (sondas por rama, condy, volcado).

**14 🟡 El agente de Mockito.** Muestra con `-verbose:class` o un transformador espía qué clases retransforma Mockito al mockear una
clase `final` (lección `mockito`).
- En `NOTAS.md`: las clases y por qué hace falta retransformar.

**15 🟡 `appendToBootstrapClassLoaderSearch`.** Un agente que instrumenta clases del JDK y necesita que su `Calls` lo vea el
bootstrap.
- Casos: sin agregar el JAR al bootstrap, `NoClassDefFoundError`; con él, funciona.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Un agente que registra excepciones.** Inserta un log al lanzarse cualquier excepción de un paquete (antes de cada
`athrow`).
- Casos: las excepciones del programa de prueba quedan registradas con su método.

**17 🟠 🎤 Cuéntame cómo funciona un APM.** Diseña uno mínimo: agente, instrumentación de llamadas HTTP y JDBC, contexto por
petición y envío de datos.
- En `NOTAS.md`: la respuesta con un diagrama.

**18 🟠 Hot reload con redefinición.** Vigila un directorio de `.class` y redefine las clases que cambian en una JVM que corre
(como el hot swap del depurador).
- Casos: cambiar el cuerpo de `Shop.version` se ve en caliente; agregar un método se rechaza.

**19 🟠 Un agente nativo frente a uno de Java.** Explica JVMTI y los agentes nativos (`-agentpath`) y qué pueden hacer que uno de
Java no.
- En `NOTAS.md`: la comparación.

**20 🟠 Agentes y módulos.** Instrumenta una clase de un módulo con nombre (lección `modules`) y resuelve los
`Instrumentation.redefineModule` que hagan falta.
- Casos: el transformador alcanza la clase del módulo.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 La seguridad de los agentes.** Explica por qué un agente puede hacer cualquier cosa en la JVM, y qué protecciones existen
(JEP 451, el mecanismo de attach, `-XX:+DisableAttachMechanism`).
- En `NOTAS.md`: la respuesta.

**22 🔴 Perfilador por muestreo.** Un agente que muestrea las pilas de todos los hilos cada 10 ms y arma un perfil de CPU (sin
instrumentar).
- Casos: el método de `CpuHog` (lección `clidebug`) domina el perfil.

**23 🔴 Instrumentar sin agente.** Logra lo mismo que `CountingAgent` con un classloader propio que transforma al cargar (lección
`classloading`), y compara.
- En `NOTAS.md`: ventajas y límites de cada enfoque.

**24 🔴 Un agente que trae su ASM.** Empaqueta el agente con ASM reubicado (Shade) para no chocar con la ASM de la app.
- Casos: una app con otra versión de ASM y el agente conviven.

**25 🔴 Medir el costo.** Mide con JMH el sobrecosto de `CountingTransformer` en un método caliente.
- En `NOTAS.md`: el costo y cómo lo reducirías (contadores por hilo, `LongAdder`).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Profiler-agente con ASM.** Inyecta medición de tiempos y escribe un flame graph.
- Requisitos: un agente que instrumenta los métodos de los paquetes elegidos con entrada y salida (incluidas las
  excepciones), arma la pila de llamadas por hilo, acumula tiempos por camino y al terminar escribe el formato
  "colapsado" de Brendan Gregg (y opcionalmente el HTML de un flame graph).
- **Se verifica con:** pruebas en JVMs hijas sobre un programa con tres niveles de llamadas conocidos: el archivo colapsado
  tiene los caminos esperados y los tiempos guardan la proporción esperada; y el agente cargado en caliente con la
  Attach API produce lo mismo desde ese momento.

[↑ Volver al índice](#índice)
