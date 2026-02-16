package com.mx.core.application.service.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.mx.core.domain.model.EmailMessage;
import com.mx.core.domain.port.EmailPort;

/**
 * Servicio de aplicación para el envío de emails.
 * 
 * <p>Orquesta el envío de notificaciones por email utilizando el puerto {@link EmailPort}.
 * Este servicio pertenece a la capa de aplicación y define los casos de uso relacionados
 * con emails.
 * 
 * <p><b>Casos de uso:</b>
 * <ul>
 *   <li>Notificación de password reset</li>
 *   <li>Notificaciones del sistema</li>
 *   <li>Alertas de seguridad</li>
 *   <li>Confirmación de registro</li>
 * </ul>
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private final EmailPort emailPort;

    public EmailService(EmailPort emailPort) {
        this.emailPort = emailPort;
    }

    /**
     * Envía un email de notificación genérico.
     * 
     * @param to Destinatario
     * @param subject Asunto
     * @param body Cuerpo del mensaje
     * @throws EmailException Si ocurre un error al enviar
     */
    public void sendNotification(String to, String subject, String body) {
        log.debug("Sending notification email to: {}", to);
        
        EmailMessage message = EmailMessage.builder()
                .to(to)
                .subject(subject)
                .body(body)
                .html(false)
                .build();
        
        try {
            emailPort.send(message);
            log.info("Notification email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send notification email to: {}", to, e);
            throw new EmailException("Failed to send notification email", e);
        }
    }

    /**
     * Envía un email HTML de notificación.
     * 
     * @param to Destinatario
     * @param subject Asunto
     * @param htmlBody Cuerpo HTML del mensaje
     * @throws EmailException Si ocurre un error al enviar
     */
    public void sendHtmlNotification(String to, String subject, String htmlBody) {
        log.debug("Sending HTML notification email to: {}", to);
        
        EmailMessage message = EmailMessage.builder()
                .to(to)
                .subject(subject)
                .body(htmlBody)
                .html(true)
                .build();
        
        try {
            emailPort.send(message);
            log.info("HTML notification email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send HTML notification email to: {}", to, e);
            throw new EmailException("Failed to send HTML notification email", e);
        }
    }

    /**
     * Envía un email de reset de password.
     * 
     * @param to Email del usuario
     * @param resetToken Token de reset
     * @param resetUrl URL completa de reset
     * @throws EmailException Si ocurre un error al enviar
     */
    public void sendPasswordReset(String to, String resetToken, String resetUrl) {
        log.info("Sending password reset email to: {}", to);
        
        String subject = "Password Reset Request";
        String body = buildPasswordResetBody(resetToken, resetUrl);
        
        EmailMessage message = EmailMessage.builder()
                .to(to)
                .subject(subject)
                .body(body)
                .html(false)
                .build();
        
        try {
            emailPort.send(message);
            log.info("Password reset email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", to, e);
            throw new EmailException("Failed to send password reset email", e);
        }
    }

    /**
     * Envía un email de bienvenida.
     * 
     * @param to Email del usuario
     * @param userName Nombre del usuario
     * @throws EmailException Si ocurre un error al enviar
     */
    public void sendWelcome(String to, String userName) {
        log.info("Sending welcome email to: {}", to);
        
        String subject = "Welcome to Core Backend!";
        String body = buildWelcomeBody(userName);
        
        EmailMessage message = EmailMessage.builder()
                .to(to)
                .subject(subject)
                .body(body)
                .html(false)
                .build();
        
        try {
            emailPort.send(message);
            log.info("Welcome email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", to, e);
            throw new EmailException("Failed to send welcome email", e);
        }
    }

    /**
     * Verifica si el servicio de email está disponible.
     * 
     * @return true si está disponible, false en caso contrario
     */
    public boolean isEmailServiceAvailable() {
        return emailPort.isAvailable();
    }

    private String buildPasswordResetBody(String token, String resetUrl) {
        return String.format("""
                Hello,
                
                You have requested to reset your password.
                
                Reset Token: %s
                Reset URL: %s
                
                This link will expire in 1 hour.
                
                If you did not request this, please ignore this email.
                
                Best regards,
                Core Backend Team
                """, token, resetUrl);
    }

    private String buildWelcomeBody(String userName) {
        return String.format("""
                Hello %s,
                
                Welcome to Core Backend!
                
                Your account has been created successfully.
                
                Best regards,
                Core Backend Team
                """, userName);
    }
}
