package dev.raul.oskar.learning.java.platform;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.server.RMIClientSocketFactory;
import java.rmi.server.RMIServerSocketFactory;
import java.util.Map;
import java.util.Set;
import javax.management.MBeanServer;
import javax.management.remote.JMXAuthenticator;
import javax.management.remote.JMXConnector;
import javax.management.remote.JMXConnectorFactory;
import javax.management.remote.JMXConnectorServer;
import javax.management.remote.JMXConnectorServerFactory;
import javax.management.remote.JMXPrincipal;
import javax.management.remote.JMXServiceURL;
import javax.management.remote.rmi.RMIConnectorServer;
import javax.security.auth.Subject;

/**
 * JMX remoto desde el código, con contraseña y solo en esta máquina. Lo habitual es activarlo con
 * {@code -Dcom.sun.management.jmxremote.*}; abierto y sin contraseña equivale a regalar el control de la JVM.
 */
public final class JmxLink implements AutoCloseable {

    private final JMXConnectorServer server;

    public JmxLink(MBeanServer beans, String user, String password) throws IOException {
        JMXAuthenticator authenticator = credentials -> {
            if (credentials instanceof String[] pair && pair.length == 2
                    && user.equals(pair[0]) && password.equals(pair[1])) {
                return new Subject(true, Set.of(new JMXPrincipal(user)), Set.of(), Set.of());
            }
            throw new SecurityException("Usuario o contraseña incorrectos");
        };
        Loopback sockets = new Loopback();
        server = JMXConnectorServerFactory.newJMXConnectorServer(new JMXServiceURL("rmi", "127.0.0.1", 0), Map.of(
                JMXConnectorServer.AUTHENTICATOR, authenticator,
                RMIConnectorServer.RMI_CLIENT_SOCKET_FACTORY_ATTRIBUTE, sockets,
                RMIConnectorServer.RMI_SERVER_SOCKET_FACTORY_ATTRIBUTE, sockets), beans);
        server.start();
    }

    /** Incluye el objeto remoto serializado, así que no hace falta un registro RMI. */
    public JMXServiceURL url() {
        return server.getAddress();
    }

    public static JMXConnector connect(JMXServiceURL url, String user, String password) throws IOException {
        return JMXConnectorFactory.connect(url, Map.of(JMXConnector.CREDENTIALS, new String[] {user, password}));
    }

    @Override
    public void close() throws IOException {
        server.stop();
    }

    /** RMI escucha por defecto en todas las interfaces; con esta fábrica, solo en 127.0.0.1. */
    record Loopback() implements RMIClientSocketFactory, RMIServerSocketFactory, java.io.Serializable {

        @Override
        public Socket createSocket(String host, int port) throws IOException {
            return new Socket(InetAddress.getLoopbackAddress(), port);
        }

        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            return new ServerSocket(port, 50, InetAddress.getLoopbackAddress());
        }
    }
}
