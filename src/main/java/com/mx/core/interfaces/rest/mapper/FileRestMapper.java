package com.mx.core.interfaces.rest.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.mx.core.domain.model.FileMetadata;
import com.mx.core.interfaces.rest.dto.FileMetadataResponse;
import com.mx.core.interfaces.rest.dto.FileUploadResponse;

/**
 * Mapper entre FileMetadata (domain) y DTOs (interfaces).
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FileRestMapper {
    
    @Mapping(target = "fileId", source = "id")
    @Mapping(target = "uploadedBy", source = "uploadedBy")
    @Mapping(target = "uploadedAt", source = "uploadedAt")
    @Mapping(target = "publicUrl", ignore = true)
    @Mapping(target = "expiresAt", source = "expiresAt")
    FileMetadataResponse toMetadataResponse(FileMetadata metadata);
    
    @Mapping(target = "fileId", source = "id")
    @Mapping(target = "uploadedAt", source = "uploadedAt")
    @Mapping(target = "publicUrl", ignore = true)
    FileUploadResponse toUploadResponse(FileMetadata metadata);
}
