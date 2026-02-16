package com.mx.core.domain.model;

/**
 * Ubicación de almacenamiento para archivos.
 * Define dónde se almacenan los archivos (local o S3).
 */
public enum StorageLocation {
    /**
     * Almacenamiento en sistema de archivos local
     */
    LOCAL,
    
    /**
     * Almacenamiento en Amazon S3
     */
    S3
}
