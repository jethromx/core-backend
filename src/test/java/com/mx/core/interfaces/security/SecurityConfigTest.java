package com.mx.core.interfaces.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SecurityConfigTest {

    @Test
    void securityConfigBeanShouldBeCreatable() {
        // Given & When
        SecurityConfig config = new SecurityConfig();

        // Then
        assertThat(config).isNotNull();
    }
}
