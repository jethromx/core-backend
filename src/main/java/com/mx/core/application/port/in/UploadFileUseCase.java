package com.mx.core.application.port.in;

import java.io.InputStream;
import java.util.UUID;

import com.mx.core.domain.model.FileMetadata;

/**
 * Puerto de entrada para subir archivos.
 * Define el caso de uso de carga de archivos al sistema.
 */
public interface UploadFileUseCase {
    
    /**
     * Sube un archivo al sistema de almacenamiento.
     *
     * @param inputStream Stream del contenido del archivo
     * @param originalFilename Nombre original del archivo
     * @param contentType Tipo MIME del archivo
     * @param fileSize Tamaño del archivo en bytes
     * @param category Categoría del archivo (avatar, document, export, etc.)
     * @param uploadedBy Usuario que sube el archivo
     * @param publicAccess Si el archivo es público o requiere autenticación
     * @return Metadatos del archivo almacenado
     */
    FileMetadata uploadFile(
        InputStream inputStream,
        String originalFilename,
        String contentType,
        Long fileSize,
        String category,
        UUID uploadedBy,
        boolean publicAccess
    );
}
