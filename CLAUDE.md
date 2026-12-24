# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A Java senior interview-prep course, from Java 8 (legacy) to **Java 21 LTS (the base)**, with Java 22–25 as a
separate "radar" section. Each lesson has runnable code, tests, 25–40 graded exercises **without solutions**, and a
⚡ "Saiyajin" mini-project. It follows the format of `~/Developer/Learning/Kotlin/kotlin-for-java-devs` (docs layout,
checklist and plan style, study guides, numbered tutorials).

Production is finished: phase A, phases B0–B12, the 11 study routes and the 🐉 final boss are written (`CHECKLIST.md`). The only
open item is the pilot review with the user (B2, step 5), which needs some solved `strings` exercises. From here on, the
work is the user's practice, fixes, and version bumps.

## Documents and what each one owns

| Document | Source of truth for |
|---|---|
| `README.md` | General index: documents, how to run, section index, versions, lesson table, exercises, "Ruta prioritaria", gotchas, test count ("Estado actual") |
| `CHECKLIST.md` | Progress per section and lesson, phase plan (A, B0–B12, "Bn en detalle"), risks, definition of done, and the dated log ("Bitácora") |
| `docs/Temario.md` | Full syllabus: 79 entries (6 tutorials + 73 lessons in 27 sections), architecture, section map, interview questions, traceability. Check it before writing a lesson |
| `docs/Decisions.md` | Course decisions with their date, and any pending ones |
| `docs/Casos.md` | The shared case study (the Tienda: orders, payments, stock): `Money`, time and id conventions, entities, invariants, data, and which lesson uses what. Check it before writing exercises that need a domain |
| `docs/Versions.md` | Every pinned version (JDKs, Maven, Gradle, JUnit, plugins) and how to bump them |
| `docs/Rutas.md` | Study paths by goal (short, language, concurrency, JVM, backend, build, design, legacy, interview, full) |
| `docs/LegacyJdks.md` | What each LTS brought from Java 6 to 25 and how to run the old JDKs |
| `docs/EffectiveJava.md` | The 90 items of *Effective Java* mapped to lessons |
| `docs/lessons/` | One study guide per lesson with code (`<section>/NN-<lesson>.md`, from `_template.md`); index and rules in `docs/lessons/README.md`. A guide is born with the lesson's code, never before. Tutorials have no guide |
| `tutorials/` | Numbered tutorial folders (`01-jshell/` … `06-climisc/`), each with `README.md` (the walkthrough), `Exercises.md` and a `check.sh` that re-runs every command in the text; index in `tutorials/README.md` |
| `scripts/check-guide-links.sh` | Checks the external links of the guides (same script as the Kotlin course) |

**Sync rules** — when something is created or finished, update in the same change:

- `CHECKLIST.md`: the cells (✅ / 🟡 / ⬜️ / ➖, with counts like `✅ 40`), the state (`PENDIENTE` / `EN CREACIÓN` /
  `LISTO`), the phase table (and its "Bn en detalle" when a phase is in progress) and a dated bullet in the
  "Bitácora" (`- **AAAA-MM-DD** · …`).
- `README.md`: the section index (state column), the lesson table, the exercise and test counts, and anything a
  reader needs to run it.
- `docs/Temario.md`: the lesson entry (`**Estado:**`, and a link to its guide) and its row in "Trazabilidad"
  (Ejercicios, Fase, Estado); if the scope changes, the entry itself. Entries are headed ``### SS · `lesson` — Title``
  (`T` for tutorials) and carry the global number as `**Lección:** N de 79`; keep that number in sync with the
  "Trazabilidad" and `CHECKLIST.md` tables. Sections are headed with the bare directory name (`## 02-language`) so
  anchors stay short.
- `docs/lessons/`: the lesson's guide and its row in `docs/lessons/README.md`; a file added, renamed or removed in a
  lesson, or a cited symbol or test that changes → that guide (cite symbols, never line numbers). Run
  `scripts/check-guide-links.sh` after editing a guide.
- `docs/Rutas.md`: drop the **(Bn)** mark of a lesson once it exists, and update the "Hoy" column of the map.
- `docs/Decisions.md` when a decision is taken; `docs/Versions.md` when a version is pinned (at the start of each
  phase, not before).

## Language rules

- **Code in English, comments in Spanish.** Identifiers, packages, directories, modules and code file names in
  English. Comments, Javadoc, tutorials, `Exercises.md`, README, checklist and docs in Spanish.
