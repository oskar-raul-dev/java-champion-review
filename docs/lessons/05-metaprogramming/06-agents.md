# 06 · `agents` — Agentes e instrumentación

<!-- toc -->
## Índice

- [06 · `agents` — Agentes e instrumentación](#06--agents--agentes-e-instrumentación)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un agente es un JAR con un manifiesto](#1-un-agente-es-un-jar-con-un-manifiesto)
    - [2. `premain`: antes del `main`](#2-premain-antes-del-main)
    - [3. El transformador](#3-el-transformador)
    - [4. `Instrumentation`: medir, retransformar y redefinir](#4-instrumentation-medir-retransformar-y-redefinir)
    - [5. La Attach API y JEP 451](#5-la-attach-api-y-jep-451)
    - [6. Quién usa todo esto](#6-quién-usa-todo-esto)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `05-metaprogramming` · **Paquete:** `dev.raul.oskar.learning.java.agents` (módulo `agent`) · **Lección:** 37 de 79
**Enlaces:** [temario](../../Temario.md#05--agents--agentes-e-instrumentación) · [ejercicios](../../../05-metaprogramming/agent/src/main/java/dev/raul/oskar/learning/java/agents/Exercises.md) · [código](../../../05-metaprogramming/agent/src/main/java/dev/raul/oskar/learning/java/agents/) · [pruebas](../../../05-metaprogramming/agent/src/test/java/dev/raul/oskar/learning/java/agents/AgentsTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se modifican clases que ya están cargadas: un agente que cuenta las llamadas a los métodos de un paquete,
cargado al arrancar (`premain`) o en caliente con la Attach API (`agentmain`), con un transformador de ASM. También
`Instrumentation` para medir objetos, retransformar y redefinir, y el aviso de JEP 451 en JDK 21. Todo en JVMs hijas,
para no cambiar las clases de la propia prueba.

[↑ Volver al índice](#índice)

## Teoría

### 1. Un agente es un JAR con un manifiesto

El manifiesto dice qué clase es el agente y qué puede hacer:

| Atributo | Para |
|---|---|
| `Premain-Class` | El agente de arranque (`-javaagent`) |
| `Agent-Class` | El agente en caliente (Attach API) |
| `Launcher-Agent-Class` | Un agente que arranca con `java -jar` del propio JAR ejecutable |
| `Can-Retransform-Classes`, `Can-Redefine-Classes` | Permisos para cambiar clases ya cargadas |

Las pruebas arman JARs de agente que **solo tienen el manifiesto**: las clases ya están en el classpath. Sin
`Premain-Class`, la JVM ni arranca ("Failed to find Premain-Class manifest attribute",
`aManifestWithoutPremainClassIsRejected`).

### 2. `premain`: antes del `main`

Con `-javaagent:agente.jar=paquete`, la JVM llama a `CountingAgent.premain(args, inst)` **antes** del `main` de la app.
El agente registra su transformador, y desde ahí cada clase del paquete que se cargue pasa por él. La app calcula lo
mismo, y el agente reporta al salir `{Shop.price=3, Shop.total=1, ShopApp.main=1}`
(`premainRunsBeforeMainAndInstrumentsTheApp`). El código de `Shop` no se tocó; sin el agente, no hay conteo
(`withoutTheAgentNothingIsCounted`).

### 3. El transformador

`CountingTransformer implements ClassFileTransformer`: la JVM le pasa los bytes de cada clase y él devuelve los que se
usarán (`null` = "no la toco"). Con ASM, inserta `Calls.hit("Shop.price")` al principio de cada método: la misma
técnica de la lección `bytecode`, ahora aplicada a clases que la JVM carga por su cuenta.

### 4. `Instrumentation`: medir, retransformar y redefinir

- **`getObjectSize`**: el tamaño superficial de un objeto. `Object` ocupa 16 bytes, `long[10]` 96 y `Shop` (sin
  campos) 16 (`instrumentationMeasuresObjectSizes`; lección `memory`).
- **Retransformar** (`retransformClasses`): pasa otra vez los bytes **originales** de clases ya cargadas por los
  transformadores registrados. Es lo que hace `agentmain` con `Shop` y `ShopApp`, que ya estaban cargadas.
- **Redefinir** (`redefineClasses`): reemplaza una clase ya cargada por **bytes nuevos**. Es el *hot swap* de un
  depurador: el mismo objeto pasa de responder `v1` a `v2`. Pero solo se pueden cambiar cuerpos de métodos: agregar un
  método falla con "attempted to add a method" (`redefinitionChangesMethodBodiesButNotTheShape`). Recargar de verdad
  pide un classloader nuevo (lección `classloading`).

### 5. La Attach API y JEP 451

`VirtualMachine.attach(pid)` y `loadAgent(jar, args)` (módulo `jdk.attach`) cargan un agente en una JVM que **ya
corre**: la JVM llama a `agentmain`, que retransforma lo ya cargado, y desde ahí se cuentan las llamadas
(`theAttachApiLoadsAnAgentAndRetransformsLoadedClasses`). Es lo que usan `jcmd`, los perfiladores y los APM al
"conectarse".

Desde JDK 21 (**JEP 451**), cargar un agente en caliente imprime "A Java agent has been loaded dynamically". Es un paso
hacia la **integridad por defecto**: en el futuro estará prohibido salvo con `-XX:+EnableDynamicAgentLoading`, que
silencia el aviso (`enableDynamicAgentLoadingSilencesTheWarning`). La salida limpia es declarar el agente con
`-javaagent` al arrancar, como hace el curso con Mockito (lección `mockito`).

→ [JEP 451][jep451] · [`java.lang.instrument`][instrument]

### 6. Quién usa todo esto

- **Mockito** (mock maker *inline*): retransforma clases para mockear `final` y estáticos.
- **JaCoCo**: inserta sondas al cargar (lección `coverage`).
- **APM** (OpenTelemetry, Datadog, New Relic): instrumentan HTTP, JDBC y mensajería sin tocar el código.
- **Perfiladores** y herramientas de hot reload (JRebel), y el depurador (redefinición).

Los agentes nativos (JVMTI, `-agentpath`) van más abajo todavía (ejercicio 19).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 05-metaprogramming/pom.xml -pl agent test -Dtest='AgentsTest'          # siete JVMs hijas, unos segundos
```

Para correr uno a mano, arma un JAR con solo el manifiesto (como `AgentsTest.agentJar`) y usa
`java -javaagent:agente.jar=dev.raul.oskar.learning.java.agents.demo -cp <classpath> ...demo.ShopApp run`.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `CountingAgent.java`: `premain`, `agentmain` y la retransformación.
2. `CountingTransformer.java` y `Calls.java`.
3. `demo/Shop.java` y `demo/ShopApp.java`: la app y sus cuatro modos.
4. `AgentsTest.java`: `AtStartup` e `InARunningJvm`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `CountingAgent.java` | Puntos de entrada del agente | `premain`, `agentmain`, `instrumentation` | `AgentsTest` |
| `CountingTransformer.java` | Un `ClassFileTransformer` con ASM | `transform` | `premainRunsBeforeMainAndInstrumentsTheApp` |
| `Calls.java` | El contador y su reporte al salir | `hit` | `AgentsTest` |
| `demo/Shop.java`, `demo/ShopApp.java` | La app instrumentada | `run`, `wait`, `size`, `redefine` | `AgentsTest` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`java.lang.instrument`][instrument] y [la Attach API][attach] (docs.oracle.com, Java SE 21).
- [JEP 451][jep451] (openjdk.org).

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 7 pruebas (`AgentsTest`, en JVMs hijas); 25 ejercicios (6 🎤) y su ⚡ (profiler-agente con flame graph);
  0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jep451]: https://openjdk.org/jeps/451
[instrument]: https://docs.oracle.com/en/java/javase/21/docs/api/java.instrument/java/lang/instrument/package-summary.html
[attach]: https://docs.oracle.com/en/java/javase/21/docs/api/jdk.attach/com/sun/tools/attach/package-summary.html
