package com.mx.core.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * Propiedades de configuración para almacenamiento de archivos.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "storage")
public class StorageProperties {
    
    /**
     * Tipo de almacenamiento: local o s3
     */
    private String type = "local";
    
    /**
     * Tamaño máximo de archivo en bytes (default: 10MB)
     */
    private Long maxFileSize = 10L * 1024 * 1024;
    
    /**
     * Tipos MIME permitidos (vacío = todos)
     */
    private String[] allowedContentTypes = {};
    
    /**
     * Configuración para almacenamiento local
     */
    private Local local = new Local();
    
    /**
     * Configuración para almacenamiento S3
     */
    private S3 s3 = new S3();
    
    @Data
    public static class Local {
        private String basePath = "uploads";
        private String publicUrlBase = "http://localhost:8080/api/v1/files";
    }
    
    @Data
    public static class S3 {
        private String bucket;
        private String region = "us-east-1";
        private String accessKey;
        private String secretKey;
    }
}
