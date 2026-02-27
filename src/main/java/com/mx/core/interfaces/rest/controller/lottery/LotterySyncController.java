package com.mx.core.interfaces.rest.controller.lottery;

import com.mx.core.application.port.in.lottery.SyncLotteryDrawsUseCase;
import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.interfaces.rest.dto.lottery.SyncErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST para sincronizar sorteos desde Pronósticos.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/lottery/sync")
@RequiredArgsConstructor
@Tag(name = "Lottery Sync", description = "Sincronización de sorteos desde sitio oficial")
public class LotterySyncController {

    private final SyncLotteryDrawsUseCase syncUseCase;

    @PostMapping("/{gameType}")
    @PreAuthorize("hasAuthority('lottery.sync')")
    @Operation(summary = "Sincronizar sorteos de un juego específico")
    public ResponseEntity<SyncLotteryDrawsUseCase.SyncResult> syncGame(
            @PathVariable GameType gameType
    ) {
        log.info("Syncing draws for game: {}", gameType);
        SyncLotteryDrawsUseCase.SyncResult result = syncUseCase.syncDraws(gameType);

        // Si hay errores y no se obtuvo ningún sorteo, retornar 500
        if (!result.errors().isEmpty() && result.totalScraped() == 0) {
            log.error("Sync failed for {}: {}", gameType, result.errors());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }

        // Si hay errores parciales pero se obtuvieron algunos sorteos, retornar 207 Multi-Status
        if (!result.errors().isEmpty() && result.totalScraped() > 0) {
            log.warn("Sync completed with errors for {}: {}", gameType, result.errors());
            return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(result);
        }

        // Sin errores, retornar 200 OK
        return ResponseEntity.ok(result);
    }

    @PostMapping("/all")
    @PreAuthorize("hasAuthority('lottery.sync')")
    @Operation(summary = "Sincronizar todos los juegos (Melate, Revancha, Revanchita)")
    public ResponseEntity<?> syncAllGames(HttpServletRequest request) {
        log.info("Syncing all games - endpoint called");
        try {
            List<SyncLotteryDrawsUseCase.SyncResult> results = syncUseCase.syncAllGames();

            // Contar cuántos tuvieron éxito (totalScraped > 0) y cuántos fallaron completamente
            long successCount = results.stream()
                    .filter(r -> r.totalScraped() > 0)
                    .count();

            long failedCount = results.stream()
                    .filter(r -> !r.errors().isEmpty() && r.totalScraped() == 0)
                    .count();

            // Si todos fallaron completamente, retornar objeto de error (no array)
            if (successCount == 0 && failedCount == results.size()) {
                log.error("All game syncs failed completely - no draws were scraped");

                // Construir lista de errores por juego
                List<SyncErrorResponse.GameError> gameErrors = results.stream()
                        .map(r -> new SyncErrorResponse.GameError(
                                r.gameType().name(),
                                r.errors().isEmpty() ? "Error desconocido" : String.join("; ", r.errors())
                        ))
                        .collect(Collectors.toList());

                SyncErrorResponse errorResponse = new SyncErrorResponse(
                        Instant.now(),
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Internal Server Error",
                        "Error al sincronizar todos los juegos - ningún sorteo pudo obtenerse",
                        request.getRequestURI(),
                        gameErrors
                );

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
            }

            // Si algunos tuvieron éxito pero otros fallaron o tuvieron errores parciales, retornar 207
            boolean hasErrors = results.stream()
                    .anyMatch(r -> !r.errors().isEmpty());

            if (hasErrors) {
                log.warn("Sync completed with some errors - {} succeeded, {} failed", successCount, failedCount);
                return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(results);
            }

            log.info("Sync completed successfully for all games");
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Error syncing all games: {}", e.getMessage(), e);
            throw e;
        }
    }
}

