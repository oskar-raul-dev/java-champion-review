# 01 · `ant` — Apache Ant (tutorial con build.xml)

<!-- toc -->
## Índice

- [01 · `ant` — Apache Ant (tutorial con build.xml)](#01--ant--apache-ant-tutorial-con-buildxml)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. El modelo de Ant](#1-el-modelo-de-ant)
    - [2. Lo que sorprende](#2-lo-que-sorprende)
    - [3. Ivy y antrun](#3-ivy-y-antrun)
    - [4. Migrar](#4-migrar)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `20-ant` (fuera del agregador de Maven) · **Lección:** 70 de 79
**Enlaces:** [temario](../../Temario.md#20--ant--apache-ant-tutorial-con-buildxml) · [tutorial](../../../20-ant/README.md) · [ejercicios](../../../20-ant/Exercises.md) · [build.xml](../../../20-ant/build.xml) · [check.sh](../../../20-ant/check.sh)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A leer y mantener un build de Ant, el de antes de Maven, que todavía aparece en migraciones de proyectos viejos y
dentro de `maven-antrun-plugin`: targets y dependencias, propiedades inmutables, filesets, condiciones, `macrodef`, y
cómo se migra a Maven y Gradle. El recorrido con comandos y salidas está en el [tutorial](../../../20-ant/README.md);
esta guía resume y apunta.

[↑ Volver al índice](#índice)

## Teoría

### 1. El modelo de Ant

Un `build.xml` es un **proyecto** con **targets**, cada uno una lista de **tareas** (`javac`, `jar`, `copy`,
`java`…), y `depends` arma el grafo entre targets. No hay convenciones (cada build decide dónde van las fuentes) ni
gestión de dependencias (los JAR estaban en `lib/` o los traía Ivy). El `build.xml` de la lección compila con
`release="21"`, empaqueta un JAR con `Main-Class` y su checksum, y lo corre (tutorial, apartado 5).

### 2. Lo que sorprende

- **Propiedades inmutables**: la primera asignación gana, y las demás se ignoran sin aviso. `-D` en la línea de
  comandos le gana al archivo (tutorial, apartado 3).
- **`if`/`unless`** en un target miran si la propiedad **existe**, no su valor.
- **`antcall`** recalcula las dependencias del target llamado. `depends` o `macrodef` son mejores.
- **`java` sin `fork`** corre dentro de la JVM de Ant.

### 3. Ivy y antrun

Ivy le dio a Ant dependencias declarativas (un `ivy.xml` que baja de Maven Central). `maven-antrun-plugin` corre
tareas de Ant dentro de una fase de Maven. Si un `pom.xml` tiene mucho antrun, es un build de Ant con otro nombre.

### 4. Migrar

La tabla de equivalencias Ant → Maven → Gradle está en el tutorial (apartado 8). La regla de una migración segura:
construir con el build viejo y con el nuevo, y comparar los artefactos. El ⚡ los compara byte a byte, con builds
reproducibles.

→ [Manual de Apache Ant][ant-manual]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
sdk install ant 1.10.18                # una vez
(cd 20-ant && ant -p && ant clean run) # los targets y el recorrido
20-ant/check.sh                        # verifica cada comando del tutorial
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. El tutorial [`20-ant/README.md`](../../../20-ant/README.md), con `build.xml` abierto al lado.
2. `ant -v dist` para ver el grafo y por qué se salta cada target.
3. Los ejercicios 08 a 10 (los del temario) sobre el propio monorepo.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Targets | Lo verifica |
|---|---|---|---|
| `20-ant/build.xml` | Proyecto, targets, propiedades, paths, filesets, condiciones, `macrodef` | `info`, `clean`, `compile`, `dist`, `run`, `poms`, `jdk-info`, `macro` | `20-ant/check.sh` |
| `20-ant/src/…/ant/Receipt.java` | El programa que se compila, empaqueta y corre | — | `20-ant/check.sh` |
| `20-ant/resources/tienda.properties` | Un recurso copiado al JAR | — | — |

[↑ Volver al índice](#índice)

## Para profundizar

- [Manual de Apache Ant][ant-manual] (ant.apache.org): las tareas y sus atributos.
- [Apache Ivy][ivy] (ant.apache.org/ivy): dependencias para Ant.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** `build.xml` con 8 targets, tutorial con 8 apartados, `check.sh` con 15 comprobaciones; 25 ejercicios (5 🎤)
  y su ⚡ (migrar Ant + Ivy a Maven y Gradle); 0 resueltos en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[ant-manual]: https://ant.apache.org/manual/
[ivy]: https://ant.apache.org/ivy/
