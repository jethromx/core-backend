package com.mx.core.interfaces.rest.controller.lottery;

import com.mx.core.application.port.in.lottery.QueryLotteryDrawsUseCase;
import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.LotteryDraw;
import com.mx.core.interfaces.rest.dto.lottery.LotteryDrawResponse;
import com.mx.core.interfaces.rest.mapper.lottery.LotteryRestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Controller REST para consultar sorteos de lotería.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/lottery/draws")
@RequiredArgsConstructor
@Tag(name = "Lottery Draws", description = "Consulta de sorteos históricos")
public class LotteryDrawController {

    private final QueryLotteryDrawsUseCase queryUseCase;
    private final LotteryRestMapper mapper;

    @GetMapping("/{id}")
    @Operation(summary = "Obtener sorteo por ID")
    public ResponseEntity<LotteryDrawResponse> getById(@PathVariable UUID id) {
        LotteryDraw draw = queryUseCase.getById(id);
        return ResponseEntity.ok(mapper.toResponse(draw));
    }

    @GetMapping("/game/{gameType}")
    @Operation(summary = "Obtener todos los sorteos de un juego")
    public ResponseEntity<List<LotteryDrawResponse>> getAllByGame(
            @PathVariable GameType gameType
    ) {
        List<LotteryDraw> draws = queryUseCase.getAllByGameType(gameType);
        List<LotteryDrawResponse> response = draws.stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/game/{gameType}/paged")
    @Operation(summary = "Obtener sorteos paginados")
    public ResponseEntity<Page<LotteryDrawResponse>> getPagedByGame(
            @PathVariable GameType gameType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Page<LotteryDraw> draws = queryUseCase.getPagedByGameType(gameType, page, size);
        return ResponseEntity.ok(draws.map(mapper::toResponse));
    }

    @GetMapping("/game/{gameType}/recent")
    @Operation(summary = "Obtener últimos N sorteos")
    public ResponseEntity<List<LotteryDrawResponse>> getRecentDraws(
            @PathVariable GameType gameType,
            @Parameter(description = "Límite de sorteos a retornar")
            @RequestParam(defaultValue = "50") int limit
    ) {
        List<LotteryDraw> draws = queryUseCase.getRecentDraws(gameType, limit);
        List<LotteryDrawResponse> response = draws.stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/game/{gameType}/latest")
    @Operation(summary = "Obtener último sorteo")
    public ResponseEntity<LotteryDrawResponse> getLatest(
            @PathVariable GameType gameType
    ) {
        LotteryDraw draw = queryUseCase.getLatestDraw(gameType);
        return ResponseEntity.ok(mapper.toResponse(draw));
    }

    @GetMapping("/game/{gameType}/draw/{drawNumber}")
    @Operation(summary = "Obtener sorteo por número de sorteo")
    public ResponseEntity<LotteryDrawResponse> getByDrawNumber(
            @PathVariable GameType gameType,
            @PathVariable Integer drawNumber
    ) {
        LotteryDraw draw = queryUseCase.getByGameTypeAndDrawNumber(gameType, drawNumber);
        return ResponseEntity.ok(mapper.toResponse(draw));
    }

    @GetMapping("/game/{gameType}/date-range")
    @Operation(summary = "Obtener sorteos por rango de fechas")
    public ResponseEntity<List<LotteryDrawResponse>> getByDateRange(
            @PathVariable GameType gameType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<LotteryDraw> draws = queryUseCase.getByDateRange(gameType, startDate, endDate);
        List<LotteryDrawResponse> response = draws.stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/game/{gameType}/draw-range")
    @Operation(summary = "Obtener sorteos por rango de números de sorteo")
    public ResponseEntity<List<LotteryDrawResponse>> getByDrawRange(
            @PathVariable GameType gameType,
            @RequestParam Integer startDrawNumber,
            @RequestParam Integer endDrawNumber
    ) {
        List<LotteryDraw> draws = queryUseCase.getByDrawNumberRange(gameType, startDrawNumber, endDrawNumber);
        List<LotteryDrawResponse> response = draws.stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/game/{gameType}/count")
    @Operation(summary = "Contar sorteos de un juego")
    public ResponseEntity<Long> countDraws(@PathVariable GameType gameType) {
        long count = queryUseCase.countDraws(gameType);
        return ResponseEntity.ok(count);
    }
}

