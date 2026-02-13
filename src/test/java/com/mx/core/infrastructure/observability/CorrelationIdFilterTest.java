package com.mx.core.infrastructure.observability;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class CorrelationIdFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private CorrelationIdFilter filter;

    @BeforeEach
    void setUp() {
        filter = new CorrelationIdFilter();
        MDC.clear();
    }

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void doFilter_NoCorrelationIdHeader_GeneratesNew() throws ServletException, IOException {
        // Given
        when(request.getHeader("X-Correlation-Id")).thenReturn(null);

        // When
        filter.doFilter(request, response, filterChain);

        // Then
        verify(response).setHeader(eq("X-Correlation-Id"), anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_ExistingCorrelationId_Propagates() throws ServletException, IOException {
        // Given
        String existingCorrelationId = "existing-correlation-id-123";
        when(request.getHeader("X-Correlation-Id")).thenReturn(existingCorrelationId);

        // When
        filter.doFilter(request, response, filterChain);

        // Then
        verify(response).setHeader("X-Correlation-Id", existingCorrelationId);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_ClearsMdcAfterRequest() throws ServletException, IOException {
        // Given
        when(request.getHeader("X-Correlation-Id")).thenReturn("test-id");

        // When
        filter.doFilter(request, response, filterChain);

        // Then - MDC should be cleared after request
        assertThat(MDC.get("correlationId")).isNull();
    }

    @Test
    void doFilter_EmptyCorrelationIdHeader_GeneratesNew() throws ServletException, IOException {
        // Given
        when(request.getHeader("X-Correlation-Id")).thenReturn("");

        // When
        filter.doFilter(request, response, filterChain);

        // Then
        verify(response).setHeader(eq("X-Correlation-Id"), anyString());
    }
}
