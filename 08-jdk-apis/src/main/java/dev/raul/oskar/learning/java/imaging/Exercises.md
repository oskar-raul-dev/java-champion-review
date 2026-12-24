# Ejercicios: Imágenes con el JDK

<!-- toc -->
## Índice

- [Ejercicios: Imágenes con el JDK](#ejercicios-imágenes-con-el-jdk)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `imaging` · **Guía:** [`docs/lessons/08-jdk-apis/01-imaging.md`](../../../../../../../../../../docs/lessons/08-jdk-apis/01-imaging.md) ·
> **Dónde se resuelven:** `08-jdk-apis/src/main/java/.../imaging/practice/` y sus pruebas en
> `08-jdk-apis/src/test/java/.../imaging/practice/` · **Correr:**
> `./mvnw -f 08-jdk-apis/pom.xml test -Dtest='**/imaging/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[11]`/`[17]`/`[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es
> de la ruta corta: no tiene 🎯. Todo se resuelve con el JDK, sin dependencias ni pantalla.

**Entrevista (🎤):** 01, 07, 11, 16, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cuánta memoria ocupa una foto?** `Memory.bytes(BufferedImage)` según su tipo.
- Casos: 4000 × 3000 en `INT_RGB`, `3BYTE_BGR` y `BYTE_GRAY`. En `NOTAS.md`: por qué un JPEG de 3 MB ocupa 48 MB.

**02 🟢 Escala de grises de dos formas.** Con `ColorConvertOp` y con la luminosidad de `AsciiArt`.
- Casos: compara el mismo rojo, verde y azul en las dos; explica por qué no dan lo mismo.

**03 🟢 Girar.** `Transform.rotate90(BufferedImage)` exacto, sin interpolación.
- Casos: 20 × 10 pasa a 10 × 20; cuatro giros devuelven la original, píxel a píxel.

**04 🟢 Miniaturas.** `Thumbnails.fit(BufferedImage, int maxSide)` conserva la proporción y nunca agranda.
- Casos: apaisada, vertical, y una de 1 × 5000.

**05 🟢 Marca de agua.** Escribe un texto semitransparente en diagonal, del tamaño de la imagen.
- Casos: la original no cambia; las esquinas quedan igual; `dispose` se llama aunque falle.

**06 🟢 ¿Qué formatos sabe leer?** Lista lectores y escritores, con sus tipos MIME y quién los aporta.
- Casos: `ppm` aparece por `PpmReaderSpi` y no se puede escribir; quítalo del registro y vuelve a mirar.

**07 🟢 🎤 ¿PNG o JPEG?** Guarda en los dos una foto sintética (degradados con ruido) y una captura con texto.
- Casos: compara tamaños. En `NOTAS.md`: cuál para cada una, y qué ofrece WebP, que el JDK no trae.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Blur separable.** Un desenfoque gaussiano en dos pasadas, horizontal y vertical.
- Casos: igual que la versión de una pasada, con tolerancia de 1; mide las dos con radio 15 en 2000 × 2000.

**09 🟡 Histograma y contraste.** `Histogram.of(image)` y `Levels.stretch(image)`, que reparte los tonos de 0 a 255.
- Casos: una imagen entre 100 y 150 acaba entre 0 y 255; una de un solo color no divide entre cero.

**10 🟡 Recorrer píxeles rápido.** Mide `getRGB` uno a uno, `getRGB` por bloque y el arreglo del `DataBufferInt`.
- Casos: los tres suman lo mismo. En `NOTAS.md`: qué pierdes al tocar el arreglo (la aceleración de `VolatileImage`).

**11 🟡 🎤 ¿Cómo recibes imágenes de usuarios?** `Uploads.accept(Path)` con límite de bytes y de píxeles, formato por contenido y
reescritura.
- Casos: un texto llamado `.png`; el PNG de 5,000 × 5,000 en 10 KB; reescribir quita los metadatos, como la ubicación.

**12 🟡 Metadatos.** Lee la resolución (DPI) de un PNG y escríbele otra.
- Casos: ida y vuelta con el formato estándar `javax_imageio_1.0`; los píxeles no cambian.

**13 🟡 Orientación de las fotos.** Los móviles guardan el giro en EXIF y `ImageIO` lo ignora. Léelo del segmento APP1.
- Casos: construye tú el JPEG de prueba, con orientación 6; la imagen sale derecha.

**14 🟡 GIF animado.** Escribe un GIF con varios cuadros y su retraso (`ImageWriter.prepareWriteSequence`).
- Casos: al leerlo hay los mismos cuadros; explica por qué los colores cambian.

**15 🟡 Texto que cabe.** `Labels.draw` parte un texto en líneas con `LineBreakMeasurer` y reduce la letra si no cabe.
- Casos: un nombre larguísimo no sale del marco; un emoji: ¿lo dibuja la fuente?

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎤 ¿Por qué falla en el servidor y no en tu máquina?** Provoca los fallos de AWT sin pantalla.
- Casos: qué clases funcionan con `headless=true` y cuáles lanzan `HeadlessException`; ¿qué pasa en un contenedor sin fuentes
  instaladas? En `NOTAS.md`: cómo se arregla.

**17 🟠 Quitar el fondo.** Vuelve transparente el fondo liso de una foto de producto, desde los bordes (*flood fill*).
- Casos: un blanco dentro del producto no se quita; sin recursión, para que 4000 × 3000 no desborde la pila.

**18 🟠 Filtros en paralelo.** Parte la imagen en franjas y aplica una convolución con varios hilos.
- Casos: idéntica a la secuencial, también en las uniones; mide con 1, 2, 4 y 8 hilos.

**19 🟠 Leer solo un trozo.** Con `ImageReadParam`, lee una región y a menor resolución de una imagen de 100 megapíxeles.
- Casos: en una JVM con `-Xmx64m`, donde leerla entera da `OutOfMemoryError`.

**20 🟠 Escribir un formato.** Un `ImageWriterSpi` para PPM, con registro por `ServiceLoader` (`EJ-01`).
- Casos: `ImageIO.write(image, "ppm", file)` y de vuelta; ¿qué responde `canEncodeImage` con transparencia?

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 ¿Son la misma foto?** Un hash perceptual (dHash de 64 bits) que resiste cambios de tamaño y compresión.
- Casos: la misma foto a mitad de tamaño y en JPEG al 30 % queda a 5 bits o menos; una distinta, a más de 20. En `NOTAS.md`: cómo
  buscarías entre un millón.

**22 🔴 Un PNG a mano.** Escribe un PNG sin `ImageIO`: firma, trozos `IHDR`, `IDAT` y `IEND`, CRC32 y `Deflater`.
- Casos: `ImageIO` lo lee igual; prueba los cinco filtros de fila y mide el tamaño.

**23 🔴 Paleta de 16 colores.** Reduce una foto con *median cut* y difusión de Floyd-Steinberg.
- Casos: exactamente 16 colores; compara el error medio con y sin difusión.

**24 🔴 Recorte con contenido.** *Seam carving*: quita las columnas menos importantes en vez de escalar.
- Casos: un objeto central conserva su ancho; programación dinámica, sin recursión.

**25 🔴 Códigos de barras.** Dibuja un Code 128 con el SKU y vuelve a leerlo de la imagen.
- Casos: `CAF-0001` ida y vuelta; con ruido leve; girado 180°.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Pipeline de filtros por línea de comandos.**
- Requisitos: `pipeline entrada.png salida.jpg --scale 800 --blur 3 --sepia --edges --ascii 80`: los filtros se aplican en el orden en
  que se escriben. Con un directorio, procesa todas sus imágenes en paralelo con un límite de memoria.
- Un filtro nuevo se agrega con una clase y sin tocar el resto. Entradas dañadas o demasiado grandes se informan y no detienen las
  demás.
- **Se verifica con:** imágenes sintéticas: el resultado de cada filtro contra valores calculados a mano; `--blur --edges` y
  `--edges --blur` dan distinto; 200 imágenes de 12 megapíxeles con `-Xmx512m`; un archivo que no es imagen entre las buenas.

[↑ Volver al índice](#índice)
