package com.mx.core.application.service.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.mx.core.domain.model.EmailMessage;
import com.mx.core.domain.port.EmailPort;

class EmailServiceTest {

    private EmailPort emailPort;
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        emailPort = mock(EmailPort.class);
        emailService = new EmailService(emailPort);
    }

    @Test
    void sendNotification_Success() {
        // Given
        String to = "user@example.com";
        String subject = "Test Subject";
        String body = "Test Body";

        // When
        emailService.sendNotification(to, subject, body);

        // Then
        ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailPort).send(captor.capture());

        EmailMessage sentMessage = captor.getValue();
        assertThat(sentMessage.getTo()).isEqualTo(to);
        assertThat(sentMessage.getSubject()).isEqualTo(subject);
        assertThat(sentMessage.getBody()).isEqualTo(body);
        assertThat(sentMessage.isHtml()).isFalse();
    }

    @Test
    void sendHtmlNotification_Success() {
        // Given
        String to = "user@example.com";
        String subject = "HTML Subject";
        String htmlBody = "<h1>HTML Content</h1>";

        // When
        emailService.sendHtmlNotification(to, subject, htmlBody);

        // Then
        ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailPort).send(captor.capture());

        EmailMessage sentMessage = captor.getValue();
        assertThat(sentMessage.getTo()).isEqualTo(to);
        assertThat(sentMessage.getSubject()).isEqualTo(subject);
        assertThat(sentMessage.getBody()).isEqualTo(htmlBody);
        assertThat(sentMessage.isHtml()).isTrue();
    }

    @Test
    void sendPasswordReset_Success() {
        // Given
        String to = "user@example.com";
        String resetToken = "abc123";
        String resetUrl = "http://localhost/reset?token=abc123";

        // When
        emailService.sendPasswordReset(to, resetToken, resetUrl);

        // Then
        ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailPort).send(captor.capture());

        EmailMessage sentMessage = captor.getValue();
        assertThat(sentMessage.getTo()).isEqualTo(to);
        assertThat(sentMessage.getSubject()).contains("Password Reset");
        assertThat(sentMessage.getBody()).contains(resetToken);
        assertThat(sentMessage.getBody()).contains(resetUrl);
    }

    @Test
    void sendWelcome_Success() {
        // Given
        String to = "newuser@example.com";
        String userName = "John Doe";

        // When
        emailService.sendWelcome(to, userName);

        // Then
        ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailPort).send(captor.capture());

        EmailMessage sentMessage = captor.getValue();
        assertThat(sentMessage.getTo()).isEqualTo(to);
        assertThat(sentMessage.getSubject()).contains("Welcome");
        assertThat(sentMessage.getBody()).contains(userName);
    }

    @Test
    void sendNotification_ThrowsException_WhenPortFails() {
        // Given
        String to = "user@example.com";
        doThrow(new RuntimeException("SMTP Error")).when(emailPort).send(any());

        // When/Then
        assertThatThrownBy(() -> emailService.sendNotification(to, "Subject", "Body"))
                .isInstanceOf(EmailException.class)
                .hasMessageContaining("Failed to send notification email");
    }

    @Test
    void isEmailServiceAvailable_ReturnsTrue_WhenPortIsAvailable() {
        // Given
        when(emailPort.isAvailable()).thenReturn(true);

        // When
        boolean available = emailService.isEmailServiceAvailable();

        // Then
        assertThat(available).isTrue();
    }

    @Test
    void isEmailServiceAvailable_ReturnsFalse_WhenPortIsNotAvailable() {
        // Given
        when(emailPort.isAvailable()).thenReturn(false);

        // When
        boolean available = emailService.isEmailServiceAvailable();

        // Then
        assertThat(available).isFalse();
    }
}
