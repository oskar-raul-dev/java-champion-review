package dev.raul.oskar.learning.java.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

/** Clave pública: firmar con Ed25519 [15] y acordar un secreto con X25519 [11]. */
public final class PublicKeys {

    private PublicKeys() {
    }

    public static KeyPair newKeys(String algorithm) throws GeneralSecurityException {
        return KeyPairGenerator.getInstance(algorithm).generateKeyPair();
    }

    public static byte[] sign(String algorithm, PrivateKey key, byte[] message) throws GeneralSecurityException {
        Signature signature = Signature.getInstance(algorithm);
        signature.initSign(key);
        signature.update(message);
        return signature.sign();
    }

    public static boolean verify(String algorithm, PublicKey key, byte[] message, byte[] signed)
            throws GeneralSecurityException {
        Signature signature = Signature.getInstance(algorithm);
        signature.initVerify(key);
        signature.update(message);
        return signature.verify(signed);
    }

    /** Una clave pública viaja como bytes X.509 (SubjectPublicKeyInfo) y se reconstruye al llegar. */
    public static PublicKey decode(String algorithm, byte[] encoded) throws GeneralSecurityException {
        return KeyFactory.getInstance(algorithm).generatePublic(new X509EncodedKeySpec(encoded));
    }

    /**
     * Las dos partes llegan a la misma clave sin mandarla. El secreto en bruto no se usa como clave: pasa por HKDF
     * (RFC 5869), aquí a mano con HMAC. ➡️ Desde 25 hay API: {@code javax.crypto.KDF}, en {@code apis25}.
     */
    public static SecretKey agree(PrivateKey mine, PublicKey theirs, String purpose) throws GeneralSecurityException {
        KeyAgreement agreement = KeyAgreement.getInstance("X25519");
        agreement.init(mine);
        agreement.doPhase(theirs, true);
        byte[] extracted = hmac(new byte[32], agreement.generateSecret()); // extract, con la sal vacía del RFC
        byte[] info = (purpose + '\u0001').getBytes(StandardCharsets.UTF_8); // expand: un solo bloque de 32 bytes
        return new SecretKeySpec(hmac(extracted, info), "AES");
    }

    private static byte[] hmac(byte[] key, byte[] data) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data);
    }
}
