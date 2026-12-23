# Ejercicios: `java.time` bien usado

<!-- toc -->
## Índice

- [Ejercicios: `java.time` bien usado](#ejercicios-javatime-bien-usado)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `datetime` · **Guía:** [`docs/lessons/02-language/10-datetime.md`](../../../../../../../../../../docs/lessons/02-language/10-datetime.md) ·
> **Dónde se resuelven:** `datetime/practice/ExNN<Nombre>.java` y su prueba en
> `src/test/java/.../datetime/practice/ExNN<Nombre>Test.java` · **Correr:**
> `./mvnw -f 02-language/pom.xml test -Dtest='**/datetime/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[8]`/`[9]` = versión de Java · `EJ-NN` = ítem de *Effective Java*. Esta
> lección no es de la ruta corta: no tiene 🎯. Todo lo que depende de "ahora" recibe un `Clock`; las pruebas usan
> `Clock.fixed` en el instante que les interesa. Las fechas de horario de verano son las reales de la base de zonas
> del JDK (Nueva York cambia el segundo domingo de marzo y el primero de noviembre).

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué no `Date`?** Demuestra con pruebas cuatro defectos de `java.util.Date` y `Calendar`: mutabilidad,
meses desde 0, `toString` con la zona de la JVM y `SimpleDateFormat` no seguro entre hilos.
- Casos: una prueba por defecto. En un comentario: qué tipo de `java.time` reemplaza a cada uso.

**02 🟢 El tipo correcto.** Para diez datos de la Tienda (fecha de nacimiento, momento del pago, hora de corte,
duración de una promoción, fecha de entrega prometida…) elige el tipo de `java.time` y guárdalo en un record.
- Firma: `record OrderTimes(...)` con los tipos elegidos
- Casos: una prueba por campo que muestra por qué otro tipo sería un error (por ejemplo, un `LocalDateTime` para el
  momento del pago se interpreta distinto en dos servidores).

**03 🟢 `Duration` frente a `Period`.** Suma "un mes" a fechas de fin de mes (31 de enero, 29 de febrero) y "30 días" a
las mismas, y compara.
- Casos: `plusMonths(1)` del 31 de enero da 28 o 29 de febrero; `plusDays(30)` da otra fecha; `Duration.ofDays(1)` no
  se puede sumar a una `LocalDate` (`UnsupportedTemporalTypeException`).

**04 🟢 Edad exacta.** La edad de un cliente en años con `Period.between` y la cantidad de días con
`ChronoUnit.DAYS.between`.
- Firma: `static int age(LocalDate birth, Clock clock)`
- Casos: el día del cumpleaños, el día anterior, nacidos el 29 de febrero en un año no bisiesto.

**05 🟢 🎤 `yyyy` frente a `YYYY` frente a `uuuu`.** Muestra con pruebas los tres y el error de fin de año.
- Casos: el 28, 29, 30 y 31 de diciembre de 2026 con `YYYY`; `yyyy` con `STRICT` falla al parsear y `uuuu` no.

**06 🟢 Zonas, no offsets.** Guarda una cita a las 10:00 en `America/New_York` como `ZonedDateTime` y como
`OffsetDateTime` con `-05:00`, y muévela a julio.
- Casos: la zonal queda a las 10:00 locales (con `-04:00`); la de offset fijo queda a las 11:00 locales. En un
  comentario: cuándo usar `OffsetDateTime` (protocolos, bases de datos).

**07 🟢 Formatear para personas.** Formatea una fecha y hora para un cliente de México y uno de EE. UU., en su idioma y
su zona, con `FormatStyle.MEDIUM`.
- Casos: el mismo instante se muestra distinto; el texto incluye la abreviatura de la zona cuando corresponde.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Corte con `Clock`.** Extiende `Shipping` con la fecha de envío: hoy si es antes de las 14:00 de un día hábil, o
el siguiente día hábil.
- Firma: `LocalDate shipDate()`
- Casos: lunes 13:59 → lunes; lunes 14:00 → martes; sábado 15:00 → lunes (el domingo no hay envíos); viernes 14:00
  antes de un lunes festivo → martes.

**09 🟡 🎤 El día del cambio de horario.** Un trabajo programado "todos los días a las 02:30" en Nueva York. ¿Qué pasa
el día que esa hora no existe y el día que existe dos veces?
- Firma: `static List<ZonedDateTime> runs(LocalDate from, LocalDate to, LocalTime at, ZoneId zone)`
- Casos: en marzo corre a las 03:30 (o se salta, según decidas: anótalo); en noviembre corre una sola vez, no dos.
  En un comentario: por qué los cron en UTC evitan el problema y qué rompen.

**10 🟡 Duración real de un turno.** Un turno de 22:00 a 06:00 en Nueva York, en las noches de cambio de horario.
- Firma: `static Duration shift(LocalDate start, ZoneId zone)`
- Casos: 8 horas normalmente, 7 en la noche de marzo y 9 en la de noviembre.

**11 🟡 Parsear lo que llega.** Parsea fechas de un CSV con formatos mezclados (`23/12/2026`, `2026-12-23`,
`Dec 23, 2026`) con un `DateTimeFormatterBuilder` y secciones opcionales.
- Firma: `static LocalDate parseFlexible(String text)`
- Casos: los tres formatos; uno inválido lanza con el texto original en el mensaje.

**12 🟡 `TemporalAdjusters`.** El último día hábil del mes, el primer lunes, el siguiente viernes y el último día del
trimestre.
- Firma: un `TemporalAdjuster` propio `nextWorkingDay(Set<LocalDate> holidays)`
- Casos: cada ajustador en un mes con festivo al final.

**13 🟡 🎤 Guardar fechas en la base.** ¿`TIMESTAMP` o `TIMESTAMP WITH TIME ZONE`? Guarda y lee un `Instant`, un
`LocalDateTime` y un `OffsetDateTime` con JDBC en H2 (lección `persistence`).
- Casos: el `Instant` vuelve igual aunque cambie la zona de la JVM (`TimeZone.setDefault` en la prueba, restaurada
  al final); el `LocalDateTime` no tiene zona y se interpreta según quien lo lea.

**14 🟡 Semanas ISO.** Agrupa ventas por semana ISO (año de la semana + número de semana) y muestra un pedido del 28 de
diciembre de 2026 en la semana 2027-W01.
- Firma: `static Map<String, Long> salesByIsoWeek(List<Sale> sales)`
- Casos: los bordes de año; usa `IsoFields.WEEK_BASED_YEAR` y `WEEK_OF_WEEK_BASED_YEAR`.

**15 🟡 `SimpleDateFormat` arreglado.** Tres formas de arreglar un `SimpleDateFormat` compartido: `ThreadLocal`, una
instancia por llamada y migrar a `DateTimeFormatter`.
- Casos: las tres pasan la prueba concurrente de la lección; mide el costo de cada una.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Reloj controlable.** Un `Clock` de pruebas que se puede adelantar (como el `ManualClock` de `resilience`) y un
servicio de expiración de carritos que lo usa.
- Firma: `final class MutableClock extends Clock` y `final class CartExpiry`
- Casos: un carrito expira a los 30 minutos exactos de inactividad; actividad a los 29 minutos lo renueva.

**17 🟠 🎤 "¿A qué hora le llega el pedido?"** Una promesa de entrega en la zona del cliente: corte en la del almacén,
tránsito en días hábiles y llegada a las 20:00 locales del cliente, para clientes en tres zonas.
- Firma: `static ZonedDateTime promise(Instant orderedAt, ZoneId customer, int transitDays)`
- Casos: un pedido de las 13:59 en CDMX para Nueva York; uno de las 14:01; uno que cruza un fin de semana. La
  respuesta de entrevista en `NOTAS.md`: qué se guarda, en qué zona y por qué.

**18 🟠 Actualizar la base de zonas.** Muestra qué versión de tzdata trae tu JDK (`java.time.zone.ZoneRulesProvider`) y
explica qué pasa cuando un país cambia sus reglas (como México en 2022) y la JDK no está actualizada.
- En `NOTAS.md`: la versión, la herramienta `tzupdater` y el riesgo de los offsets fijos en datos guardados.

**19 🟠 Intervalos de tiempo.** Un `record Interval(Instant start, Instant end)` con `overlaps`, `contains`,
`intersection` y la fusión de intervalos solapados.
- Casos: bordes cerrados y abiertos (decide y documenta); intervalos que se tocan; intervalos vacíos.

**20 🟠 Calendario fiscal.** Un año fiscal que empieza el 1 de abril y semanas que empiezan en domingo: un
`TemporalField` o un cálculo propio para el trimestre fiscal de una fecha.
- Casos: el 31 de marzo es el último día del año fiscal anterior; el 1 de abril, el primero del trimestre 1.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Migrar `Date` a `java.time` en un proyecto legado.** Un módulo con `Date`, `Calendar` y `SimpleDateFormat` en
su API pública: plan de migración sin romper a los clientes (métodos puente, deprecación, pruebas de
caracterización).
- En `NOTAS.md`: el plan; en el código, la API vieja delegando en la nueva y las pruebas de que se comportan igual.

**22 🔴 Recurrencias.** Reglas de recurrencia ("el último viernes de cada mes", "cada dos semanas los martes y jueves")
y la generación de las próximas N ocurrencias en una zona.
- Firma: `sealed interface Rule` y `static List<ZonedDateTime> next(Rule rule, ZonedDateTime from, int n)`
- Casos: meses de 4 y 5 viernes; una ocurrencia que cae en el hueco del horario de verano.

**23 🔴 Segundos intercalares y `Instant`.** Lee la documentación de `Instant` sobre la escala de tiempo de Java y
explica qué pasa con los segundos intercalares y por qué `Instant` no los cuenta.
- En `NOTAS.md`: la explicación con el ejemplo del 31 de diciembre de 2016.

**24 🔴 Rendimiento de formatear.** Mide formatear un millón de fechas con un `DateTimeFormatter` constante, con
`ofPattern` en cada llamada y con `SimpleDateFormat` por llamada (lección `memory`: presión de asignación).
- En `NOTAS.md`: los tiempos y la asignación medida con `ThreadMXBean`.

**25 🔴 Cron propio.** Un intérprete de expresiones cron de cinco campos que calcula la próxima ejecución en una zona
dada, con DST.
- Firma: `static ZonedDateTime nextRun(String cron, ZonedDateTime after)`
- Casos: `0 2 * * *` en Nueva York la noche de marzo; `*/15 * * * *`; `0 9 * * 1-5`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Calendario de entregas de la Tienda.** Días hábiles por país con festivos, horario de verano, corte a las 14:00
en la zona del almacén y promesas de entrega calculadas con un `Clock` inyectado, probado en las transiciones de DST.
- Firma: `final class DeliveryCalendar { DeliveryCalendar(Clock clock, Map<String, Set<LocalDate>> holidaysByCountry); DeliveryPromise promise(Instant orderedAt, String country, ZoneId customerZone); }`
- Requisitos: el almacén está en `America/Mexico_City` (sin horario de verano desde 2022); los clientes de EE. UU.
  en `America/New_York` (con él); el corte es de lunes a sábado; los festivos son ficticios y distintos por país; la
  promesa da el día y una ventana horaria en la zona del cliente.
- **Se verifica con:** al menos 20 casos que incluyen los días de cambio de horario de Nueva York (marzo y noviembre),
  pedidos a las 13:59 y 14:00 locales del almacén, fines de semana, festivos encadenados y un pedido hecho en 2021
  (cuando México todavía tenía horario de verano) recalculado con las reglas de ese año.

[↑ Volver al índice](#índice)
