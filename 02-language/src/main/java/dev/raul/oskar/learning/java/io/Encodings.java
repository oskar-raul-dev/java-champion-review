package dev.raul.oskar.learning.java.io;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.charset.CharacterCodingException;
import java.nio.ByteBuffer;

/**
 * Bytes frente a caracteres. Un {@link InputStream} entrega bytes; un {@code Reader} entrega caracteres, y entre los
 * dos hay una codificación. Leer UTF-8 como ISO-8859-1 produce "Ã©" en lugar de "é" (mojibake). Desde 18 (JEP 400)
 * la codificación por defecto es UTF-8 en todas las plataformas; antes dependía del sistema, y un programa probado en
 * macOS se rompía en un servidor Windows.
 */
public final class Encodings {

    private Encodings() {
    }

    public static String decode(byte[] bytes, Charset charset) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(bytes), charset))) {
            return reader.readLine();
        }
    }

    public static Charset platformDefault() {
        return Charset.defaultCharset();
    }

    /**
     * Por defecto, un byte inválido se reemplaza en silencio por U+FFFD (�). Con un decodificador estricto, se
     * entera quien lee: mejor un error que datos corruptos guardados.
     */
    public static String decodeStrict(byte[] bytes) throws CharacterCodingException {
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }
}
