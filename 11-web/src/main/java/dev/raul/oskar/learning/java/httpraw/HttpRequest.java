package dev.raul.oskar.learning.java.httpraw;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Una petición HTTP/1.1 ya leída: la línea de petición, las cabeceras (sin distinguir mayúsculas, como dice el RFC) y
 * el cuerpo en bytes.
 */
public record HttpRequest(String method, String target, String version, Map<String, String> headers, byte[] body) {

    public HttpRequest {
        TreeMap<String, String> caseInsensitive = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        caseInsensitive.putAll(headers);
        headers = java.util.Collections.unmodifiableMap(caseInsensitive);
    }

    public Optional<String> header(String name) {
        return Optional.ofNullable(headers.get(name));
    }

    public String bodyText() {
        return new String(body, StandardCharsets.UTF_8);
    }

    /** Si la conexión sigue abierta después de responder: HTTP/1.1 sí por defecto, HTTP/1.0 no. */
    public boolean keepAlive() {
        String connection = header("Connection").orElse("");
        return version.equals("HTTP/1.1") ? !connection.equalsIgnoreCase("close") : connection.equalsIgnoreCase("keep-alive");
    }
}
