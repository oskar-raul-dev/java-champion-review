# Tutoriales

Guías de la terminal y de las herramientas del JDK: nivel 0, sin build de Maven. Cada tutorial es una carpeta con su
`README.md` (el recorrido), ejemplos que corren, un `Exercises.md` y un `check.sh` que vuelve a ejecutar todos los
comandos del texto y compara sus salidas, para que el tutorial no quede desactualizado sin que se note. Es el mismo
formato que los tutoriales de `kotlin-for-java-devs` (decisión 16 de [`docs/Decisions.md`](../docs/Decisions.md)).

> **Estado:** `01-jshell`, `02-clibuild`, `03-decompile`, `04-clidiagnostics` y `05-clidebug` listos (primero, por la ruta corta: decisión 22). `02-clibuild` y `03-decompile` nacen en la fase **B1**;
> `04-clidiagnostics` y `06-climisc`, en **B5**, junto con los scripts de
> [`22-cli-labs/`](../22-cli-labs/) ([plan](../CHECKLIST.md#fase-b)). El contenido de cada uno está en el
> [temario](../docs/Temario.md#tutorials).

## Preparar

```bash
sdk env install          # en la raíz del repo: JDK 21 (.sdkmanrc)
java -version            # la base del curso: 21
```

Los tutoriales que comparan versiones usan las JDK 8, 11, 17 y 25 instaladas con SDKMAN
([`docs/LegacyJdks.md`](../docs/LegacyJdks.md)).

## Índice

El número de la carpeta es el orden sugerido. Los paquetes Java de los ejemplos no llevan el número
(`…tutorials.jshell`, porque un paquete no puede empezar con un dígito).

| Tutorial | Qué cubre | Cuándo leerlo | Ejercicios | Verificar | Fase | Estado |
|---|---|---|---|---|---|---|
| `01-jshell/` | REPL, comandos, scripts `.jsh`, el curso desde jshell, API de JShell, Java sin build (source launcher) | Al empezar | 25 + ⚡ | `tutorials/01-jshell/check.sh` (38 comprobaciones) | B1 | ✅ |
| `02-clibuild/` | `java`, `javac` (`--release`), `jar`, `jdeps`, `jlink`, `jpackage`, `jmod`, `jdeprscan`; un multi-módulo sin Maven | Al empezar | 25 + ⚡ | `tutorials/02-clibuild/check.sh` (23 comprobaciones) | B1 | ✅ |
| `03-decompile/` | `javap`, Vineflower, CFR y Procyon; qué genera javac para boxing, concatenación, lambdas, `switch`, records y patrones | Con `02-language` | 25 + ⚡ | `tutorials/03-decompile/check.sh` (20 comprobaciones) | B1 | ✅ |
| `04-clidiagnostics/` | `jcmd`, `jps`, `jinfo`, `jstat`, `jstack`, `jmap`, `jhsdb`, JFR y JMC, VisualVM, MAT, async-profiler | Después de `03-concurrency` y `04-jvm-internals` | 25 + ⚡ | `tutorials/04-clidiagnostics/check.sh` (24 comprobaciones) | B5 | ✅ |
| `05-clidebug/` | `jdb`, JDWP, recetas de incidente con las apps víctima, Linux y contenedores, contar un incidente en cinco partes | Después de `03-concurrency` y `04-jvm-internals` | 25 + ⚡ | `tutorials/05-clidebug/check.sh` (34 comprobaciones) | B5 | ✅ |
| `06-climisc/` | `keytool`, `jarsigner`, `jwebserver`, `serialver`, el cementerio del `bin/` | Después de `03-concurrency` y `04-jvm-internals` | — | `tutorials/06-climisc/check.sh` | B5 | ⬜️ |

```bash
for t in tutorials/0*/check.sh; do "$t" || break; done   # todos, en orden (cuando existan)
```

## Convenciones

- Las soluciones van en `tutorials/<tutorial>/practice/` (código y un `NOTAS.md` con comandos y respuestas).
- Todo comando que aparezca en un `README.md` tiene su comprobación en el `check.sh` del tutorial. Si cambias uno,
  cambias el otro.
- Las salidas se miden con la JDK que dice el encabezado del tutorial (21 salvo que se diga otra) y se copian tal
  cual; lo que depende de la máquina (PID, rutas, tiempos) se normaliza en `check.sh`.
- Los tutoriales no tienen guía en `docs/lessons/`: su `README.md` ya es el recorrido.
