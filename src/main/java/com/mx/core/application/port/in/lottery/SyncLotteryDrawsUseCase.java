package com.mx.core.application.port.in.lottery;

import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.LotteryDraw;

import java.util.List;

/**
 * Caso de uso para sincronizar sorteos desde el sitio oficial.
 */
public interface SyncLotteryDrawsUseCase {

    /**
     * Sincronizar sorteos de un juego específico
     */
    SyncResult syncDraws(GameType gameType);

    /**
     * Sincronizar todos los juegos
     */
    List<SyncResult> syncAllGames();

    record SyncResult(
        GameType gameType,
        int totalScraped,
        int newDraws,
        int existingDraws,
        List<String> errors
    ) {}
}

