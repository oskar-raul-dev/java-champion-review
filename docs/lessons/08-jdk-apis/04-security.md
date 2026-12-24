# 04 · `security` — Criptografía con JCA/JCE

<!-- toc -->
## Índice

- [04 · `security` — Criptografía con JCA/JCE](#04--security--criptografía-con-jcajce)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué herramienta para qué](#1-qué-herramienta-para-qué)
    - [2. La arquitectura: nombres y proveedores](#2-la-arquitectura-nombres-y-proveedores)
    - [3. Resúmenes y HMAC](#3-resúmenes-y-hmac)
    - [4. Contraseñas](#4-contraseñas)
    - [5. AES y sus modos](#5-aes-y-sus-modos)
    - [6. El IV de GCM no se repite](#6-el-iv-de-gcm-no-se-repite)
    - [7. Clave pública](#7-clave-pública)
    - [8. Dónde se guardan las claves](#8-dónde-se-guardan-las-claves)
    - [9. Azar](#9-azar)
    - [10. SecurityManager y JAAS](#10-securitymanager-y-jaas)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `08-jdk-apis` · **Paquete:** `dev.raul.oskar.learning.java.security` · **Lección:** 43 de 79
**Enlaces:** [temario](../../Temario.md#08--security--criptografía-con-jcajce) · [ejercicios](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/security/Exercises.md) · [código](../../../08-jdk-apis/src/main/java/dev/raul/oskar/learning/java/security/) · [pruebas](../../../08-jdk-apis/src/test/java/dev/raul/oskar/learning/java/security/SecurityTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-23.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Cómo resumir, cifrar, firmar y acordar claves con lo que trae el JDK, y qué opción de cada API es la segura. La criptografía
casi nunca se rompe por el algoritmo, sino por cómo se usa: un modo por defecto, un IV repetido, una comparación con `equals`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué herramienta para qué

| Necesito… | Herramienta | Clave | Clase del JDK |
|---|---|---|---|
| Pasar bytes por texto | Base64, hexadecimal | No | `Base64`, `HexFormat` |
| Saber si un archivo cambió por accidente | Resumen (SHA-256) | No | `MessageDigest` |
| Saber que lo mandó alguien con mi secreto | HMAC | Compartida | `Mac` |
| Que nadie lo lea ni lo cambie | AES-GCM | Compartida | `Cipher` |
| Probar ante terceros quién lo firmó | Firma (Ed25519, ECDSA, RSA) | Privada y pública | `Signature` |
| Acordar una clave por un canal abierto | X25519 | Un par por lado | `KeyAgreement` |
| Guardar una contraseña | PBKDF2 (o Argon2, bcrypt) | No, una sal | `SecretKeyFactory` |

### 2. La arquitectura: nombres y proveedores

Todas las clases (*engines*) se piden igual: `getInstance("nombre")`. El JDK recorre los **proveedores** instalados, en orden, y
usa el primero que tenga ese algoritmo (`aCipherIsAskedByNameToAProvider`: `SunJCE` da AES y `SUN` da SHA-256). Por eso un nombre
mal escrito no falla al compilar, sino con `NoSuchAlgorithmException`.

- Los objetos **guardan estado y no son thread-safe**: se crea uno por uso. Lo que sí se comparte es la clave.
- Hasta Java 8, según la versión, AES de 256 bits pedía instalar aparte unos archivos de política. Desde 9 no hay límite.

→ [JCA Reference Guide][jca] · [Nombres estándar][names]

### 3. Resúmenes y HMAC

Un cambio mínimo altera cerca de la mitad de los bits (`oneBitChangesHalfTheDigest`). Pero un resumen no dice **quién** lo hizo:
quien cambia el archivo puede recalcularlo. `Digests.hmac` mezcla una clave, y sin ella no se puede rehacer
(`anHmacNeedsTheKey`); así firman sus webhooks las pasarelas de pago.

Al comprobarlo, `verifyHmac` usa `MessageDigest.isEqual`, que tarda lo mismo falle donde falle. MD5 y SHA-1 siguen en el JDK por
compatibilidad, pero se les conocen colisiones: no valen para seguridad.

### 4. Contraseñas

No se cifran: se guardan con una función **lenta** y una **sal** aleatoria por usuario. SHA-256 no sirve, justo porque es rápido.

- `equalPasswordsAreStoredDifferently`: la sal evita las tablas precalculadas y esconde quién comparte contraseña.
- `Passwords.hash` guarda las iteraciones junto al resultado, así se pueden subir sin invalidar lo ya guardado
  (`theCostTravelsWithTheHash`, `needsRehash`).
- OWASP pide 600,000 iteraciones para PBKDF2 con HMAC-SHA256, y prefiere Argon2id, que también gasta memoria. El JDK no lo trae.

→ [OWASP: Password Storage][owasp]

### 5. AES y sus modos

AES cifra bloques de 16 bytes; el **modo** dice cómo se encadenan.

| Modo | Esconde patrones | Detecta cambios | Prueba |
|---|---|---|---|
| ECB | No: bloques iguales salen iguales | No | `aesAloneMeansEcbAndEcbShowsPatterns` |
| CBC | Sí, con IV aleatorio | No | `cbcHidesButDoesNotProtect` |
| GCM | Sí, con IV que no se repite | **Sí** | `gcmRoundTripAndDetectsAnyChange` |

- **La trampa del JDK:** `Cipher.getInstance("AES")` significa `AES/ECB/PKCS5Padding`. Hay que escribir la transformación completa.
- En CBC, cambiar un bit del cifrado cambia ese mismo bit del bloque **siguiente**: la prueba sube un monto de 120 a 920 sin la
  clave. El bloque alterado queda en basura, pero nadie avisa.
- GCM agrega un *tag* de 16 bytes. Si algo no cuadra, lanza `AEADBadTagException` y no entrega nada.
- Los **datos asociados** (AAD) no se cifran, pero se comprueban: atan una tarjeta cifrada a su pedido
  (`theContextTiesAMessageToItsOrder`).

→ [`Cipher`][cipher] · [NIST SP 800-38D][gcm]

### 6. El IV de GCM no se repite

GCM genera una secuencia de bits con la clave y el IV, y la combina con el mensaje mediante XOR. Con el mismo par, la secuencia
es la misma: el XOR de los dos cifrados es el XOR de los dos textos, y quien conoce uno lee el otro
(`aRepeatedIvLeaksTheXorOfTheMessages`). Además permite falsificar mensajes.

El `Cipher` del JDK se niega a repetir el IV, pero solo dentro del **mismo objeto**. Por eso `AesGcm.encrypt` no lo recibe: lo
genera y lo pone delante del mensaje, porque no es secreto.

### 7. Clave pública

- **Firmar**: con la privada se firma y con la pública se comprueba (`aSignatureProvesTheAuthorAndTheContent`). Con HMAC, quien
  verifica también podría haber firmado; aquí no.
- **Ed25519** [15] es determinista; ECDSA necesita un número aleatorio en cada firma, y repetirlo revela la clave privada
  (`ed25519IsDeterministicAndEcdsaIsNot`).
- **Acordar una clave**: con X25519 [11] cada lado combina su privada con la pública del otro y llegan al mismo secreto, que
  pasa por HKDF antes de usarse (`PublicKeys.agree`, `bothSidesAgreeOnAKeyThatNeverTravels`). No dice **con quién** hablas: para
  eso TLS añade certificados.
- **RSA** solo cifra mensajes más cortos que su clave (`rsaOnlyFitsAShortMessage`): se usa para cifrar una clave AES, no un archivo.

➡️ Java 24 agrega ML-KEM y ML-DSA, resistentes a computadoras cuánticas; Java 25, la API de KDF y PEM en preview. Se ven en
[`apis25`](../26-java25/02-apis25.md).

→ [JEP 339: EdDSA][jep339] · [JEP 324: X25519][jep324]

### 8. Dónde se guardan las claves

Un `KeyStore` es un archivo de claves y certificados protegido con contraseña. Desde Java 9 el tipo por defecto es **PKCS12**, un
estándar que otros programas leen; JKS es propio de Java y no admite claves simétricas (`pkcs12IsTheDefaultAndJksRejectsSecretKeys`).

Una contraseña incorrecta llega como `IOException`, igual que un archivo dañado. Lo que las distingue es la causa:
`UnrecoverableKeyException` (`aWrongPasswordIsAnIoExceptionWithItsCause`). La herramienta de consola, `keytool`, está en el tutorial
[`06-climisc`](../../../tutorials/06-climisc/README.md).

→ [JEP 229: PKCS12][jep229]

### 9. Azar

`Random` es predecible: con dos valores de `nextInt()` se calcula el resto de la serie en un instante
(`twoValuesOfRandomRevealTheRest`). Cupones, tokens e IV salen de `SecureRandom`.

`new SecureRandom()` toma la entropía del sistema. En `SHA1PRNG`, `setSeed` antes del primer uso **sustituye** la semilla y la serie
se repite; en el de por defecto de macOS y Linux solo se agrega (`sha1prngWithASeedRepeatsButTheDefaultDoesNot`). En la práctica, no se llama
a `setSeed`.

### 10. SecurityManager y JAAS

- **SecurityManager** limitaba lo que podía hacer el código, pensado para los applets. Deprecado para remoción en 17 y, desde 18, no
  se puede instalar en marcha salvo que se pida al arrancar (`theSecurityManagerCannotBeInstalled`). En 24 quedó deshabilitado del todo. Hoy se aísla con
  procesos y contenedores.
- **JAAS** separa cómo te identificas (`LoginModule`) de quién eres (`Subject` con sus `Principal`). Sobrevive en Kerberos y en
  servidores de aplicaciones. `Subject.callAs` y `current` [18] sustituyen a `doAs`
  (`jaasSeparatesHowYouLogInFromWhoYouAre`).

→ [JEP 411][jep411] · [JEP 486][jep486]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./mvnw -f 08-jdk-apis/pom.xml compile exec:java -Dlesson=security
./mvnw -f 08-jdk-apis/pom.xml test -Dtest='SecurityTest'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Digests.java` y `Passwords.java`.
2. `AesGcm.java`, y luego `SecurityTest.Ciphers`: cada forma de usar mal AES.
3. `PublicKeys.java` y `KeyVault.java`.
4. `SecurityTest.Randomness`: cómo se adivina un `Random`.
5. `Main.java`: el recorrido completo.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Digests.java` | Resumen por bloques, HMAC y tiempo constante | `sha256`, `hmac`, `verifyHmac` | `sha256MatchesTheKnownVector`, `anHmacNeedsTheKey` |
| `Passwords.java` | PBKDF2 con sal y costo guardado | `hash`, `verify`, `needsRehash` | `equalPasswordsAreStoredDifferently`, `theCostTravelsWithTheHash` |
| `AesGcm.java` | Cifrado autenticado con IV propio | `newKey`, `encrypt`, `decrypt` | `SecurityTest.Ciphers` |
| `PublicKeys.java` | Firmas y acuerdo de claves | `sign`, `verify`, `decode`, `agree` | `SecurityTest.PublicKeyCryptography` |
| `KeyVault.java` | Almacén PKCS12 | `open`, `put`, `get` | `SecurityTest.KeyStores` |
| `Main.java` | Recorrido | `main` | `MainTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [JCA Reference Guide][jca] (docs.oracle.com, Java SE 21): la arquitectura completa, con ejemplos.
- [Nombres estándar de algoritmos][names] (docs.oracle.com, Java SE 21): qué se puede pasar a `getInstance`.
- [`Cipher`][cipher] (docs.oracle.com, Java SE 21): transformaciones y la regla del IV en GCM.
- [JEP 339][jep339] (EdDSA), [JEP 324][jep324] (X25519), [JEP 229][jep229] (PKCS12), [JEP 411][jep411] y [JEP 486][jep486]
  (SecurityManager) (openjdk.org).

**Lecturas**

- [Password Storage Cheat Sheet][owasp] (OWASP): algoritmos y costos recomendados.
- [NIST SP 800-38D][gcm] (csrc.nist.gov): GCM y los límites de su IV.
- [RFC 5869][hkdf] (rfc-editor.org): HKDF, con vectores de prueba.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 22 pruebas (`SecurityTest`); 25 ejercicios (7 🎤) y su ⚡ (bóveda de archivos cifrados); 0 resueltos en
  `practice/`.
- **Falta:** resolver los ejercicios.

[↑ Volver al índice](#índice)

[jca]: https://docs.oracle.com/en/java/javase/21/security/java-cryptography-architecture-jca-reference-guide.html
[names]: https://docs.oracle.com/en/java/javase/21/docs/specs/security/standard-names.html
[cipher]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/javax/crypto/Cipher.html
[owasp]: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html
[gcm]: https://csrc.nist.gov/pubs/sp/800/38/d/final
[hkdf]: https://www.rfc-editor.org/rfc/rfc5869
[jep229]: https://openjdk.org/jeps/229
[jep324]: https://openjdk.org/jeps/324
[jep339]: https://openjdk.org/jeps/339
[jep411]: https://openjdk.org/jeps/411
[jep486]: https://openjdk.org/jeps/486
