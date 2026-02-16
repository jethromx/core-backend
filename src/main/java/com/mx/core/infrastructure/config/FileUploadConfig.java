package com.mx.core.infrastructure.config;

import org.springframework.boot.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;

import jakarta.servlet.MultipartConfigElement;
import lombok.RequiredArgsConstructor;

/**
 * Configuración para file upload.
 */
@Configuration
@RequiredArgsConstructor
public class FileUploadConfig {
    
    private final StorageProperties storageProperties;
    
    @Bean
    public MultipartResolver multipartResolver() {
        return new StandardServletMultipartResolver();
    }
    
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        factory.setMaxFileSize(DataSize.ofBytes(storageProperties.getMaxFileSize()));
        factory.setMaxRequestSize(DataSize.ofBytes(storageProperties.getMaxFileSize() * 2));
        return factory.createMultipartConfig();
    }
}
