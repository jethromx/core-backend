package com.mx.core.interfaces.rest.controller.lottery;

import com.mx.core.application.port.in.lottery.AnalyzeLotteryNumbersUseCase;
import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.NumberAnalysis;
import com.mx.core.interfaces.rest.dto.lottery.NumberAnalysisResponse;
import com.mx.core.interfaces.rest.mapper.lottery.LotteryRestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller REST para análisis estadísticos de sorteos.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/lottery/analysis")
@RequiredArgsConstructor
@Tag(name = "Lottery Analysis", description = "Análisis estadístico de sorteos")
public class LotteryAnalysisController {

    private final AnalyzeLotteryNumbersUseCase analysisUseCase;
    private final LotteryRestMapper mapper;

    @GetMapping("/{gameType}/frequency")
    @Operation(summary = "Obtener frecuencia de todos los números")
    public ResponseEntity<List<NumberAnalysisResponse>> getNumberFrequency(
            @PathVariable GameType gameType,
            @Parameter(description = "Ventana de sorteos a analizar (null = todos)")
            @RequestParam(required = false) Integer window
    ) {
        List<NumberAnalysis> analysis = analysisUseCase.getNumberFrequency(gameType, window);
        List<NumberAnalysisResponse> response = analysis.stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{gameType}/hot-numbers")
    @Operation(summary = "Obtener números calientes (más frecuentes)")
    public ResponseEntity<List<NumberAnalysisResponse>> getHotNumbers(
            @PathVariable GameType gameType,
            @Parameter(description = "Ventana de sorteos (ej: 50, 100, 200)")
            @RequestParam(required = false) Integer window,
            @Parameter(description = "Límite de números a retornar")
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        List<NumberAnalysis> analysis = analysisUseCase.getHotNumbers(gameType, window, limit);
        List<NumberAnalysisResponse> response = analysis.stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{gameType}/cold-numbers")
    @Operation(summary = "Obtener números fríos (menos frecuentes)")
    public ResponseEntity<List<NumberAnalysisResponse>> getColdNumbers(
            @PathVariable GameType gameType,
            @Parameter(description = "Ventana de sorteos")
            @RequestParam(required = false) Integer window,
            @Parameter(description = "Límite de números a retornar")
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        List<NumberAnalysis> analysis = analysisUseCase.getColdNumbers(gameType, window, limit);
        List<NumberAnalysisResponse> response = analysis.stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{gameType}/pairs")
    @Operation(summary = "Obtener pares de números más frecuentes")
    public ResponseEntity<List<AnalyzeLotteryNumbersUseCase.NumberPair>> getMostFrequentPairs(
            @PathVariable GameType gameType,
            @RequestParam(required = false) Integer window,
            @RequestParam(defaultValue = "20") Integer limit
    ) {
        List<AnalyzeLotteryNumbersUseCase.NumberPair> pairs =
                analysisUseCase.getMostFrequentPairs(gameType, window, limit);
        return ResponseEntity.ok(pairs);
    }

    @GetMapping("/{gameType}/trios")
    @Operation(summary = "Obtener tríos de números más frecuentes")
    public ResponseEntity<List<AnalyzeLotteryNumbersUseCase.NumberTrio>> getMostFrequentTrios(
            @PathVariable GameType gameType,
            @RequestParam(required = false) Integer window,
            @RequestParam(defaultValue = "20") Integer limit
    ) {
        List<AnalyzeLotteryNumbersUseCase.NumberTrio> trios =
                analysisUseCase.getMostFrequentTrios(gameType, window, limit);
        return ResponseEntity.ok(trios);
    }

    @GetMapping("/{gameType}/gaps")
    @Operation(summary = "Obtener gaps (sorteos desde última aparición) para cada número")
    public ResponseEntity<Map<Integer, Integer>> getNumberGaps(
            @PathVariable GameType gameType
    ) {
        Map<Integer, Integer> gaps = analysisUseCase.getNumberGaps(gameType);
        return ResponseEntity.ok(gaps);
    }

    @GetMapping("/{gameType}/decade-distribution")
    @Operation(summary = "Obtener distribución por decenas (1-10, 11-20, etc.)")
    public ResponseEntity<Map<String, Long>> getDecadeDistribution(
            @PathVariable GameType gameType,
            @RequestParam(required = false) Integer window
    ) {
        Map<String, Long> distribution = analysisUseCase.getDecadeDistribution(gameType, window);
        return ResponseEntity.ok(distribution);
    }

    @GetMapping("/{gameType}/sum-distribution")
    @Operation(summary = "Obtener distribución de sumas de números")
    public ResponseEntity<Map<Integer, Long>> getSumDistribution(
            @PathVariable GameType gameType,
            @RequestParam(required = false) Integer window
    ) {
        Map<Integer, Long> distribution = analysisUseCase.getSumDistribution(gameType, window);
        return ResponseEntity.ok(distribution);
    }

    @GetMapping("/{gameType}/even-odd")
    @Operation(summary = "Obtener distribución de números pares e impares")
    public ResponseEntity<AnalyzeLotteryNumbersUseCase.EvenOddDistribution> getEvenOddDistribution(
            @PathVariable GameType gameType,
            @RequestParam(required = false) Integer window
    ) {
        AnalyzeLotteryNumbersUseCase.EvenOddDistribution distribution =
                analysisUseCase.getEvenOddDistribution(gameType, window);
        return ResponseEntity.ok(distribution);
    }
}

