package dev.raul.oskar.learning.java.networking;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;

/** Direcciones: resolver un nombre y decidir si el servidor puede conectarse a él. */
public final class Addresses {

    private Addresses() {
    }

    /**
     * Cierto si TODAS las direcciones del host son públicas. Es la primera defensa contra SSRF: que un usuario mande
     * una URL ("la foto de mi producto") que apunta a la red interna.
     *
     * <p>No basta por sí sola: entre esta consulta y la conexión, el DNS puede cambiar de respuesta.
     */
    public static boolean isPublic(URI uri) throws UnknownHostException {
        if (uri.getHost() == null) {
            return false;
        }
        for (InetAddress address : InetAddress.getAllByName(uri.getHost())) { // un nombre puede tener varias
            if (address.isLoopbackAddress() || address.isAnyLocalAddress() || address.isLinkLocalAddress()
                    || address.isSiteLocalAddress() || address.isMulticastAddress() || isUniqueLocalV6(address)) {
                return false;
            }
        }
        return true;
    }

    /** fc00::/7, las privadas de IPv6: {@code isSiteLocalAddress} solo conoce el rango viejo, fec0::/10. */
    private static boolean isUniqueLocalV6(InetAddress address) {
        byte[] bytes = address.getAddress();
        return bytes.length == 16 && (bytes[0] & 0xFE) == 0xFC;
    }
}
