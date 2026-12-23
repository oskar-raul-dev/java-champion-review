package dev.raul.oskar.learning.java.servlets;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/** Recorrido de la lección {@code servlets}: arranca Tomcat embebido, hace dos peticiones y lo detiene. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        try (EmbeddedTomcat server = new EmbeddedTomcat()) {
            int port = server.start();
            HttpClient client = HttpClient.newHttpClient();
            for (String path : new String[] {"/despacho?modo=include", "/inventario"}) {
                HttpResponse<String> r = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).build(),
                        HttpResponse.BodyHandlers.ofString());
                System.out.println("GET " + path + " → " + r.statusCode() + " " + r.body());
            }
        }
    }
}
