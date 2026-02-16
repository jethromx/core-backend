package com.mx.core.infrastructure.adapter.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import com.mx.core.application.service.email.EmailException;
import com.mx.core.domain.model.EmailMessage;
import com.mx.core.domain.port.EmailPort;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Adaptador de email que utiliza SMTP para el envío real de emails.
 * 
 * <p>Utiliza Spring's {@link JavaMailSender} para conectarse a un servidor SMTP
 * y enviar mensajes de email. Soporta tanto texto plano como HTML.
 * 
 * <p><b>Configuración requerida en application.yml:</b>
 * <pre>
 * spring:
 *   mail:
 *     host: smtp.gmail.com
 *     port: 587
 *     username: your-email@gmail.com
 *     password: your-app-password
 *     properties:
 *       mail:
 *         smtp:
 *           auth: true
 *           starttls:
 *             enable: true
 * 
 * app:
 *   email:
 *     from: noreply@example.com
 *     from-name: Core Backend
 * </pre>
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 */
public class SmtpEmailAdapter implements EmailPort {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailAdapter.class);
    
    private final JavaMailSender mailSender;
    private final String fromEmail;
    private final String fromName;

    public SmtpEmailAdapter(JavaMailSender mailSender, String fromEmail, String fromName) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
        this.fromName = fromName;
    }

    @Override
    public void send(EmailMessage message) {
        try {
            if (message.isHtml()) {
                sendHtmlEmail(message);
            } else {
                sendPlainTextEmail(message);
            }
            log.info("Email sent successfully via SMTP to: {}", message.getTo());
        } catch (MailException | MessagingException e) {
            log.error("Failed to send email via SMTP to: {}", message.getTo(), e);
            throw new EmailException("Failed to send email via SMTP", e);
        }
    }

    private void sendPlainTextEmail(EmailMessage message) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formatFromAddress());
        mailMessage.setTo(message.getTo());
        
        if (!message.getCc().isEmpty()) {
            mailMessage.setCc(message.getCc().toArray(new String[0]));
        }
        if (!message.getBcc().isEmpty()) {
            mailMessage.setBcc(message.getBcc().toArray(new String[0]));
        }
        
        mailMessage.setSubject(message.getSubject());
        mailMessage.setText(message.getBody());
        
        mailSender.send(mailMessage);
    }

    private void sendHtmlEmail(EmailMessage message) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        
        helper.setFrom(formatFromAddress());
        helper.setTo(message.getTo());
        
        if (!message.getCc().isEmpty()) {
            helper.setCc(message.getCc().toArray(new String[0]));
        }
        if (!message.getBcc().isEmpty()) {
            helper.setBcc(message.getBcc().toArray(new String[0]));
        }
        
        helper.setSubject(message.getSubject());
        helper.setText(message.getBody(), true); // true = HTML
        
        mailSender.send(mimeMessage);
    }

    private String formatFromAddress() {
        return String.format("%s <%s>", fromName, fromEmail);
    }

    @Override
    public boolean isAvailable() {
        try {
            // Test connection by creating a session
            mailSender.createMimeMessage();
            return true;
        } catch (Exception e) {
            log.warn("SMTP email service is not available: {}", e.getMessage());
            return false;
        }
    }
}
