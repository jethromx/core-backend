package com.mx.core.interfaces.versioning;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Interceptor que agrega headers de deprecación a las respuestas de endpoints deprecated.
 * <p>
 * Headers agregados:
 * - Deprecation: true
 * - Sunset: Fecha de eliminación (si está disponible)
 * - Link: URL del endpoint de reemplazo (rel="successor-version")
 */
@Component
public class DeprecationInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(DeprecationInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // Buscar anotación @ApiDeprecated en el método
        ApiDeprecated methodDeprecation = handlerMethod.getMethodAnnotation(ApiDeprecated.class);
        
        // Si no está en el método, buscar en la clase
        ApiDeprecated classDeprecation = handlerMethod.getBeanType().getAnnotation(ApiDeprecated.class);
        
        ApiDeprecated deprecation = methodDeprecation != null ? methodDeprecation : classDeprecation;
        
        if (deprecation != null) {
            // Header estándar de deprecación (RFC 8594)
            response.setHeader("Deprecation", "true");
            
            // Información adicional sobre la deprecación
            response.setHeader("X-API-Deprecated-Since", deprecation.since());
            response.setHeader("X-API-Remove-In", deprecation.removeIn());
            
            if (!deprecation.replacement().isEmpty()) {
                response.setHeader("X-API-Replacement", deprecation.replacement());
                // Link header (RFC 8288) indicando el sucesor
                response.setHeader("Link", String.format("<%s>; rel=\"successor-version\"", deprecation.replacement()));
            }
            
            if (!deprecation.reason().isEmpty()) {
                response.setHeader("X-API-Deprecation-Reason", deprecation.reason());
            }
            
            if (!deprecation.documentationUrl().isEmpty()) {
                response.setHeader("X-API-Deprecation-Info", deprecation.documentationUrl());
            }
            
            // Log warning para monitoreo
            log.warn("Deprecated endpoint accessed: {} {} - Will be removed in version {}", 
                    request.getMethod(), 
                    request.getRequestURI(), 
                    deprecation.removeIn());
        }

        return true;
    }
}
