# 10 · `datetime` — `java.time` bien usado

<!-- toc -->
## Índice

- [10 · `datetime` — `java.time` bien usado](#10--datetime--javatime-bien-usado)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Los tipos y cuándo usar cada uno](#1-los-tipos-y-cuándo-usar-cada-uno)
    - [2. `Duration` frente a `Period`](#2-duration-frente-a-period)
    - [3. Zonas y horario de verano](#3-zonas-y-horario-de-verano)
    - [4. Formatear y parsear](#4-formatear-y-parsear)
    - [5. `Clock` inyectado](#5-clock-inyectado)
    - [6. El mundo de antes](#6-el-mundo-de-antes)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `02-language` · **Paquete:** `dev.raul.oskar.learning.java.datetime` · **Lección:** 17 de 79
**Enlaces:** [temario](../../Temario.md#02--datetime--javatime-bien-usado) · [ejercicios](../../../02-language/src/main/java/dev/raul/oskar/learning/java/datetime/Exercises.md) · [código](../../../02-language/src/main/java/dev/raul/oskar/learning/java/datetime/) · [pruebas](../../../02-language/src/test/java/dev/raul/oskar/learning/java/datetime/DatetimeTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué tipo de `java.time` usar para cada dato, por qué un día no siempre dura 24 horas, qué hace `ZonedDateTime` con
las horas que no existen o se repiten en el cambio de horario, las trampas de los patrones de formato (`YYYY`,
`yyyy` y `uuuu`), cómo probar código que depende de "ahora" con un `Clock` y por qué `Date` y `SimpleDateFormat` se
quedaron en el pasado.

[↑ Volver al índice](#índice)

## Teoría

### 1. Los tipos y cuándo usar cada uno

| Tipo | Qué es | En la Tienda |
|---|---|---|
| `Instant` | Un punto en la línea de tiempo (UTC, nanosegundos) | El momento de un pago o de un pedido: se guarda y se compara |
| `LocalDate` | Una fecha sin hora ni zona | Fecha de nacimiento, día festivo |
| `LocalTime` | Una hora sin fecha ni zona | El corte de las 14:00 |
| `LocalDateTime` | Fecha y hora sin zona: **no es un instante** | Casi nunca; "las 10:00" sin zona no dice cuándo |
| `ZonedDateTime` | Fecha, hora y zona con reglas (`America/New_York`) | Mostrar al cliente, reglas de negocio locales |
| `OffsetDateTime` | Fecha, hora y offset fijo (`-05:00`) | Protocolos y bases de datos |
| `Duration` / `Period` | Cantidad de tiempo en segundos / en días, meses y años | Plazo de un timeout / antigüedad de un cliente |

La regla del caso de la Tienda: **instantes en UTC** para guardar, y la zona solo al final, para mostrar o para una
regla local. `TimeTypes.sameInstant`: el mismo `Instant` es una hora distinta en CDMX y en Nueva York.
`TimeTypes.interpret`: el mismo `LocalDateTime` son instantes distintos según la zona
(`aLocalDateTimeNeedsAZoneToBecomeAnInstant`).

### 2. `Duration` frente a `Period`

`Period` cuenta **días de calendario**; `Duration` cuenta **segundos**. Casi siempre coinciden, salvo el día del cambio
de horario. El sábado 13 de marzo de 2027 a las 12:00 en Nueva York, `+ P1D` da el domingo a las 12:00, y
`+ PT24H` da el domingo a las 13:00, porque ese domingo dura 23 horas (`aDayIsNotAlways24HoursLong`). Para la edad o
la antigüedad, `Period.between` (años, meses y días), no días divididos entre 365
(`periodBetweenDatesIsCalendarAware`).

### 3. Zonas y horario de verano

Una zona (`ZoneId`) tiene **reglas** que cambian con los años; un offset (`ZoneOffset`) es un número fijo. En el
cambio de horario:

- **Hueco** (primavera): el 14 de marzo de 2027 a las 02:00, Nueva York salta a las 03:00. Pedir las 02:30 da las
  **03:30** con `-04:00` (`aMissingLocalTimeMovesForward`).
- **Solapamiento** (otoño): el 1 de noviembre de 2026, de 01:00 a 02:00 pasa dos veces. `ZonedDateTime` elige el
  offset **anterior** (`-04:00`) y `withLaterOffsetAtOverlap()` da el posterior (`-05:00`): una hora de diferencia
  (`aRepeatedLocalTimeHasTwoInstants`).

Las reglas cambian por decisión política. **México eliminó el horario de verano en 2022** (salvo la frontera norte):
el almacén estaba en `-05:00` en julio de 2021 y está en `-06:00` en julio de 2026
(`mexicoDroppedDaylightSavingIn2022`). La base de zonas del JDK (tzdata) lo sabe; un offset fijo guardado en datos o
en configuración, no. Por eso se guarda la zona, no el offset, y se actualiza la JDK (o su tzdata).

→ [`ZonedDateTime` (Java SE 21)][zoned]

### 4. Formatear y parsear

`DateTimeFormatter` es inmutable y seguro entre hilos: se crea una vez y se reusa. Dos trampas de los patrones:

- **`YYYY`** es el año de la **semana ISO**. El 28 de diciembre de 2026 cae en la semana 1 de 2027, así que `YYYY`
  imprime 2027 (`bigYIsTheWeekBasedYear`): el error que aparece cada fin de año en algún sistema.
- **`yyyy`** es el año **de la era**. Con `ResolverStyle.STRICT` no alcanza para armar una fecha sin la era (`G`).
  El patrón correcto es **`uuuu`**, el año proléptico (`strictParsingNeedsUuuu`).

`STRICT` rechaza fechas imposibles (29 de febrero de 2026, 31 de abril). El modo por defecto, `SMART`, ajusta el 30 de
febrero al 28 (`smartResolvesTheEndOfAShortMonth`). Los nombres de meses y días dependen del `Locale`
(`namesDependOnTheLocale`: "miércoles 23 de diciembre de 2026").

### 5. `Clock` inyectado

`Instant.now()`, `LocalDate.now()` y compañía leen el reloj del sistema, y una prueba no puede fijarlo. Con un
`Clock` inyectado, la prueba elige el instante. `Shipping` recibe uno y decide si un pedido sale hoy: el corte es a
las 14:00 **en la zona del almacén**. A las 19:59 UTC (13:59 en CDMX) sale y a las 20:00 UTC ya no
(`theCutoffIsInTheWarehouseZone`). Lo mismo con domingos y festivos (`sundaysAndHolidaysDoNotShip`). En producción
se pasa `Clock.systemUTC()`; en las pruebas, `Clock.fixed(...)` o un reloj que se adelanta a mano (lección
`resilience`).

### 6. El mundo de antes

| Problema | En `java.util` | En `java.time` |
|---|---|---|
| Mutabilidad | `Date.setTime` cambia el objeto para todos (`aDateIsMutable`) | Todo inmutable |
| Meses | `Calendar.MONTH` empieza en 0: diciembre es 11 (`calendarMonthsStartAtZero`) | `Month.DECEMBER`, `getMonthValue()` = 12 |
| Zona implícita | `Date.toString` usa la zona de la JVM | La zona es explícita |
| Hilos | `SimpleDateFormat` compartido da fechas equivocadas o excepciones (`aSharedSimpleDateFormatBreaksUnderConcurrency`) | `DateTimeFormatter` es seguro |

Para cruzar entre los dos mundos: `Date.toInstant()` y `Date.from(instant)`, `GregorianCalendar.toZonedDateTime()`,
`Timestamp.toLocalDateTime()` (`conversionsBetweenBothWorlds`). Desde JDBC 4.2, los drivers aceptan los tipos de
`java.time` directamente.

→ [JSR 310 en el tutorial de Java][tutorial]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 02-language/pom.xml exec:java -Dlesson=datetime            # DST, días de 23 horas, YYYY
./mvnw -f 02-language/pom.xml test -Dtest='DatetimeTest'              # las pruebas de la lección
./mvnw -f 02-language/pom.xml test -Dtest='**/datetime/**/*Test'      # la lección y tus ejercicios de practice/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `TimeTypes.java`: los tipos y `Duration` frente a `Period`.
2. `Dst.java`: hueco, solapamiento y México.
3. `Formats.java`: `YYYY`, `yyyy`, `uuuu`, `STRICT`.
4. `Shipping.java`: el `Clock`.
5. `Legacy.java`: lo viejo y los puentes.
6. `DatetimeTest.java`; luego `Main`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `TimeTypes.java` | Instante frente a hora local, `Period` frente a `Duration` | `sameInstant`, `addOneDayBothWays`, `interpret`, `between` | `DatetimeTest.Types` |
| `Dst.java` | Hueco y solapamiento, México sin horario de verano | `inTheGap`, `inTheOverlap`, `warehouseOffsetInJuly`, `observesDst` | `DatetimeTest.DaylightSaving` |
| `Formats.java` | Patrones, `STRICT` frente a `SMART`, `Locale` | `ISO_STRICT`, `format`, `parseStrict`, `parseSmart`, `spanishLong` | `DatetimeTest.Formatting` |
| `Shipping.java` | Corte con `Clock` en la zona del almacén | `shipsToday`, `isWorkingDay`, `nextWorkingDay` | `DatetimeTest.InjectedClock` |
| `Legacy.java` | `SimpleDateFormat` entre hilos, puentes con `java.util` y `java.sql` | `parseConcurrently`, `toInstant`, `toZoned`, `calendarMonthOf`, `fromTimestamp` | `DatetimeTest.TheOldWorld` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Tutorial de Date-Time][tutorial] (docs.oracle.com): los tipos de JSR 310 y cuándo usar cada uno.
- [`ZonedDateTime`][zoned] y [`DateTimeFormatter`][formatter] (docs.oracle.com, Java SE 21): huecos, solapamientos y
  la tabla de patrones.

**Artículos**

- [Jon Skeet, *Storing UTC is not a silver bullet*][skeet]: cuándo guardar la zona y no solo el instante.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 20 pruebas (`DatetimeTest`); 25 ejercicios (6 🎤) y su ⚡ (calendario de entregas); 0 resueltos
  en `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[tutorial]: https://docs.oracle.com/javase/tutorial/datetime/index.html
[zoned]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/ZonedDateTime.html
[formatter]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/format/DateTimeFormatter.html
[skeet]: https://codeblog.jonskeet.uk/2019/03/27/storing-utc-is-not-a-silver-bullet/
