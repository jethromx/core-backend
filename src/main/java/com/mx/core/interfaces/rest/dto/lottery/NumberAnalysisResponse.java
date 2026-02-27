package com.mx.core.interfaces.rest.dto.lottery;

import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.NumberClassification;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de respuesta para análisis de frecuencia de un número.
 */
@Schema(description = "Análisis de frecuencia de un número")
public record NumberAnalysisResponse(

    @Schema(description = "Tipo de juego", example = "MELATE")
    GameType gameType,

    @Schema(description = "Número analizado", example = "23")
    Integer number,

    @Schema(description = "Frecuencia de aparición", example = "145")
    Long frequency,

    @Schema(description = "Porcentaje de aparición", example = "14.5")
    Double percentage,

    @Schema(description = "Clasificación del número", example = "HOT")
    NumberClassification classification,

    @Schema(description = "Sorteos desde la última aparición", example = "2")
    Integer drawsSinceLastAppearance
) {}

