package com.mx.core.application.port.in;

import java.util.UUID;

/**
 * Puerto de entrada para eliminar archivos.
 * Define el caso de uso de eliminación de archivos del sistema.
 */
public interface DeleteFileUseCase {
    
    /**
     * Elimina un archivo del sistema (soft delete).
     *
     * @param fileId Identificador del archivo
     * @param userId Usuario que solicita la eliminación
     * @throws com.mx.core.domain.exception.FileNotFoundException si el archivo no existe
     * @throws com.mx.core.domain.exception.AccessDeniedException si el usuario no tiene permisos
     */
    void deleteFile(UUID fileId, UUID userId);
    
    /**
     * Elimina permanentemente un archivo del sistema (hard delete).
     * Elimina tanto los metadatos como el archivo físico del storage.
     *
     * @param fileId Identificador del archivo
     * @throws com.mx.core.domain.exception.FileNotFoundException si el archivo no existe
     */
    void permanentlyDeleteFile(UUID fileId);
}
