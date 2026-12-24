# 01 · `awt` — El toolkit nativo

<!-- toc -->
## Índice

- [01 · `awt` — El toolkit nativo](#01--awt--el-toolkit-nativo)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Componentes pesados](#1-componentes-pesados)
    - [2. Layouts](#2-layouts)
    - [3. El hilo de eventos](#3-el-hilo-de-eventos)
    - [4. Pintar](#4-pintar)
    - [5. El escritorio](#5-el-escritorio)
    - [6. Applets](#6-applets)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `10-gui` · **Paquete:** `dev.raul.oskar.learning.java.awt` · **Lección:** 47 de 79
**Enlaces:** [temario](../../Temario.md#10--awt--el-toolkit-nativo) · [ejercicios](../../../10-gui/src/main/java/dev/raul/oskar/learning/java/awt/Exercises.md) · [código](../../../10-gui/src/main/java/dev/raul/oskar/learning/java/awt/) · [pruebas](../../../10-gui/src/test/java/dev/raul/oskar/learning/java/awt/AwtTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo pinta y reparte eventos el toolkit original de Java. Casi nadie escribe hoy una app con AWT, pero Swing está construido encima: su
hilo de eventos, sus layouts y su `Graphics2D` son estos. Las tres lecciones de la sección hacen la misma app, un visor de
tareas, para compararlos.

[↑ Volver al índice](#índice)

## Teoría

### 1. Componentes pesados

En AWT [1.0] cada `Button` o `List` tiene detrás un componente del sistema operativo, su *peer*. Por eso se llaman **pesados**: se ven como los
demás programas, pero solo existe lo que hay en todos los sistemas. No hay tabla, ni árbol, ni botón con icono. Swing nació para resolver
eso: pinta él todo y solo le pide al sistema la ventana.

`TaskViewerAwt` se queda en una `List` de textos por esa razón. Sin pantalla, un `Button` ni se crea
(`withoutAScreenTheNativeToolkitRefuses`), pero un `Container` sí, porque no tiene peer.

### 2. Layouts

Nadie coloca componentes con coordenadas: cada contenedor tiene un `LayoutManager` que reparte el espacio.

| Layout | Qué hace |
|---|---|
| `FlowLayout` | En fila; baja de línea si no caben |
| `BorderLayout` | Cuatro bordes y un centro que se queda con el resto (`nothingHasASizeUntilItIsLaidOut`) |
| `GridLayout` | Celdas iguales |
| `GridBagLayout` | Rejilla con pesos; el más potente y el más pesado de escribir |
| `CardLayout` | Uno visible a la vez |

- Hasta que se colocan, todo mide 0 × 0. `pack()` calcula el tamaño de la ventana.
- `BorderLayout` guarda **uno** por zona: agregar dos sin decir dónde deja el primero sin sitio (`borderLayoutKeepsOneComponentPerZone`).
- Escribir uno propio son dos métodos que importan, `preferredLayoutSize` y `layoutContainer` (`ColumnsLayout`, `columnsDependOnTheWidth`).

→ [Tutorial: layouts][layouts]

### 3. El hilo de eventos

Clics, teclas y repintados van a una cola, la `EventQueue`, y **un solo hilo** los atiende en orden (`oneThreadRunsEverythingInOrder`). De ahí
salen las dos reglas de cualquier interfaz:

1. **Nada lento en ese hilo.** Mientras un listener trabaja, la ventana no pinta ni responde. `SlowEvents` sustituye la cola y avisa de los eventos
   que tardan (`aSlowListenerIsCaught`).
2. **Los componentes solo se tocan desde ese hilo.** Desde otro se usa `EventQueue.invokeLater`, como hace la carga de `TaskViewerAwt`.

`invokeAndWait` espera el resultado; llamarlo desde el propio hilo de eventos sería un deadlock, y AWT lo convierte en un error
(`waitingForTheEventThreadFromItselfIsAnError`).

El modelo de listeners es de Java 1.1. Los que tienen varios métodos llevan un *adapter* para escribir solo el que interesa.

→ [`EventQueue`][queue]

### 4. Pintar

- **Pasivo**: el sistema pide pintar y AWT llama a `paint`. `repaint()` no pinta: deja una petición en la cola, y varias seguidas se juntan.
- **Activo**: la app pinta cuando quiere, con `BufferStrategy`. Es lo de los juegos. `ActiveCanvas.render` lleva los dos bucles que pide la
  documentación, porque la memoria de vídeo se puede perder a medio cuadro (`activeRenderingDrawsWhenTheAppWants`).

El mismo `paint` sirve para la pantalla, una imagen o la impresora (`aComponentPaintsWhereverYouTellIt`): solo cambia el `Graphics`. Así se prueba
sin ventana.

En una pantalla HiDPI [9], un punto son varios píxeles y AWT escala por ti; los iconos necesitan varias versiones
(`onAHiDpiScreenOnePointIsSeveralPixels`). En macOS el pintado usa Metal desde 17 (opcional) y por defecto desde 19.

→ [`BufferStrategy`][strategy] · [JEP 263: HiDPI][jep263] · [JEP 382: Metal][jep382]

### 5. El escritorio

- **Portapapeles**: guarda un `Transferable` que ofrece varios formatos, y quien pega elige (`theClipboardOffersFlavors`). La prueba usa uno propio para
  no tocar el tuyo.
- **Impresión**: el sistema pide páginas a un `Printable` hasta que responde `NO_SUCH_PAGE`, y puede pedir la misma varias veces: `print` no
  debe guardar estado (`printingAsksForPagesUntilThereAreNone`).
- `Desktop`, `SystemTray` y `Taskbar` [9]: siempre con su `isSupported()` delante. `Robot` mueve el ratón y captura la pantalla; macOS pide permiso.

### 6. Applets

Un applet corría dentro del navegador con un plugin nativo. Murieron por sus fallos de seguridad y porque los navegadores quitaron los plugins.
La API está en desuso desde 9 y marcada para eliminarse desde 17 (`appletsAreStillThereButMarkedForRemoval`).

➡️ En Java 26 se eliminó (JEP 504).

→ [JEP 398][jep398] · [JEP 504][jep504]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 10-gui/pom.xml compile exec:java -Dlesson=awt                       # sin ventanas
./mvnw -f 10-gui/pom.xml compile exec:java -Dlesson=awt -Dexec.args=--show    # el visor de tareas
./mvnw -f 10-gui/pom.xml test -Dtest='AwtTest'
./mvnw -f 10-gui/pom.xml test -Pwindows -Dtest='AwtWindowTest'                # abre ventanas unos segundos
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `TaskViewerAwt.java`, y ábrelo con `--show`.
2. `ColumnsLayout.java` y `AwtTest.Layouts`.
3. `SlowEvents.java` y `AwtTest.Events`: el hilo de eventos.
4. `ActiveCanvas.java` y `Receipt.java`: tres formas de pintar.
5. `AwtTest.Desktop`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `ShopTask.java`, `TaskSource.java` (paquete `taskviewer`) | Los datos comunes a las tres lecciones | `matches`, `load`, `sample` | `TaskSourceTest` |
| `TaskViewerAwt.java` | El visor con componentes nativos | `show` | `AwtWindowTest` (`theViewerLoadsInTheBackgroundAndFilters`) |
| `ColumnsLayout.java` | Un layout propio | `layoutContainer`, `preferredLayoutSize` | `columnsDependOnTheWidth` |
| `SlowEvents.java` | Medir el hilo de eventos | `install`, `dispatchEvent` | `aSlowListenerIsCaught` |
| `ActiveCanvas.java` | Render activo | `render` | `AwtWindowTest` (`activeRenderingDrawsWhenTheAppWants`) |
| `Receipt.java` | Imprimir por páginas | `print` | `printingAsksForPagesUntilThereAreNone` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`EventQueue`][queue] y [`BufferStrategy`][strategy] (docs.oracle.com, Java SE 21).
- [Tutorial de layouts][layouts] (docs.oracle.com): cada layout con su ejemplo.
- [JEP 263][jep263] (HiDPI), [JEP 382][jep382] (Metal), [JEP 398][jep398] y [JEP 504][jep504] (applets) (openjdk.org).

**Lecturas**

- [Painting in AWT and Swing][painting] (Oracle): pintado pasivo, `update` y doble buffer.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 15 pruebas (`AwtTest` y `TaskSourceTest`), más 2 con ventanas (`AwtWindowTest`, profile `windows`); 25 ejercicios (5 🎤) y su ⚡ (partículas con
  render activo); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[queue]: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/java/awt/EventQueue.html
[strategy]: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/java/awt/image/BufferStrategy.html
[layouts]: https://docs.oracle.com/javase/tutorial/uiswing/layout/index.html
[painting]: https://www.oracle.com/java/technologies/painting.html
[jep263]: https://openjdk.org/jeps/263
[jep382]: https://openjdk.org/jeps/382
[jep398]: https://openjdk.org/jeps/398
[jep504]: https://openjdk.org/jeps/504
