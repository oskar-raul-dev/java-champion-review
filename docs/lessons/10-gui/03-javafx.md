# 03 · `javafx` — La GUI moderna fuera del JDK

<!-- toc -->
## Índice

- [03 · `javafx` — La GUI moderna fuera del JDK](#03--javafx--la-gui-moderna-fuera-del-jdk)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Dentro y fuera del JDK](#1-dentro-y-fuera-del-jdk)
    - [2. Ciclo de vida e hilos](#2-ciclo-de-vida-e-hilos)
    - [3. Propiedades y enlaces](#3-propiedades-y-enlaces)
    - [4. Referencias débiles: las dos caras](#4-referencias-débiles-las-dos-caras)
    - [5. Colecciones observables](#5-colecciones-observables)
    - [6. MVVM](#6-mvvm)
    - [7. FXML y CSS](#7-fxml-y-css)
    - [8. Trabajo en segundo plano](#8-trabajo-en-segundo-plano)
    - [9. Celdas y gráficos](#9-celdas-y-gráficos)
    - [10. Panorama](#10-panorama)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `10-gui` · **Paquete:** `dev.raul.oskar.learning.java.javafx` · **Lección:** 49 de 79
**Enlaces:** [temario](../../Temario.md#10--javafx--la-gui-moderna-fuera-del-jdk) · [ejercicios](../../../10-gui/src/main/java/dev/raul/oskar/learning/java/javafx/Exercises.md) · [código](../../../10-gui/src/main/java/dev/raul/oskar/learning/java/javafx/) · [pruebas](../../../10-gui/src/test/java/dev/raul/oskar/learning/java/javafx/JavafxTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo se usa JavaFX ahora que no viene en el JDK, y su idea central: la pantalla no se actualiza, se **enlaza** a propiedades. Con eso, casi
toda la interfaz se prueba sin abrir una ventana.

[↑ Volver al índice](#índice)

## Teoría

### 1. Dentro y fuera del JDK

JavaFX empezó como un lenguaje propio (JavaFX Script), pasó a ser una librería Java en 2011, vino con el JDK 8 de Oracle y **salió en 11**. Hoy es
OpenJFX, con versiones que siguen a las de Java. Hay dos formas de tenerlo:

- **Dependencias `org.openjfx`**, como en el `pom.xml` de la sección. Cada una trae un JAR con código nativo para tu sistema.
- **Un JDK que lo incluye**, como los builds `fx` de Zulu. Entonces ganan las clases del JDK: `Main` imprime de dónde vienen.

El error famoso, medido con Zulu 21.0.12 sin JavaFX:

```text
$ java -cp … dev.raul.oskar.learning.java.javafx.TaskViewerFx
Error: JavaFX runtime components are missing, and are required to run this application
```

Los componentes **no** faltan: están en el classpath. Java lo comprueba cuando la clase principal extiende `Application` y exige que JavaFX esté como
módulo. Con una clase principal normal (`Main`) que llama a `Application.launch`, funciona, con un aviso de "Unsupported JavaFX
configuration". Lo correcto en producción es el *module path*.

→ [OpenJFX: primeros pasos][start]

### 2. Ciclo de vida e hilos

`LifecycleWindowTest` lo registra:

| Método | Hilo |
|---|---|
| `init` | `JavaFX-Launcher`: aquí no se crea ninguna ventana |
| `start`, `stop`, eventos | `JavaFX Application Thread` |

🎤 *¿Qué cambia respecto a Swing?* Los dos usan un solo hilo, cada uno el suyo. Swing no comprueba nada; JavaFX lanza `IllegalStateException` si
tocas un nodo **visible** desde otro hilo (`touchingAVisibleNodeFromAnotherThreadFails`). Antes de mostrarlo sí se puede. Al mezclarlos con `SwingNode` o
`JFXPanel`, cada parte se toca desde su hilo, y esperar a uno desde el otro es un deadlock.

→ [`Application`][application]

### 3. Propiedades y enlaces

Una propiedad es un valor que avisa. Un **binding** es un valor calculado a partir de otros, que se mantiene al día solo.

- **Son perezosos**: cambiar el origen solo marca el resultado como viejo, y se calcula al leerlo (`aBindingIsLazy`).
- `InvalidationListener` se entera de "ya no vale", una vez hasta que alguien lee. `ChangeListener` recibe el valor nuevo, y eso obliga a calcular
  siempre (`anInvalidationListenerIsToldOnceUntilSomeoneReads`, `aChangeListenerMakesItEager`).
- Una propiedad enlazada no se puede asignar; una con enlace bidireccional, sí (`aBoundPropertyCannotBeSet`).
- **No son atómicos.** Al cambiar la lista, `Main` imprime un resumen intermedio, `0 de 100 tareas · 3353 min`, antes del bueno. En la pantalla no se ve,
  porque se pinta una vez por cuadro; un listener sí lo ve.

→ [`Property`][property]

### 4. Referencias débiles: las dos caras

- Un binding observa su origen con una referencia **débil**. Si nadie guarda el binding, el GC se lo lleva y el listener deja de sonar sin ningún
  error (`aBindingNobodyKeepsDisappears`). Es el "a veces deja de actualizarse".
- Un listener normal es una referencia **fuerte**: puesto sobre algo global, retiene la vista. `WeakChangeListener` lo evita
  (`aNormalListenerLeaksAndAWeakOneDoesNot`).

### 5. Colecciones observables

- Un aviso agrupa varios cambios, y se recorren con `next()` (`changesArriveInGroups`).
- `FilteredList` y `SortedList` son **vistas** de la original: `TaskViewerModel` encadena las tres.
- Una lista no se entera de lo que cambia **dentro** de sus elementos si no se le da un *extractor* (`aListOnlyNoticesItsElementsWithAnExtractor`).

### 6. MVVM

| Pieza | En la lección | Conoce JavaFX |
|---|---|---|
| Modelo | `ShopTask`, `TaskSource` | No |
| ViewModel | `TaskViewerModel`: filtro, lista visible, resumen | Solo propiedades y colecciones |
| Vista | `taskviewer.fxml`, `taskviewer.css` y `TaskViewerController` | Sí |

El controlador casi solo enlaza. Por eso `theWholeScreenIsTestedWithoutAScreen` prueba filtro, orden y totales sin arrancar JavaFX. En AWT y Swing, sin
enlaces, encaja mejor MVP: un presentador que le dice a la vista qué enseñar.

### 7. FXML y CSS

**FXML** describe la vista. `FXMLLoader` crea los nodos, rellena los campos `@FXML` por reflexión y llama a `initialize`: en el constructor todavía son
`null`. `setControllerFactory` es el sitio para pasarle dependencias. Scene Builder lo edita de forma visual.

El **CSS** se parece al de la web, con prefijo `-fx-`. Una **pseudoclase** propia lleva un estado de Java al estilo: `StockBadge` activa `:low` y el
color lo decide la hoja (`theStyleFollowsAPseudoClass`).

→ [Referencia de CSS][css]

### 8. Trabajo en segundo plano

`Task` es el `SwingWorker` de JavaFX: progreso, mensaje y estado son propiedades que se enlazan a la barra y a la etiqueta. Un fallo queda en
`exception` y no se imprime (`aTaskReportsCancellationAndFailureAsState`). `Service` repite una tarea y `ScheduledService` la repite cada cierto tiempo.

→ [`Task`][task]

### 9. Celdas y gráficos

`ListView` y `TableView` **reutilizan** las celdas: con un millón de filas se crean menos de cien (`aMillionRowsNeedFewCells`). En `updateItem` hay que limpiar las
vacías, o quedan textos de otra fila.

El *scene graph* guarda cada nodo, con sus eventos y estilos; `Canvas` son solo píxeles. Para decenas de miles de elementos, `Canvas`.

### 10. Panorama

- **Distribuir**: `jlink` con los módulos de JavaFX y `jpackage`, como en el tutorial [`02-clibuild`](../../../tutorials/02-clibuild/README.md).
- **Probar**: TestFX maneja ventanas de verdad; su última versión es de 2024. Aquí basta con `Platform.startup` y JUnit.
- **Alternativas**: Compose Multiplatform (Kotlin), SWT (Eclipse) y Swing con FlatLaf. Gluon lleva JavaFX al móvil con GraalVM.
- **Accesibilidad**: `accessibleText` y `accessibleRole` en cada nodo; en Swing, `AccessibleContext`.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 10-gui/pom.xml compile exec:java -Dlesson=javafx                       # sin ventanas
./mvnw -f 10-gui/pom.xml compile exec:java -Dlesson=javafx -Dexec.args=--show    # el visor de tareas
./mvnw -f 10-gui/pom.xml test -Dtest='JavafxTest'
./mvnw -f 10-gui/pom.xml test -Pwindows -Dtest='JavafxWindowTest,LifecycleWindowTest'   # abre ventanas unos segundos
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `TaskViewerModel.java` y `JavafxTest.ViewModel`: la pantalla sin pantalla.
2. `JavafxTest.PropertiesAndBindings`.
3. `taskviewer.fxml`, `TaskViewerController.java` y `TaskViewerFx.java`; ábrelo con `--show`.
4. `LoadTask.java`, comparado con el `LoadWorker` de `swing`.
5. `StockBadge.java` y `taskviewer.css`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `TaskViewerModel.java` | ViewModel con listas y enlaces | `filterProperty`, `visible`, `summary` | `JavafxTest.ViewModel` |
| `TaskViewerController.java`, `taskviewer.fxml` | La vista y sus enlaces | `initialize`, `load`, `cancel` | `theViewerLoadsFiltersAndReports` |
| `TaskViewerFx.java` | `Application`, FXML con inyección y CSS | `start`, `scene` | `JavafxWindowTest` |
| `LoadTask.java` | Trabajo en segundo plano | `call`, `cancelled`, `failed` | `aTaskReportsCancellationAndFailureAsState` |
| `StockBadge.java`, `taskviewer.css` | Control propio con pseudoclase | `stockProperty` | `theStyleFollowsAPseudoClass` |
| `Main.java` | Recorrido, y arranque sin módulos | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [OpenJFX: primeros pasos][start] (openjfx.io): Maven, Gradle, módulos e IDE.
- [`Application`][application], [`Property`][property] y [`Task`][task] (openjfx.io, JavaFX 21).
- [Referencia de CSS de JavaFX][css] (openjfx.io, JavaFX 21).

**Lecturas**

- [Scene Builder][builder] (Gluon): el editor visual de FXML.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas (`JavafxTest`), más 6 con ventanas (`JavafxWindowTest` y `LifecycleWindowTest`, profile `windows`); 25 ejercicios (6 🎤) y
  su ⚡ (mini VisualVM); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[start]: https://openjfx.io/openjfx-docs/
[application]: https://openjfx.io/javadoc/21/javafx.graphics/javafx/application/Application.html
[property]: https://openjfx.io/javadoc/21/javafx.base/javafx/beans/property/Property.html
[task]: https://openjfx.io/javadoc/21/javafx.graphics/javafx/concurrent/Task.html
[css]: https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/doc-files/cssref.html
[builder]: https://gluonhq.com/products/scene-builder/
