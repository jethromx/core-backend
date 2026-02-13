package com.mx.core.infrastructure.observability;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro de correlación que genera o propaga un Correlation ID único para cada request.
 * 
 * <p>Este filtro es el PRIMERO en ejecutarse (@Order(HIGHEST_PRECEDENCE)) y se encarga de:
 * <ul>
 *   <li>Generar un Correlation ID único si no viene en el header X-Correlation-Id</li>
 *   <li>Propagar el ID existente si viene del cliente o de otro servicio</li>
 *   <li>Inyectar el ID en el MDC de SLF4J para que aparezca en todos los logs</li>
 *   <li>Agregar el ID al response header X-Correlation-Id para tracking</li>
 * </ul>
 * 
 * <p><b>Uso en arquitectura de microservicios:</b>
 * El Correlation ID permite rastrear una petición a través de múltiples servicios.
 * Cada servicio propaga el mismo ID, permitiendo correlacionar logs distribuidos.
 * 
 * <p><b>Ejemplo de flujo:</b>
 * <pre>
 * Frontend → Service A (genera: corr-123) → Service B (propaga: corr-123) → Service C (propaga: corr-123)
 * 
 * Logs:
 * Service A: [correlationId=corr-123] Processing user request
 * Service B: [correlationId=corr-123] Validating user data
 * Service C: [correlationId=corr-123] Storing in database
 * </pre>
 * 
 * <p><b>Orden de ejecución:</b>
 * <pre>
 * 1. CorrelationIdFilter    ← Genera/propaga correlationId
 * 2. RequestLoggingFilter   ← Loguea con correlationId
 * 3. RateLimitFilter        ← Usa correlationId en logs
 * 4. JwtAuthenticationFilter
 * 5. Controllers
 * </pre>
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 * @see org.slf4j.MDC
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter implements Filter {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        try {
            String correlationId = httpRequest.getHeader(CORRELATION_ID_HEADER);
            
            if (correlationId == null || correlationId.isBlank()) {
                correlationId = UUID.randomUUID().toString();
            }

            MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
            httpResponse.setHeader(CORRELATION_ID_HEADER, correlationId);

            chain.doFilter(request, response);
        } finally {
            MDC.remove(CORRELATION_ID_MDC_KEY);
        }
    }
}