- Root package: `dev.raul.oskar.learning.java`; each lesson is a subpackage named after the lesson
  (`…java.strings`, `…java.locks`, `…java.language25`).

## Versions are pinned on purpose

| Where | JDK | Build | Notes |
|---|---|---|---|
| Core sections `01`–`25` | 21 (`release 21`; `.sdkmanrc`: `java=21.0.12-zulu`; the default `java` on this machine is the same version with JavaFX, `21.0.12.fx-zulu`) | Maven 3.10.0 (Maven Wrapper 3.3.4) at the root, also in `06-packaging/` and `09-sockets/` | JUnit 6.1.3, AssertJ 3.27.7, compiler 3.16.0, surefire 3.6.1, exec 3.7.0 |
| `26-java25/` | 25 (`release 25`, `--enable-preview`; own `.sdkmanrc`: `java=25.0.4-tem`) | Root wrapper, profile `java25` | Anything that only exists after Java 21 goes here, never into the core; core lessons point to it with ➡️ |
| `19-gradle/*` | 21 (toolchain) | Gradle Wrapper 9.9.0 in each project | Outside the Maven aggregator |
| `20-ant/` | 21 | Ant 1.10.18 (SDKMAN: `sdk install ant 1.10.18`) | Outside the aggregator; `20-ant/check.sh` runs its README |

Other JDKs via SDKMAN for labs and comparisons: `~/.sdkman/candidates/java/{8.0.502.fx-zulu,11.0.32.fx-zulu,
17.0.16-zulu,21.0.12-zulu,25.0.4-tem}`. They run natively, not in containers (decision 20).

Versions are repeated on purpose in each section `pom.xml` (no common parent); keep them in sync and in
`docs/Versions.md`. Never upgrade a version ad hoc; new libraries are pinned at the start of their phase.

## Commands

```bash
./mvnw verify                                             # whole aggregator (JDK 21: core only)
JAVA_HOME=~/.sdkman/candidates/java/25.0.4-tem ./mvnw verify   # JDK 25: profile java25 adds 26-java25
./mvnw -f 02-language/pom.xml verify                      # one section
./mvnw -f 02-language/pom.xml test -Dtest='MainTest'      # one test class
./mvnw -f 02-language/pom.xml test -Dtest='**/strings/**/*Test'   # one lesson, with its practice/
./mvnw -f 02-language/pom.xml exec:java -Dlesson=strings  # run a lesson's Main
./mvnw -f 04-jvm-internals/pom.xml test -Pboss            # final boss contract (tagged "boss"; fails until solved)
./mvnw -f 10-gui/pom.xml test -Pwindows                   # GUI tests tagged "window" (verify skips them)
(cd 19-gradle/mirror && ./gradlew build)                  # Gradle projects are outside the aggregator
scripts/check-guide-links.sh                              # external links of the study guides
for t in tutorials/0*/check.sh; do "$t" || break; done    # every tutorial's commands (once they exist)
```

## Architecture

A monorepo of **independent projects**, one per section, each with the **minimum build it needs** (levels 0–5 in
`docs/Temario.md#arquitectura`).

- The root `pom.xml` **aggregates without inheritance**: it only lists `<modules>`. There is no common parent;
  every section `pom.xml` is self-contained and builds alone with `-f`.
- Multi-module only where the topic requires it: `05-metaprogramming`, `07-modules`, `09-sockets`, `13-logging`,
  `16-testing`, `26-java25`. Their child modules inherit from the section `pom.xml`. `18-maven/extensions` is its own
  small aggregator (a Maven plugin and a core extension for `mavenadvanced`), listed in the root before `18-maven`.
- Outside the Maven aggregator: `tutorials/` (Markdown and scripts), `19-gradle/` (three Gradle builds: `mirror`
  Kotlin DSL, `groovy`, `extensions`), `20-ant/` (`build.xml`), `24-ci/` (Jenkins in Docker). `26-java25/` enters
  only through the `java25` profile (activated by JDK 25).
- Each section `pom.xml` starts minimal (compiler with `-Xlint:all`, surefire, exec, JUnit, AssertJ). Plugins and
  dependencies are added when a section is developed, not before.
- Every lesson package has a `Main.java` (play in the IDE / `exec:java`) and a mirrored `MainTest.java` smoke test.
  Real tests are named after the class they test (`StringsTest`); integration tests end in `IT`.

## Exercise conventions

