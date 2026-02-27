package com.mx.core.application.port.in.lottery;

import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.NumberAnalysis;

import java.util.List;
import java.util.Map;

/**
 * Caso de uso para análisis de frecuencia de números.
 */
public interface AnalyzeLotteryNumbersUseCase {

    /**
     * Obtener frecuencia de todos los números
     */
    List<NumberAnalysis> getNumberFrequency(GameType gameType, Integer window);

    /**
     * Obtener números calientes (más frecuentes)
     */
    List<NumberAnalysis> getHotNumbers(GameType gameType, Integer window, Integer limit);

    /**
     * Obtener números fríos (menos frecuentes)
     */
    List<NumberAnalysis> getColdNumbers(GameType gameType, Integer window, Integer limit);

    /**
     * Obtener pares más frecuentes
     */
    List<NumberPair> getMostFrequentPairs(GameType gameType, Integer window, Integer limit);

    /**
     * Obtener tríos más frecuentes
     */
    List<NumberTrio> getMostFrequentTrios(GameType gameType, Integer window, Integer limit);

    /**
     * Análisis de gaps (sorteos desde última aparición)
     */
    Map<Integer, Integer> getNumberGaps(GameType gameType);

    /**
     * Distribución por decenas
     */
    Map<String, Long> getDecadeDistribution(GameType gameType, Integer window);

    /**
     * Distribución de sumas
     */
    Map<Integer, Long> getSumDistribution(GameType gameType, Integer window);

    /**
     * Distribución par/impar
     */
    EvenOddDistribution getEvenOddDistribution(GameType gameType, Integer window);

    record NumberPair(Integer number1, Integer number2, Long frequency) {}
    record NumberTrio(Integer number1, Integer number2, Integer number3, Long frequency) {}
    record EvenOddDistribution(Long evenCount, Long oddCount, Double evenPercentage, Double oddPercentage) {}
}

