package com.mx.core.interfaces.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de respuesta para metadatos de archivo.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMetadataResponse {
    private String fileId;
    private String originalFilename;
    private String storedFilename;
    private String contentType;
    private Long fileSize;
    private String storageLocation;
    private String storagePath;
    private String category;
    private String uploadedBy;
    private String uploadedAt;
    private boolean publicAccess;
    private String publicUrl;
    private String md5Hash;
    private String expiresAt;
}
