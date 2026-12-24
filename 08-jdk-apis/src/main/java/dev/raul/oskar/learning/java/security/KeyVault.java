package dev.raul.oskar.learning.java.security;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import javax.crypto.SecretKey;

/** Un almacén PKCS12, el formato por defecto desde Java 9 (antes, JKS, que ni siquiera guarda claves simétricas). */
public final class KeyVault {

    private final Path file;
    private final char[] password;
    private final KeyStore store;

    private KeyVault(Path file, char[] password, KeyStore store) {
        this.file = file;
        this.password = password;
        this.store = store;
    }

    /** Abre el almacén o, si el archivo no existe, empieza uno vacío. */
    public static KeyVault open(Path file, char[] password) throws IOException, GeneralSecurityException {
        KeyStore store = KeyStore.getInstance("PKCS12");
        if (Files.exists(file)) {
            try (InputStream input = Files.newInputStream(file)) {
                store.load(input, password); // comprueba la integridad: una contraseña mala falla aquí
            }
        } else {
            store.load(null, password);
        }
        return new KeyVault(file, password.clone(), store);
    }

    public void put(String alias, SecretKey key) throws IOException, GeneralSecurityException {
        store.setEntry(alias, new KeyStore.SecretKeyEntry(key), new KeyStore.PasswordProtection(password));
        try (OutputStream output = Files.newOutputStream(file)) {
            store.store(output, password);
        }
    }

    /** La clave, o {@code null} si no hay ninguna con ese alias. */
    public SecretKey get(String alias) throws GeneralSecurityException {
        return (SecretKey) store.getKey(alias, password);
    }
}
