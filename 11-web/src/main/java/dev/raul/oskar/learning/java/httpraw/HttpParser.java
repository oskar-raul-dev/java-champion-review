package dev.raul.oskar.learning.java.httpraw;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * El lector de HTTP/1.1 a mano, byte por byte: línea de petición, cabeceras hasta la línea vacía y el cuerpo según
 * {@code Content-Length} o {@code Transfer-Encoding: chunked}. Todo lo que hace un servidor antes de llamar a tu código.
 */
public final class HttpParser {

    /** Una petición que no se entiende: el servidor responde 400. */
    public static final class BadRequest extends IOException {
        private static final long serialVersionUID = 1L;

        public BadRequest(String message) {
            super(message);
        }
    }

    private static final int MAX_LINE = 8 * 1024;

    private HttpParser() {
    }

    /** Lee una petición; devuelve {@code null} si el cliente cerró la conexión antes de mandar nada. */
    public static HttpRequest read(InputStream in) throws IOException {
        String requestLine = line(in);
        if (requestLine == null) {
            return null;
        }
        String[] parts = requestLine.split(" ");
        if (parts.length != 3 || !parts[2].startsWith("HTTP/")) {
            throw new BadRequest("línea de petición inválida: " + requestLine);
        }
        Map<String, String> headers = new LinkedHashMap<>();
        for (String header = line(in); header != null && !header.isEmpty(); header = line(in)) {
            int colon = header.indexOf(':');
            if (colon <= 0) {
                throw new BadRequest("cabecera inválida: " + header);
            }
            headers.put(header.substring(0, colon).strip(), header.substring(colon + 1).strip());
        }
        HttpRequest head = new HttpRequest(parts[0], parts[1], parts[2], headers, new byte[0]);
        byte[] body;
        if (head.header("Transfer-Encoding").filter(v -> v.equalsIgnoreCase("chunked")).isPresent()) {
            body = chunked(in);
        } else {
            int length = Integer.parseInt(head.header("Content-Length").orElse("0"));
            body = in.readNBytes(length);
            if (body.length != length) {
                throw new BadRequest("cuerpo incompleto: " + body.length + " de " + length);
            }
        }
        return new HttpRequest(parts[0], parts[1], parts[2], headers, body);
    }

    /**
     * Cuerpo en trozos: cada trozo es "tamaño en hexadecimal CRLF datos CRLF", y un trozo de tamaño 0 lo termina
     * (seguido de cabeceras finales opcionales y una línea vacía).
     */
    static byte[] chunked(InputStream in) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        while (true) {
            String sizeLine = line(in);
            if (sizeLine == null) {
                throw new BadRequest("trozos incompletos");
            }
            int semicolon = sizeLine.indexOf(';'); // extensiones de trozo: se ignoran
            int size = Integer.parseInt((semicolon >= 0 ? sizeLine.substring(0, semicolon) : sizeLine).strip(), 16);
            if (size == 0) {
                for (String trailer = line(in); trailer != null && !trailer.isEmpty(); trailer = line(in)) {
                    // cabeceras finales: se leen y se descartan
                }
                return body.toByteArray();
            }
            body.write(in.readNBytes(size));
            line(in); // el CRLF después de los datos
        }
    }

    /** Una línea terminada en CRLF (se tolera LF solo), en ISO-8859-1 como manda HTTP/1.1 para la cabecera. */
    static String line(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') {
                byte[] bytes = buffer.toByteArray();
                int end = bytes.length > 0 && bytes[bytes.length - 1] == '\r' ? bytes.length - 1 : bytes.length;
                return new String(bytes, 0, end, StandardCharsets.ISO_8859_1);
            }
            buffer.write(b);
            if (buffer.size() > MAX_LINE) {
                throw new BadRequest("línea demasiado larga");
            }
        }
        return buffer.size() == 0 ? null : buffer.toString(StandardCharsets.ISO_8859_1);
    }
}
