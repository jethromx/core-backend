package com.mx.core.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Metadatos de un archivo almacenado en el sistema.
 * Entidad de dominio que representa información sobre archivos cargados.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMetadata {
    
    /**
     * Identificador único del archivo
     */
    private UUID id;
    
    /**
     * Nombre original del archivo al momento de la carga
     */
    private String originalFilename;
    
    /**
     * Nombre almacenado (generalmente UUID + extensión)
     */
    private String storedFilename;
    
    /**
     * Tipo MIME del archivo (ej: image/jpeg, application/pdf)
     */
    private String contentType;
    
    /**
     * Tamaño del archivo en bytes
     */
    private Long fileSize;
    
    /**
     * Ubicación de almacenamiento (LOCAL o S3)
     */
    private StorageLocation storageLocation;
    
    /**
     * Ruta o clave del archivo en el storage
     * - Para LOCAL: ruta relativa (ej: avatars/uuid.jpg)
     * - Para S3: key del objeto (ej: avatars/uuid.jpg)
     */
    private String storagePath;
    
    /**
     * Bucket de S3 (solo si storageLocation = S3)
     */
    private String s3Bucket;
    
    /**
     * Región de S3 (solo si storageLocation = S3)
     */
    private String s3Region;
    
    /**
     * Usuario que subió el archivo
     */
    private UUID uploadedBy;
    
    /**
     * Fecha de carga
     */
    private LocalDateTime uploadedAt;
    
    /**
     * Indica si el archivo es público (accesible sin autenticación)
     */
    private boolean publicAccess;
    
    /**
     * Categoría o tipo de archivo (avatar, document, export, etc.)
     */
    private String category;
    
    /**
     * Metadata adicional en formato JSON (opcional)
     */
    private String additionalMetadata;
    
    /**
     * Hash MD5 del archivo para validación de integridad
     */
    private String md5Hash;
    
    /**
     * Fecha de expiración (opcional, para archivos temporales)
     */
    private LocalDateTime expiresAt;
    
    /**
     * Indica si el archivo fue eliminado (soft delete)
     */
    private boolean deleted;
    
    /**
     * Fecha de eliminación
     */
    private LocalDateTime deletedAt;
}
