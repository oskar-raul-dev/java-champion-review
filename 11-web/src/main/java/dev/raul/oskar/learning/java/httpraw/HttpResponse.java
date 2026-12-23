package dev.raul.oskar.learning.java.httpraw;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Una respuesta HTTP/1.1: con cuerpo completo ({@code Content-Length}) o en trozos ({@code Transfer-Encoding: chunked},
 * cuando no se sabe el tamaño de antemano).
 */
public record HttpResponse(int status, String reason, Map<String, String> headers, List<byte[]> chunks, boolean chunked) {

    public static HttpResponse text(int status, String reason, String body) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "text/plain; charset=utf-8");
        return new HttpResponse(status, reason, headers, List.of(body.getBytes(StandardCharsets.UTF_8)), false);
    }

    public static HttpResponse streamed(String... parts) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "text/plain; charset=utf-8");
        return new HttpResponse(200, "OK", headers,
                java.util.Arrays.stream(parts).map(p -> p.getBytes(StandardCharsets.UTF_8)).toList(), true);
    }

    /** Escribe la respuesta; {@code keepAlive} decide la cabecera {@code Connection}. */
    public void writeTo(OutputStream out, boolean keepAlive) throws IOException {
        StringBuilder head = new StringBuilder("HTTP/1.1 ").append(status).append(' ').append(reason).append("\r\n");
        headers.forEach((k, v) -> head.append(k).append(": ").append(v).append("\r\n"));
        if (chunked) {
            head.append("Transfer-Encoding: chunked\r\n");
        } else {
            head.append("Content-Length: ").append(chunks.stream().mapToInt(c -> c.length).sum()).append("\r\n");
        }
        head.append("Connection: ").append(keepAlive ? "keep-alive" : "close").append("\r\n\r\n");
        out.write(head.toString().getBytes(StandardCharsets.ISO_8859_1));
        for (byte[] chunk : chunks) {
            if (chunked) {
                out.write((Integer.toHexString(chunk.length) + "\r\n").getBytes(StandardCharsets.ISO_8859_1));
                out.write(chunk);
                out.write("\r\n".getBytes(StandardCharsets.ISO_8859_1));
                out.flush(); // cada trozo sale en cuanto está listo
            } else {
                out.write(chunk);
            }
        }
        if (chunked) {
            out.write("0\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
        }
        out.flush();
    }
}
