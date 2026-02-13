package com.mx.core.infrastructure.observability;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro de logging que registra información detallada de cada request HTTP.
 * 
 * <p>Este filtro se ejecuta DESPUÉS del CorrelationIdFilter (@Order(2)) y registra:
 * <ul>
 *   <li><b>Request ID:</b> ID único generado para cada petición</li>
 *   <li><b>Correlation ID:</b> ID de correlación (heredado del filtro anterior)</li>
 *   <li><b>User ID:</b> Email del usuario autenticado (si existe)</li>
 *   <li><b>HTTP Method:</b> GET, POST, PUT, DELETE, etc.</li>
 *   <li><b>Path:</b> URI del endpoint llamado</li>
 *   <li><b>Status Code:</b> Código de respuesta HTTP</li>
 *   <li><b>Duration:</b> Tiempo de procesamiento en milisegundos</li>
 * </ul>
 * 
 * <p><b>MDC (Mapped Diagnostic Context):</b>
 * Toda esta información se inyecta en el MDC de SLF4J, permitiendo que aparezca
 * automáticamente en TODOS los logs generados durante el procesamiento del request.
 * 
 * <p><b>Ejemplo de log generado:</b>
 * <pre>
 * 2026-02-13 10:30:45.123 [http-nio-8080-exec-1] INFO c.m.c.i.r.c.AuthController
 * [correlationId=abc-123-def] [requestId=req-456-ghi] [userId=admin@local.dev]
 * [POST /api/v1/auth/login] - User logged in successfully
 * </pre>
 * 
 * <p><b>Exclusiones:</b>
 * No loguea peticiones a endpoints de infraestructura:
 * <ul>
 *   <li>/actuator/* (métricas de salud)</li>
 *   <li>/swagger-ui/* (documentación)</li>
 *   <li>/v3/api-docs (OpenAPI)</li>
 * </ul>
 * 
 * <p><b>Orden de ejecución:</b>
 * <pre>
 * 1. CorrelationIdFilter    ← Genera correlationId
 * 2. RequestLoggingFilter   ← Genera requestId y loguea (AQUÍ)
 * 3. RateLimitFilter
 * 4. JwtAuthenticationFilter
 * 5. Controllers
 * </pre>
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 * @see CorrelationIdFilter
 * @see org.slf4j.MDC
 */
@Component
@Order(2)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    private static final String REQUEST_ID_MDC_KEY = "requestId";
    private static final String USER_ID_MDC_KEY = "userId";
    private static final String PATH_MDC_KEY = "path";
    private static final String METHOD_MDC_KEY = "method";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString();
        String path = request.getRequestURI();
        String method = request.getMethod();

        MDC.put(REQUEST_ID_MDC_KEY, requestId);
        MDC.put(PATH_MDC_KEY, path);
        MDC.put(METHOD_MDC_KEY, method);

        long startTime = System.currentTimeMillis();

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                String userId = auth.getName();
                MDC.put(USER_ID_MDC_KEY, userId);
            }

            log.info("Incoming request: {} {}", method, path);

            filterChain.doFilter(request, response);

            long duration = System.currentTimeMillis() - startTime;
            log.info("Request completed: {} {} - Status: {} - Duration: {}ms",
                    method, path, response.getStatus(), duration);

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("Request failed: {} {} - Duration: {}ms - Error: {}",
                    method, path, duration, e.getMessage(), e);
            throw e;
        } finally {
            MDC.remove(REQUEST_ID_MDC_KEY);
            MDC.remove(USER_ID_MDC_KEY);
            MDC.remove(PATH_MDC_KEY);
            MDC.remove(METHOD_MDC_KEY);
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator/") || path.startsWith("/swagger-ui/") || path.startsWith("/v3/api-docs");
    }
}
