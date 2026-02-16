package com.mx.core.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

import com.mx.core.domain.port.EmailPort;
import com.mx.core.infrastructure.adapter.email.ConsoleEmailAdapter;
import com.mx.core.infrastructure.adapter.email.SmtpEmailAdapter;

/**
 * Configuración del servicio de email.
 * 
 * <p>Configura el adaptador de email según el perfil activo:
 * <ul>
 *   <li><b>dev:</b> {@link ConsoleEmailAdapter} - Imprime emails en consola</li>
 *   <li><b>prod:</b> {@link SmtpEmailAdapter} - Envía emails vía SMTP</li>
 * </ul>
 * 
 * <p><b>Configuración en application.yml:</b>
 * <pre>
 * app:
 *   email:
 *     adapter: console  # o 'smtp' para producción
 *     from: noreply@example.com
 *     from-name: Core Backend
 * 
 * # Solo necesario si adapter=smtp
 * spring:
 *   mail:
 *     host: smtp.gmail.com
 *     port: 587
 *     username: ${EMAIL_USERNAME}
 *     password: ${EMAIL_PASSWORD}
 *     properties:
 *       mail.smtp.auth: true
 *       mail.smtp.starttls.enable: true
 * </pre>
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 */
@Configuration
public class EmailConfig {

    private static final Logger log = LoggerFactory.getLogger(EmailConfig.class);

    @Bean
    @ConfigurationProperties(prefix = "app.email")
    public EmailProperties emailProperties() {
        return new EmailProperties();
    }

    @Bean
    @ConditionalOnProperty(name = "app.email.adapter", havingValue = "console", matchIfMissing = true)
    public EmailPort consoleEmailPort() {
        log.info("Configuring Console Email Adapter (Development Mode)");
        return new ConsoleEmailAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "app.email.adapter", havingValue = "smtp")
    public EmailPort smtpEmailPort(JavaMailSender mailSender, EmailProperties properties) {
        log.info("Configuring SMTP Email Adapter (Production Mode)");
        log.info("Email from: {} <{}>", properties.getFromName(), properties.getFrom());
        return new SmtpEmailAdapter(mailSender, properties.getFrom(), properties.getFromName());
    }

    public static class EmailProperties {
        private String adapter = "console";
        private String from = "noreply@example.com";
        private String fromName = "Core Backend";

        public String getAdapter() { return adapter; }
        public void setAdapter(String adapter) { this.adapter = adapter; }

        public String getFrom() { return from; }
        public void setFrom(String from) { this.from = from; }

        public String getFromName() { return fromName; }
        public void setFromName(String fromName) { this.fromName = fromName; }
    }
}
