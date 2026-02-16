package com.mx.core.application.port.in;

import java.util.List;
import java.util.UUID;

import com.mx.core.domain.model.FileMetadata;

/**
 * Puerto de entrada para obtener metadatos de archivos.
 * Define el caso de uso de consulta de información de archivos.
 */
public interface GetFileMetadataUseCase {
    
    /**
     * Obtiene los metadatos de un archivo por su ID.
     *
     * @param fileId Identificador del archivo
     * @return Metadatos del archivo
     * @throws com.mx.core.domain.exception.FileNotFoundException si el archivo no existe
     */
    FileMetadata getFileMetadata(UUID fileId);
    
    /**
     * Lista todos los archivos de un usuario.
     *
     * @param userId Identificador del usuario
     * @param category Categoría opcional para filtrar
     * @return Lista de metadatos de archivos
     */
    List<FileMetadata> getUserFiles(UUID userId, String category);
    
    /**
     * Lista archivos por categoría.
     *
     * @param category Categoría de archivos
     * @return Lista de metadatos de archivos
     */
    List<FileMetadata> getFilesByCategory(String category);
}
