package com.mx.core.interfaces.security;


import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mx.core.application.service.auth.jwt.JwtTokenProvider;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity() //prePostEnabled = true default
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Bean
    @SuppressWarnings("unused") // Spring invoke this method via reflection
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtTokenProvider tokenProvider) {
        log.info("SecurityConfig.securityFilterChain loaded");
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                // Security Headers
                .headers(headers -> headers
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000) // 1 year
                        )
                        .contentTypeOptions(Customizer.withDefaults()) // X-Content-Type-Options: nos-niff
                        .xssProtection(Customizer.withDefaults()) // X-XSS-Protection: 1; mode=block
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny) // X-Frame-Options: DENY
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("default-src 'self'; frame-ancestors 'none'")
                        )
                )
                
                // Exception Handling for Authentication/Authorization errors
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> 
                                sendJsonErrorResponse(request, response, HttpStatus.UNAUTHORIZED, 
                                        "Authentication required", "Missing or invalid authentication token"))
                        .accessDeniedHandler((request, response, accessDeniedException) -> 
                                sendJsonErrorResponse(request, response, HttpStatus.FORBIDDEN, 
                                        "Access denied", "You don't have permission to access this resource"))
                )
                
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers("/api/versions/**").permitAll()
                        .requestMatchers("/api/v*/example/**").permitAll() // Example endpoints for versioning demo
                        .requestMatchers("/api/v*/examples/**").permitAll() // Pagination examples
                        .anyRequest().authenticated()
                )
                .addFilterBefore(new JwtAuthenticationFilter(tokenProvider), UsernamePasswordAuthenticationFilter.class)
                .build();
    }
    
    /**
     * Envía una respuesta JSON de error para excepciones de seguridad.
     */
    private void sendJsonErrorResponse(HttpServletRequest request, HttpServletResponse response, 
            HttpStatus status, String error, String message) throws IOException {
        
        log.warn("Security error at {}: {} - {}", request.getRequestURI(), status, message);
        
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        body.put("path", request.getRequestURI());
        
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
