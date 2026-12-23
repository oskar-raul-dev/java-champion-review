package dev.raul.oskar.learning.java.servlets;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serial;

/**
 * Filtros: una cadena (Chain of Responsibility, lección {@code gof}) que envuelve al servlet. Cada filtro puede hacer
 * algo antes, cortar la cadena (no llamar a {@code chain.doFilter}) o hacer algo después. El orden de registro es el
 * orden de ejecución.
 */
public final class ShopFilters {

    private ShopFilters() {
    }

    /** Agrega el orden en que pasó la petición, para ver la cadena. */
    public static final class TraceFilter extends HttpFilter {
        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
                throws IOException, ServletException {
            resp.addHeader("X-Trace", "traza");
            chain.doFilter(req, resp);
        }
    }

    /** Corta la cadena si falta el token: el servlet nunca se entera. */
    public static final class AuthFilter extends HttpFilter {
        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
                throws IOException, ServletException {
            if (!"secreto".equals(req.getHeader("X-Token"))) {
                resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "falta el token");
                return; // no se llama a chain.doFilter: la cadena se corta aquí
            }
            resp.addHeader("X-Trace", "auth");
            chain.doFilter(req, resp);
        }
    }
}
