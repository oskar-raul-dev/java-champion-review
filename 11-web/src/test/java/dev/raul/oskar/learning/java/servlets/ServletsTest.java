package dev.raul.oskar.learning.java.servlets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.Timeout;

/** Un Tomcat para toda la clase: arrancarlo cuesta; cada prueba usa su propia ruta. */
@Timeout(60)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ServletsTest {

    private EmbeddedTomcat server;
    private String base;
    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeAll
    void start() throws Exception {
        server = new EmbeddedTomcat();
        base = "http://127.0.0.1:" + server.start();
    }

    @AfterAll
    void stop() throws Exception {
        server.close();
    }

    private HttpResponse<String> get(String path, String... headers) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(base + path));
        for (int i = 0; i < headers.length; i += 2) {
            request.header(headers[i], headers[i + 1]);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void initRunsOnceAtStartupAndServiceOncePerRequest() throws Exception {
        get("/vida");
        get("/vida");
        List<String> events = ShopServlets.LifecycleServlet.EVENTS;
        assertThat(events).first().isEqualTo("init centro");             // loadOnStartup: antes de la primera petición
        assertThat(events.stream().filter(e -> e.startsWith("service"))).hasSizeGreaterThanOrEqualTo(2);
        assertThat(events).contains("service true");                       // un hilo del pool del conector (http-nio)
    }

    @Test
    void aFieldInAServletIsSharedByConcurrentRequests() throws Exception {
        List<CompletableFuture<HttpResponse<String>>> calls = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            calls.add(client.sendAsync(HttpRequest.newBuilder(URI.create(base + "/visitas")).build(),
                    HttpResponse.BodyHandlers.ofString()));
        }
        CompletableFuture.allOf(calls.toArray(CompletableFuture[]::new)).join();
        String[] counts = get("/visitas?leer").body().split(",");
        assertThat(Integer.parseInt(counts[1])).isEqualTo(200);             // AtomicInteger: todas
        assertThat(Integer.parseInt(counts[0])).isLessThan(200);            // el int: se pierden incrementos
    }

    @Test
    void theSessionRemembersTheCartThroughTheJsessionidCookie() throws Exception {
        HttpClient withCookies = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
        HttpClient withoutCookies = HttpClient.newHttpClient();
        var add = (java.util.function.Function<String, HttpRequest>) sku -> HttpRequest
                .newBuilder(URI.create(base + "/carrito?sku=" + sku)).POST(HttpRequest.BodyPublishers.noBody()).build();
        HttpResponse<String> first = withCookies.send(add.apply("CAF-0001"), HttpResponse.BodyHandlers.ofString());
        assertThat(first.headers().firstValue("Set-Cookie")).get().asString().startsWith("JSESSIONID=").contains("HttpOnly");
        assertThat(withCookies.send(add.apply("TAZ-0001"), HttpResponse.BodyHandlers.ofString()).body())
                .isEqualTo("[CAF-0001, TAZ-0001]");
        assertThat(withoutCookies.send(add.apply("TAZ-0001"), HttpResponse.BodyHandlers.ofString()).body())
                .isEqualTo("[TAZ-0001]");                                    // sin cookie, otra sesión
    }

    @Test
    void forwardReplacesTheResponseAndIncludeEmbedsIt() throws Exception {
        assertThat(get("/despacho?modo=forward").body()).isEqualTo("{fragmento}");
        assertThat(get("/despacho?modo=include").body()).isEqualTo("[antes]{fragmento}[después]");
    }

    @Test
    void filtersRunInRegistrationOrderAndCanCutTheChain() throws Exception {
        HttpResponse<String> denied = get("/admin/reporte");
        assertThat(denied.statusCode()).isEqualTo(401);
        assertThat(denied.headers().allValues("X-Trace")).containsExactly("traza");     // auth cortó la cadena
        HttpResponse<String> allowed = get("/admin/reporte", "X-Token", "secreto");
        assertThat(allowed.statusCode()).isEqualTo(200);
        assertThat(allowed.headers().allValues("X-Trace")).containsExactly("traza", "auth");
    }

    @Test
    void anAsyncServletFreesTheContainerThread() throws Exception {
        HttpResponse<String> r = get("/cotizacion");
        assertThat(r.statusCode()).isEqualTo(200);
        assertThat(r.body()).startsWith("cotización lista; la pidió http-nio"); // la respuesta la escribió otro hilo
    }

    @Test
    void anExceptionGoesToTheErrorPage() throws Exception {
        HttpResponse<String> r = get("/inventario");
        assertThat(r.statusCode()).isEqualTo(500);
        assertThat(r.body()).isEqualTo("Lo sentimos: inventario no disponible");
    }

    @Test
    void javaxIsGoneJakartaIsTheNamespace() {
        assertThatThrownBy(() -> Class.forName("javax.servlet.http.HttpServlet")).isInstanceOf(ClassNotFoundException.class);
        assertThat(jakarta.servlet.http.HttpServlet.class.getPackageName()).isEqualTo("jakarta.servlet.http");
    }
}
