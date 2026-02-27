package com.mx.core.application.port.out.lottery;

import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.LotteryDraw;

import java.util.List;

/**
 * Puerto de salida para scraping de sorteos desde sitio oficial.
 */
public interface LotteryScraperPort {

    /**
     * Obtener histórico de sorteos de un juego específico
     *
     * @param gameType Tipo de juego (MELATE, REVANCHA, REVANCHITA)
     * @return Lista de sorteos scrapeados
     */
    List<LotteryDraw> scrapeDraws(GameType gameType);

    /**
     * Obtener últimos N sorteos de un juego
     *
     * @param gameType Tipo de juego
     * @param limit Número de sorteos a obtener
     * @return Lista de sorteos
     */
    List<LotteryDraw> scrapeRecentDraws(GameType gameType, int limit);
}

