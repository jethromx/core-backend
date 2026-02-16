package com.mx.core.infrastructure.adapter.storage;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.mx.core.application.port.out.FileStoragePort;
import com.mx.core.domain.exception.FileNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Adaptador de almacenamiento local en sistema de archivos.
 * Implementa FileStoragePort para guardar archivos en disco local.
 */
@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class LocalFileStorageAdapter implements FileStoragePort {
    
    @Value("${storage.local.base-path:uploads}")
    private String basePath;
    
    @Value("${storage.local.public-url-base:http://localhost:8080/api/v1/files}")
    private String publicUrlBase;
    
    @Override
    public String store(InputStream inputStream, String storagePath, String contentType) {
        try {
            Path fullPath = Paths.get(basePath, storagePath);
            
            // Crear directorios si no existen
            Files.createDirectories(fullPath.getParent());
            
            // Guardar archivo
            Files.copy(inputStream, fullPath, StandardCopyOption.REPLACE_EXISTING);
            
            log.info("File stored successfully at: {}", fullPath);
            return storagePath;
            
        } catch (IOException e) {
            log.error("Error storing file: {}", storagePath, e);
            throw new RuntimeException("Failed to store file", e);
        }
    }
    
    @Override
    public InputStream retrieve(String storagePath) {
        try {
            Path fullPath = Paths.get(basePath, storagePath);
            
            if (!Files.exists(fullPath)) {
                throw new FileNotFoundException("File not found: " + storagePath);
            }
            
            return new FileInputStream(fullPath.toFile());
            
        } catch (IOException e) {
            log.error("Error retrieving file: {}", storagePath, e);
            throw new RuntimeException("Failed to retrieve file", e);
        }
    }
    
    @Override
    public void delete(String storagePath) {
        try {
            Path fullPath = Paths.get(basePath, storagePath);
            Files.deleteIfExists(fullPath);
            log.info("File deleted: {}", fullPath);
            
        } catch (IOException e) {
            log.error("Error deleting file: {}", storagePath, e);
            throw new RuntimeException("Failed to delete file", e);
        }
    }
    
    @Override
    public boolean exists(String storagePath) {
        Path fullPath = Paths.get(basePath, storagePath);
        return Files.exists(fullPath);
    }
    
    @Override
    public String getPublicUrl(String storagePath) {
        return publicUrlBase + "/" + storagePath;
    }
}
