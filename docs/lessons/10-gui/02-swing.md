# 02 · `swing` — JFC por dentro

<!-- toc -->
## Índice

- [02 · `swing` — JFC por dentro](#02--swing--jfc-por-dentro)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Todo pintado en Java](#1-todo-pintado-en-java)
    - [2. Modelo y vista](#2-modelo-y-vista)
    - [3. La regla del EDT](#3-la-regla-del-edt)
    - [4. `SwingWorker`](#4-swingworker)
    - [5. `JTable`](#5-jtable)
    - [6. Texto](#6-texto)
    - [7. Acciones y teclas](#7-acciones-y-teclas)
    - [8. Fugas](#8-fugas)
    - [9. Probar](#9-probar)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `10-gui` · **Paquete:** `dev.raul.oskar.learning.java.swing` · **Lección:** 48 de 79
**Enlaces:** [temario](../../Temario.md#10--swing--jfc-por-dentro) · [ejercicios](../../../10-gui/src/main/java/dev/raul/oskar/learning/java/swing/Exercises.md) · [código](../../../10-gui/src/main/java/dev/raul/oskar/learning/java/swing/) · [pruebas](../../../10-gui/src/test/java/dev/raul/oskar/learning/java/swing/SwingTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo separa Swing los datos de lo que se ve, por qué solo un hilo puede tocar la interfaz y cómo se hace trabajo lento sin congelarla.
Hay mucho Swing vivo en herramientas internas, bancos e IDE: IntelliJ IDEA es Swing.

[↑ Volver al índice](#índice)

## Teoría

### 1. Todo pintado en Java

Un `JFrame` es la única ventana del sistema; dentro, cada componente es **ligero** y se pinta en Java. Por eso se ve igual en todas partes, admite
tablas y árboles, y se puede pintar en una imagen sin ventana (`theWholePanelPaintsWithoutAWindow`).

`TaskViewerSwing` arma un `JPanel` y no una ventana: así se prueba y se coloca donde haga falta.

### 2. Modelo y vista

Cada componente tiene un **modelo** con los datos y un **UI delegate** que pinta y atiende el ratón.

- El modelo avisa de sus cambios y las vistas se actualizan: dos tablas pueden compartirlo (`twoViewsShareOneModel`).
- Conviene avisar con precisión: `fireTableRowsInserted` conserva la selección, y `fireTableDataChanged` la pierde
  (`theModelTellsExactlyWhatChanged`).
- El *look and feel* cambia los delegates en marcha, pero los componentes ya creados necesitan `updateComponentTreeUI`
  (`theLookIsAnObjectThatCanBeSwapped`). FlatLaf es hoy la opción moderna.

→ [Arquitectura de Swing][architecture]

### 3. La regla del EDT

Swing **no es thread-safe**: todo componente se crea, se lee y se cambia en el *Event Dispatch Thread*. Con candados habría deadlocks, porque los
eventos bajan del sistema al componente y los cambios suben en sentido contrario.

Romper la regla **no da error**: suele funcionar y falla de vez en cuando. `EdtGuard` lo detecta, porque todo repintado pasa por el
`RepaintManager` (`theGuardCatchesWhoeverTouchesSwingFromOutside`). Vale la pena activarlo en desarrollo.

🎤 *¿Por qué la UI se congela cuando hago una consulta en un `ActionListener`?* Porque el listener corre en el EDT, el mismo hilo que pinta.
Hasta que la consulta vuelve no se atiende nada más. Se arregla moviéndola a otro hilo y volviendo al EDT solo para enseñar el resultado: eso
hace `SwingWorker`.

→ [Concurrencia en Swing][concurrency]

### 4. `SwingWorker`

| Método | Hilo | Para qué |
|---|---|---|
| `doInBackground` | Uno de fondo | El trabajo lento. Sin tocar componentes |
| `publish` → `process` | De fondo → EDT | Resultados parciales, agrupados |
| `setProgress` | De fondo | Avisa a los `PropertyChangeListener`, en el EDT |
| `done` | EDT | Al terminar, bien o mal |

`aWorkerUsesEachThreadForItsJob` lo comprueba con 50 tareas. Tres trampas:

- **Los errores se callan** si nadie llama a `get()` en `done` (`anErrorInTheBackgroundOnlyShowsUpInGet`).
- `cancel(true)` solo interrumpe: el trabajo tiene que hacer caso (`cancellingInterruptsTheLoad`).
- Se usa **una vez**; el segundo `execute()` no hace nada y no avisa (`aWorkerIsUsedOnce`).

Todos los workers comparten un pool de 10 hilos. `javax.swing.Timer` avisa en el EDT; `java.util.Timer`, en el suyo.

→ [`SwingWorker`][worker]

### 5. `JTable`

- **Los índices de la vista no son los del modelo** en cuanto se ordena o filtra. Hay que traducirlos con `convertRowIndexToModel`; si no, borras
  otra fila (`theViewSortsAndFiltersWithoutTouchingTheModel`).
- `getColumnClass` decide el orden: sin él, 10 va antes que 9.
- **Un solo renderer** pinta todas las celdas: se configura y se estampa. Con un millón de filas se pintan unas veinte
  (`aMillionRowsPaintOnlyTheVisibleOnes`). Por eso siempre se ponen todos sus colores: si no, se quedan los de la celda anterior.

→ [Tutorial de tablas][tables]

### 6. Texto

Un campo enseña un `Document`. Un `DocumentFilter` decide qué cambios entran, también al pegar, cosa que un `KeyListener` no ve
(`aDocumentFilterAlsoStopsWhatIsPasted`). `UndoManager` escucha las ediciones del documento (`undoRecordsEditsOfTheDocument`).

### 7. Acciones y teclas

Un `Action` junta texto, icono, atajo, estado y código. El mismo sirve al botón y a F5, y al desactivarlo se desactivan los dos
(`oneActionServesTheButtonAndTheKey`). Las teclas se registran con `InputMap` y `ActionMap`; un `KeyListener` solo oye al componente que tiene el foco.

### 8. Fugas

Un modelo que vive más que su vista la retiene por la lista de listeners (`aLongLivedModelKeepsDeadViewsAlive`). Es la fuga típica de Swing: diálogos
que se abren y cierran sobre un modelo global. Se encuentra con un heap dump, como en [`memory`](../04-jvm-internals/03-memory.md).

### 9. Probar

Lo más rentable es separar: modelo y workers se prueban sin ventana. **AssertJ Swing** maneja ventanas de verdad, pero no publica versiones desde
2020; por eso esta lección usa JUnit y un par de métodos propios.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 10-gui/pom.xml compile exec:java -Dlesson=swing                       # sin ventanas
./mvnw -f 10-gui/pom.xml compile exec:java -Dlesson=swing -Dexec.args=--show    # el visor de tareas
./mvnw -f 10-gui/pom.xml test -Dtest='SwingTest'
./mvnw -f 10-gui/pom.xml test -Pwindows -Dtest='SwingWindowTest'                # abre una ventana unos segundos
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `TaskViewerSwing.java` con `--show`: carga, filtra mientras carga y cancela.
2. `TaskTableModel.java` y `SwingTest.Tables`.
3. `LoadWorker.java` y `SwingTest.Threads`.
4. `EdtGuard.java`.
5. `SkuFilter.java` y `SwingTest.Architecture`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `TaskViewerSwing.java` | El visor completo: acciones, filtro, progreso | `panel` | `SwingWindowTest`, `theWholePanelPaintsWithoutAWindow` |
| `TaskTableModel.java` | Modelo de tabla con avisos precisos | `addAll`, `getColumnClass` | `SwingTest.Tables` |
| `LoadWorker.java` | Carga en segundo plano | `doInBackground`, `process`, `done` | `SwingTest.Threads` |
| `EdtGuard.java` | Detectar accesos desde otro hilo | `addDirtyRegion` | `theGuardCatchesWhoeverTouchesSwingFromOutside` |
| `SkuFilter.java` | Validar lo que se escribe y se pega | `replace` | `aDocumentFilterAlsoStopsWhatIsPasted` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`SwingWorker`][worker] (docs.oracle.com, Java SE 21).
- [Concurrencia en Swing][concurrency] y [tablas][tables] (docs.oracle.com, tutoriales).
- [A Swing Architecture Overview][architecture] (Oracle): por qué modelo y delegate.

**Lecturas**

- [FlatLaf][flatlaf] (FormDev): el aspecto moderno más usado, con temas de IntelliJ.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 15 pruebas (`SwingTest`), más 1 con ventana (`SwingWindowTest`, profile `windows`); 25 ejercicios (6 🎤) y su ⚡ (editor con
  resaltado); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[worker]: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/swing/SwingWorker.html
[concurrency]: https://docs.oracle.com/javase/tutorial/uiswing/concurrency/index.html
[tables]: https://docs.oracle.com/javase/tutorial/uiswing/components/table.html
[architecture]: https://www.oracle.com/java/technologies/a-swing-architecture.html
[flatlaf]: https://www.formdev.com/flatlaf/
