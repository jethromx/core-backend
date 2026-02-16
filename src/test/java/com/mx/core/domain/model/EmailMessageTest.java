package com.mx.core.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class EmailMessageTest {

    @Test
    void build_Success_WithAllFields() {
        // Given/When
        EmailMessage message = EmailMessage.builder()
                .to("user@example.com")
                .cc("cc1@example.com", "cc2@example.com")
                .bcc("bcc@example.com")
                .subject("Test Subject")
                .body("Test Body")
                .html(true)
                .build();

        // Then
        assertThat(message.getTo()).isEqualTo("user@example.com");
        assertThat(message.getCc()).containsExactly("cc1@example.com", "cc2@example.com");
        assertThat(message.getBcc()).containsExactly("bcc@example.com");
        assertThat(message.getSubject()).isEqualTo("Test Subject");
        assertThat(message.getBody()).isEqualTo("Test Body");
        assertThat(message.isHtml()).isTrue();
    }

    @Test
    void build_Success_WithMinimalFields() {
        // Given/When
        EmailMessage message = EmailMessage.builder()
                .to("user@example.com")
                .subject("Subject")
                .body("Body")
                .build();

        // Then
        assertThat(message.getTo()).isEqualTo("user@example.com");
        assertThat(message.getCc()).isEmpty();
        assertThat(message.getBcc()).isEmpty();
        assertThat(message.getSubject()).isEqualTo("Subject");
        assertThat(message.getBody()).isEqualTo("Body");
        assertThat(message.isHtml()).isFalse();
    }

    @Test
    void build_ThrowsException_WhenToIsNull() {
        // Given/When/Then
        assertThatThrownBy(() ->
                EmailMessage.builder()
                        .subject("Subject")
                        .body("Body")
                        .build()
        ).isInstanceOf(NullPointerException.class)
                .hasMessageContaining("recipient cannot be null");
    }

    @Test
    void build_ThrowsException_WhenSubjectIsNull() {
        // Given/When/Then
        assertThatThrownBy(() ->
                EmailMessage.builder()
                        .to("user@example.com")
                        .body("Body")
                        .build()
        ).isInstanceOf(NullPointerException.class)
                .hasMessageContaining("subject cannot be null");
    }

    @Test
    void build_ThrowsException_WhenBodyIsNull() {
        // Given/When/Then
        assertThatThrownBy(() ->
                EmailMessage.builder()
                        .to("user@example.com")
                        .subject("Subject")
                        .build()
        ).isInstanceOf(NullPointerException.class)
                .hasMessageContaining("body cannot be null");
    }

    @Test
    void build_ThrowsException_WhenToEmailIsInvalid() {
        // Given/When/Then
        assertThatThrownBy(() ->
                EmailMessage.builder()
                        .to("invalid-email")
                        .subject("Subject")
                        .body("Body")
                        .build()
        ).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid email address");
    }

    @Test
    void build_ThrowsException_WhenCcEmailIsInvalid() {
        // Given/When/Then
        assertThatThrownBy(() ->
                EmailMessage.builder()
                        .to("user@example.com")
                        .cc("invalid-email")
                        .subject("Subject")
                        .body("Body")
                        .build()
        ).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid email address");
    }

    @Test
    void toString_ReturnsFormattedString() {
        // Given
        EmailMessage message = EmailMessage.builder()
                .to("user@example.com")
                .subject("Test")
                .body("Body")
                .html(true)
                .build();

        // When
        String result = message.toString();

        // Then
        assertThat(result).contains("user@example.com");
        assertThat(result).contains("Test");
        assertThat(result).contains("html=true");
    }
}
