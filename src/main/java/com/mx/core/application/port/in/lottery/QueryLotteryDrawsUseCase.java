package com.mx.core.application.port.in.lottery;

import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.LotteryDraw;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Caso de uso para consultar sorteos.
 */
public interface QueryLotteryDrawsUseCase {

    LotteryDraw getById(UUID id);

    LotteryDraw getByGameTypeAndDrawNumber(GameType gameType, Integer drawNumber);

    List<LotteryDraw> getAllByGameType(GameType gameType);

    Page<LotteryDraw> getPagedByGameType(GameType gameType, int page, int size);

    List<LotteryDraw> getByDateRange(GameType gameType, LocalDate startDate, LocalDate endDate);

    List<LotteryDraw> getRecentDraws(GameType gameType, int limit);

    LotteryDraw getLatestDraw(GameType gameType);

    List<LotteryDraw> getByDrawNumberRange(GameType gameType, Integer startDrawNumber, Integer endDrawNumber);

    long countDraws(GameType gameType);
}

