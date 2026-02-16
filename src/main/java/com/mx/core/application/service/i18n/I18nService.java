package com.mx.core.application.service.i18n;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para internacionalización (i18n).
 * Proporciona métodos para obtener mensajes traducidos.
 */
@Service
@RequiredArgsConstructor
public class I18nService {
    
    private final MessageSource messageSource;
    
    /**
     * Obtiene un mensaje traducido usando el locale actual del contexto.
     *
     * @param key Clave del mensaje
     * @return Mensaje traducido
     */
    public String getMessage(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
    
    /**
     * Obtiene un mensaje traducido con parámetros.
     *
     * @param key Clave del mensaje
     * @param args Argumentos para reemplazar en el mensaje
     * @return Mensaje traducido con parámetros reemplazados
     */
    public String getMessage(String key, Object... args) {
        return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
    }
    
    /**
     * Obtiene un mensaje traducido con un locale específico.
     *
     * @param key Clave del mensaje
     * @param locale Locale a usar
     * @return Mensaje traducido
     */
    public String getMessage(String key, Locale locale) {
        return messageSource.getMessage(key, null, locale);
    }
    
    /**
     * Obtiene un mensaje traducido con parámetros y locale específico.
     *
     * @param key Clave del mensaje
     * @param args Argumentos para reemplazar
     * @param locale Locale a usar
     * @return Mensaje traducido
     */
    public String getMessage(String key, Object[] args, Locale locale) {
        return messageSource.getMessage(key, args, locale);
    }
    
    /**
     * Obtiene un mensaje con un valor por defecto si no existe la clave.
     *
     * @param key Clave del mensaje
     * @param defaultMessage Mensaje por defecto
     * @return Mensaje traducido o mensaje por defecto
     */
    public String getMessageOrDefault(String key, String defaultMessage) {
        return messageSource.getMessage(key, null, defaultMessage, LocaleContextHolder.getLocale());
    }
    
    /**
     * Obtiene el locale actual del contexto.
     *
     * @return Locale actual
     */
    public Locale getCurrentLocale() {
        return LocaleContextHolder.getLocale();
    }
}
