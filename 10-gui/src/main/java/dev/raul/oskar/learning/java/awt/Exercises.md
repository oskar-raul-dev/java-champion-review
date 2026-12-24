# Ejercicios: AWT, el toolkit nativo

<!-- toc -->
## Índice

- [Ejercicios: AWT, el toolkit nativo](#ejercicios-awt-el-toolkit-nativo)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `awt` · **Guía:** [`docs/lessons/10-gui/01-awt.md`](../../../../../../../../../../docs/lessons/10-gui/01-awt.md) ·
> **Dónde se resuelven:** `10-gui/src/main/java/.../awt/practice/` y sus pruebas en
> `10-gui/src/test/java/.../awt/practice/` · **Correr:**
> `./mvnw -f 10-gui/pom.xml test -Dtest='**/awt/practice/*Test'` (con `-Pwindows`, las que abren ventanas)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[11]`/`[17]`/`[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es
> de la ruta corta: no tiene 🎯. Lo que abra una ventana lleva `@Tag("window")`; la lógica se prueba sin ella.

**Entrevista (🎤):** 01, 05, 09, 16, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué diferencia hay entre AWT y Swing?** Abre el mismo botón con los dos y compáralos.
- Casos: cuál tiene un componente del sistema detrás. En `NOTAS.md`: componentes pesados y ligeros, con un ejemplo de cada uno.

**02 🟢 Cuatro layouts.** La misma ventana de cinco botones con `FlowLayout`, `BorderLayout`, `GridLayout` y `CardLayout`.
- Casos: sin ventana, comprueba posiciones con `doLayout` a 300 y a 600 de ancho.

**03 🟢 Preguntar antes de cerrar.** `ExitGuard` pide confirmación si hay cambios sin guardar.
- Casos: la decisión está en una interfaz, así que se prueba sin ventana; sin cambios, cierra directamente.

**04 🟢 Dibujar un reloj.** Un componente que pinta la hora con `Graphics2D` y se actualiza cada segundo.
- Casos: a las 3:00, pintado en una imagen, hay píxeles de la manecilla a la derecha del centro y no a la izquierda.

**05 🟢 🎤 ¿`paint`, `repaint` o `update`?** Cuenta cuántas veces se llama a `paint` tras 100 `repaint()` seguidos.
- Casos: con `@Tag("window")`. En `NOTAS.md`: quién llama a cada uno y por qué son muchas menos de 100.

**06 🟢 Adapters y lambdas.** Escribe un `Clicks.onDoubleClick(Component, Runnable)`.
- Casos: un clic no lo activa, dos sí; ¿por qué `MouseListener` no se puede escribir como lambda?

**07 🟢 Copiar varios formatos.** Un `Transferable` que ofrece un producto como texto y como CSV.
- Casos: con un `Clipboard` propio; un formato que no está da `UnsupportedFlavorException`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Un layout con etiquetas.** `FormLayout`: una columna de etiquetas alineada a la derecha y otra de campos que se estira.
- Casos: la primera mide lo que la etiqueta más ancha; un componente invisible no ocupa sitio.

**09 🟡 🎤 ¿Por qué se congela la ventana?** Provócalo con una carga en un `ActionListener` y mídelo con `SlowEvents`.
- Casos: antes, un evento de más de un segundo; después de moverlo a otro hilo, ninguno pasa de 50 ms.

**10 🟡 Parpadeo.** Anima un cuadro sobre un fondo con `paint` directo y con una imagen intermedia.
- Casos: cuenta los cuadros a medio pintar. En `NOTAS.md`: qué es el doble buffer.

**11 🟡 Atajos globales.** Un `KeyEventDispatcher` que atiende `Ctrl+K` esté donde esté el foco.
- Casos: consume el evento; no se dispara al escribir `k` en un campo.

**12 🟡 Arrastrar archivos.** Una zona que acepta archivos soltados (`DropTarget`) y rechaza lo demás.
- Casos: la lógica de aceptar se prueba con un `Transferable` falso; un directorio se rechaza.

**13 🟡 Recibo con encabezado.** Amplía `Receipt` con título, número de página y total al final.
- Casos: "Página 2 de 3" en cada hoja; el total no queda solo en la última. Píntalo en imágenes.

**14 🟡 Zoom y desplazamiento.** Un visor de imágenes con `AffineTransform`: la rueda acerca hacia el puntero.
- Casos: el punto bajo el puntero no se mueve al acercar; las coordenadas de pantalla e imagen se convierten en los dos sentidos.

**15 🟡 Escritorio.** `Notifier` avisa por `SystemTray` si existe, y si no, por consola.
- Casos: sin pantalla no falla; `Taskbar` `[9]` enseña un progreso donde se puede.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎤 ¿Qué pasa al hacer clic?** Traza el camino de un evento desde la cola hasta tu listener.
- Casos: una `EventQueue` propia que apunta cada paso; un `AWTEventListener` que lo ve antes. En `NOTAS.md`: el dibujo del
  recorrido.

**17 🟠 `GridBagLayout` sin sufrir.** Un constructor fluido de `GridBagConstraints` y un formulario de pago con él.
- Casos: columnas que se estiran en proporción 1 a 2; compáralo con el código sin el constructor.

**18 🟠 Autómata de la vida.** El juego de Conway con render activo y `ActiveCanvas`.
- Casos: las reglas se prueban aparte (bloque, parpadeador, planeador); la simulación no depende de los FPS.

**19 🟠 Selector de región.** Una ventana transparente a pantalla completa para elegir un trozo y capturarlo con `Robot`.
- Casos: el rectángulo se normaliza al arrastrar hacia arriba a la izquierda; con pantalla HiDPI, la imagen mide el doble. ¿Qué
  permiso pide macOS?

**20 🟠 Prueba con un robot.** `UiRobot` escribe y hace clic de verdad en `TaskViewerAwt`.
- Casos: espera a que la condición se cumpla, sin `sleep` fijos; falla con una captura de la pantalla.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Por qué todos los toolkits usan un solo hilo?** Escribe uno mínimo con candados y encuentra su deadlock.
- Casos: los eventos bajan del sistema al componente y los cambios suben al revés. En `NOTAS.md`: relaciónalo con el orden de
  candados (lección `locks`) y con lo que intentó AWT al principio.

**22 🔴 Un toolkit propio.** Botón, etiqueta y columna sobre un solo `Canvas`: medida, posición, foco y eventos.
- Casos: el clic llega al hijo correcto; `Tab` recorre los botones; solo se repinta la zona sucia. Es la idea de Swing.

**23 🔴 Editor de diagramas.** Cajas que se arrastran y flechas que las siguen, con deshacer.
- Casos: la selección usa `Shape.contains`; mil cajas a 60 cuadros por segundo.

**24 🔴 Imprimir un informe largo.** Una tabla de 500 filas en varias hojas, con encabezado repetido.
- Casos: ninguna fila se corta; `print` da lo mismo si le piden dos veces la misma página; guarda cada hoja como imagen.

**25 🔴 Medir el retraso.** Cuánto pasa desde un clic de `Robot` hasta que el píxel cambia.
- Casos: mediana y p99 de 200 clics con pintado pasivo y con `BufferStrategy`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Simulación de partículas con render activo.**
- Requisitos: una ventana con miles de partículas que rebotan y se atraen hacia el puntero, pintadas con `BufferStrategy`. El bucle
  separa simulación y pintado: la física avanza a pasos fijos aunque los FPS bajen.
- En pantalla: FPS, milisegundos de simulación y de pintado, y número de partículas. Las teclas agregan, quitan y pausan.
- **Se verifica con:** pruebas sin ventana de la física (la energía se conserva sin rozamiento; el mismo resultado a 30 y a 144 FPS;
  semilla fija) y del bucle con un reloj falso, incluido un parón de dos segundos. En `NOTAS.md`: cuántas partículas aguanta a 60
  FPS, y dónde se va el tiempo.

[↑ Volver al índice](#índice)
