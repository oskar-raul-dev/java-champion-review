# Ejercicios: JavaFX

<!-- toc -->
## Índice

- [Ejercicios: JavaFX](#ejercicios-javafx)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `javafx` · **Guía:** [`docs/lessons/10-gui/03-javafx.md`](../../../../../../../../../../docs/lessons/10-gui/03-javafx.md) ·
> **Dónde se resuelven:** `10-gui/src/main/java/.../javafx/practice/` y sus pruebas en
> `10-gui/src/test/java/.../javafx/practice/` · **Correr:**
> `./mvnw -f 10-gui/pom.xml test -Dtest='**/javafx/practice/*Test'` (con `-Pwindows`, las que abren ventanas)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[11]`/`[17]`/`[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es
> de la ruta corta: no tiene 🎯. Lo que abra una ventana lleva `@Tag("window")`; la lógica se prueba sin ella.

**Entrevista (🎤):** 01, 06, 10, 15, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué pasó con JavaFX en Java 11?** Corre `TaskViewerFx` directamente con un JDK sin JavaFX y con otro que lo trae.
- En `NOTAS.md`: el error, por qué `Main` lo evita y las dos formas de usar JavaFX hoy.

**02 🟢 Propiedades.** Un `CartLine` con `quantity`, `price` y `total` enlazado.
- Casos: cambiar la cantidad cambia el total; asignar el total lanza una excepción.

**03 🟢 Convertidor.** Dos campos, pesos y dólares, que se actualizan entre sí.
- Casos: sin bucle infinito; un texto inválido no borra el otro campo.

**04 🟢 Una ventana en FXML.** Un formulario de producto con su controlador.
- Casos: el controlador recibe un servicio por constructor; en `NOTAS.md`: qué falla si escribes mal un `fx:id`.

**05 🟢 Estilos.** Un tema oscuro para `taskviewer.css` que se cambia con un botón.
- Casos: los colores están en variables (`-fx-base` y propias); ningún color en Java.

**06 🟢 🎤 ¿`InvalidationListener` o `ChangeListener`?** Cuenta los cálculos de un binding caro con cada uno.
- Casos: 100 cambios sin leer. En `NOTAS.md`: qué significa que un binding sea perezoso.

**07 🟢 Animar.** Un aviso que aparece, espera dos segundos y se va, con `SequentialTransition`.
- Casos: tres avisos seguidos hacen cola; con la duración reducida, la prueba no espera.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Celdas propias.** Una columna con `StockBadge` y un botón para reponer.
- Casos: al desplazarse, ninguna fila enseña datos de otra: es el error de no limpiar la celda.

**09 🟡 Editar la tabla.** Minutos editables con validación.
- Casos: `Escape` cancela; un valor inválido no llega al modelo.

**10 🟡 🎤 ¿Por qué deja de actualizarse mi etiqueta?** Reproduce `aBindingNobodyKeepsDisappears` en una ventana.
- Casos: falla después de un GC. En `NOTAS.md`: dos formas de arreglarlo.

**11 🟡 Carga que se repite.** Un `ScheduledService` que actualiza el stock cada 5 segundos.
- Casos: si falla, espera más antes de volver; al cerrar la ventana se detiene.

**12 🟡 Validar formularios.** Un `Validator` que une los errores de varios campos en una sola propiedad.
- Casos: "Guardar" está enlazado a que no haya errores; sin arrancar JavaFX en la prueba.

**13 🟡 Lista que vigila a sus elementos.** Un total del carrito que cambia al cambiar una cantidad.
- Casos: sin `extractor` no se entera; quitar una línea deja de observarla.

**14 🟡 Idiomas.** El visor en español e inglés, con cambio en marcha.
- Casos: `ResourceBundle` en el FXML (`%clave`) y textos enlazados al idioma actual (lección `xmltext`).

**15 🟡 🎤 ¿En qué hilo corre esto?** Imprime el hilo de `init`, `start`, `stop`, un `onAction`, `call` y `succeeded`.
- Casos: una tabla en `NOTAS.md`; ¿qué pasa si `init` crea un `Stage`?

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Control con *skin*.** Un `Rating` de estrellas con `Control`, `SkinBase` y propiedades que se cambian desde CSS.
- Casos: teclado y ratón; `-fx-star-size` en el CSS; dos aspectos para el mismo control.

**17 🟠 🎤 ¿Swing y JavaFX en la misma ventana?** Mete el `TaskViewerSwing` en JavaFX con `SwingNode`, y una gráfica de JavaFX en Swing con
`JFXPanel`.
- Casos: cada uno en su hilo. En `NOTAS.md`: el deadlock de esperar a un hilo desde el otro.

**18 🟠 Navegación.** Un `Router` con historial entre tres pantallas, cada una con su ViewModel.
- Casos: volver conserva el filtro; salir de una pantalla cancela su carga; se prueba sin ventana.

**19 🟠 `Canvas` o nodos.** El mismo mapa de calor de 200 × 200 con rectángulos y con `Canvas`.
- Casos: memoria y tiempo por cuadro de cada uno; qué pierdes con `Canvas` (eventos y CSS por celda).

**20 🟠 Distribuir.** Un runtime con `jlink` y un instalador con `jpackage` del visor.
- Casos: arranca sin JDK instalado; compara tamaños; ¿qué módulos de JavaFX hacen falta?

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 MVC, MVP o MVVM.** El visor con las tres arquitecturas y las mismas pruebas de lógica.
- Casos: cuántas líneas tocan JavaFX en cada una. En `NOTAS.md`: cuál encaja con AWT, Swing y JavaFX, y por qué.

**22 🔴 Deshacer en todo.** Un `UndoStack` que registra cambios de propiedades y listas observables.
- Casos: un cambio enlazado no cuenta doble; agrupar cambios; deshacer no se registra a sí mismo.

**23 🔴 Editor de nodos.** Cajas conectadas con curvas, zoom y selección múltiple.
- Casos: las curvas están enlazadas a las cajas, sin código que las mueva; 500 nodos fluidos.

**24 🔴 Gráfica rápida.** Una serie en vivo con 100,000 puntos en `Canvas`, donde `LineChart` se atasca.
- Casos: reduce los puntos sin perder picos; mide los dos con `AnimationTimer`.

**25 🔴 WebView y Java.** Un mapa o gráfica en HTML que llama a Java y recibe datos.
- Casos: ida y vuelta de un objeto; el puente se pierde si nadie lo referencia; solo se cargan páginas propias.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Mini VisualVM.**
- Requisitos: lista las JVM de la máquina, se conecta a una con la Attach API y JMX, y grafica en vivo heap por zonas, hilos por estado,
  CPU y pausas de GC. Botones para pedir un GC, un volcado de hilos y uno de heap.
- MVVM: el muestreo va en un `ScheduledService` y la interfaz no se bloquea aunque la JVM remota no responda. Si se cae, lo dice y
  deja elegir otra.
- **Se verifica con:** las apps víctima de `22-cli-labs`: `HeapLeak` sube sin bajar, `Deadlock` se detecta y se señala; la JVM observada
  se detiene de golpe; dos horas de datos simulados sin que crezca la memoria; el ViewModel probado sin ventana con un origen falso.

[↑ Volver al índice](#índice)
