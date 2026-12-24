package dev.raul.oskar.learning.java.security;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Arrays;
import java.util.HexFormat;
import javax.crypto.AEADBadTagException;
import javax.crypto.SecretKey;

/** Recorrido de la lección {@code security}: resumir, cifrar, firmar y acordar claves con lo que trae el JDK. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Proveedores: " + Arrays.stream(Security.getProviders()).map(p -> p.getName()).toList());
        System.out.println("SecureRandom: " + new SecureRandom().getAlgorithm());

        byte[] order = "ORD-00000001 · 120.00 MXN".getBytes(StandardCharsets.UTF_8);
        System.out.println("SHA-256: " + Digests.sha256(new ByteArrayInputStream(order)));

        String stored = Passwords.hash("café con leche".toCharArray(), Passwords.ITERATIONS);
        System.out.println("Contraseña guardada: " + stored);
        System.out.println("¿coincide? " + Passwords.verify("café con leche".toCharArray(), stored));

        SecretKey key = AesGcm.newKey();
        byte[] encrypted = AesGcm.encrypt(key, order, "ORD-00000001");
        System.out.println("AES-GCM: " + HexFormat.of().formatHex(encrypted));
        encrypted[AesGcm.IV_BYTES] ^= 1;
        try {
            AesGcm.decrypt(key, encrypted, "ORD-00000001");
        } catch (AEADBadTagException e) {
            System.out.println("Con un bit cambiado: " + e.getMessage());
        }

        KeyPair signer = PublicKeys.newKeys("Ed25519");
        byte[] signature = PublicKeys.sign("Ed25519", signer.getPrivate(), order);
        System.out.println("Firma Ed25519 de " + signature.length + " bytes: "
                + PublicKeys.verify("Ed25519", signer.getPublic(), order, signature));

        KeyPair shop = PublicKeys.newKeys("X25519");
        KeyPair bank = PublicKeys.newKeys("X25519");
        System.out.println("Tienda y banco acuerdan la misma clave: "
                + PublicKeys.agree(shop.getPrivate(), bank.getPublic(), "pagos")
                        .equals(PublicKeys.agree(bank.getPrivate(), shop.getPublic(), "pagos")));
    }
}
