# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A Java senior interview-prep course, from Java 8 (legacy) to **Java 21 LTS (the base)**, with Java 22–25 as a
separate "radar" section. Each lesson has runnable code, tests, 25–40 graded exercises **without solutions**, and a
⚡ "Saiyajin" mini-project. It follows the format of `~/Developer/Learning/Kotlin/kotlin-for-java-devs`.

The repo is in its early phase: the structure exists, lesson content is being written section by section.

- `docs/Temario.md` is the full syllabus (79 lessons, 27 sections, architecture, decisions). It is the guide while
  content is developed; check it before writing a lesson.
- `docs/EffectiveJava.md` maps the 90 items of *Effective Java* (3rd ed.) to lessons and to Java 21/25.
- `README.md` is the general index; `CHECKLIST.md` is the progress log.

## Language rules

- **Code in English, comments in Spanish.** Identifiers, packages, directories, modules and code file names in
  English. Comments, Javadoc, tutorials, `Exercises.md`, README, checklist and docs in Spanish.
- Root package: `dev.raul.oskar.learning.java`; each lesson is a subpackage named after the lesson
  (`…java.strings`, `…java.locks`, `…java.language25`).

## JDKs

- Core sections `01`–`25` compile with `release 21`. The default `java` on this machine is Zulu 21
  (`.sdkmanrc`: `java=21.0.8-zulu`).
- `26-java25/` compiles with `release 25` and `--enable-preview`; it needs JDK 25 (its own `.sdkmanrc`:
  `java=25.0.4-tem`). Anything that only exists after Java 21 goes there, never into the core; core lessons point
  to it with ➡️.
- Other JDKs via SDKMAN for labs and comparisons: `~/.sdkman/candidates/java/{8.0.502.fx-zulu,11.0.32.fx-zulu,
  17.0.16-zulu,21.0.8-zulu,25.0.4-tem}`.

## Commands

```bash
./mvnw verify                                             # whole aggregator (JDK 21: core only)
JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw verify   # JDK 25: profile java25 adds 26-java25
./mvnw -f 02-language/pom.xml verify                      # one section
./mvnw -f 02-language/pom.xml test -Dtest='MainTest'      # one test class
./mvnw -f 02-language/pom.xml exec:java -Dlesson=strings  # run a lesson's Main
(cd 19-gradle/mirror && ./gradlew build)                  # Gradle projects are outside the aggregator
```

Maven Wrapper 3.10.0 lives at the root and also in `06-packaging/` and `09-sockets/`. Gradle Wrapper 9.9.0 lives in
each `19-gradle/*` project. Ant is not installed (`sdk install ant` when `20-ant` needs it).

## Architecture

A monorepo of **independent projects**, one per section, each with the **minimum build it needs** (levels 0–5 in
`docs/Temario.md#arquitectura`).

- The root `pom.xml` **aggregates without inheritance**: it only lists `<modules>`. There is no common parent;
  every section `pom.xml` is self-contained and builds alone with `-f`. Versions (JUnit 6.1.3, AssertJ 3.27.7,
  compiler 3.16.0, surefire 3.6.1, exec 3.7.0) are repeated on purpose in each section; keep them in sync.
- Multi-module only where the topic requires it: `05-metaprogramming`, `07-modules`, `09-sockets`, `13-logging`,
  `16-testing`, `26-java25`. Their child modules inherit from the section `pom.xml`.
- Outside the Maven aggregator: `tutorials/` (Markdown only), `19-gradle/` (three Gradle builds: `mirror` Kotlin DSL,
  `groovy`, `extensions`), `20-ant/` (`build.xml`), `24-ci/` (Jenkins in Docker). `26-java25/` enters only through
  the `java25` profile (activated by JDK 25).
- Each section `pom.xml` starts minimal (compiler with `-Xlint:all`, surefire, exec, JUnit, AssertJ). Plugins and
  dependencies are added when a section is developed, not before.
- Every lesson package has a `Main.java` (play in the IDE / `exec:java`) and a mirrored `MainTest.java` smoke test.
  Real tests are named after the class they test (`StringsTest`); integration tests end in `IT`.

## Exercise conventions

- Solutions go in `<lesson>/practice/ExNN<Name>.java`, tests in the mirrored `src/test/java/.../<lesson>/practice/`.
- Stubs throw `UnsupportedOperationException("ejercicio NN")`; tests against a stub fail on purpose.
- Don't write exercise solutions unless asked; this is the user's practice.
- Each `Exercises.md` has 25–40 graded exercises (more if the topic needs it) plus its ⚡, each with a suggested
  signature and minimum test cases. Legend: 🟢 easy · 🟡 medium · 🟠 hard · 🔴 very hard · ⚡ Saiyajin ·
  🐉 final boss · 🎤 interview question · 🎯 priority.
- Since `01-unit-testing`, every lesson demonstrates its cases with tests; `Main` is only a short walkthrough.

## Keeping docs in sync

When something is created or finished, update in the same change:

- `CHECKLIST.md`: the cells (✅ / 🟡 / ⬜️ / ➖), the state (`PENDIENTE` / `EN CREACIÓN` / `LISTO`) and a dated line
  in the "Bitácora".
- `README.md`: the section index and anything a reader needs to run it.
- `docs/Temario.md` if the scope of a lesson changes (keep the "Mapa general" numbering in sync with the
  `### N.` lesson headings).

## Known gotchas (already handled — don't "fix" them away)

- XML comments cannot contain `--`; never write flags like `--enable-preview` inside `<!-- -->` in a `pom.xml`.
- `.gitignore` ignores files named `core` (core dumps) but re-includes directories with `!core/`, because
  `05-metaprogramming/core/` is a module.
- `exec:java` runs inside Maven's JVM: lessons in `26-java25` that use preview features need `--enable-preview` in
  `MAVEN_OPTS` or an IntelliJ run configuration (`.run/`).
- IntelliJ imports `26-java25/pom.xml` as a separate Maven project (`.idea/misc.xml`); its modules need JDK 25 as
  module SDK, set by hand in *Project Structure → Modules*.
- `release 21` produces bytecode 65 even when Maven runs on JDK 25; `26-java25` produces bytecode 69.
