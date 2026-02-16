package com.mx.core.application.port.out;

import java.io.InputStream;

/**
 * Puerto de salida para almacenamiento de archivos.
 * Define las operaciones que debe implementar un adaptador de storage.
 */
public interface FileStoragePort {
    
    /**
     * Almacena un archivo en el sistema de storage.
     *
     * @param inputStream Stream del contenido del archivo
     * @param storagePath Ruta donde se almacenará el archivo
     * @param contentType Tipo MIME del archivo
     * @return Ruta completa donde se almacenó el archivo
     */
    String store(InputStream inputStream, String storagePath, String contentType);
    
    /**
     * Recupera un archivo del sistema de storage.
     *
     * @param storagePath Ruta del archivo en el storage
     * @return Stream del contenido del archivo
     */
    InputStream retrieve(String storagePath);
    
    /**
     * Elimina un archivo del sistema de storage.
     *
     * @param storagePath Ruta del archivo en el storage
     */
    void delete(String storagePath);
    
    /**
     * Verifica si un archivo existe en el storage.
     *
     * @param storagePath Ruta del archivo
     * @return true si el archivo existe, false en caso contrario
     */
    boolean exists(String storagePath);
    
    /**
     * Obtiene la URL pública de un archivo (si es público).
     *
     * @param storagePath Ruta del archivo
     * @return URL pública del archivo
     */
    String getPublicUrl(String storagePath);
}
