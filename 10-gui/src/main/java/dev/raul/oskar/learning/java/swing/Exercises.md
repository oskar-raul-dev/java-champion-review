# Ejercicios: Swing por dentro

<!-- toc -->
## Índice

- [Ejercicios: Swing por dentro](#ejercicios-swing-por-dentro)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `swing` · **Guía:** [`docs/lessons/10-gui/02-swing.md`](../../../../../../../../../../docs/lessons/10-gui/02-swing.md) ·
> **Dónde se resuelven:** `10-gui/src/main/java/.../swing/practice/` y sus pruebas en
> `10-gui/src/test/java/.../swing/practice/` · **Correr:**
> `./mvnw -f 10-gui/pom.xml test -Dtest='**/swing/practice/*Test'` (con `-Pwindows`, las que abren ventanas)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[11]`/`[17]`/`[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es
> de la ruta corta: no tiene 🎯. Lo que abra una ventana lleva `@Tag("window")`; la lógica se prueba sin ella.

**Entrevista (🎤):** 01, 06, 09, 13, 17, 22.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué se congela la interfaz al consultar la base en un `ActionListener`?** Demuéstralo y arréglalo con `SwingWorker`.
- Casos: mide cuánto tarda en contestar el EDT en los dos. En `NOTAS.md`: la explicación en cuatro frases.

**02 🟢 Contador.** Un botón que suma, con el número en un modelo propio y dos etiquetas que lo enseñan.
- Casos: las dos cambian juntas; la prueba usa `doClick()` y no abre ventanas.

**03 🟢 Una acción, tres sitios.** El mismo `Action` en un botón, un menú y `Ctrl+S`.
- Casos: desactivarlo los desactiva todos; el atajo sale en el menú.

**04 🟢 Lista de productos.** Un `ListModel` propio y un renderer con nombre y precio.
- Casos: agregar avisa con el intervalo exacto; el renderer no crea componentes nuevos por celda.

**05 🟢 Dos relojes.** Un reloj con `javax.swing.Timer` y otro con `java.util.Timer`.
- Casos: `EdtGuard` solo acusa a uno.

**06 🟢 🎤 ¿Qué es el EDT?** `Edt.run(Runnable)` ejecuta ya si está en el EDT y, si no, lo manda.
- Casos: desde los dos hilos; ¿por qué `invokeAndWait` desde el EDT lanza un error?

**07 🟢 Campo de importe.** Un `JFormattedTextField` para dinero en español.
- Casos: `1,234.50` en `es-MX`; con un texto inválido, vuelve al último valor bueno.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Editar en la tabla.** Haz editable la columna de minutos en `TaskTableModel`.
- Casos: valida de 1 a 480; con la tabla ordenada y filtrada se edita la fila correcta.

**09 🟡 🎤 ¿Por qué borro la fila equivocada?** Un "eliminar" que usa `getSelectedRow` directamente en el modelo.
- Casos: provoca el fallo con la tabla ordenada; arréglalo, también con varias filas seleccionadas.

**10 🟡 Buscar mientras se escribe.** Espera 300 ms sin teclas antes de filtrar.
- Casos: diez letras seguidas filtran una sola vez; con un reloj controlado por la prueba.

**11 🟡 Validación visible.** Un `JLayer` `[7]` que pinta un borde rojo y un mensaje sobre cualquier componente inválido.
- Casos: el componente no sabe que está decorado; se pinta en una imagen y se comprueba el color.

**12 🟡 Árbol de categorías.** Un `TreeModel` sobre categorías y productos que carga cada rama al abrirla.
- Casos: abrir una rama la pide una vez; expandir no bloquea el EDT.

**13 🟡 🎤 ¿Cómo pierde memoria una app Swing?** Encuentra la vista retenida por un modelo compartido con un heap dump.
- Casos: el fallo de `aLongLivedModelKeepsDeadViewsAlive` en 100 aperturas de un diálogo. En `NOTAS.md`: la cadena de referencias
  (lección `memory`).

**14 🟡 Un formulario con `GroupLayout`.** Etiquetas alineadas con sus campos por la línea base.
- Casos: compara el mismo formulario con `GridBagLayout`; cambia el tamaño de letra y nada se corta.

**15 🟡 Progreso con cancelación.** Un diálogo modal que enseña el progreso de cualquier `SwingWorker`.
- Casos: solo aparece si tarda más de 500 ms; cancelar interrumpe; un error se enseña.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Tabla de un millón de filas.** Un modelo que pide las filas por páginas en segundo plano y guarda las últimas.
- Casos: desplazarse rápido no pide las páginas que ya no se ven; mientras llega, la celda dice "…".

**17 🟠 🎤 ¿`SwingWorker` o hilos virtuales?** Haz las 200 cargas de imagen de una galería con los dos.
- Casos: `SwingWorker` usa como mucho 10 hilos: mídelo. En `NOTAS.md`: qué pierdes al dejar `SwingWorker`.

**18 🟠 Componente propio.** Un `RangeSlider` de dos tiradores con su modelo, su `ComponentUI` y accesibilidad.
- Casos: el teclado también lo mueve; los tiradores no se cruzan; `AccessibleContext` da su valor.

**19 🟠 Tema claro y oscuro.** Cambia los colores de Nimbus con `UIDefaults` en marcha.
- Casos: sin reiniciar; los componentes ya creados también cambian; compáralo con FlatLaf.

**20 🟠 Deshacer con sentido.** Un `UndoManager` que junta las letras de una palabra en un solo paso.
- Casos: escribir `café molido` se deshace en dos; pegar es un paso aparte.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 Docking.** Paneles que se arrastran a los lados, se agrupan en pestañas y se separan en ventanas.
- Casos: la disposición se guarda y se recupera; la lógica se prueba sin ventana.

**22 🔴 🎤 ¿Cómo está hecho Swing?** Escribe un `JToggle` completo: modelo, UI delegate y vista.
- Casos: dos vistas de un modelo; cambiar el UI no pierde el estado. En `NOTAS.md`: por qué Swing junta vista y controlador
  en el delegate.

**23 🔴 Gráfica en vivo.** Una línea con 100,000 puntos que entran a 1,000 por segundo.
- Casos: agrupa puntos por columna de píxeles sin perder máximos; el EDT nunca pasa de 16 ms por cuadro.

**24 🔴 Probar la interfaz.** Un mini AssertJ Swing: `find(panel).button("Cargar").click()` y `table().requireRowCount(3)`.
- Casos: todo corre en el EDT aunque la prueba no lo sepa; si no encuentra el componente, el error lista los que hay.

**25 🔴 De MVC a MVP.** Reescribe `TaskViewerSwing` con un presentador sin una sola clase de Swing.
- Casos: el presentador se prueba con una vista falsa; la misma lógica sirve para `TaskViewerAwt`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Editor de texto con resaltado de sintaxis.**
- Requisitos: abre y guarda archivos Java, colorea palabras clave, textos y comentarios mientras escribes, numera las líneas y busca. Deshacer
  y rehacer no incluyen los cambios de color. Un botón compila en segundo plano con `javax.tools` y subraya los errores en su línea.
- Archivos de 20,000 líneas sin retraso al escribir: solo se vuelve a colorear lo que cambió.
- **Se verifica con:** el analizador probado sin interfaz (comentario sin cerrar, comillas dentro de comentario, bloque de texto);
  escribir en un archivo de 20,000 líneas ocupa el EDT menos de 16 ms por tecla; compilar no lo bloquea y cancelar funciona; `EdtGuard`
  no encuentra ninguna violación.

[↑ Volver al índice](#índice)
