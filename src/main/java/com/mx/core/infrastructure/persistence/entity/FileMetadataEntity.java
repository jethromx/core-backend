package com.mx.core.infrastructure.persistence.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import com.mx.core.domain.model.StorageLocation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad JPA para metadatos de archivos.
 */
@Entity
@Table(name = "file_metadata")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMetadataEntity {
    
    @Id
    private UUID id;
    
    @Column(name = "original_filename", nullable = false, length = 500)
    private String originalFilename;
    
    @Column(name = "stored_filename", nullable = false, length = 500)
    private String storedFilename;
    
    @Column(name = "content_type", length = 100)
    private String contentType;
    
    @Column(name = "file_size")
    private Long fileSize;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "storage_location", nullable = false, length = 20)
    private StorageLocation storageLocation;
    
    @Column(name = "storage_path", nullable = false, length = 1000)
    private String storagePath;
    
    @Column(name = "s3_bucket", length = 255)
    private String s3Bucket;
    
    @Column(name = "s3_region", length = 50)
    private String s3Region;
    
    @Column(name = "uploaded_by", nullable = false)
    private UUID uploadedBy;
    
    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;
    
    @Column(name = "public_access", nullable = false)
    private boolean publicAccess;
    
    @Column(name = "category", length = 100)
    private String category;
    
    @Column(name = "additional_metadata", columnDefinition = "TEXT")
    private String additionalMetadata;
    
    @Column(name = "md5_hash", length = 32)
    private String md5Hash;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @Column(name = "deleted", nullable = false)
    private boolean deleted;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
