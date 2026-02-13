package com.mx.core.interfaces.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.mx.core.application.port.in.AuthUseCase;
import com.mx.core.application.service.auth.AuthException;
import com.mx.core.application.service.auth.AuthTokens;
import com.mx.core.interfaces.exception.GlobalExceptionHandler;

class AuthControllerTest {

    private MockMvc mockMvc;
    private AuthUseCase authUseCase;

    @BeforeEach
    void setUp() {
        authUseCase = mock(AuthUseCase.class);
        AuthController controller = new AuthController(authUseCase);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {
        // Given
        var tokens = new AuthTokens("access-token", 3600L, "refresh-token", 86400L, "Bearer");
        when(authUseCase.login(anyString(), anyString(), org.mockito.ArgumentMatchers.any(com.mx.core.domain.model.SessionInfo.class))).thenReturn(tokens);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "email": "test@example.com",
                        "password": "password123"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.accessTokenExpiresInSeconds").value(3600))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.refreshTokenExpiresInSeconds").value(86400))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));

        verify(authUseCase).login(org.mockito.ArgumentMatchers.eq("test@example.com"), org.mockito.ArgumentMatchers.eq("password123"), org.mockito.ArgumentMatchers.any(com.mx.core.domain.model.SessionInfo.class));
    }

    @Test
    void shouldFailLoginWithInvalidCredentials() throws Exception {
        // Given
        when(authUseCase.login(anyString(), anyString(), org.mockito.ArgumentMatchers.any(com.mx.core.domain.model.SessionInfo.class)))
            .thenThrow(new AuthException("INVALID_CREDENTIALS"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "email": "test@example.com",
                        "password": "wrongpassword"
                    }
                    """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void shouldFailLoginWithMissingFields() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "email": ""
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRefreshTokenSuccessfully() throws Exception {
        // Given
        var tokens = new AuthTokens("new-access-token", 3600L, "new-refresh-token", 86400L, "Bearer");
        when(authUseCase.refresh(anyString())).thenReturn(tokens);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "refreshToken": "old-refresh-token"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access-token"))
                .andExpect(jsonPath("$.refreshToken").value("new-refresh-token"));

        verify(authUseCase).refresh("old-refresh-token");
    }

    @Test
    void shouldFailRefreshWithExpiredToken() throws Exception {
        // Given
        when(authUseCase.refresh(anyString()))
            .thenThrow(new AuthException("REFRESH_EXPIRED"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "refreshToken": "expired-token"
                    }
                    """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("REFRESH_EXPIRED"));
    }

    @Test
    void shouldLogoutSuccessfully() throws Exception {
        // Given
        doNothing().when(authUseCase).logout(anyString());

        // When & Then
        mockMvc.perform(post("/api/v1/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "refreshToken": "valid-refresh-token"
                    }
                    """))
                .andExpect(status().isNoContent());

        verify(authUseCase).logout("valid-refresh-token");
    }

    @Test
    void shouldHandleInvalidJsonFormat() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ invalid json }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }
}
