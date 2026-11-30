package com.sistemas.crud;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Expone el puerto de la instancia en la respuesta HTTP para evidenciar el balanceo de carga.
 */
@Component
public class InstanciaHeaderFiltro extends OncePerRequestFilter {

    @Value("${server.port:8081}")
    private String puertoInstancia;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        response.setHeader("X-Instancia-Puerto", puertoInstancia);
        filterChain.doFilter(request, response);
    }
}
