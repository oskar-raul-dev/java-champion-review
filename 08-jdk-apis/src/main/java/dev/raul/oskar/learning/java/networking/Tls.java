package dev.raul.oskar.learning.java.networking;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLEngineResult.HandshakeStatus;
import javax.net.ssl.SSLException;
import javax.net.ssl.TrustManagerFactory;

/** TLS con JSSE: de un almacén PKCS12 a un {@link SSLContext}, y un saludo completo sin red con {@link SSLEngine}. */
public final class Tls {

    private Tls() {
    }

    /** Crea con {@code keytool} una clave y su certificado autofirmado para {@code host}. */
    public static void selfSigned(Path store, String password, String host) throws IOException, InterruptedException {
        Process keytool = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "keytool").toString(),
                "-genkeypair", "-alias", "tienda", "-keyalg", "EC", "-dname", "CN=" + host,
                "-ext", "san=dns:" + host, "-validity", "2", "-storetype", "PKCS12",
                "-keystore", store.toString(), "-storepass", password)
                .redirectErrorStream(true)
                .start();
        String output = new String(keytool.getInputStream().readAllBytes());
        if (keytool.waitFor() != 0) {
            throw new IOException("keytool falló: " + output);
        }
    }

    /** El servidor presenta su clave (KeyManager); el cliente decide en quién confía (TrustManager). */
    public static SSLContext context(Path store, char[] password) throws IOException, GeneralSecurityException {
        KeyStore keys = KeyStore.getInstance("PKCS12");
        try (InputStream input = Files.newInputStream(store)) {
            keys.load(input, password);
        }
        KeyManagerFactory identity = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        identity.init(keys, password);
        KeyStore trusted = KeyStore.getInstance("PKCS12"); // solo el certificado, como lo tendría el cliente
        trusted.load(null, null);
        trusted.setCertificateEntry("tienda", keys.getCertificate("tienda"));
        TrustManagerFactory trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trust.init(trusted);

        SSLContext context = SSLContext.getInstance("TLS");
        context.init(identity.getKeyManagers(), trust.getTrustManagers(), null);
        return context;
    }

    /**
     * El saludo entre dos motores en memoria. {@link SSLEngine} no toca la red: dice qué bytes mandar y espera los que
     * llegan. Es lo que hay debajo de un servidor NIO con TLS. Devuelve quién habló y cuántos bytes mandó.
     */
    public static List<String> handshake(SSLEngine client, SSLEngine server) throws SSLException {
        client.setUseClientMode(true);
        server.setUseClientMode(false);
        ByteBuffer toServer = ByteBuffer.allocate(client.getSession().getPacketBufferSize() * 2);
        ByteBuffer toClient = ByteBuffer.allocate(server.getSession().getPacketBufferSize() * 2);
        List<String> flights = new ArrayList<>();
        client.beginHandshake();
        server.beginHandshake();
        for (int turns = 0; turns < 100 && !(finished(client) && finished(server)); turns++) {
            step(client, "cliente", toClient, toServer, flights);
            step(server, "servidor", toServer, toClient, flights);
        }
        return flights;
    }

    private static boolean finished(SSLEngine engine) {
        return engine.getHandshakeStatus() == HandshakeStatus.NOT_HANDSHAKING;
    }

    private static void step(SSLEngine engine, String name, ByteBuffer in, ByteBuffer out, List<String> flights)
            throws SSLException {
        switch (engine.getHandshakeStatus()) {
            case NEED_WRAP -> {
                int before = out.position();
                engine.wrap(ByteBuffer.allocate(0), out);
                flights.add(name + " → " + (out.position() - before));
            }
            case NEED_UNWRAP -> {
                in.flip();
                engine.unwrap(in, ByteBuffer.allocate(engine.getSession().getApplicationBufferSize()));
                in.compact();
            }
            case NEED_TASK -> { // lo pesado (firmas, claves) se entrega aparte para no frenar al selector
                for (Runnable task = engine.getDelegatedTask(); task != null; task = engine.getDelegatedTask()) {
                    task.run();
                }
            }
            default -> {
            }
        }
    }
}
