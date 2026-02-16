package com.mx.core.application.port.in;

import java.io.InputStream;
import java.util.UUID;

/**
 * Puerto de entrada para descargar archivos.
 * Define el caso de uso de descarga de archivos del sistema.
 */
public interface DownloadFileUseCase {
    
    /**
     * Descarga un archivo del sistema de almacenamiento.
     *
     * @param fileId Identificador del archivo
     * @param userId Usuario que solicita la descarga (para validar permisos)
     * @return Stream del contenido del archivo
     * @throws com.mx.core.domain.exception.FileNotFoundException si el archivo no existe
     * @throws com.mx.core.domain.exception.AccessDeniedException si el usuario no tiene permisos
     */
    InputStream downloadFile(UUID fileId, UUID userId);
}
