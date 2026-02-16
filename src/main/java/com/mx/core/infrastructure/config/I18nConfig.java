package com.mx.core.infrastructure.config;

import java.util.Arrays;
import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

/**
 * Configuración de internacionalización (i18n).
 * Soporta múltiples idiomas mediante resource bundles.
 */
@Configuration
public class I18nConfig implements WebMvcConfigurer {
    
    /**
     * Configura el MessageSource para cargar mensajes internacionalizados.
     * Los archivos de mensajes deben estar en src/main/resources/i18n/messages_{locale}.properties
     */
    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasenames("i18n/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setFallbackToSystemLocale(false);
        messageSource.setDefaultLocale(Locale.forLanguageTag("es"));
        messageSource.setUseCodeAsDefaultMessage(true); // Evitar excepciones si no existe una clave
        return messageSource;
    }
    
    /**
     * Resuelve el locale basándose en el header Accept-Language de la petición HTTP.
     * Locales soportados: es (español), en (inglés)
     */
    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver localeResolver = new AcceptHeaderLocaleResolver();
        localeResolver.setSupportedLocales(Arrays.asList(
            Locale.forLanguageTag("es"),
            Locale.forLanguageTag("en")
        ));
        localeResolver.setDefaultLocale(Locale.forLanguageTag("es"));
        return localeResolver;
    }
    
    /**
     * Interceptor para permitir cambiar el locale mediante parámetro ?lang=es/en
     */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
