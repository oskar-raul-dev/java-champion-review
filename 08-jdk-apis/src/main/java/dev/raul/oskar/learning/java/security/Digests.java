package dev.raul.oskar.learning.java.security;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.SecretKey;

/** Resúmenes: con {@link MessageDigest} cualquiera puede recalcularlo; con {@link Mac} hace falta la clave. */
public final class Digests {

    private Digests() {
    }

    /** SHA-256 en hexadecimal, leyendo por bloques: sirve para un archivo de cualquier tamaño. */
    public static String sha256(InputStream input) throws IOException, GeneralSecurityException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[8192];
        for (int read = input.read(buffer); read != -1; read = input.read(buffer)) {
            digest.update(buffer, 0, read);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    /** La firma de un webhook de la pasarela de pagos: demuestra que lo mandó quien tiene la clave. */
    public static byte[] hmac(SecretKey key, String body) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256"); // ni Mac ni MessageDigest son thread-safe: uno por uso
        mac.init(key);
        return mac.doFinal(body.getBytes(StandardCharsets.UTF_8));
    }

    /** Compara en tiempo constante: {@code Arrays.equals} para en el primer byte distinto y eso se puede medir. */
    public static boolean verifyHmac(SecretKey key, String body, byte[] received) throws GeneralSecurityException {
        return MessageDigest.isEqual(hmac(key, body), received);
    }
}
