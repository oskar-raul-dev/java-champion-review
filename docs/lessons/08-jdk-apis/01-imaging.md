# 01 · `imaging` — Imágenes con el JDK

<!-- toc -->
## Índice

- [01 · `imaging` — Imágenes con el JDK](#01--imaging--imágenes-con-el-jdk)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Píxeles y su significado](#1-píxeles-y-su-significado)
    - [2. Filtros](#2-filtros)
    - [3. Dibujar con Java2D](#3-dibujar-con-java2d)
    - [4. Sin pantalla](#4-sin-pantalla)
    - [5. `ImageIO`](#5-imageio)
    - [6. Un formato nuevo por SPI](#6-un-formato-nuevo-por-spi)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `08-jdk-apis` · **Paquete:** `dev.raul.oskar.learning.java.imaging` · **Lección:** 40 de 79
**Enlaces:** [temario](../../Temario.md#08--imaging--imágenes-con-el-jdk) · [ejercicios](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/imaging/Exercises.md) · [código](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/imaging/) · [pruebas](../../../08-jdk-apis/src/test/java/dev/raul/oskar/learning/java/imaging/ImagingTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Crear, filtrar, leer y guardar imágenes sin librerías ni pantalla: qué hay dentro de un `BufferedImage`, cómo funciona un filtro y
qué comprobar antes de abrir la imagen que subió un usuario.

[↑ Volver al índice](#índice)

## Teoría

### 1. Píxeles y su significado

Un `BufferedImage` une dos piezas: un **`Raster`**, que son los números, y un **`ColorModel`**, que dice qué color representan. El
`SampleModel` dice cómo están colocados (`anImageIsNumbersPlusTheirMeaning`).

| Tipo | Bytes por píxel | Uso |
|---|---|---|
| `TYPE_INT_ARGB` | 4 | Con transparencia; el más cómodo para trabajar |
| `TYPE_INT_RGB` | 4 | Opaca |
| `TYPE_3BYTE_BGR` | 3 | Lo que suele devolver `ImageIO` con un JPEG |
| `TYPE_BYTE_GRAY` | 1 | Grises |
| `TYPE_BYTE_INDEXED` | 1 | Paleta de 256 colores, como GIF |

- El tipo decide qué colores caben: lo que no, se cambia por el más parecido, sin aviso (`theTypeDecidesWhichColorsFit`).
- `getSubimage` es una **vista**: escribir en ella cambia la original (`aSubimageSharesThePixels`).
- En memoria no hay compresión: 4000 × 3000 en ARGB son 48 MB, pese lo que pese el archivo.

→ [`BufferedImage`][buffered]

### 2. Filtros

| Operación | Cada píxel nuevo depende de… | En `Filters` |
|---|---|---|
| `ConvolveOp` | Sus vecinos, con pesos | `blur`, `sharpen`, `edges` |
| `RescaleOp` | Sí mismo: multiplicar y sumar | `brighten` |
| `LookupOp` | Sí mismo: una tabla | `invert` |
| `AffineTransformOp` | Otra posición | `scale` |
| A mano, con `getRGB` por bloque | Lo que quieras | `sepia` |

En una convolución, la **suma de los pesos** lo explica casi todo: si es 1, el brillo se conserva; si es 0, solo queda lo que cambia, que
son los bordes (`edgesOnlyRemainWhereSomethingChanges`).

Trampas:

- `ConvolveOp` deja por defecto un marco negro, porque al borde le faltan vecinos (`theDefaultConvolutionPaintsABlackFrame`).
- Origen y destino no pueden ser la misma imagen, y las de paleta casi no se admiten (`someFormatsAreNotSupportedByEveryOperation`).
- Un canal va de 0 a 255. Las operaciones del JDK recortan, y lo recortado **no vuelve** (`brighteningLosesWhatGoesOver`). Si lo haces a
  mano y olvidas el tope, 300 se convierte en 44 (`sepiaIsWarmAndClamped`).

→ [`ConvolveOp`][convolve]

### 3. Dibujar con Java2D

`createGraphics()` da un `Graphics2D` que pinta sobre la imagen (`ProductCard.draw`):

- **Antialiasing** se pide con `RenderingHints`; sin él, las curvas salen en escalera (`antialiasingLeavesHalfCoveredPixels`).
- **Composición**: `AlphaComposite` decide cómo se mezcla lo nuevo con lo que había.
- La `y` de `drawString` es la **línea base** del texto, no su esquina. El ancho se mide con `FontMetrics`, porque depende de la fuente
  instalada en cada máquina.
- `dispose()` en un `finally`: detrás hay recursos nativos.

→ [Tutorial de Java 2D][java2d]

### 4. Sin pantalla

Con `-Djava.awt.headless=true` todo lo anterior funciona; una ventana lanza `HeadlessException`
(`drawingNeedsNoScreenButAWindowDoes`). La propiedad se lee la primera vez que se toca AWT, así que se pone al arrancar. En macOS evita
además que aparezca un icono en el Dock; por eso el `pom.xml` la pasa a las pruebas.

En un contenedor mínimo el fallo típico es otro: no hay fuentes instaladas y el texto falla.

### 5. `ImageIO`

El formato se decide por **contenido**, no por extensión. Tres silencios que conviene conocer:

| Qué haces | Qué pasa | Prueba |
|---|---|---|
| `read` de algo que no es imagen | Devuelve `null` | `anUnknownFileIsNullOrAnError` |
| `write` de una imagen con transparencia en JPEG | Devuelve `false` y no escribe | `aJpegWithTransparencyIsNotWrittenAndNobodyComplains` |
| `read` de una imagen enorme en un archivo pequeño | Reserva toda la memoria | `theSizeIsCheckedBeforeDecoding` |

El último es un ataque: 25 millones de píxeles caben en menos de 10 KB. `ImageFiles.read` mira el tamaño en el encabezado antes de
decodificar.

JPEG pierde detalle a cambio de tamaño (`pngIsExactAndJpegIsNot`, `qualityTradesSizeForDetail`): bueno para fotos y malo para texto o
para guardar algo que se va a volver a editar. TIFF viene incluido desde 9 (`tiffIsBuiltInAndMetadataIsATree`). WebP y AVIF no.

→ [`ImageIO`][imageio] · [JEP 262: TIFF][jep262]

### 6. Un formato nuevo por SPI

`PpmReaderSpi` enseña a leer PPM. Se anuncia en `META-INF/services` y, con solo estar en el classpath, `ImageIO.read` lo encuentra
(`aPluginOnTheClasspathTeachesANewFormat`). Es el mismo mecanismo de `ServiceLoader` que en [`modules`](../07-modules/01-modules.md). Así se
agregan WebP o HEIC con librerías de terceros. `canDecodeInput` se pregunta a todos los plugins, y cada uno debe dejar el stream donde lo
encontró.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 08-jdk-apis/pom.xml compile exec:java -Dlesson=imaging
./mvnw -f 08-jdk-apis/pom.xml compile exec:java -Dlesson=imaging -Dexec.args=target/imagenes   # deja las imágenes para verlas
./mvnw -f 08-jdk-apis/pom.xml test -Dtest='ImagingTest'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `ImagingTest.Pixels`: qué guarda una imagen.
2. `Filters.java` con `ImagingTest.FilterTests`.
3. `ProductCard.java`: córrela con un directorio y abre el resultado.
4. `ImageFiles.java` y los tres silencios de `ImageIO`.
5. `AsciiArt.java` y `PpmReaderSpi.java`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Filters.java` | Convolución, tablas, escala y píxel a píxel | `blur`, `edges`, `sepia`, `scale` | `ImagingTest.FilterTests` |
| `ProductCard.java` | Java2D sin pantalla | `draw` | `ImagingTest.Drawing` |
| `ImageFiles.java` | Lectura con límite y JPEG con calidad | `read`, `writeJpeg`, `flatten` | `ImagingTest.FilesAndFormats` |
| `AsciiArt.java` | Luminosidad por celdas | `render`, `luminance` | `asciiArtFollowsTheLight` |
| `PpmReaderSpi.java` | Un lector como plugin | `canDecodeInput`, `readableFormats` | `aPluginOnTheClasspathTeachesANewFormat` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`BufferedImage`][buffered], [`ConvolveOp`][convolve] e [`ImageIO`][imageio] (docs.oracle.com, Java SE 21).
- [Tutorial de Java 2D][java2d] (docs.oracle.com): formas, texto, composición e imágenes.
- [JEP 262][jep262] (openjdk.org): TIFF en `ImageIO`.

**Lecturas**

- [Image Kernels Explained Visually][kernels] (Victor Powell): prueba pesos de convolución en el navegador.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 22 pruebas (`ImagingTest`); 25 ejercicios (5 🎤) y su ⚡ (pipeline de filtros); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[buffered]: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/java/awt/image/BufferedImage.html
[convolve]: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/java/awt/image/ConvolveOp.html
[imageio]: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/imageio/ImageIO.html
[java2d]: https://docs.oracle.com/javase/tutorial/2d/index.html
[jep262]: https://openjdk.org/jeps/262
[kernels]: https://setosa.io/ev/image-kernels/
