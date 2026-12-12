# NN · `<subpaquete>` — <Título del temario>

**Sección:** `<sección>` · **Paquete:** `dev.raul.oskar.learning.java.<subpaquete>` · **Lección:** N de 79
**Enlaces:** [temario](../../Temario.md#<sección>) · [ejercicios](../../../<sección>/src/main/java/dev/raul/oskar/learning/java/<subpaquete>/Exercises.md) · [código](../../../<sección>/src/main/java/dev/raul/oskar/learning/java/<subpaquete>/) · [pruebas](../../../<sección>/src/test/java/dev/raul/oskar/learning/java/<subpaquete>/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el AAAA-MM-DD.

## Qué vas a aprender

<2 o 3 líneas, de la pregunta que responde la lección en el temario.>

## Teoría

### 1. <Concepto>

<El concepto, cómo era en Java 8 y qué cambió hasta 21 (con su versión: `[11]`, `[17]`…), el **mecanismo** que hay
debajo (lo que muestra `javap`, JOL, un log o una medición), el símbolo de la lección que lo muestra (`simbolo` en
`Archivo.java`) y la fuente.> → [Fuente oficial][ref]

<De 4 a 12 apartados. Los temas largos o difíciles llevan más apartados y más detalle del mecanismo; los cortos,
menos. Lo que la teoría afirma y no está en las fuentes se mide antes de escribirlo. Lo posterior a 21 se menciona
con ➡️ y remite a `26-java25`.>

## Cómo correrla

```bash
./mvnw -f <sección>/pom.xml exec:java -Dlesson=<subpaquete>
./mvnw -f <sección>/pom.xml test -Dtest='<Lección>Test'
```

## Recorrido sugerido

1. `<Archivo>.java`: qué mirar primero y por qué (símbolos entre comillas invertidas).
2. …
3. `<Lección>Test.java`: cada trampa del temario con la prueba que la demuestra.
4. `Main.java`: el recorrido corto que imprime todo junto.

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `<Archivo>.java` | … | `simbolo1`, `simbolo2` | `<Lección>Test` (`nombreDeLaPrueba`) |

## Para profundizar

**Documentación oficial**

- [Título][ref] (docs.oracle.com, Java SE 21): qué mirar ahí.
- [JEP NNN: Título][jep] (openjdk.org): qué aporta.

**Lecturas**

- [Título][ref2] (autor o sitio): qué aporta. Las de español se marcan *(es)*.

**Videos**

- [Título][ref3] (orador, evento y año): qué cubre. Los de español se marcan *(es)*.

## Estado

- **Hecho:** código y N pruebas; N ejercicios (N 🎯, N 🎤) y su ⚡; N resueltos en `practice/`.
- **Falta:** <pasos del plan que tocan esta lección>.

[ref]: https://docs.oracle.com/en/java/javase/21/docs/api/…
[jep]: https://openjdk.org/jeps/NNN

<!--
Reglas (docs/lessons/README.md):
- Se citan símbolos, no números de línea; cada fila del mapa apunta a una prueba que existe.
- Fuentes: primero lo oficial (Java SE 21, o 25 en el radar) y los JEPs, luego lecturas y videos; solo inglés o
  español (o con subtítulos fiables en inglés); inglés primero, español cuando hay material de la misma calidad,
  marcado (es). Cada enlace comprobado con scripts/check-guide-links.sh.
- "Estado" habla solo de esta lección; el total vive en CHECKLIST.md.
-->
