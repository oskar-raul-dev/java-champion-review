package dev.raul.oskar.learning.java.security;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * AES-GCM: cifra y además detecta cambios. El mensaje sale como {@code IV (12) ‖ cifrado ‖ tag (16)}.
 *
 * <p>El IV no es secreto, pero no se puede repetir con la misma clave: por eso se genera aquí y no se recibe.
 */
public final class AesGcm {

    public static final int IV_BYTES = 12;
    public static final int TAG_BYTES = 16;

    private static final String TRANSFORMATION = "AES/GCM/NoPadding"; // "AES" a secas sería ECB
    private static final SecureRandom RANDOM = new SecureRandom();

    private AesGcm() {
    }

    public static SecretKey newKey() throws GeneralSecurityException {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        return generator.generateKey();
    }

    /** {@code context} no se cifra, pero queda atado al mensaje: por ejemplo, el id del pedido al que pertenece. */
    public static byte[] encrypt(SecretKey key, byte[] plain, String context) throws GeneralSecurityException {
        byte[] iv = new byte[IV_BYTES];
        RANDOM.nextBytes(iv);
        Cipher cipher = cipher(Cipher.ENCRYPT_MODE, key, iv, context);
        return ByteBuffer.allocate(IV_BYTES + cipher.getOutputSize(plain.length))
                .put(iv)
                .put(cipher.doFinal(plain))
                .array();
    }

    /** @throws AEADBadTagException si cambió un solo bit, o si la clave o el contexto son otros */
    public static byte[] decrypt(SecretKey key, byte[] message, String context) throws GeneralSecurityException {
        if (message.length < IV_BYTES + TAG_BYTES) {
            throw new AEADBadTagException("Mensaje demasiado corto");
        }
        byte[] iv = new byte[IV_BYTES];
        ByteBuffer buffer = ByteBuffer.wrap(message).get(iv);
        byte[] encrypted = new byte[buffer.remaining()];
        buffer.get(encrypted);
        return cipher(Cipher.DECRYPT_MODE, key, iv, context).doFinal(encrypted);
    }

    private static Cipher cipher(int mode, SecretKey key, byte[] iv, String context) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(mode, key, new GCMParameterSpec(TAG_BYTES * 8, iv));
        cipher.updateAAD(context.getBytes(StandardCharsets.UTF_8));
        return cipher;
    }
}
