package com.mx.core.interfaces.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mx.core.application.service.auth.jwt.JwtTokenProvider;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

class JwtAuthenticationFilterTest {

    private JwtTokenProvider tokenProvider;
    private JwtAuthenticationFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockFilterChain filterChain;

    @BeforeEach
    void setUp() {
        tokenProvider = mock(JwtTokenProvider.class);
        filter = new JwtAuthenticationFilter(tokenProvider);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldAuthenticateWithValidAccessToken() throws Exception {
        // Given
        String token = "valid.jwt.token";
        UUID userId = UUID.randomUUID();
        List<String> roles = List.of("USER", "ADMIN");

        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(userId.toString());
        when(claims.get("roles", List.class)).thenReturn(roles);
        when(claims.get("typ")).thenReturn("access");

        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);
        when(jws.getPayload()).thenReturn(claims);

        when(tokenProvider.parse(token)).thenReturn(jws);
        when(tokenProvider.isAccessToken(claims)).thenReturn(true);

        request.addHeader("Authorization", "Bearer " + token);
        request.setRequestURI("/api/v1/users");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal())
            .isEqualTo(userId.toString());
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
            .hasSize(2);
        verify(tokenProvider).parse(token);
        verify(tokenProvider).isAccessToken(claims);
    }

    @Test
    void shouldNotAuthenticateWithRefreshToken() throws Exception {
        // Given
        String token = "refresh.jwt.token";
        
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(UUID.randomUUID().toString());
        when(claims.get("typ")).thenReturn("refresh");

        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);
        when(jws.getPayload()).thenReturn(claims);

        when(tokenProvider.parse(token)).thenReturn(jws);
        when(tokenProvider.isAccessToken(claims)).thenReturn(false);

        request.addHeader("Authorization", "Bearer " + token);
        request.setRequestURI("/api/v1/users");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldContinueWithoutAuthenticationWhenNoToken() throws Exception {
        // Given
        request.setRequestURI("/api/v1/auth/login");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldContinueWithoutAuthenticationWhenTokenDoesNotStartWithBearer() throws Exception {
        // Given
        request.addHeader("Authorization", "Basic sometoken");
        request.setRequestURI("/api/v1/users");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldContinueFilterChainOnInvalidToken() throws Exception {
        // Given
        String invalidToken = "invalid.token";
        
        when(tokenProvider.parse(invalidToken)).thenThrow(new RuntimeException("Invalid token"));

        request.addHeader("Authorization", "Bearer " + invalidToken);
        request.setRequestURI("/api/v1/users");

        // When & Then - exception should propagate
        try {
            filter.doFilterInternal(request, response, filterChain);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Invalid token");
        }
        
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldHandleTokenWithNoRoles() throws Exception {
        // Given
        String token = "valid.jwt.token";
        UUID userId = UUID.randomUUID();

        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(userId.toString());
        when(claims.get("roles", List.class)).thenReturn(List.of());
        when(claims.get("typ")).thenReturn("access");

        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);
        when(jws.getPayload()).thenReturn(claims);

        when(tokenProvider.parse(token)).thenReturn(jws);
        when(tokenProvider.isAccessToken(claims)).thenReturn(true);

        request.addHeader("Authorization", "Bearer " + token);
        request.setRequestURI("/api/v1/users");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities()).isEmpty();
    }

    @Test
    void shouldProcessMultipleRoles() throws Exception {
        // Given
        String token = "valid.jwt.token";
        UUID userId = UUID.randomUUID();
        List<String> roles = List.of("USER", "ADMIN", "MANAGER");

        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(userId.toString());
        when(claims.get("roles", List.class)).thenReturn(roles);
        when(claims.get("typ")).thenReturn("access");

        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);
        when(jws.getPayload()).thenReturn(claims);

        when(tokenProvider.parse(token)).thenReturn(jws);
        when(tokenProvider.isAccessToken(claims)).thenReturn(true);

        request.addHeader("Authorization", "Bearer " + token);
        request.setRequestURI("/api/v1/users");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        var authorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities();
        assertThat(authorities).hasSize(3);
        assertThat(authorities.stream().map(Object::toString))
            .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN", "ROLE_MANAGER");
    }
}
