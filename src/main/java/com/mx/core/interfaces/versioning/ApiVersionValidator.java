package com.mx.core.interfaces.versioning;

import java.io.IOException;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro que valida la versión del API solicitada.
 * Retorna 404 si la versión no existe o 410 Gone si la versión fue eliminada.
 */
@Component
public class ApiVersionValidator extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ApiVersionValidator.class);
    
    // Versiones soportadas actualmente
    private static final Set<String> SUPPORTED_VERSIONS = Set.of("v1", "v2", "v3");
    
    // Versiones que fueron eliminadas (retornan 410 Gone)
    private static final Set<String> SUNSET_VERSIONS = Set.of();
    
    // Pattern para extraer versión de la URL: /api/v{version}/...
    private static final Pattern VERSION_PATTERN = Pattern.compile("^/api/(v\\d+)/.*$");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String uri = request.getRequestURI();
        
        // Solo validar rutas que empiezan con /api/
        if (!uri.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // Extraer versión de la URL
        Matcher matcher = VERSION_PATTERN.matcher(uri);
        
        if (matcher.matches()) {
            String version = matcher.group(1);
            
            // Verificar si la versión fue eliminada
            if (SUNSET_VERSIONS.contains(version)) {
                log.warn("Client attempted to access sunset API version: {} - {}", version, uri);
                response.setStatus(HttpStatus.GONE.value());
                response.setContentType("application/json");
                response.getWriter().write(String.format(
                    "{\"error\":\"API version %s has been sunset and is no longer available\",\"supportedVersions\":%s}",
                    version, SUPPORTED_VERSIONS
                ));
                return;
            }
            
            // Verificar si la versión es soportada
            if (!SUPPORTED_VERSIONS.contains(version)) {
                log.warn("Client attempted to access unsupported API version: {} - {}", version, uri);
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setContentType("application/json");
                response.getWriter().write(String.format(
                    "{\"error\":\"API version %s is not supported\",\"supportedVersions\":%s}",
                    version, SUPPORTED_VERSIONS
                ));
                return;
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
