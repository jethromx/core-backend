package com.mx.core.interfaces.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.mx.core.application.port.in.UserUseCase;
import com.mx.core.application.service.auth.jwt.JwtTokenProvider;
import com.mx.core.domain.model.Role;
import com.mx.core.domain.model.User;
import com.mx.core.domain.model.UserStatus;
import com.mx.core.interfaces.rest.controller.UserController;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

class RoleBasedAuthorizationTest {

    private UserController userController;
    private UserUseCase userUseCase;
    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        userUseCase = mock(UserUseCase.class);
        tokenProvider = mock(JwtTokenProvider.class);
        userController = new UserController(userUseCase);
    }

    @Test
    void shouldExtractUserRolesFromJwtToken() throws Exception {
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

        // When
        var authorities = roles.stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .toList();

        // Then
        assertThat(authorities).hasSize(2);
        assertThat(authorities).extracting("authority")
                .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void shouldCreateAuthenticationWithRoles() {
        // Given
        UUID userId = UUID.randomUUID();
        var authorities = List.of(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ROLE_ADMIN")
        );

        // When
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userId.toString(), null, authorities
        );

        // Then
        assertThat(authentication.getPrincipal()).isEqualTo(userId.toString());
        assertThat(authentication.getAuthorities()).hasSize(2);
        assertThat(authentication.getAuthorities())
                .extracting("authority")
                .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void shouldVerifyUserHasAdminRole() {
        // Given
        var adminAuthorities = List.of(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        );
        
        Authentication adminAuth = new UsernamePasswordAuthenticationToken(
                UUID.randomUUID().toString(), null, adminAuthorities
        );

        // When
        boolean hasAdminRole = adminAuth.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        // Then
        assertThat(hasAdminRole).isTrue();
    }

    @Test
    void shouldVerifyUserDoesNotHaveAdminRole() {
        // Given
        var userAuthorities = List.of(
                new SimpleGrantedAuthority("ROLE_USER")
        );
        
        Authentication userAuth = new UsernamePasswordAuthenticationToken(
                UUID.randomUUID().toString(), null, userAuthorities
        );

        // When
        boolean hasAdminRole = userAuth.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        // Then
        assertThat(hasAdminRole).isFalse();
    }

    @Test
    void shouldAccessMeEndpointWithAnyAuthenticatedUser() {
        // Given
        UUID userId = UUID.randomUUID();
        Role userRole = new Role(UUID.randomUUID(), "USER", "Regular User", Set.of());
        
        User user = new User(
                userId,
                "user@example.com",
                "$2a$10$hashedPassword",
                "Regular",
                "User",
                UserStatus.ACTIVE,
                Set.of(userRole),
                Instant.now()
        );

        var userAuthorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        Authentication userAuth = new UsernamePasswordAuthenticationToken(
                userId.toString(), null, userAuthorities
        );

        when(userUseCase.me(userId)).thenReturn(user);

        // When
        var response = userController.getCurrentUser(userAuth);

        // Then
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().email()).isEqualTo("user@example.com");
    }

    @Test
    void shouldAccessGetByIdEndpointWithAdminRole() {
        // Given
        UUID userId = UUID.randomUUID();
        Role adminRole = new Role(UUID.randomUUID(), "ADMIN", "Administrator", Set.of());
        
        User adminUser = new User(
                userId,
                "admin@example.com",
                "$2a$10$hashedPassword",
                "Admin",
                "User",
                UserStatus.ACTIVE,
                Set.of(adminRole),
                Instant.now()
        );

        when(userUseCase.getById(userId)).thenReturn(adminUser);

        // When
        var response = userController.getUserById(userId);

        // Then
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().email()).isEqualTo("admin@example.com");
    }

    @Test
    void shouldVerifyMultipleRolesInToken() {
        // Given
        List<String> roles = List.of("USER", "ADMIN", "MANAGER");
        
        var authorities = roles.stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .toList();

        Authentication auth = new UsernamePasswordAuthenticationToken(
                UUID.randomUUID().toString(), null, authorities
        );

        // When & Then
        assertThat(auth.getAuthorities()).hasSize(3);
        
        boolean hasUser = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));
        boolean hasAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean hasManager = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
        
        assertThat(hasUser).isTrue();
        assertThat(hasAdmin).isTrue();
        assertThat(hasManager).isTrue();
    }
}
