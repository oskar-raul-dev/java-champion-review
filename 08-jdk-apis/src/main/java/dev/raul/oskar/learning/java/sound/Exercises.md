# Ejercicios: Audio y MIDI

<!-- toc -->
## Índice

- [Ejercicios: Audio y MIDI](#ejercicios-audio-y-midi)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `sound` · **Guía:** [`docs/lessons/08-jdk-apis/02-sound.md`](../../../../../../../../../../docs/lessons/08-jdk-apis/02-sound.md) ·
> **Dónde se resuelven:** `08-jdk-apis/src/main/java/.../sound/practice/` y sus pruebas en
> `08-jdk-apis/src/test/java/.../sound/practice/` · **Correr:**
> `./mvnw -f 08-jdk-apis/pom.xml test -Dtest='**/sound/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[11]`/`[17]`/`[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es
> de la ruta corta: no tiene 🎯. Las pruebas miden frecuencias con `Waves.strength`; no necesitan tarjeta de sonido.

**Entrevista (🎤):** 01, 08, 16. Casi nadie pregunta por audio: aquí las 🎤 son de bytes, buffers y tiempo real.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cuánto ocupa un minuto de audio?** `AudioSizes.bytes(AudioFormat, Duration)`.
- Casos: CD estéreo, 10,584,000 bytes; telefonía de 8 kHz y 8 bits, 480,000. En `NOTAS.md`: qué es una trama (*frame*).

**02 🟢 Volumen en decibelios.** `Gain.apply(double[] samples, double db)`.
- Casos: -6 dB deja cerca de la mitad de amplitud; 0 dB no cambia nada; subir no pasa de 1.

**03 🟢 Acordes.** `Chords.major(int pitch)` y `minor` con `Waves.mix`.
- Casos: las tres frecuencias tienen fuerza y una cuarta no.

**04 🟢 Tonos de teléfono.** `Dtmf.tone(char key)`: cada tecla son dos frecuencias a la vez.
- Casos: el 5 son 770 y 1336 Hz; las doce teclas dan pares distintos.

**05 🟢 Al revés y más rápido.** `Edit.reverse` y `Edit.speed(samples, factor)`.
- Casos: al doble de velocidad, el La de 440 suena a 880 y dura la mitad.

**06 🟢 Escalas.** `Scales.of(int root, String pattern)` con el patrón en semitonos, `"2212221"` la mayor.
- Casos: Do mayor no lleva sostenidos; la escala termina una octava arriba.

**07 🟢 Quitar silencios.** `Edit.trim(samples, threshold)` recorta el principio y el final.
- Casos: un silencio en medio se conserva; un sonido entero en silencio queda vacío.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 🎤 ¿Big-endian o little-endian?** Lee a mano el encabezado de un WAV con `ByteBuffer`, sin `javax.sound`.
- Casos: igual que `AudioSystem.getAudioFileFormat`; un trozo `LIST` antes de `data`; un archivo cortado da un error claro.

**09 🟡 Estéreo.** Un `Pan.of(samples, position)` que reparte el sonido entre los dos canales.
- Casos: el PCM va intercalado (izquierda, derecha); en el centro los dos son iguales; la potencia total no cambia.

**10 🟡 Envolvente ADSR.** Ataque, caída, sostenido y liberación, como un sintetizador.
- Casos: el máximo está al final del ataque; una nota más corta que el ataque no falla.

**11 🟡 Eco.** `Echo.apply(samples, delay, feedback)`.
- Casos: un solo impulso produce repeticiones cada vez más débiles; con `feedback` de 1 o más, se rechaza.

**12 🟡 Cambiar la frecuencia de muestreo.** De 44,100 a 22,050 con y sin filtro previo.
- Casos: un tono de 15,000 Hz se convierte en otro si no se filtra: di en cuál, antes de medirlo.

**13 🟡 De MIDI a texto.** `Melody.from(Sequence)`, lo contrario de `toMidi`.
- Casos: ida y vuelta; muchos archivos apagan una nota con `NOTE_ON` y velocidad 0: también cuenta.

**14 🟡 Varias pistas.** Melodía, bajo y batería (canal 10) en un mismo `Sequence`.
- Casos: tres pistas; `setTrackMute` calla una; explica por qué el canal 10 es distinto.

**15 🟡 Un metrónomo.** `ScheduledExecutorService` frente a contar muestras en un solo sonido.
- Casos: mide el error acumulado de cada uno en dos minutos simulados. ¿Cuál no se desfasa?

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 🎤 ¿Cómo reproduces algo que no cabe en memoria?** Un reproductor que lee un WAV de una hora por trozos y lo entrega a una
interfaz tuya, con pausa y salto.
- Casos: el doble de prueba recibe todos los bytes en orden con `-Xmx32m`; pausar bloquea al que escribe. En `NOTAS.md`: qué se oye
  si el buffer se vacía.

**17 🟠 Afinador.** Detecta la nota de un sonido por autocorrelación.
- Casos: las 88 teclas del piano con cada forma de onda, con error menor de un cuarto de semitono; con ruido.

**18 🟠 Transformada de Fourier.** Una FFT de base 2 y el espectro de un acorde.
- Casos: los tres picos más altos son las tres notas; igual que `Waves.strength` en esas frecuencias.

**19 🟠 Cuerda pulsada.** El algoritmo de Karplus-Strong: ruido en un buffer circular que se promedia.
- Casos: la frecuencia sale del tamaño del buffer; el volumen baja con el tiempo; con semilla fija se repite.

**20 🟠 Grabar.** Una grabadora con `TargetDataLine` detrás de una interfaz, que para al detectar silencio.
- Casos: con un micrófono falso en la prueba; sin micrófono, un error que se entiende. ¿Qué pide macOS la primera vez?

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 MIDI a WAV.** Convierte cualquier `Sequence` en muestras con tus ondas: tempo variable, canales y velocidad.
- Casos: un cambio de tempo a la mitad; dos notas a la vez; el volumen sigue a la velocidad.

**22 🔴 Mensaje escondido.** Guarda un texto en el bit menos importante de cada muestra de un WAV.
- Casos: ida y vuelta; la diferencia no pasa de 1/32,768; ¿sobrevive a pasar por 8 bits?

**23 🔴 Módem.** Manda bytes como dos tonos (FSK) y recupéralos con `Waves.strength`.
- Casos: 1 KB sin errores; con ruido, mide cuántos bits fallan; agrega una suma de control.

**24 🔴 Comprimir sin pérdida.** Predice cada muestra a partir de las anteriores y guarda la diferencia con códigos de Rice.
- Casos: ida y vuelta exacta; un seno baja de la mitad; el ruido no se comprime. Es la idea de FLAC.

**25 🔴 Reconocer una canción.** Huellas a partir de los picos del espectro, como Shazam.
- Casos: diez melodías generadas con semilla; tres segundos con ruido bastan para encontrar la correcta.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Sintetizador: de notación de texto a WAV y MIDI.**
- Requisitos: un formato de texto con tempo, varias voces, notas, silencios, ligaduras y repeticiones; cada voz elige onda y envolvente.
  `synth cancion.txt --wav salida.wav --midi salida.mid` genera los dos desde el mismo modelo.
- Los errores del texto dicen línea y columna. Una canción de diez minutos se genera sin tener todas las muestras en memoria.
- **Se verifica con:** una canción a tres voces: la nota esperada tiene fuerza en cada pulso, WAV y MIDI duran lo mismo, ninguna muestra
  pasa de 1, diez minutos con `-Xmx32m` y cinco textos con errores.

[↑ Volver al índice](#índice)