- Solutions go in `<lesson>/practice/ExNN<Name>.java`, tests in the mirrored `src/test/java/.../<lesson>/practice/`.
  Follow the signature and minimum cases from the exercise statement.
- Stubs throw `UnsupportedOperationException("ejercicio NN")`; tests against a stub fail on purpose.
- "Explica en un comentario" answers go in the test, next to the case that demonstrates it.
- Don't write exercise solutions unless asked; this is the user's practice.
- Each `Exercises.md` has 25–40 graded exercises (more if the topic needs it) plus its ⚡, each with a suggested
  signature and minimum test cases. Legend: 🟢 easy · 🟡 medium · 🟠 hard · 🔴 very hard · ⚡ Saiyajin · 🐉 final
  boss · 🎤 interview question · 🎯 priority · `[8]`/`[11]`/`[17]`/`[21]`/`[25]` version · `[pv N]`/`[inc N]`
  preview/incubator · `[dep N]`/`[rm N]` deprecated/removed · `EJ-NN` *Effective Java* item.
- Since `01-unit-testing`, every lesson demonstrates its cases with tests; `Main` is only a short walkthrough.

## Adding a lesson

In the right section, put the logic in classes next to its `Main.java` (it already exists since phase A, with its
`MainTest`), add `<Lesson>Test.java`, write `Exercises.md` (graded exercises with signature and cases, 🎤, `EJ-NN`
and its ⚡), write its guide from `docs/lessons/_template.md` (and the row in `docs/lessons/README.md`), add the row
to the README lesson table, and apply the sync rules above. The definition of done is in `CHECKLIST.md`
("Cuándo una lección está lista").

## Known gotchas (already handled — don't "fix" them away)

- XML comments cannot contain `--`; never write flags like `--enable-preview` inside `<!-- -->` in a `pom.xml`.
- `.gitignore` ignores files named `core` (core dumps) but re-includes directories with `!core/`, because
  `05-metaprogramming/core/` is a module.
- `exec:java` runs inside Maven's JVM: lessons in `26-java25` that use preview features need `--enable-preview` in
  `MAVEN_OPTS` or an IntelliJ run configuration (`.run/`).
- IntelliJ imports `26-java25/pom.xml` as a separate Maven project (`.idea/misc.xml`); its modules need JDK 25 as
  module SDK, set by hand in *Project Structure → Modules*.
- `release 21` produces bytecode 65 even when Maven runs on JDK 25; `26-java25` produces bytecode 69.
- `*.code-workspace` is git-ignored on purpose (personal VS Code settings).
- `.mvn/maven.config` turns off the resolver's prefix filter: an old POM (`javax.annotation-api` via `jvnet-parent`)
  declares a repository with an expired certificate, and Maven warned on every `17-quality` build.
- `17-quality` verify prints one PMD warning ("Adding current platform jrt-fs.jar"): harmless, the platform is JDK 21.
  Its test classpath excludes Checkstyle's Saxon 13 because PMD 7 needs Saxon 12.
- `./mvnw -q` hides compiler warnings: check "zero warnings" with a plain `./mvnw clean verify` and grep `[WARNING]`.
  The only expected ones are that PMD line and the skipped test of `junit` (aborted on purpose).
- `26-java25` compiles with `-Xlint:-preview`: preview is the section's topic, and `@SuppressWarnings("preview")`
  cannot reach imports or classes compiled with preview. Every other `-Xlint` check stays on.
- `12-data` declares `spotbugs-annotations` and `error_prone_annotations` as `provided`: JDBI's classes use them, and
  without the jars javac warns "Cannot find annotation method".

- `10-gui` runs headless in `verify`; tests that open windows carry `@Tag("window")` and run with `-Pwindows`. JavaFX comes
  from `org.openjfx` (the 21 line), and its lesson must work on JDKs with and without bundled JavaFX.
- `04-jvm-internals/.../interpreter` is the 🐉 final boss: stubs on purpose. Its tests carry `@Tag("boss")`, outside `verify`.
  Don't solve it unless asked. It has no `Main` because it is not a lesson.

## Git

- Don't commit or push unless the user asks. The remote is `origin` (GitHub, public); push tags explicitly (`git push origin main --tags`).
- No attribution lines: never add `Co-Authored-By` (or "Generated with") to commits, tags or PRs.
- One commit per batch of work; an annotated tag when a phase closes (`phase-b0`, …), as in `CHECKLIST.md`.
