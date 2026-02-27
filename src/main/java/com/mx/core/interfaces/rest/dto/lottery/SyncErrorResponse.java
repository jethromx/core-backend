package com.mx.core.interfaces.rest.dto.lottery;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * DTO de respuesta para errores generales de sincronización.
 */
@Schema(description = "Respuesta de error cuando falla la sincronización completa")
public record SyncErrorResponse(

    @Schema(description = "Timestamp del error", example = "2026-02-26T10:30:00Z")
    Instant timestamp,

    @Schema(description = "Código de estado HTTP", example = "500")
    int status,

    @Schema(description = "Mensaje de error principal", example = "Error al sincronizar todos los juegos")
    String error,

    @Schema(description = "Descripción detallada", example = "Todos los juegos fallaron al intentar obtener sorteos")
    String message,

    @Schema(description = "Ruta del endpoint", example = "/api/v1/lottery/sync/all")
    String path,

    @Schema(description = "Lista de errores por juego")
    List<GameError> details
) {

    @Schema(description = "Error específico de un juego")
    public record GameError(
        @Schema(description = "Tipo de juego", example = "MELATE")
        String gameType,

        @Schema(description = "Mensaje de error", example = "Error de conexión: No subject alternative DNS name matching...")
        String error
    ) {}
}

