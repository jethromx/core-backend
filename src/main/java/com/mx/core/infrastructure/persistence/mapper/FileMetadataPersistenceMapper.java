package com.mx.core.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.mx.core.domain.model.FileMetadata;
import com.mx.core.infrastructure.persistence.entity.FileMetadataEntity;

/**
 * Mapper entre FileMetadata (domain) y FileMetadataEntity (persistence).
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FileMetadataPersistenceMapper {
    
    FileMetadata toDomain(FileMetadataEntity entity);
    
    FileMetadataEntity toEntity(FileMetadata domain);
}
