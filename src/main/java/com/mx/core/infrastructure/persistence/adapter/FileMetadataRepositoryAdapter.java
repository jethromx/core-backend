package com.mx.core.infrastructure.persistence.adapter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.mx.core.application.port.out.FileMetadataRepositoryPort;
import com.mx.core.domain.model.FileMetadata;
import com.mx.core.infrastructure.persistence.mapper.FileMetadataPersistenceMapper;
import com.mx.core.infrastructure.persistence.repository.JpaFileMetadataRepository;

import lombok.RequiredArgsConstructor;

/**
 * Adaptador de persistencia para metadatos de archivos.
 * Implementa FileMetadataRepositoryPort usando JPA.
 */
@Component
@RequiredArgsConstructor
public class FileMetadataRepositoryAdapter implements FileMetadataRepositoryPort {
    
    private final JpaFileMetadataRepository jpaRepository;
    private final FileMetadataPersistenceMapper mapper;
    
    @Override
    public FileMetadata save(FileMetadata fileMetadata) {
        var entity = mapper.toEntity(fileMetadata);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
    
    @Override
    public Optional<FileMetadata> findById(UUID id) {
        return jpaRepository.findById(id)
            .map(mapper::toDomain);
    }
    
    @Override
    public List<FileMetadata> findByUploadedBy(UUID userId) {
        return jpaRepository.findByUploadedByAndDeletedFalse(userId)
            .stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<FileMetadata> findByCategory(String category) {
        return jpaRepository.findByCategoryAndDeletedFalse(category)
            .stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<FileMetadata> findByUploadedByAndCategory(UUID userId, String category) {
        return jpaRepository.findByUploadedByAndCategoryAndDeletedFalse(userId, category)
            .stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
    
    @Override
    public List<FileMetadata> findExpiredFiles() {
        return jpaRepository.findExpiredFiles(LocalDateTime.now())
            .stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }
}
