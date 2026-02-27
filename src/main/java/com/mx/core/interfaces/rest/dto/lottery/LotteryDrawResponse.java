package com.mx.core.interfaces.rest.dto.lottery;

import com.mx.core.domain.model.lottery.GameType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO de respuesta para un sorteo de lotería.
 */
@Schema(description = "Respuesta con información de un sorteo")
public record LotteryDrawResponse(

    @Schema(description = "ID único del sorteo", example = "123e4567-e89b-12d3-a456-426614174000")
    UUID id,

    @Schema(description = "Tipo de juego", example = "MELATE")
    GameType gameType,

    @Schema(description = "Número de sorteo", example = "4567")
    Integer drawNumber,

    @Schema(description = "Fecha del sorteo", example = "2026-02-26")
    LocalDate drawDate,

    @Schema(description = "Números principales sorteados (6 números)", example = "[5, 12, 23, 34, 45, 56]")
    List<Integer> numbers,

    @Schema(description = "Número adicional", example = "15")
    Integer additionalNumber,

    @Schema(description = "Suma de todos los números", example = "175")
    Integer sum,

    @Schema(description = "Cantidad de números pares", example = "3")
    Long evenCount,

    @Schema(description = "Cantidad de números impares", example = "3")
    Long oddCount
) {}

