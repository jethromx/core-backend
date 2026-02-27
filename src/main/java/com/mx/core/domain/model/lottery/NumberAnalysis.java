package com.mx.core.domain.model.lottery;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Análisis estadístico de números de lotería.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NumberAnalysis {

    /**
     * Tipo de juego analizado
     */
    private GameType gameType;

    /**
     * Número analizado (1-56)
     */
    private Integer number;

    /**
     * Frecuencia de aparición
     */
    private Long frequency;

    /**
     * Porcentaje de aparición
     */
    private Double percentage;

    /**
     * Último sorteo donde apareció
     */
    private Integer lastDrawNumber;

    /**
     * Sorteos desde la última aparición (gap)
     */
    private Integer drawsSinceLastAppearance;

    /**
     * Clasificación: HOT, COLD, NORMAL
     */
    private NumberClassification classification;

    /**
     * Tendencia en ventana móvil
     */
    private String trend;
}

