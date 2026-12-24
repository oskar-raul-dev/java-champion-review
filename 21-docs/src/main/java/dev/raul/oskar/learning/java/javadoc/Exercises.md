# Ejercicios: documentación del código y su HTML

<!-- toc -->
## Índice

- [Ejercicios: documentación del código y su HTML](#ejercicios-documentación-del-código-y-su-html)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `javadoc` · **Guía:** [`docs/lessons/21-docs/01-javadoc.md`](../../../../../../../../../../docs/lessons/21-docs/01-javadoc.md) ·
> **Dónde se resuelven:** `javadoc/practice/ExNN<Nombre>.java` (fuentes a documentar, taglets y doclets) y su prueba en
> `src/test/java/.../javadoc/practice/ExNN<Nombre>Test.java`, que corre javadoc con el helper `JavadocTest.javadoc` ·
> **Correr:** `./mvnw -f 21-docs/pom.xml test -Dtest='**/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[10]`…`[23]` = versión. Esta lección no es de la ruta corta: no tiene 🎯.
> javadoc corre dentro del mismo proceso (`ToolProvider`); los taglets y doclets se pasan con `-tagletpath` y
> `-docletpath target/classes`. `maven-javadoc-plugin` y Asciidoctor se fijan en `docs/Versions.md` al usarlos.

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿`@apiNote`, `@implNote` o `@implSpec`?** Explica las tres con `Catalog` y con un ejemplo del propio JDK
(`Object.hashCode`, `AbstractList`).
- Casos: `tagsBecomeSections` explicada. En `NOTAS.md`: la respuesta (para quien usa, para quien implementa una
  subclase, sobre esta implementación).

**02 🟢 Documenta una clase sin documentar.** Toma una clase del curso sin Javadoc y documéntala hasta que `-Xdoclint:all` no avise
nada.
- Casos: javadoc con `-Xdoclint:all` termina sin avisos sobre tu clase.

**03 🟢 `{@link}` frente a `{@linkplain}` y `{@code}`.** Escribe un comentario con los tres y mira el HTML.
- Casos: `{@link}` sale en fuente de código y enlazado; `{@linkplain}`, enlazado en texto normal; `{@code}`, sin
  enlace.

**04 🟢 `{@value}` e `{@inheritDoc}`.** Una constante citada con `{@value}` y una subclase que hereda y amplía la documentación
con `{@inheritDoc}`.
- Casos: el HTML de la subclase contiene el texto heredado y el nuevo.

**05 🟢 🎤 ¿Cómo evitas que un ejemplo en Javadoc se desactualice?** Usa `{@snippet}` externo con regiones y compílalo (como
`snippet-files/CatalogExample.java`).
- Casos: `aSnippetWithAnUnknownRegionFails` y un cambio de API que rompe la compilación del fragmento. En `NOTAS.md`: la
  respuesta.

**06 🟢 `package-info` y `overview.html`.** Agrega una página de resumen con `-overview` y documentación de paquete.
- Casos: `index.html` muestra el resumen; la página del paquete, su descripción.

**07 🟢 Deprecación completa.** Depreca un método con `@deprecated` y `@Deprecated(since, forRemoval)` y comprueba los avisos en
`javac` y el HTML.
- Casos: el HTML marca "for removal"; compilar a un cliente da el aviso `removal`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 `{@snippet}` a fondo.** Usa `@highlight` con `regex` y `type="italic"`, `@replace` y `@link` dentro de un fragmento.
- Casos: el HTML contiene el resaltado, el reemplazo y el enlace.

**09 🟡 🎤 ¿Qué revisa `-Xdoclint`?** Provoca un error de cada grupo (`accessibility`, `html`, `missing`, `reference`, `syntax`)
y apaga uno con `-Xdoclint:all,-missing`.
- Casos: un caso por grupo con su mensaje. En `NOTAS.md`: la respuesta y cuándo usarlo en `javac`.

**10 🟡 Módulos documentados.** Genera el Javadoc de los módulos de `07-modules` con `--module-source-path` y documenta su
`module-info.java`.
- Casos: la página del módulo lista sus paquetes exportados.

**11 🟡 `maven-javadoc-plugin`.** Configura el plugin en `21-docs` con `-tag` para `apiNote`/`implSpec`/`implNote`, el taglet y la
hoja de estilos, y genera `javadoc:jar`.
- Casos: el JAR de Javadoc contiene el mismo HTML que `JavadocTest`.

**12 🟡 Un taglet en línea.** Un taglet en línea `{@sku CAF-0001}` que pinte el SKU con un enlace a una página de catálogo.
- Casos: el HTML contiene el enlace generado.

**13 🟡 🎤 ¿Doclet o post-procesar el HTML?** Compara cambiar la salida con un doclet, con un taglet o post-procesando el HTML.
- En `NOTAS.md`: la respuesta con un ejemplo de cada uno.

**14 🟡 Encabezados y pies.** Personaliza `-header`, `-footer`, `-bottom`, `-top`, `-doctitle` y `-windowtitle`, y anota cuáles
existen en JDK 21 y en 25.
- Casos: cada texto aparece en el HTML; en `NOTAS.md`, la tabla por JDK.

**15 🟡 Javadoc en Markdown [23].** Escribe la documentación de una clase con `///` (Markdown) en `26-java25` y compárala con la de
HTML (lección `language25`).
- En `NOTAS.md`: el antes y el después.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Cobertura de documentación en el build.** Usa `CoverageDoclet` en el build de una sección y haz fallar el build si la
cobertura baja de un umbral.
- Casos: un método público nuevo sin comentario rompe el build.

**17 🟠 🎤 El modelo de `javax.lang.model` y `DocTrees`.** Extiende el doclet para listar las etiquetas `@throws` de cada método y
comprobar que coinciden con las excepciones declaradas.
- Casos: un método que declara `IOException` sin documentarla aparece en el reporte. En `NOTAS.md`: cómo recorre el doclet
  el modelo.

**18 🟠 Un índice JSON.** Un doclet que escriba un índice JSON con clases, métodos y su resumen, para un buscador propio.
- Casos: el JSON tiene una entrada por método público con su `@summary` o primera oración.

**19 🟠 Maven Site.** Genera el sitio de `21-docs` con `site` y reportes (Javadoc, Surefire, JaCoCo).
- Casos: el sitio enlaza los tres reportes.

**20 🟠 AsciiDoc.** Escribe la guía de una lección en AsciiDoc con Asciidoctor y genera HTML con fragmentos incluidos desde el
código.
- Casos: el HTML contiene el fragmento real, con la región incluida por etiqueta.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 La documentación como parte de la API.** Defiende qué documentar (contratos, efectos, hilos, nulidad) y qué no, con
ejemplos del JDK y del curso.
- En `NOTAS.md`: la respuesta de entrevista.

**22 🔴 Un doclet que genere pruebas.** Un doclet que lea `{@snippet}` marcados como ejecutables y genere una prueba JUnit por
fragmento.
- Casos: las pruebas generadas corren y fallan si el fragmento ya no compila.

**23 🔴 Documentación de una API REST.** Documenta el adaptador HTTP de `architecture` con OpenAPI (a mano o con una librería) y
genera la página.
- En `NOTAS.md`: el archivo OpenAPI y cómo se mantiene en sincronía con el código.

**24 🔴 Enlaces que no se rompen.** Un verificador de los enlaces del Javadoc generado (internos y externos) en el build, como
`scripts/check-guide-links.sh` para las guías.
- Casos: un `{@link}` a un método borrado rompe el build.

**25 🔴 La plantilla completa.** Un tema propio para el Javadoc del curso (colores del README, logotipo, modo oscuro) con hoja de
estilos, recursos e insignias del taglet.
- En `NOTAS.md`: capturas en texto y la lista de opciones usadas.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Doclet de índice, taglet `@java` y hoja de estilos.** Un doclet propio que genere el índice de lecciones en Markdown, más
un taglet `@java` que pinte la versión como insignia y una hoja de estilos del repo.
- Requisitos: el doclet recorre los paquetes de las lecciones y escribe una tabla Markdown (lección, resumen del
  `package-info`, versión mínima con `@java`); el taglet de la lección ampliado para varias versiones (`@java 21 25`);
  una hoja de estilos con las insignias; un perfil de Maven en `21-docs` que lo genere todo.
- **Se verifica con:** pruebas que corren el doclet sobre tres paquetes de ejemplo (tabla esperada), el taglet con una y
  dos versiones, y el HTML generado con la hoja de estilos enlazada.

[↑ Volver al índice](#índice)
