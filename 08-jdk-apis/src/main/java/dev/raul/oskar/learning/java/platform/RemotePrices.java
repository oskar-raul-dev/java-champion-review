package dev.raul.oskar.learning.java.platform;

import java.rmi.NoSuchObjectException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Map;

/** RMI: llamar a un objeto de otra JVM como si fuera local. Hoy sobrevive debajo de JMX. */
public interface RemotePrices extends Remote {

    /** {@link RemoteException} es obligatoria: la red puede fallar aunque el método no falle. */
    String price(String sku) throws RemoteException;

    /** Vacía la lista que recibe… que es una copia. */
    int drain(List<String> skus) throws RemoteException;

    /** La implementación, en el servidor. */
    final class Server implements RemotePrices, AutoCloseable {

        private final Map<String, String> prices;

        public Server(Map<String, String> prices) {
            this.prices = Map.copyOf(prices);
        }

        /** Publica el objeto y devuelve su stub: el proxy que convierte cada llamada en un mensaje. */
        public RemotePrices export() throws RemoteException {
            JmxLink.Loopback sockets = new JmxLink.Loopback();
            return (RemotePrices) UnicastRemoteObject.exportObject(this, 0, sockets, sockets);
        }

        @Override
        public String price(String sku) {
            return prices.get(sku);
        }

        @Override
        public int drain(List<String> skus) {
            int size = skus.size();
            skus.clear();
            return size;
        }

        @Override
        public void close() throws NoSuchObjectException {
            UnicastRemoteObject.unexportObject(this, true); // si no, la JVM no termina
        }
    }
}
