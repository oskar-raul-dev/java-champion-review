# Ejercicios: el resto del `bin/`

<!-- toc -->
## Índice

- [Ejercicios: el resto del `bin/`](#ejercicios-el-resto-del-bin)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Tutorial:** [`06-climisc`](README.md) · **Dónde se resuelven:** scripts en `tutorials/06-climisc/practice/`
> (`exNN-<nombre>.sh`, con comprobaciones al estilo de `check.sh`) y las respuestas en `NOTAS.md`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra el tutorial · `[9]`…`[18]` = versión, `[rm N]` = removida. Solo herramientas del `bin/` de
> la JDK (y `curl`/`openssl` para comprobar desde afuera).

**Entrevista (🎤):** 01, 05, 09, 13, 17, 21.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Keystore o truststore?** Explica la diferencia con los dos almacenes del tutorial y cuál usa un servidor y cuál un
cliente en TLS.
- En `NOTAS.md`: la respuesta de entrevista.

**02 🟢 RSA y EC.** Genera una llave RSA de 3072 bits y una EC P-256 y compara tamaños de certificado y de firma.
- Script: `ex02-keys.sh` que comprueba el algoritmo de cada una con `keytool -list -v`.

**03 🟢 Cambiar contraseñas y alias.** Cambia la contraseña del almacén (`-storepasswd`) y el alias de una entrada (`-changealias`).
- Script: `ex03-change.sh` con las comprobaciones antes y después.

**04 🟢 JKS a PKCS12.** Convierte un almacén JKS a PKCS12 con `-importkeystore`.
- Script: `ex04-convert.sh` que comprueba el tipo del almacén nuevo.

**05 🟢 🎤 ¿Qué protege la firma de un JAR?** Explica qué garantiza (integridad, origen) y qué no (que el código sea bueno).
- En `NOTAS.md`: la respuesta con el experimento del JAR alterado.

**06 🟢 `jwebserver` con tipos MIME.** Sirve un directorio con HTML, CSS, JSON e imágenes y mira el `Content-Type` de cada uno.
- Script: `ex06-mime.sh` que comprueba los cuatro tipos con `curl -I`.

**07 🟢 Los módulos de cada JDK.** Compara `java --list-modules` de la JDK 11, 17, 21 y 25.
- En `NOTAS.md`: los módulos que aparecieron y desaparecieron (lección `versions`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 Una cadena de certificados.** Crea una autoridad propia, firma con ella el certificado de `localhost` (`-certreq` y
`-gencert`) e importa la cadena.
- Script: `ex08-ca.sh` que comprueba que el certificado lo emite tu autoridad.

**09 🟡 🎤 ¿Cómo confía Java en un certificado?** Muestra el `cacerts` de la JDK, agrega tu autoridad a un truststore propio y úsalo
con `-Djavax.net.ssl.trustStore`.
- Casos: un cliente que falla con `PKIX path building failed` sin el truststore y funciona con él. En `NOTAS.md`: la
  respuesta.

**10 🟡 Firmar con marca de tiempo.** Firma con una TSA (`-tsa`) y explica por qué la firma sigue siendo válida cuando el
certificado vence.
- En `NOTAS.md`: la respuesta y la salida de `jarsigner -verify -verbose`.

**11 🟡 `serialver` y la compatibilidad.** Cambia la clase `Pedido` (un campo nuevo) y compara su `serialVersionUID` antes y
después; fíjalo y deserializa un objeto viejo.
- Casos: sin fijarlo, `InvalidClassException`; fijado, funciona (lección `serialization`).

**12 🟡 RMI a mano.** Un servicio remoto mínimo registrado en `rmiregistry` y un cliente que lo llama.
- Casos: el cliente recibe la respuesta; en `NOTAS.md`, por qué RMI casi ya no se usa.

**13 🟡 🎤 ¿Qué hace `jlink` y por qué achica la imagen?** Arma una imagen con solo `java.base` y `jdk.httpserver` y compara su tamaño
con la JDK completa.
- En `NOTAS.md`: la respuesta y los tamaños.

**14 🟡 `jimage extract`.** Extrae una clase de `lib/modules` y muéstrala con `javap`.
- Script: `ex14-extract.sh` que extrae `java/lang/String.class` y comprueba su versión de bytecode.

**15 🟡 `jdeps` y `jdeprscan` fuera de la lección `versions`.** Corre los dos sobre una sección del curso.
- En `NOTAS.md`: las dependencias de módulos y las APIs deprecadas que aparecen.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 TLS con `HttpsServer`.** Sirve el sitio por HTTPS con `com.sun.net.httpserver.HttpsServer` y el almacén del tutorial.
- Casos: `curl --cacert tienda.pem` funciona; sin el certificado, falla la verificación.

**17 🟠 🎤 Diagnosticar un error de TLS.** Provoca tres errores (certificado vencido, nombre que no coincide, cadena incompleta) y
diagnostícalos con `-Djavax.net.debug=ssl:handshake`.
- En `NOTAS.md`: la respuesta con el fragmento de log de cada uno.

**18 🟠 Verificar un JAR de Maven Central.** Descarga un JAR firmado, verifica su firma con `jarsigner` y su checksum.
- En `NOTAS.md`: los pasos y qué garantiza cada uno.

**19 🟠 El cementerio en vivo.** Usa `jjs` y `native2ascii` en la JDK 8 y su reemplazo en la 21 (un motor de scripts externo, los
`.properties` en UTF-8).
- Casos: el mismo resultado con la herramienta vieja y la nueva.

**20 🟠 `jpackage`.** Empaqueta `app.jar` como instalador nativo de tu sistema (tutorial `clibuild`).
- En `NOTAS.md`: el tamaño y qué incluye el instalador.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 🎤 Rotación de certificados sin caída.** Cambia el certificado de un servidor que corre sin reiniciarlo (recargar el
`SSLContext`).
- En `NOTAS.md`: la respuesta y una prueba con dos certificados.

**22 🔴 Firmas y módulos.** Firma un JAR modular y explica qué pasa con un JAR firmado en el module path.
- En `NOTAS.md`: lo que encontraste.

**23 🔴 mTLS.** Autenticación mutua: el servidor pide certificado al cliente, con dos almacenes cruzados.
- Casos: el cliente sin certificado es rechazado; con él, entra.

**24 🔴 Un `keytool` mínimo.** Con `java.security.KeyStore` y `KeyPairGenerator`, reproduce `-genkeypair`, `-list` y
`-exportcert`.
- Casos: el almacén que generas lo lee `keytool -list`.

**25 🔴 Inventario de una JDK.** Un script que liste herramientas, módulos y tamaño de una JDK y compare dos versiones.
- Script: `ex25-inventario.sh` sobre la JDK 17 y 21.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Tienda servida en HTTPS de punta a punta con la CLI.** Almacén y certificado con `keytool`, JAR firmado y verificado con
`jarsigner`, sitio estático con `jwebserver`; `check.sh` falla si la firma o el certificado no validan.
- Requisitos: una autoridad propia y el certificado de `localhost` firmado por ella; el JAR de la Tienda firmado y
  verificado; el sitio servido por HTTPS (`jwebserver` no habla TLS, así que delante va un `HttpsServer` mínimo o un
  proxy con la API del JDK); un truststore para los clientes.
- **Se verifica con:** un `check.sh` que levanta todo, comprueba la cadena del certificado con `curl --cacert` y la firma
  del JAR, y falla a propósito con un JAR alterado y con un certificado de otra autoridad.

[↑ Volver al índice](#índice)
