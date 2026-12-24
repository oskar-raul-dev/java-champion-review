# 02 · `sound` — Audio y MIDI

<!-- toc -->
## Índice

- [02 · `sound` — Audio y MIDI](#02--sound--audio-y-midi)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Muestras](#1-muestras)
    - [2. Ondas y timbre](#2-ondas-y-timbre)
    - [3. Lo que se oye mal](#3-lo-que-se-oye-mal)
    - [4. WAV](#4-wav)
    - [5. Reproducir y grabar](#5-reproducir-y-grabar)
    - [6. MIDI](#6-midi)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `08-jdk-apis` · **Paquete:** `dev.raul.oskar.learning.java.sound` · **Lección:** 41 de 79
**Enlaces:** [temario](../../Temario.md#08--sound--audio-y-midi) · [ejercicios](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/sound/Exercises.md) · [código](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/sound/) · [pruebas](../../../08-jdk-apis/src/test/java/dev/raul/oskar/learning/java/sound/SoundTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué es el sonido para un programa, cómo se genera, se guarda y se reproduce, y en qué se diferencia de MIDI. De paso, dos temas que
sirven fuera del audio: el orden de los bytes y trabajar con un buffer que se vacía en tiempo real.

[↑ Volver al índice](#índice)

## Teoría

### 1. Muestras

El sonido digital es una lista de números: la posición del altavoz muchas veces por segundo. `AudioFormat` dice cómo leerlos:

| Dato | En un CD | Qué cambia |
|---|---|---|
| Frecuencia de muestreo | 44,100 Hz | El tono más agudo que cabe |
| Bits por muestra | 16 | El ruido de fondo |
| Canales | 2 | Van intercalados: izquierda, derecha, izquierda… |
| Signo y orden de bytes | Con signo, *little-endian* | Leerlos mal suena a ruido |

**Nyquist**: solo caben tonos por debajo de la mitad de la frecuencia de muestreo. Uno de 30,000 Hz a 44,100 **es** uno de 14,100: las
muestras coinciden (`aToneAboveHalfTheRateBecomesAnother`).

Con 8 bits hay 256 escalones en lugar de 65,536, y la diferencia se oye como ruido (`eightBitsAddNoise`).

→ [`AudioFormat`][format]

### 2. Ondas y timbre

La frecuencia da la nota: La4 son 440 Hz, y una octava más es el doble. La **forma** de la onda da el timbre, porque suma armónicos. Un seno
solo tiene su frecuencia (`aSineHasOnlyItsFrequency`); una cuadrada, los múltiplos impares, y una sierra, todos
(`theTimbreIsInTheHarmonics`).

`Waves.strength` mide cuánto hay de una frecuencia con el algoritmo de Goertzel. Así las pruebas comprueban lo que "suena" sin altavoz.

### 3. Lo que se oye mal

- **Chasquidos**: empezar o cortar una onda en seco es un salto. Se arregla con una rampa de pocos milisegundos (`Waves.fade`).
- **Saturación**: sumar voces puede pasar de 1. `Waves.mix` divide entre cuántas son (`fadingAvoidsTheClickAndMixingAvoidsClipping`).
- **Desbordamiento**: convertir 1.5 a `short` sin tope da un número **negativo**, y un pico se vuelve un golpe
  (`aPeakIsLimitedInsteadOfTurningAround`). `Math.clamp` llegó en 21.

### 4. WAV

Un WAV sencillo es un encabezado de 44 bytes y las muestras tal cual (`aWavIsAHeaderAndTheNumbers`). `AudioSystem` lo escribe, lo lee y
convierte entre formatos PCM. El largo de `AudioInputStream` se da en **tramas**, no en bytes.

El JDK lee WAV, AIFF y AU. MP3, AAC u Ogg no: da `UnsupportedAudioFileException` (`anUnknownFormatIsAnError`), y se agregan con librerías por
SPI, como en [`imaging`](01-imaging.md).

→ [`AudioSystem`][system]

### 5. Reproducir y grabar

| Clase | Cómo trabaja | Para qué |
|---|---|---|
| `Clip` | Carga todo en memoria | Efectos cortos, repetir |
| `SourceDataLine` | Le das trozos; `write` bloquea si está lleno | Sonidos largos o generados al vuelo |
| `TargetDataLine` | Le pides trozos | Grabar del micrófono |

`Speaker.play` usa `SourceDataLine`. `drain()` espera a que suene lo pendiente: sin él, `close` corta el final. Un buffer grande aguanta
retrasos pero responde tarde; uno pequeño, al revés.

En un servidor no hay tarjeta de sonido, así que `Speaker` está aparte y las pruebas no lo tocan.

→ [Tutorial de Java Sound][tutorial]

### 6. MIDI

Un archivo MIDI no guarda sonido, sino **instrucciones**: baja la tecla 60 con fuerza 90, suéltala medio pulso después. Por eso la misma
melodía ocupa mil veces menos que en WAV (`midiStoresInstructionsNotSound`), y se puede acelerar sin cambiar el tono
(`aSequencerWithoutASynthesizerNeedsNoSoundCard`).

- `Sequence` tiene pistas; cada pista, eventos con su *tick*. El tempo dice cuántos microsegundos dura un pulso.
- `Sequencer` marca el tiempo y `Synthesizer` produce el sonido, con un `Soundbank` de instrumentos. El JDK trae los dos.
- Cada `NOTE_ON` necesita su `NOTE_OFF`: si falta, la nota se queda sonando (`everyKeyThatGoesDownComesUp`).

→ [`javax.sound.midi`][midi]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 08-jdk-apis/pom.xml compile exec:java -Dlesson=sound
./mvnw -f 08-jdk-apis/pom.xml compile exec:java -Dlesson=sound -Dexec.args=--play   # se oye por el altavoz
./mvnw -f 08-jdk-apis/pom.xml test -Dtest='SoundTest'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Waves.java` y `SoundTest.Samples`.
2. `WavFiles.java`: de números a bytes.
3. `Melody.java`: la misma melodía como muestras (`render`) y como instrucciones (`toMidi`).
4. `Main.java` con `--play`, para oír la diferencia.
5. `Speaker.java`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Waves.java` | Ondas, mezcla y medida de una frecuencia | `generate`, `fade`, `mix`, `strength` | `SoundTest.Samples` |
| `WavFiles.java` | PCM y WAV | `toPcm`, `write`, `read` | `SoundTest.Wav` |
| `Melody.java` | De texto a muestras y a MIDI | `parse`, `render`, `toMidi` | `SoundTest.Music` |
| `Speaker.java` | Reproducir por el altavoz | `play`, `mixers` | A mano, con `--play` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [`AudioFormat`][format], [`AudioSystem`][system] y [`javax.sound.midi`][midi] (docs.oracle.com, Java SE 21).
- [Tutorial de Java Sound][tutorial] (docs.oracle.com): líneas, mezcladores y secuenciador.

**Lecturas**

- [Digital Show & Tell][xiph] (Monty Montgomery, xiph.org): vídeo que demuestra con aparatos por qué bastan las muestras.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 14 pruebas (`SoundTest`); 25 ejercicios (3 🎤) y su ⚡ (sintetizador de texto a WAV y MIDI); 0 resueltos en
  `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[format]: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/sound/sampled/AudioFormat.html
[system]: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/sound/sampled/AudioSystem.html
[midi]: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/javax/sound/midi/package-summary.html
[tutorial]: https://docs.oracle.com/javase/tutorial/sound/index.html
[xiph]: https://xiph.org/video/vid2.shtml
