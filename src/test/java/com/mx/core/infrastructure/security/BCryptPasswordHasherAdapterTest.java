package com.mx.core.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class BCryptPasswordHasherAdapterTest {

    private PasswordEncoder passwordEncoder;
    private BCryptPasswordHasherAdapter adapter;

    @BeforeEach
    void setUp() {
        passwordEncoder = mock(PasswordEncoder.class);
        adapter = new BCryptPasswordHasherAdapter(passwordEncoder);
    }

    @Test
    void shouldHashPassword() {
        // Given
        String rawPassword = "mySecretPassword123";
        String hashedPassword = "$2a$10$hashedPasswordValue";
        when(passwordEncoder.encode(rawPassword)).thenReturn(hashedPassword);

        // When
        String result = adapter.hash(rawPassword);

        // Then
        assertThat(result).isEqualTo(hashedPassword);
        verify(passwordEncoder).encode(rawPassword);
    }

    @Test
    void shouldMatchPasswordsWhenCorrect() {
        // Given
        String rawPassword = "correctPassword";
        String hashedPassword = "$2a$10$hashedPasswordValue";
        when(passwordEncoder.matches(rawPassword, hashedPassword)).thenReturn(true);

        // When
        boolean result = adapter.matches(rawPassword, hashedPassword);

        // Then
        assertThat(result).isTrue();
        verify(passwordEncoder).matches(rawPassword, hashedPassword);
    }

    @Test
    void shouldNotMatchPasswordsWhenIncorrect() {
        // Given
        String rawPassword = "wrongPassword";
        String hashedPassword = "$2a$10$hashedPasswordValue";
        when(passwordEncoder.matches(rawPassword, hashedPassword)).thenReturn(false);

        // When
        boolean result = adapter.matches(rawPassword, hashedPassword);

        // Then
        assertThat(result).isFalse();
        verify(passwordEncoder).matches(rawPassword, hashedPassword);
    }

    @Test
    void shouldHandleEmptyPassword() {
        // Given
        String rawPassword = "";
        String hashedPassword = "$2a$10$hashedForEmptyString";
        when(passwordEncoder.encode(rawPassword)).thenReturn(hashedPassword);

        // When
        String result = adapter.hash(rawPassword);

        // Then
        assertThat(result).isEqualTo(hashedPassword);
    }

    @Test
    void shouldHashDifferentPasswordsDifferently() {
        // Given
        String password1 = "password1";
        String password2 = "password2";
        String hash1 = "$2a$10$hash1";
        String hash2 = "$2a$10$hash2";
        
        when(passwordEncoder.encode(password1)).thenReturn(hash1);
        when(passwordEncoder.encode(password2)).thenReturn(hash2);

        // When
        String result1 = adapter.hash(password1);
        String result2 = adapter.hash(password2);

        // Then
        assertThat(result1).isNotEqualTo(result2);
    }

    @Test
    void shouldVerifyMultiplePasswords() {
        // Given
        String rawPassword = "testPassword";
        String correctHash = "$2a$10$correctHash";
        String wrongHash = "$2a$10$wrongHash";
        
        when(passwordEncoder.matches(rawPassword, correctHash)).thenReturn(true);
        when(passwordEncoder.matches(rawPassword, wrongHash)).thenReturn(false);

        // When & Then
        assertThat(adapter.matches(rawPassword, correctHash)).isTrue();
        assertThat(adapter.matches(rawPassword, wrongHash)).isFalse();
    }
}
