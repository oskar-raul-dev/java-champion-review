package dev.raul.oskar.learning.java.apis25;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PEMEncoder;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Arrays;
import javax.crypto.KDF;
import javax.crypto.KEM;
import javax.crypto.SecretKey;
import javax.crypto.spec.HKDFParameterSpec;

/**
 * Criptografía nueva de 24 y 25:
 *
 * <ul>
 *   <li><b>KDF API</b> [25] (JEP 510): derivar claves con HKDF sin librerías ({@code javax.crypto.KDF}).</li>
 *   <li><b>ML-KEM</b> [24] (JEP 496): intercambio de claves resistente a computadoras cuánticas (encapsular un
 *       secreto con la clave pública del otro).</li>
 *   <li><b>ML-DSA</b> [24] (JEP 497): firmas resistentes a computadoras cuánticas.</li>
 *   <li><b>PEM</b> [pv 25] (JEP 470): codificar y decodificar claves en el formato de texto de siempre.</li>
 * </ul>
 */
@SuppressWarnings("preview")
public final class Crypto25 {

    private Crypto25() {
    }

    /** Deriva una clave AES de 32 bytes a partir de un secreto, una sal y un contexto ("info"). */
    public static SecretKey deriveAesKey(byte[] secret, byte[] salt, byte[] info) throws Exception {
        KDF hkdf = KDF.getInstance("HKDF-SHA256");
        var spec = HKDFParameterSpec.ofExtract().addIKM(secret).addSalt(salt).thenExpand(info, 32);
        return hkdf.deriveKey("AES", spec);
    }

    /** ML-KEM: el emisor encapsula un secreto con la clave pública; el receptor lo recupera con la privada. */
    public static boolean kemRoundTrip() throws Exception {
        KeyPair receiver = KeyPairGenerator.getInstance("ML-KEM").generateKeyPair();
        KEM kem = KEM.getInstance("ML-KEM");
        KEM.Encapsulated sent = kem.newEncapsulator(receiver.getPublic()).encapsulate();
        SecretKey recovered = kem.newDecapsulator(receiver.getPrivate()).decapsulate(sent.encapsulation());
        return Arrays.equals(sent.key().getEncoded(), recovered.getEncoded());
    }

    /** ML-DSA: firma un mensaje y verifica la firma; un mensaje alterado no verifica. */
    public static boolean[] signAndVerify(byte[] message) throws Exception {
        KeyPair keys = KeyPairGenerator.getInstance("ML-DSA").generateKeyPair();
        Signature signer = Signature.getInstance("ML-DSA");
        signer.initSign(keys.getPrivate());
        signer.update(message);
        byte[] signature = signer.sign();

        Signature verifier = Signature.getInstance("ML-DSA");
        verifier.initVerify(keys.getPublic());
        verifier.update(message);
        boolean ok = verifier.verify(signature);

        byte[] tampered = message.clone();
        tampered[0] ^= 1;
        verifier.initVerify(keys.getPublic());
        verifier.update(tampered);
        return new boolean[] {ok, verifier.verify(signature)};
    }

    /** Una clave pública en PEM ("-----BEGIN PUBLIC KEY-----"). */
    public static String publicKeyPem() throws Exception {
        PublicKey key = KeyPairGenerator.getInstance("EC").generateKeyPair().getPublic();
        return PEMEncoder.of().encodeToString(key);
    }
}
