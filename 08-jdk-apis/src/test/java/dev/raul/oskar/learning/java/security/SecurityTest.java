package dev.raul.oskar.learning.java.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.InvalidAlgorithmParameterException;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.security.SecureRandom;
import java.security.Security;
import java.security.UnrecoverableKeyException;
import java.util.Arrays;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.security.auth.Subject;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.PasswordCallback;
import javax.security.auth.login.AppConfigurationEntry;
import javax.security.auth.login.AppConfigurationEntry.LoginModuleControlFlag;
import javax.security.auth.login.Configuration;
import javax.security.auth.login.FailedLoginException;
import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;
import javax.security.auth.spi.LoginModule;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SecurityTest {

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] xor(byte[] a, byte[] b) {
        byte[] result = new byte[Math.min(a.length, b.length)];
        for (int i = 0; i < result.length; i++) {
            result[i] = (byte) (a[i] ^ b[i]);
        }
        return result;
    }

    @Nested
    class DigestsAndPasswords {

        @Test
        void sha256MatchesTheKnownVector() throws Exception {
            // Vector de prueba de FIPS 180: comprueba el algoritmo contra un dato ajeno, no contra sí mismo
            assertThat(Digests.sha256(new ByteArrayInputStream(bytes("abc"))))
                    .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
        }

        @Test
        void oneBitChangesHalfTheDigest() throws Exception {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] a = sha.digest(bytes("120.00")); // digest() además reinicia el objeto
            byte[] b = sha.digest(bytes("120.01"));
            int different = 0;
            for (byte bits : xor(a, b)) {
                different += Integer.bitCount(bits & 0xFF);
            }
            assertThat(different).isBetween(90, 166); // de 256; lo esperado son 128
        }

        @Test
        void anHmacNeedsTheKey() throws Exception {
            SecretKey key = new SecretKeySpec(bytes("clave-del-webhook"), "HmacSHA256");
            byte[] signature = Digests.hmac(key, "{\"pago\":\"PAY-1\",\"monto\":120}");
            assertThat(Digests.verifyHmac(key, "{\"pago\":\"PAY-1\",\"monto\":120}", signature)).isTrue();
            assertThat(Digests.verifyHmac(key, "{\"pago\":\"PAY-1\",\"monto\":1}", signature)).isFalse();
            SecretKey other = new SecretKeySpec(bytes("otra"), "HmacSHA256");
            assertThat(Digests.verifyHmac(other, "{\"pago\":\"PAY-1\",\"monto\":120}", signature)).isFalse();
        }

        @Test
        void equalPasswordsAreStoredDifferently() throws Exception {
            String ana = Passwords.hash("secreto".toCharArray(), 1_000);
            String luis = Passwords.hash("secreto".toCharArray(), 1_000);
            assertThat(ana).isNotEqualTo(luis); // la sal: una tabla precalculada no sirve
            assertThat(Passwords.verify("secreto".toCharArray(), ana)).isTrue();
            assertThat(Passwords.verify("Secreto".toCharArray(), ana)).isFalse();
        }

        @Test
        void theCostTravelsWithTheHash() throws Exception {
            String old = Passwords.hash("secreto".toCharArray(), 1_000);
            assertThat(Passwords.verify("secreto".toCharArray(), old)).isTrue(); // sigue sirviendo
            assertThat(Passwords.needsRehash(old, Passwords.ITERATIONS)).isTrue();
            assertThatThrownBy(() -> Passwords.verify("x".toCharArray(), "5ebe2294ecd0e0f0"))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class Ciphers {

        private final byte[] iv = new byte[16];

        @Test
        void aesAloneMeansEcbAndEcbShowsPatterns() throws Exception {
            SecretKey key = AesGcm.newKey();
            byte[] plain = "A".repeat(32).getBytes(StandardCharsets.US_ASCII); // dos bloques iguales
            Cipher byDefault = Cipher.getInstance("AES");
            byDefault.init(Cipher.ENCRYPT_MODE, key);
            byte[] encrypted = byDefault.doFinal(plain);
            assertThat(Arrays.copyOfRange(encrypted, 0, 16)).isEqualTo(Arrays.copyOfRange(encrypted, 16, 32));

            Cipher ecb = Cipher.getInstance("AES/ECB/PKCS5Padding");
            ecb.init(Cipher.ENCRYPT_MODE, key);
            assertThat(ecb.doFinal(plain)).isEqualTo(encrypted); // "AES" y ECB son lo mismo
        }

        @Test
        void cbcHidesButDoesNotProtect() throws Exception {
            SecretKey key = AesGcm.newKey();
            Cipher cbc = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cbc.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
            byte[] encrypted = cbc.doFinal(bytes("pedido=ORD-00001monto=0120.00MXN"));

            encrypted[7] ^= '1' ^ '9'; // cambia el bloque 1: el byte 7 del bloque 2 cambia igual

            cbc.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
            String tampered = new String(cbc.doFinal(encrypted), StandardCharsets.ISO_8859_1);
            assertThat(tampered).endsWith("monto=0920.00MXN"); // sin la clave, y sin ningún error
        }

        @Test
        void gcmRoundTripAndDetectsAnyChange() throws Exception {
            SecretKey key = AesGcm.newKey();
            byte[] message = AesGcm.encrypt(key, bytes("4111 1111"), "ORD-00000001");
            assertThat(message).hasSize(AesGcm.IV_BYTES + 9 + AesGcm.TAG_BYTES); // sin relleno
            assertThat(AesGcm.decrypt(key, message, "ORD-00000001")).isEqualTo(bytes("4111 1111"));

            for (int i = 0; i < message.length; i++) {
                byte[] tampered = message.clone();
                tampered[i] ^= 1;
                assertThatThrownBy(() -> AesGcm.decrypt(key, tampered, "ORD-00000001"))
                        .isInstanceOf(AEADBadTagException.class);
            }
        }

        @Test
        void theContextTiesAMessageToItsOrder() throws Exception {
            SecretKey key = AesGcm.newKey();
            byte[] message = AesGcm.encrypt(key, bytes("4111 1111"), "ORD-00000001");
            // Alguien copia la tarjeta cifrada a otro pedido de la base de datos
            assertThatThrownBy(() -> AesGcm.decrypt(key, message, "ORD-00000002"))
                    .isInstanceOf(AEADBadTagException.class);
        }

        @Test
        void aRepeatedIvLeaksTheXorOfTheMessages() throws Exception {
            SecretKey key = AesGcm.newKey();
            GCMParameterSpec spec = new GCMParameterSpec(128, new byte[12]);
            Cipher first = Cipher.getInstance("AES/GCM/NoPadding");
            first.init(Cipher.ENCRYPT_MODE, key, spec);
            byte[] a = first.doFinal(bytes("saldo: 100"));
            // El mismo objeto se niega…
            assertThatThrownBy(() -> first.init(Cipher.ENCRYPT_MODE, key, spec))
                    .isInstanceOf(InvalidAlgorithmParameterException.class);
            // … pero uno nuevo no sabe nada del anterior
            Cipher second = Cipher.getInstance("AES/GCM/NoPadding");
            second.init(Cipher.ENCRYPT_MODE, key, spec);
            byte[] b = second.doFinal(bytes("saldo: 999"));

            byte[] recovered = xor(xor(a, b), bytes("saldo: 100")); // quien conoce un mensaje lee el otro
            assertThat(recovered).isEqualTo(bytes("saldo: 999"));
        }

        @Test
        void aCipherIsAskedByNameToAProvider() throws Exception {
            assertThat(Cipher.getInstance("AES/GCM/NoPadding").getProvider().getName()).isEqualTo("SunJCE");
            assertThat(MessageDigest.getInstance("SHA-256").getProvider().getName()).isEqualTo("SUN");
            assertThatThrownBy(() -> Cipher.getInstance("AES/MAGIA/NoPadding"))
                    .isInstanceOf(NoSuchAlgorithmException.class);
            assertThat(Cipher.getMaxAllowedKeyLength("AES")).isEqualTo(Integer.MAX_VALUE); // sin el límite de 128 [9]
            assertThat(Security.getAlgorithms("KeyAgreement")).contains("X25519");
        }
    }

    @Nested
    class PublicKeyCryptography {

        @Test
        void aSignatureProvesTheAuthorAndTheContent() throws Exception {
            KeyPair keys = PublicKeys.newKeys("Ed25519");
            byte[] signed = PublicKeys.sign("Ed25519", keys.getPrivate(), bytes("reembolso de 100"));
            assertThat(signed).hasSize(64);
            var received = PublicKeys.decode("Ed25519", keys.getPublic().getEncoded());
            assertThat(PublicKeys.verify("Ed25519", received, bytes("reembolso de 100"), signed)).isTrue();
            assertThat(PublicKeys.verify("Ed25519", received, bytes("reembolso de 900"), signed)).isFalse();
            var other = PublicKeys.newKeys("Ed25519").getPublic();
            assertThat(PublicKeys.verify("Ed25519", other, bytes("reembolso de 100"), signed)).isFalse();
        }

        @Test
        void ed25519IsDeterministicAndEcdsaIsNot() throws Exception {
            KeyPair ed = PublicKeys.newKeys("Ed25519");
            assertThat(PublicKeys.sign("Ed25519", ed.getPrivate(), bytes("x")))
                    .isEqualTo(PublicKeys.sign("Ed25519", ed.getPrivate(), bytes("x")));
            KeyPair ec = PublicKeys.newKeys("EC");
            assertThat(PublicKeys.sign("SHA256withECDSA", ec.getPrivate(), bytes("x")))
                    .isNotEqualTo(PublicKeys.sign("SHA256withECDSA", ec.getPrivate(), bytes("x")));
        }

        @Test
        void bothSidesAgreeOnAKeyThatNeverTravels() throws Exception {
            KeyPair shop = PublicKeys.newKeys("X25519");
            KeyPair bank = PublicKeys.newKeys("X25519");
            SecretKey shopKey = PublicKeys.agree(shop.getPrivate(), bank.getPublic(), "pagos");
            SecretKey bankKey = PublicKeys.agree(bank.getPrivate(), shop.getPublic(), "pagos");
            byte[] message = AesGcm.encrypt(shopKey, bytes("hola"), "saludo");
            assertThat(AesGcm.decrypt(bankKey, message, "saludo")).isEqualTo(bytes("hola"));
            assertThat(PublicKeys.agree(shop.getPrivate(), bank.getPublic(), "logs")).isNotEqualTo(shopKey);
        }

        @Test
        void rsaOnlyFitsAShortMessage() throws Exception {
            Cipher rsa = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            rsa.init(Cipher.ENCRYPT_MODE, PublicKeys.newKeys("RSA").getPublic());
            assertThat(rsa.doFinal(AesGcm.newKey().getEncoded())).isNotEmpty(); // una clave AES sí cabe
            assertThatThrownBy(() -> rsa.doFinal(new byte[1_000]))
                    .isInstanceOf(GeneralSecurityException.class); // por eso RSA cifra la clave, no el archivo
        }
    }

    @Nested
    class KeyStores {

        @Test
        void aKeySurvivesInThePkcs12File(@TempDir Path directory) throws Exception {
            Path file = directory.resolve("claves.p12");
            SecretKey key = AesGcm.newKey();
            KeyVault.open(file, "cambiame".toCharArray()).put("tarjetas", key);

            KeyVault reopened = KeyVault.open(file, "cambiame".toCharArray());
            assertThat(reopened.get("tarjetas").getEncoded()).isEqualTo(key.getEncoded());
            assertThat(reopened.get("otra")).isNull();
        }

        @Test
        void aWrongPasswordIsAnIoExceptionWithItsCause(@TempDir Path directory) throws Exception {
            Path file = directory.resolve("claves.p12");
            KeyVault.open(file, "cambiame".toCharArray()).put("tarjetas", AesGcm.newKey());
            assertThatThrownBy(() -> KeyVault.open(file, "otra".toCharArray()))
                    .isInstanceOf(IOException.class)
                    .hasCauseInstanceOf(UnrecoverableKeyException.class);
            Files.write(file, new byte[] {1, 2, 3}); // un archivo dañado también es IOException, sin esa causa
            assertThatThrownBy(() -> KeyVault.open(file, "cambiame".toCharArray()))
                    .isInstanceOf(IOException.class)
                    .hasNoCause();
        }

        @Test
        void pkcs12IsTheDefaultAndJksRejectsSecretKeys() throws Exception {
            assertThat(KeyStore.getDefaultType()).isEqualTo("pkcs12");
            KeyStore jks = KeyStore.getInstance("JKS");
            jks.load(null, null);
            SecretKey key = AesGcm.newKey();
            assertThatThrownBy(() -> jks.setKeyEntry("tarjetas", key, "cambiame".toCharArray(), null))
                    .isInstanceOf(KeyStoreException.class);
        }
    }

    @Nested
    class Randomness {

        @Test
        void twoValuesOfRandomRevealTheRest() {
            Random coupons = new Random();
            int first = coupons.nextInt();
            int second = coupons.nextInt();
            // El estado tiene 48 bits y nextInt() enseña 32: quedan 65,536 posibilidades
            long state = -1;
            for (long low = 0; low < 1 << 16; low++) {
                long candidate = ((first & 0xFFFF_FFFFL) << 16) | low;
                if ((int) (next(candidate) >>> 16) == second) {
                    state = next(candidate);
                }
            }
            assertThat((int) (next(state) >>> 16)).isEqualTo(coupons.nextInt());
        }

        private static long next(long state) {
            return (state * 0x5DEECE66DL + 0xBL) & ((1L << 48) - 1);
        }

        @Test
        void sha1prngWithASeedRepeatsButTheDefaultDoesNot() throws Exception {
            SecureRandom a = SecureRandom.getInstance("SHA1PRNG");
            SecureRandom b = SecureRandom.getInstance("SHA1PRNG");
            a.setSeed(42); // antes del primer uso, la semilla SUSTITUYE a la del sistema
            b.setSeed(42);
            assertThat(a.nextLong()).isEqualTo(b.nextLong());

            SecureRandom c = new SecureRandom();
            SecureRandom d = new SecureRandom();
            c.setSeed(42); // en el de por defecto solo se suma a la entropía
            d.setSeed(42);
            assertThat(c.nextLong()).isNotEqualTo(d.nextLong());
        }
    }

    @Nested
    class LegacyAccessControl {

        @Test
        @SuppressWarnings("removal")
        void theSecurityManagerCannotBeInstalled() {
            assertThat(System.getSecurityManager()).isNull();
            assertThatThrownBy(() -> System.setSecurityManager(new SecurityManager()))
                    .isInstanceOf(UnsupportedOperationException.class); // [18]: hay que pedirlo al arrancar
        }

        @Test
        void jaasSeparatesHowYouLogInFromWhoYouAre() throws Exception {
            Subject subject = login("cambiame");
            assertThat(subject.getPrincipals()).extracting(Principal::getName).containsExactly("almacen");
            String current = Subject.callAs(subject, // [18], en lugar de doAs
                    () -> Subject.current().getPrincipals().iterator().next().getName());
            assertThat(current).isEqualTo("almacen");
            assertThat(Subject.current()).isNull(); // fuera de callAs no hay nadie
            assertThatThrownBy(() -> login("mala")).isInstanceOf(FailedLoginException.class);
        }

        private static Subject login(String password) throws LoginException {
            CallbackHandler handler = callbacks -> ((PasswordCallback) callbacks[0]).setPassword(password.toCharArray());
            Configuration configuration = new Configuration() {
                @Override
                public AppConfigurationEntry[] getAppConfigurationEntry(String name) {
                    return new AppConfigurationEntry[] {new AppConfigurationEntry(
                            WarehouseLogin.class.getName(), LoginModuleControlFlag.REQUIRED, Map.of())};
                }
            };
            LoginContext context = new LoginContext("tienda", new Subject(), handler, configuration);
            context.login();
            return context.getSubject();
        }
    }

    record User(String name) implements Principal {
        @Override
        public String getName() {
            return name;
        }
    }

    /** JAAS lo crea por reflexión, en dos fases: {@code login} comprueba y {@code commit} agrega la identidad. */
    public static final class WarehouseLogin implements LoginModule {

        private Subject subject;
        private CallbackHandler handler;

        @Override
        public void initialize(Subject newSubject, CallbackHandler newHandler, Map<String, ?> shared,
                Map<String, ?> options) {
            subject = newSubject;
            handler = newHandler;
        }

        @Override
        public boolean login() throws LoginException {
            PasswordCallback callback = new PasswordCallback("Contraseña: ", false);
            try {
                handler.handle(new Callback[] {callback});
            } catch (Exception e) {
                throw new LoginException(e.getMessage());
            }
            if (!Arrays.equals(callback.getPassword(), "cambiame".toCharArray())) {
                throw new FailedLoginException("Contraseña incorrecta");
            }
            return true;
        }

        @Override
        public boolean commit() {
            return subject.getPrincipals().addAll(Set.of(new User("almacen")));
        }

        @Override
        public boolean abort() {
            return true;
        }

        @Override
        public boolean logout() {
            return subject.getPrincipals().removeIf(User.class::isInstance);
        }
    }
}
