package dev.raul.oskar.learning.java.servlets;

import jakarta.servlet.FilterRegistration;
import jakarta.servlet.ServletContainerInitializer;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletRegistration;
import java.util.EnumSet;
import java.util.Set;

/**
 * Registra toda la aplicación por código, sin {@code web.xml}: el contenedor llama a {@code onStartup} al arrancar. Es
 * el mecanismo con el que Spring Boot (y Spring MVC sin Boot) se registra en un Tomcat: un
 * {@link ServletContainerInitializer} que da de alta su {@code DispatcherServlet}.
 */
public final class ShopInitializer implements ServletContainerInitializer {

    @Override
    public void onStartup(Set<Class<?>> classes, ServletContext ctx) {
        ServletRegistration.Dynamic lifecycle = ctx.addServlet("lifecycle", new ShopServlets.LifecycleServlet());
        lifecycle.setInitParameter("tienda", "centro");
        lifecycle.setLoadOnStartup(1); // init al arrancar, no en la primera petición
        lifecycle.addMapping("/vida");

        ctx.addServlet("visits", new ShopServlets.VisitsServlet()).addMapping("/visitas");
        ctx.addServlet("cart", new ShopServlets.CartServlet()).addMapping("/carrito");
        ctx.addServlet("dispatch", new ShopServlets.DispatchServlet()).addMapping("/despacho");
        ctx.addServlet("fragment", new ShopServlets.FragmentServlet()).addMapping("/fragmento");
        ServletRegistration.Dynamic async = ctx.addServlet("async", new ShopServlets.AsyncQuoteServlet());
        async.setAsyncSupported(true);
        async.addMapping("/cotizacion");
        ctx.addServlet("failing", new ShopServlets.FailingServlet()).addMapping("/inventario");
        ctx.addServlet("errorPage", new ShopServlets.ErrorPageServlet()).addMapping("/error");

        FilterRegistration.Dynamic trace = ctx.addFilter("trace", new ShopFilters.TraceFilter());
        trace.addMappingForUrlPatterns(EnumSet.allOf(jakarta.servlet.DispatcherType.class), false, "/admin/*");
        FilterRegistration.Dynamic auth = ctx.addFilter("auth", new ShopFilters.AuthFilter());
        auth.addMappingForUrlPatterns(null, false, "/admin/*"); // después de trace: el orden de registro manda
        ctx.addServlet("admin", new ShopServlets.FragmentServlet()).addMapping("/admin/reporte");
    }
}
