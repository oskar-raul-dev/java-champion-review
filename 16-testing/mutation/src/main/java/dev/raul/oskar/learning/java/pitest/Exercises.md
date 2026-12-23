# Ejercicios: pruebas de mutación con PIT

<!-- toc -->
## Índice

- [Ejercicios: pruebas de mutación con PIT](#ejercicios-pruebas-de-mutación-con-pit)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `pitest` · **Guía:** [`docs/lessons/16-testing/04-pitest.md`](../../../../../../../../../../../docs/lessons/16-testing/04-pitest.md) ·
> **Dónde se resuelven:** `mutation/src/main/java/.../pitest/practice/ExNN<Nombre>.java` y su prueba en
> `mutation/src/test/java/.../pitest/practice/ExNN<Nombre>Test.java` · **Correr PIT:**
> `./mvnw -f 16-testing/pom.xml -pl mutation test-compile org.pitest:pitest-maven:mutationCoverage` (reporte en
> `mutation/target/pit-reports/index.html`)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Esta lección no es de la ruta corta: no tiene 🎯. PIT 1.31.1 y
> `pitest-junit5-plugin` 1.2.3 ya están en `mutation` (funcionan con JUnit 6). Para mutar tus clases de `practice/`,
> cambia `targetClasses` y `targetTests` en la línea de comandos (`-DtargetClasses=... -DtargetTests=...`) o usa el
> helper `PitestTest.pit`.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué el 90 % de cobertura no garantiza buenas pruebas?** Explica con `ShippingRulesWeakSuite` y la respuesta de
entrevista.
- Casos: la suite débil tiene 100 % de líneas y menos del 50 % de mutantes muertos (`PitestTest`). En `NOTAS.md`: qué
  mide cada número.

**02 🟢 Lee el reporte.** Corre PIT sobre `ShippingRules` y, en el reporte HTML, encuentra cada mutante de la línea 32
(`subtotalCents >= FREE_FROM_CENTS`) y la prueba que lo mató.
- En `NOTAS.md`: la tabla mutante → prueba que lo mata.

**03 🟢 Mata los mutantes de la suite débil.** Copia `ShippingRulesWeakSuite` a `practice/` y agrega aserciones hasta que solo
sobrevivan los equivalentes, una por una, anotando qué mutante mató cada una.
- Casos: el puntaje de tu suite iguala al de `ShippingRulesTest`.

**04 🟢 Cada mutador por defecto.** Escribe una clase pequeña con un ejemplo para cada mutador del grupo `DEFAULTS`, y una
prueba que mate cada mutante.
- Casos: PIT reporta 100 %; en un comentario por método, cuál es el mutante.

**05 🟢 🎤 ¿Qué es un mutante sobreviviente y uno equivalente?** Explica con los tres sobrevivientes de `ShippingRulesTest` por
qué no se pueden matar.
- Casos: `theEquivalentMutantReallyBehavesTheSame`, extendida a los dos equivalentes de `costCents`. En `NOTAS.md`: la
  respuesta y qué revelan del código.

**06 🟢 Elimina el código que revelan los equivalentes.** Simplifica `costCents` quitando la rama del primer kilo (los
equivalentes muestran que sobra) y vuelve a correr PIT.
- Casos: las mismas pruebas pasan; PIT deja de reportar los dos equivalentes de la línea 34.

**07 🟢 Sin cobertura.** Agrega a `ShippingRules` un método que ninguna prueba llame y mira cómo aparece en el reporte.
- Casos: sus mutantes salen como `NO_COVERAGE`; en un comentario, la diferencia con `SURVIVED`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 `STRONGER` y `ALL`.** Corre PIT con los grupos `STRONGER` y `ALL` sobre `ShippingRules` y compara los mutantes nuevos.
- En `NOTAS.md`: cuántos mutantes genera cada grupo, cuáles sobreviven y si vale la pena matarlos.

**09 🟡 🎤 ¿Cómo funciona PIT por dentro?** Describe el recorrido: cobertura por prueba, mutación de bytecode con ASM, *minions*
y selección de pruebas.
- Casos: `pitOnlyRunsTheTestsThatCoverEachMutant` con números; en `NOTAS.md`, la respuesta y por qué no recompila.

**10 🟡 Tiempos de espera.** Una clase con un bucle que un mutante vuelve infinito (`i++` → `i--`) y cómo PIT lo marca
`TIMED_OUT`.
- Casos: el mutante sale como `TIMED_OUT` (cuenta como muerto); en un comentario, `timeoutConstant` y
  `timeoutFactor`.

**11 🟡 `avoidCallsTo` y `excludedMethods`.** Agrega logging con `System.Logger` a `ShippingRules` y evita que PIT genere
mutantes inútiles sobre esas llamadas.
- Casos: sin la configuración, mutantes sobre el logging; con ella, ninguno.

**12 🟡 Mutación en una lección del curso.** Corre PIT sobre otra lección (por ejemplo `strings` o `collections`) con su suite
y anota el puntaje.
- En `NOTAS.md`: el puntaje, los tres sobrevivientes más interesantes y si son equivalentes.

**13 🟡 🎤 ¿Cómo meterías PIT en el CI sin que tarde una hora?** Configura el análisis incremental (`withHistory`) y mide la
segunda corrida.
- Casos: la segunda corrida sin cambios tarda mucho menos (anota los tiempos). En `NOTAS.md`: la respuesta
  (incremental, solo lo cambiado, hilos, límites).

**14 🟡 Umbrales.** Configura `mutationThreshold` y `coverageThreshold` para que el build falle si alguien agrega código sin
pruebas.
- Casos: un método nuevo sin pruebas rompe el build; con sus pruebas, pasa.

**15 🟡 Pruebas parametrizadas y mutación.** Reescribe `ShippingRulesTest` como `@ParameterizedTest` con una tabla de casos y
compara el puntaje.
- Casos: el mismo puntaje con menos código; en un comentario, qué casos de la tabla son los que matan.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Descartes.** Corre Descartes (*extreme mutation*) sobre una lección y encuentra los *pseudo-tested methods*.
- En `NOTAS.md`: los métodos pseudoprobados encontrados y la aserción que faltaba en cada uno.

**17 🟠 🎤 Cobertura frente a mutación en entrevista.** Compara JaCoCo (lección `coverage`) y PIT sobre la misma suite y prepara
la respuesta "¿qué métrica pedirías en un equipo?".
- En `NOTAS.md`: los dos números y la respuesta.

**18 🟠 `scmMutationCoverage`.** Configura PIT para mutar solo las clases cambiadas en el último commit (goal
`scmMutationCoverage`).
- Casos: después de cambiar una clase, solo esa se muta (anota el log).

**19 🟠 PIT en Gradle.** Configura el plugin `info.solidsoft.pitest` en un proyecto de `19-gradle` y compara el reporte con el
de Maven.
- Casos: el mismo puntaje en los dos builds.

**20 🟠 Mutantes equivalentes clásicos.** Escribe cinco mutantes equivalentes conocidos (en bucles, cachés, `Math.max`,
`hashCode`) y prueba que no se pueden matar.
- Casos: una prueba por mutante que compara la versión original con la mutada en todo el dominio.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Defiende el puntaje.** Para una lección con más de 50 mutantes, explica cada sobreviviente: matarlo, aceptarlo como
equivalente o aceptarlo por costo.
- En `NOTAS.md`: la tabla con la decisión y su razón; la respuesta de entrevista sobre "100 % de mutantes".

**22 🔴 Un mutador propio.** Implementa un `MethodMutatorFactory` que cambie `BigDecimal.ROUND_HALF_UP` por `HALF_DOWN` (o
`RoundingMode` en general) y regístralo como plugin.
- Casos: tu mutador aparece en el reporte y una prueba de redondeo lo mata.

**23 🔴 Mutación manual frente a PIT.** Compara diez mutantes que introduzcas a mano (lección `testingtools`, ejercicio 23) con
los de PIT sobre la misma clase.
- En `NOTAS.md`: cuáles genera PIT, cuáles no y por qué.

**24 🔴 Mutación y concurrencia.** Corre PIT sobre una clase concurrente (`concurrentcollections`) y explica los mutantes que
dan resultados inestables.
- En `NOTAS.md`: los mutantes inestables y cómo se configuran o excluyen.

**25 🔴 Rendimiento de PIT.** Mide el tiempo de PIT sobre una sección completa con 1, 2, 4 y 8 hilos, con y sin historial.
- En `NOTAS.md`: la tabla de tiempos y la configuración recomendada para el CI del curso.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ 100 % de mutantes muertos e incremental en el build.** Lleva una lección del repo a 100 % de mutantes muertos (salvo
equivalentes documentados) y mete PIT incremental en el build.
- Requisitos: elige una lección con al menos 40 mutantes; mata cada sobreviviente con una aserción comentada (qué
  mutante mata); documenta cada equivalente con una prueba que compare original y mutante; configura PIT con
  historial, umbral y solo la lección elegida en un perfil `mutation` de su sección.
- **Se verifica con:** el reporte de PIT al 100 % de los no equivalentes, `./mvnw -P mutation verify` que falla si baja el
  puntaje, una segunda corrida sin cambios más rápida que la primera y un `NOTAS.md` con el antes y el después.

[↑ Volver al índice](#índice)
