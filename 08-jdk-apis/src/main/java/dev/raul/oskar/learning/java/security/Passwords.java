package dev.raul.oskar.learning.java.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/** Contraseñas con PBKDF2: lento a propósito y con una sal distinta por usuario. */
public final class Passwords {

    /** Lo que recomienda OWASP para PBKDF2 con HMAC-SHA256. */
    public static final int ITERATIONS = 600_000;

    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Passwords() {
    }

    /** Devuelve {@code pbkdf2$iteraciones$sal$hash}: guardar las iteraciones permite subirlas después. */
    public static String hash(char[] password, int iterations) throws GeneralSecurityException {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        Base64.Encoder base64 = Base64.getEncoder();
        return String.join("$", "pbkdf2", Integer.toString(iterations), base64.encodeToString(salt),
                base64.encodeToString(derive(password, salt, iterations)));
    }

    public static boolean verify(char[] password, String stored) throws GeneralSecurityException {
        String[] parts = split(stored);
        Base64.Decoder base64 = Base64.getDecoder();
        byte[] actual = derive(password, base64.decode(parts[2]), Integer.parseInt(parts[1]));
        return MessageDigest.isEqual(base64.decode(parts[3]), actual);
    }

    /** Cierto si se guardó con menos iteraciones que las de hoy: se vuelve a calcular en el siguiente login. */
    public static boolean needsRehash(String stored, int iterations) {
        return Integer.parseInt(split(stored)[1]) < iterations;
    }

    /** Una clave AES a partir de una contraseña. */
    public static SecretKey aesKey(char[] password, byte[] salt, int iterations) throws GeneralSecurityException {
        return new SecretKeySpec(derive(password, salt, iterations), "AES");
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword(); // la copia que hizo el spec; la original la borra quien la pidió
        }
    }

    private static String[] split(String stored) {
        String[] parts = stored.split("\\$");
        if (parts.length != 4 || !parts[0].equals("pbkdf2")) {
            throw new IllegalArgumentException("Formato de contraseña desconocido");
        }
        return parts;
    }
}
