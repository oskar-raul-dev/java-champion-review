# 22-cli-labs · Labs de CLI

El material práctico de los tutoriales [`04`](../tutorials/04-clidiagnostics/README.md) a [`06`](../tutorials/06-climisc/README.md) y de la
lección [`gc`](../docs/lessons/04-jvm-internals/04-gc.md). No tiene lecciones propias.

- **Apps víctima** (`src/`, paquete `victims`): nueve programas que fallan a propósito. Se usan en el tutorial
  [`05-clidebug`](../tutorials/05-clidebug/README.md).
- **Scripts por JDK** (`scripts/`): la misma prueba en las JDK 8, 11, 17, 21 y 25, para ver qué cambia.

## Los scripts

```bash
22-cli-labs/scripts/gc/compare.sh       # la misma carga con cada recolector (~1 min)
22-cli-labs/scripts/cli/compare.sh      # qué herramientas entran y salen
22-cli-labs/scripts/debug/compare.sh    # cómo cuenta cada JVM un NPE y un deadlock
22-cli-labs/scripts/jar/compare.sh      # un mismo JAR en las cinco
```

Usan las JDK de SDKMAN de [`Versions.md`](../docs/Versions.md) y se saltan las que falten. Para elegir otras:
`JDKS="/ruta/jdk-a /ruta/jdk-b" 22-cli-labs/scripts/gc/compare.sh`. Compilan para Java 8 en una carpeta temporal y no dejan nada en el repo.

Lo que sigue se midió el 2026-12-23 en una Mac con Apple Silicon. Tus tiempos serán otros; las diferencias entre versiones, no.

### `gc`: recolectores

Tres millones de arreglos de 1 KB, con 20 MB vivos y un heap de 128 MB. Milisegundos en total y, entre paréntesis, en pausa:

| JDK | Serial | Parallel | CMS | G1 | ZGC | Shenandoah |
|---|---|---|---|---|---|---|
| 8 | 657 (387) | **1522 (1087)** | 1130 (523) | 758 (324) | — | — |
| 11 | 620 (367) | 715 (406) | 849 (316) | **600 (237)** | — | 11048 (9) |
| 17 | 656 (383) | 690 (374) | — | **524 (159)** | 360 (0) | 9924 (4) |
| 21 | 635 (377) | 664 (339) | — | **518 (154)** | 389 (0) | 10539 (3) |
| 25 | 636 (373) | 609 (297) | — | **502 (147)** | 302 (0) | 1257 (4) |

En negrita, el que cada JDK elige sola en esta máquina. Es una sola corrida por celda: sirve para ver tendencias, no para elegir recolector.

- **G1 mejoró sin que nadie tocara nada**: menos de la mitad del tiempo en pausa entre 8 y 17.
- **Pausas cortas no significan rápido.** Shenandoah suma 4 ms en pausa y tarda 10 s. La causa es su *pacing*: cuando el heap va justo, frena a los hilos que
  asignan, y ese freno no cuenta como pausa. En 21, sin él (`-XX:-ShenandoahPacing`), la misma carga tarda 0.3 s; con un heap de 512 MB, 1 s.
- ZGC no está en la JDK 11 de macOS: ahí llegó en 14. La JDK 8 de Zulu no trae Shenandoah.

### `cli`: herramientas

| JDK | Herramientas | Entran | Salen | Órdenes de `jcmd` |
|---|---|---|---|---|
| 8 | 43 | | | 26 |
| 11 | 32 | `jshell`, `jlink`, `jmod`, `jimage`, `jhsdb`, `jdeprscan` | `jhat`, `javah`, `wsimport`, `xjc`, `appletviewer` y 12 más | 45 |
| 17 | 28 | `jpackage` | `jjs`, `pack200`, `unpack200`, `rmic`, `rmid` | 46 |
| 21 | 29 | `jwebserver` | | 48 |
| 25 | 30 | `jnativescan` | | 54 |

### `debug`: el mismo fallo

- **NPE**: 8 y 11 solo dicen `NullPointerException`. Desde 14, la JVM dice qué era `null`:
  `Cannot invoke "String.length()" because "customer.address.city" is null`.
- **Deadlock**: `jstack` lo encuentra en las cinco. Desde 11, cada hilo trae su CPU y su tiempo de vida (`cpu=… elapsed=…`), que en 8 había que sacar con
  `top -H`.

### `jar`: el mismo archivo

| | 8 | 11 | 17 | 21 y 25 |
|---|---|---|---|---|
| Multi-release: la clase que elige | base | `versions/11` | `versions/11` | `versions/21` |
| `setAccessible` sobre un campo de `String` | Abierto | Abierto, con aviso | `InaccessibleObjectException` | `InaccessibleObjectException` |
| Lo mismo, con `Add-Opens` en el manifiesto | Abierto | Abierto | Abierto | Abierto |
| Un `.class` de Java 21 | `UnsupportedClassVersionError` | Igual | Igual | Funciona |

`Add-Opens` en el manifiesto solo vale para el JAR que se corre con `-jar`.
