# Tutorial 06 · `climisc` — El resto del `bin/`

<!-- toc -->
## Índice

- [Tutorial 06 · `climisc` — El resto del `bin/`](#tutorial-06--climisc--el-resto-del-bin)
  - [Antes de empezar](#antes-de-empezar)
  - [1. `keytool`: llaves y certificados](#1-keytool-llaves-y-certificados)
  - [2. `jarsigner`: firmar y verificar](#2-jarsigner-firmar-y-verificar)
  - [3. `jwebserver`: un servidor de archivos en una línea](#3-jwebserver-un-servidor-de-archivos-en-una-línea)
  - [4. `serialver` y `rmiregistry`](#4-serialver-y-rmiregistry)
  - [5. Qué trae una JDK: módulos y `jimage`](#5-qué-trae-una-jdk-módulos-y-jimage)
  - [6. El cementerio](#6-el-cementerio)
  - [Chuleta](#chuleta)
  - [Trampas](#trampas)
<!-- /toc -->

**Pregunta:** ¿Qué más trae el `bin/` del JDK? · **Lección:** 6 de 79 · **Verificación:** [`check.sh`](check.sh), 19
comprobaciones · **Ejercicios:** [`Exercises.md`](Exercises.md) · **Temario:**
[`climisc`](../../docs/Temario.md#t--climisc--el-resto-del-bin)

Las herramientas del `bin/` que no son de compilar ni de diagnosticar: llaves y certificados, firmas de JARs, un
servidor de archivos, el `serialVersionUID`, y un recorrido por lo que trae (y lo que ya no trae) cada JDK.

[↑ Volver al índice](#índice)

## Antes de empezar

```bash
sdk env          # la JDK 21 del repo
mkdir -p /tmp/climisc && cd /tmp/climisc
```

[↑ Volver al índice](#índice)

## 1. `keytool`: llaves y certificados

```bash
keytool -genkeypair -alias tienda -keyalg EC -groupname secp256r1 \
  -dname "CN=localhost, O=Tienda, C=MX" -validity 30 \
  -keystore tienda.p12 -storetype PKCS12 -storepass cambiame -ext "SAN=dns:localhost,ip:127.0.0.1"
keytool -list -keystore tienda.p12 -storepass cambiame          # "tienda, …, PrivateKeyEntry"
keytool -exportcert -alias tienda -keystore tienda.p12 -storepass cambiame -rfc -file tienda.pem
keytool -printcert -file tienda.pem                              # dueño, validez y "DNSName: localhost"
keytool -importcert -alias tienda -file tienda.pem -keystore confianza.p12 -storepass cambiame -noprompt
```

- Un **almacén de llaves** (*keystore*) guarda tu llave privada con su certificado (`PrivateKeyEntry`). Un **almacén
  de confianza** (*truststore*) guarda certificados de otros en los que confías (`trustedCertEntry`).
- **PKCS12** es el formato estándar y el predeterminado desde Java 9; JKS es el viejo.
- El **SAN** (*Subject Alternative Name*) es lo que validan los clientes TLS modernos: el `CN` solo ya no basta.
- Un certificado autofirmado sirve para laboratorios. En producción lo firma una autoridad (`-certreq`).

[↑ Volver al índice](#índice)

## 2. `jarsigner`: firmar y verificar

```bash
jar --create --file app.jar --main-class tienda.App -C cls .
jarsigner -keystore tienda.p12 -storepass cambiame app.jar tienda
jar tf app.jar                     # aparecen META-INF/TIENDA.SF y META-INF/TIENDA.EC
jarsigner -verify app.jar          # "jar verified." (y un aviso: el certificado es autofirmado)
```

La firma guarda un *digest* de cada entrada en el `.SF`, y el `.EC` (o `.RSA`) firma ese archivo. Si alguien cambia una
clase después de firmar (`jar uf alterado.jar ...`), la verificación falla con "SHA-256 digest error for
tienda/App.class", y `java -jar` se niega a correrlo con una `SecurityException`. Por eso un fat JAR que copia firmas
de otro JAR se rompe (lección `jar`).

[↑ Volver al índice](#índice)

## 3. `jwebserver`: un servidor de archivos en una línea

```bash
jwebserver -d "$PWD/sitio" -b 127.0.0.1 -p 8000    # "Serving /…/sitio and subdirectories on 127.0.0.1 port 8000"
curl 127.0.0.1:8000/index.html
```

`jwebserver` [18] (JEP 408) sirve archivos estáticos con un log de cada petición. Es para desarrollo y pruebas: solo
GET y HEAD, sin HTTPS. Su API es `SimpleFileServer` (lección `httpraw`).

[↑ Volver al índice](#índice)

## 4. `serialver` y `rmiregistry`

```bash
serialver -classpath . Pedido      # "Pedido:    private static final long serialVersionUID = 7106924338844865556L;"
rmiregistry 1099 &                 # el registro de RMI; se detiene con kill
```

`serialver` calcula el `serialVersionUID` que la JVM le asignaría a una clase `Serializable`. Sirve para fijarlo a mano
y que un cambio inocente no rompa la compatibilidad (lección `serialization`). `rmiregistry` es el registro de nombres
de RMI, la tecnología de objetos remotos que hoy casi solo aparece en JMX y en código legado.

[↑ Volver al índice](#índice)

## 5. Qué trae una JDK: módulos y `jimage`

```bash
java --list-modules | head          # java.base@21…, java.sql@21…, jdk.httpserver@21…
jimage list "$JAVA_HOME/lib/modules" | head
```

Desde Java 9, la JDK son unos 70 **módulos**. Las clases viven en un solo archivo, `lib/modules` (formato **jimage**),
en lugar del viejo `rt.jar`. `jlink` arma una JDK a medida con solo los módulos que usa tu app (lección `modules`).

[↑ Volver al índice](#índice)

## 6. El cementerio

| Herramienta | Qué era | Removida en |
|---|---|---|
| `native2ascii` | Convertir archivos a `\uXXXX` (los `.properties` eran ISO-8859-1) | [rm 9]: los `.properties` se leen en UTF-8 desde 9 |
| `javah` | Generar encabezados C para JNI | [rm 10]: `javac -h` |
| `appletviewer` | Correr applets | [rm 11]: los applets murieron |
| `jjs` | El intérprete de Nashorn (JavaScript) | [rm 15]: Nashorn se removió (lección `versions`) |
| `jaotc` | Compilación AOT experimental con Graal | [rm 17]: GraalVM Native Image |
| `jhat` | Analizar heap dumps | [rm 9]: MAT y VisualVM |

`check.sh` comprueba que ninguna está en la JDK 21 y que `jjs` todavía estaba en la JDK 8 de SDKMAN.

[↑ Volver al índice](#índice)

## Chuleta

```bash
keytool -genkeypair … -keystore x.p12 -storetype PKCS12 -ext "SAN=dns:localhost"
keytool -list | -exportcert -rfc | -importcert -noprompt | -printcert
jarsigner -keystore x.p12 app.jar alias        # firmar
jarsigner -verify -verbose -certs app.jar       # verificar
jwebserver -d DIR -b 127.0.0.1 -p 8000
serialver -classpath . MiClase
java --list-modules ; jimage list "$JAVA_HOME/lib/modules"
```

[↑ Volver al índice](#índice)

## Trampas

- `keytool` sin `-ext SAN=...` produce un certificado que los navegadores y `HttpClient` rechazan para `localhost`.
- `jarsigner -verify` dice "jar verified." aunque el certificado sea autofirmado o esté vencido: hay que leer los
  avisos (`-verbose -certs`).
- `jwebserver` solo escucha en 127.0.0.1 por defecto. Con `-b 0.0.0.0` queda abierto a la red, sin autenticación.
- `serialver` necesita la clase compilada en el classpath, no el `.java`.

[↑ Volver al índice](#índice)
