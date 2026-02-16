package com.mx.core.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mx.core.domain.model.StorageLocation;
import com.mx.core.infrastructure.persistence.entity.FileMetadataEntity;

/**
 * Repositorio JPA para metadatos de archivos.
 */
@Repository
public interface JpaFileMetadataRepository extends JpaRepository<FileMetadataEntity, UUID> {
    
    List<FileMetadataEntity> findByUploadedByAndDeletedFalse(UUID uploadedBy);
    
    List<FileMetadataEntity> findByCategoryAndDeletedFalse(String category);
    
    List<FileMetadataEntity> findByUploadedByAndCategoryAndDeletedFalse(UUID uploadedBy, String category);
    
    @Query("SELECT f FROM FileMetadataEntity f WHERE f.expiresAt < :now AND f.deleted = false")
    List<FileMetadataEntity> findExpiredFiles(LocalDateTime now);
    
    List<FileMetadataEntity> findByStorageLocationAndDeletedFalse(StorageLocation location);
}
