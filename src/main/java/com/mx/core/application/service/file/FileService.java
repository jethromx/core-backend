package com.mx.core.application.service.file;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mx.core.application.port.in.DeleteFileUseCase;
import com.mx.core.application.port.in.DownloadFileUseCase;
import com.mx.core.application.port.in.GetFileMetadataUseCase;
import com.mx.core.application.port.in.UploadFileUseCase;
import com.mx.core.application.port.out.FileMetadataRepositoryPort;
import com.mx.core.application.port.out.FileStoragePort;
import com.mx.core.domain.exception.AccessDeniedException;
import com.mx.core.domain.exception.FileNotFoundException;
import com.mx.core.domain.model.FileMetadata;
import com.mx.core.domain.model.StorageLocation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio de gestión de archivos.
 * Implementa todos los casos de uso relacionados con upload/download de archivos.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileService implements 
    UploadFileUseCase, 
    DownloadFileUseCase, 
    DeleteFileUseCase, 
    GetFileMetadataUseCase {
    
    private final FileStoragePort fileStoragePort;
    private final FileMetadataRepositoryPort fileMetadataRepository;
    
    @Override
    @Transactional
    public FileMetadata uploadFile(
        InputStream inputStream,
        String originalFilename,
        String contentType,
        Long fileSize,
        String category,
        UUID uploadedBy,
        boolean publicAccess
    ) {
        log.info("Uploading file: {} (size: {}, type: {}, category: {})", 
            originalFilename, fileSize, contentType, category);
        
        try {
            // Generar nombre único para almacenamiento
            String extension = getFileExtension(originalFilename);
            String storedFilename = UUID.randomUUID().toString() + extension;
            String storagePath = buildStoragePath(category, storedFilename);
            
            // Calcular MD5 hash
            byte[] fileBytes = inputStream.readAllBytes();
            String md5Hash = org.apache.commons.codec.digest.DigestUtils.md5Hex(fileBytes);
            InputStream newInputStream = new java.io.ByteArrayInputStream(fileBytes);
            
            // Almacenar archivo
            String finalPath = fileStoragePort.store(newInputStream, storagePath, contentType);
            
            // Crear metadatos
            FileMetadata metadata = FileMetadata.builder()
                .id(UUID.randomUUID())
                .originalFilename(originalFilename)
                .storedFilename(storedFilename)
                .contentType(contentType)
                .fileSize(fileSize)
                .storageLocation(StorageLocation.LOCAL) // Cambiar dinámicamente según config
                .storagePath(finalPath)
                .uploadedBy(uploadedBy)
                .uploadedAt(LocalDateTime.now())
                .publicAccess(publicAccess)
                .category(category)
                .md5Hash(md5Hash)
                .deleted(false)
                .build();
            
            // Persistir metadatos
            FileMetadata saved = fileMetadataRepository.save(metadata);
            
            log.info("File uploaded successfully: {} -> {}", originalFilename, finalPath);
            return saved;
            
        } catch (IOException e) {
            log.error("Error uploading file: {}", originalFilename, e);
            throw new RuntimeException("Failed to upload file", e);
        }
    }
    
    @Override
    public InputStream downloadFile(UUID fileId, UUID userId) {
        log.info("Downloading file: {} by user: {}", fileId, userId);
        
        FileMetadata metadata = fileMetadataRepository.findById(fileId)
            .orElseThrow(() -> new FileNotFoundException("File not found: " + fileId));
        
        // Validar permisos
        if (!metadata.isPublicAccess() && !metadata.getUploadedBy().equals(userId)) {
            log.warn("Access denied to file {} for user {}", fileId, userId);
            throw new AccessDeniedException("You don't have permission to access this file");
        }
        
        if (metadata.isDeleted()) {
            throw new FileNotFoundException("File has been deleted: " + fileId);
        }
        
        return fileStoragePort.retrieve(metadata.getStoragePath());
    }
    
    @Override
    @Transactional
    public void deleteFile(UUID fileId, UUID userId) {
        log.info("Soft deleting file: {} by user: {}", fileId, userId);
        
        FileMetadata metadata = fileMetadataRepository.findById(fileId)
            .orElseThrow(() -> new FileNotFoundException("File not found: " + fileId));
        
        // Validar permisos
        if (!metadata.getUploadedBy().equals(userId)) {
            log.warn("Access denied to delete file {} for user {}", fileId, userId);
            throw new AccessDeniedException("You don't have permission to delete this file");
        }
        
        // Soft delete
        metadata.setDeleted(true);
        metadata.setDeletedAt(LocalDateTime.now());
        fileMetadataRepository.save(metadata);
        
        log.info("File soft deleted: {}", fileId);
    }
    
    @Override
    @Transactional
    public void permanentlyDeleteFile(UUID fileId) {
        log.info("Permanently deleting file: {}", fileId);
        
        FileMetadata metadata = fileMetadataRepository.findById(fileId)
            .orElseThrow(() -> new FileNotFoundException("File not found: " + fileId));
        
        // Eliminar archivo físico
        fileStoragePort.delete(metadata.getStoragePath());
        
        // Eliminar metadatos
        fileMetadataRepository.deleteById(fileId);
        
        log.info("File permanently deleted: {}", fileId);
    }
    
    @Override
    public FileMetadata getFileMetadata(UUID fileId) {
        return fileMetadataRepository.findById(fileId)
            .orElseThrow(() -> new FileNotFoundException("File not found: " + fileId));
    }
    
    @Override
    public List<FileMetadata> getUserFiles(UUID userId, String category) {
        if (category != null && !category.isBlank()) {
            return fileMetadataRepository.findByUploadedByAndCategory(userId, category);
        }
        return fileMetadataRepository.findByUploadedBy(userId);
    }
    
    @Override
    public List<FileMetadata> getFilesByCategory(String category) {
        return fileMetadataRepository.findByCategory(category);
    }
    
    /**
     * Limpia archivos expirados (para scheduled task).
     */
    @Transactional
    public void cleanupExpiredFiles() {
        log.info("Starting cleanup of expired files");
        
        List<FileMetadata> expiredFiles = fileMetadataRepository.findExpiredFiles();
        
        for (FileMetadata file : expiredFiles) {
            try {
                permanentlyDeleteFile(file.getId());
                log.info("Deleted expired file: {}", file.getId());
            } catch (Exception e) {
                log.error("Error deleting expired file: {}", file.getId(), e);
            }
        }
        
        log.info("Expired files cleanup completed. Deleted: {}", expiredFiles.size());
    }
    
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
    
    private String buildStoragePath(String category, String filename) {
        if (category == null || category.isBlank()) {
            return "uploads/" + filename;
        }
        return category + "/" + filename;
    }
}
