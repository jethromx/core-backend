package com.mx.core.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa un mensaje de email en el dominio.
 * 
 * <p>Este value object encapsula toda la información necesaria para enviar un email,
 * manteniendo la lógica de negocio independiente de la infraestructura de envío.
 * 
 * @author Core Team
 * @version 1.0
 * @since 1.0
 */
public class EmailMessage {

    private final String to;
    private final List<String> cc;
    private final List<String> bcc;
    private final String subject;
    private final String body;
    private final boolean html;

    private EmailMessage(Builder builder) {
        this.to = Objects.requireNonNull(builder.to, "Email recipient cannot be null");
        this.cc = builder.cc != null ? List.copyOf(builder.cc) : List.of();
        this.bcc = builder.bcc != null ? List.copyOf(builder.bcc) : List.of();
        this.subject = Objects.requireNonNull(builder.subject, "Email subject cannot be null");
        this.body = Objects.requireNonNull(builder.body, "Email body cannot be null");
        this.html = builder.html;
        
        validateEmail(to);
        cc.forEach(this::validateEmail);
        bcc.forEach(this::validateEmail);
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address: " + email);
        }
    }

    public String getTo() { return to; }
    public List<String> getCc() { return cc; }
    public List<String> getBcc() { return bcc; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public boolean isHtml() { return html; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String to;
        private List<String> cc = new ArrayList<>();
        private List<String> bcc = new ArrayList<>();
        private String subject;
        private String body;
        private boolean html = false;

        public Builder to(String to) {
            this.to = to;
            return this;
        }

        public Builder cc(String... cc) {
            Collections.addAll(this.cc, cc);
            return this;
        }

        public Builder bcc(String... bcc) {
            Collections.addAll(this.bcc, bcc);
            return this;
        }

        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder html(boolean html) {
            this.html = html;
            return this;
        }

        public EmailMessage build() {
            return new EmailMessage(this);
        }
    }

    @Override
    public String toString() {
        return "EmailMessage{" +
                "to='" + to + '\'' +
                ", cc=" + cc +
                ", subject='" + subject + '\'' +
                ", html=" + html +
                '}';
    }
}
