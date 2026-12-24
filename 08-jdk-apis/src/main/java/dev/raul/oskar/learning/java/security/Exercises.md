# Ejercicios: Criptografía con JCA/JCE

<!-- toc -->
## Índice

- [Ejercicios: Criptografía con JCA/JCE](#ejercicios-criptografía-con-jcajce)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `security` · **Guía:** [`docs/lessons/08-jdk-apis/04-security.md`](../../../../../../../../../../docs/lessons/08-jdk-apis/04-security.md) ·
> **Dónde se resuelven:** `08-jdk-apis/src/main/java/.../security/practice/` y sus pruebas en
> `08-jdk-apis/src/test/java/.../security/practice/` · **Correr:**
> `./mvnw -f 08-jdk-apis/pom.xml test -Dtest='**/security/practice/*Test'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil · **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[11]`/`[17]`/`[21]` = versión · `EJ-NN` = ítem de *Effective Java*. Esta lección no es
> de la ruta corta: no tiene 🎯. Todo se resuelve con el JDK, sin dependencias. Lo que escribas aquí es para aprender: en
> producción se usa el algoritmo ya hecho, nunca uno propio.

**Entrevista (🎤):** 01, 05, 08, 11, 14, 18, 22.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Codificar, resumir, cifrar o firmar?** Una clase de prueba con Base64, SHA-256, AES-GCM y Ed25519 sobre el mismo
texto.
- Casos: cuáles se revierten, cuáles piden clave y cuáles detectan cambios. En `NOTAS.md`: un uso en la Tienda para cada uno.

**02 🟢 Comprobar una descarga.** `Checksums.verify(Path file, String expectedHex)` con `DigestInputStream`.
- Casos: un hash en mayúsculas también vale; un archivo vacío da `e3b0c442…`; uno alterado, `false`.

**03 🟢 ¿Qué hay instalado?** `Algorithms.list(String service)` lista los algoritmos de un servicio (`Cipher`, `Signature`…) con
su proveedor.
- Casos: `MessageDigest` contiene `SHA-256` y `MD5`. En `NOTAS.md`: por qué MD5 sigue ahí y para qué no sirve.

**04 🟢 Tokens de un solo uso.** `Tokens.next()` devuelve 32 bytes aleatorios en Base64 para URL, sin relleno.
- Casos: 43 caracteres de `[A-Za-z0-9_-]`; 10,000 tokens sin repetir. ¿Por qué no `UUID.randomUUID()`? ¿Y `Random`?

**05 🟢 🎤 ¿Por qué una contraseña va en `char[]` y no en `String`?** Demuéstralo con `Passwords.hash` y borrando el arreglo.
- Casos: después de borrarlo, `verify` con ese arreglo falla. En `NOTAS.md`: qué protege de verdad y qué no.

**06 🟢 La clave en Base64.** Guarda y recupera una `SecretKey` AES con `getEncoded` y `SecretKeySpec`.
- Casos: la recuperada descifra lo que cifró la original; 15 bytes no son una clave AES válida (¿quién se queja, y cuándo?).

**07 🟢 Vectores de prueba.** Comprueba `Digests.hmac` con los casos 1 y 2 del RFC 4231.
- Casos: los dos valores del RFC, en hexadecimal con `HexFormat` `[17]`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**08 🟡 🎤 ¿Por qué no se cifra con ECB?** Cifra con ECB, CBC y GCM un mapa de bits con zonas grandes de un solo color.
- Casos: cuenta los bloques de 16 bytes repetidos en cada salida. En `NOTAS.md`: qué revela ECB y qué le falta a CBC.

**09 🟡 Contraseñas que mejoran solas.** `Accounts.login(user, password)` valida y, si `needsRehash`, vuelve a guardar el hash.
- Casos: tras un login correcto suben las iteraciones; tras uno incorrecto no cambia nada; un usuario que no existe tarda lo
  mismo que uno que sí.

**10 🟡 Webhooks sin repeticiones.** Firma con HMAC la marca de tiempo junto con el cuerpo, y rechaza lo que tenga más de cinco
minutos (con `Clock` inyectado) o un id ya visto.
- Casos: válido, alterado, viejo, repetido, y con la marca de tiempo cambiada sin volver a firmar.

**11 🟡 🎤 ¿Simétrica o asimétrica?** Mide cifrar 10 MB con AES-GCM y firmar y verificar con RSA, ECDSA y Ed25519.
- Casos: tamaños de clave y firma de cada una. En `NOTAS.md`: por qué TLS usa las dos.

**12 🟡 Claves en PEM.** `Pem.encode(PublicKey)` y `Pem.decode(String, String algorithm)` con `Base64.getMimeEncoder`.
- Casos: ida y vuelta con RSA, EC y Ed25519; líneas de 64 caracteres. ➡️ En 25 hay `PEMEncoder` `[pv 25]` (`apis25`).

**13 🟡 Cifrar sin cargar todo en memoria.** Cifra un archivo de 200 MB con AES-GCM en una JVM con `-Xmx32m`.
- Casos: `CipherInputStream` al descifrar un archivo alterado: ¿lanza excepción, o termina antes en silencio? Mídelo, y
  explica por qué GCM en el JDK guarda todo el mensaje hasta comprobar el tag.

**14 🟡 🎤 ¿Qué pasa si se repite el IV en GCM?** Recupera un mensaje a partir de otro conocido, como
`aRepeatedIvLeaksTheXorOfTheMessages`, y con textos de distinto largo.
- En `NOTAS.md`: cuántos mensajes caben por clave con IV aleatorio de 12 bytes (cumpleaños), y qué se hace al llegar.

**15 🟡 De JKS a PKCS12.** Convierte un almacén JKS creado con `keytool` a PKCS12 desde Java, sin perder certificados.
- Casos: los mismos alias y claves; `KeyStore.getInstance(File, char[])` `[9]` reconoce el tipo de los dos.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**16 🟠 Cifrado de sobre.** Cada documento se cifra con su propia clave, y esa clave, con una maestra (`Cipher.WRAP_MODE`,
`AESWrap`). `Envelope.rotate(master, newMaster)` cambia la maestra.
- Casos: rotar no toca los datos cifrados; con la maestra vieja ya no se abre nada.

**17 🟠 HKDF completo.** Termina el HKDF de `PublicKeys.agree`: sal opcional, `info` y salidas de más de un bloque.
- Casos: los tres primeros vectores del RFC 5869.

**18 🟠 🎤 ¿Cómo se guarda un secreto de una aplicación?** Compara variable de entorno, archivo de propiedades, `KeyStore` y un gestor
externo.
- Casos: demuestra que una propiedad `-D` se ve con `jcmd <pid> VM.system_properties`. En `NOTAS.md`: ¿dónde guardas la
  contraseña del `KeyStore`?

**19 🟠 Certificado autofirmado y su cadena.** Con `keytool` crea una raíz y un certificado firmado por ella, y valida la cadena con
`CertPathValidator`.
- Casos: cadena válida; raíz desconocida; certificado vencido, con la fecha en `PKIXParameters.setDate`.

**20 🟠 Tu propio proveedor.** Un `Provider` con un `MessageDigest` llamado `CRC32-DEMO`, registrado con `Security.addProvider`.
- Casos: `MessageDigest.getInstance("CRC32-DEMO")` funciona; ¿qué cambia si va en la posición 1? En `NOTAS.md`: relación con
  `ServiceLoader` (`EJ-01`).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**21 🔴 JWT a mano.** `Jwt.sign` y `Jwt.verify` para `HS256` y `EdDSA`, sin librerías.
- Casos: `alg: none` se rechaza; un token `EdDSA` cambiado a `HS256` y firmado con la clave **pública** como secreto se
  rechaza; `exp` vencido.

**22 🔴 🎤 ¿Por qué comparar con `equals` filtra información?** Mide la diferencia entre `Arrays.equals` y `MessageDigest.isEqual`
según cuántos bytes coinciden.
- Casos: arreglos de 1 MB, para que se note. En `NOTAS.md`: cuánto cuesta explotarlo por red, y por qué se evita igual.

**23 🔴 Extensión de longitud.** Muestra que `SHA-256(secreto ‖ mensaje)` no sirve como firma: calcula el hash de un mensaje más
largo sin saber el secreto.
- Casos: necesitas un SHA-256 propio que acepte un estado inicial; el mismo ataque contra `HmacSHA256` falla.

**24 🔴 Oráculo de relleno.** Un servicio que descifra CBC y responde "relleno inválido" o "datos inválidos". Recupera el texto sin
la clave.
- Casos: un mensaje de tres bloques recuperado completo; con AES-GCM no hay nada que preguntar.

**25 🔴 Secreto compartido de Shamir.** Reparte una clave de 256 bits en `n` partes de modo que `k` cualesquiera la reconstruyen
(polinomios sobre un primo, con `BigInteger`).
- Casos: 3 de 5 en todas sus combinaciones; con 2 partes el resultado no es la clave.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**26 ⚡ Bóveda de archivos cifrados.**
- Requisitos: un comando `vault` con `init`, `add <archivo>`, `list`, `get <nombre>` y `passwd`. La contraseña deriva una clave con
  PBKDF2; esa clave cifra una maestra, y la maestra cifra cada archivo con AES-GCM. Los nombres también van cifrados. Un
  encabezado versionado lleva la sal y las iteraciones.
- Los archivos se cifran por trozos de 1 MB, cada uno con su IV y su número de orden en los datos asociados: sirve con archivos
  más grandes que el heap.
- `passwd` cambia la contraseña sin volver a cifrar los archivos.
- **Se verifica con:** ida y vuelta de un archivo de 200 MB con `-Xmx64m`; contraseña incorrecta; un bit cambiado en cualquier
  parte; dos trozos intercambiados; el último trozo borrado; dos archivos intercambiados. Los seis se detectan, y ningún archivo
  a medio descifrar queda en disco.

[↑ Volver al índice](#índice)
