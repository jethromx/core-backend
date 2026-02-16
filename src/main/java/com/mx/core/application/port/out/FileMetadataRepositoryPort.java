package com.mx.core.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.mx.core.domain.model.FileMetadata;

/**
 * Puerto de salida para persistencia de metadatos de archivos.
 * Define las operaciones de repositorio para FileMetadata.
 */
public interface FileMetadataRepositoryPort {
    
    /**
     * Guarda los metadatos de un archivo.
     *
     * @param fileMetadata Metadatos a guardar
     * @return Metadatos guardados con ID generado
     */
    FileMetadata save(FileMetadata fileMetadata);
    
    /**
     * Busca metadatos de archivo por ID.
     *
     * @param id Identificador del archivo
     * @return Optional con los metadatos si existe
     */
    Optional<FileMetadata> findById(UUID id);
    
    /**
     * Lista todos los archivos de un usuario.
     *
     * @param userId Identificador del usuario
     * @return Lista de metadatos de archivos del usuario
     */
    List<FileMetadata> findByUploadedBy(UUID userId);
    
    /**
     * Lista archivos por categoría.
     *
     * @param category Categoría de archivos
     * @return Lista de metadatos de archivos de la categoría
     */
    List<FileMetadata> findByCategory(String category);
    
    /**
     * Lista archivos de un usuario filtrados por categoría.
     *
     * @param userId Identificador del usuario
     * @param category Categoría de archivos
     * @return Lista de metadatos de archivos
     */
    List<FileMetadata> findByUploadedByAndCategory(UUID userId, String category);
    
    /**
     * Elimina metadatos de un archivo.
     *
     * @param id Identificador del archivo
     */
    void deleteById(UUID id);
    
    /**
     * Lista archivos expirados.
     *
     * @return Lista de archivos cuya fecha de expiración ya pasó
     */
    List<FileMetadata> findExpiredFiles();
}
