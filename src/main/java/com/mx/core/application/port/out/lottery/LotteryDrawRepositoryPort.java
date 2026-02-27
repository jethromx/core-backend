package com.mx.core.application.port.out.lottery;

import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.LotteryDraw;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida para operaciones de persistencia de sorteos.
 */
public interface LotteryDrawRepositoryPort {

    LotteryDraw save(LotteryDraw draw);

    List<LotteryDraw> saveAll(List<LotteryDraw> draws);

    Optional<LotteryDraw> findById(UUID id);

    Optional<LotteryDraw> findByGameTypeAndDrawNumber(GameType gameType, Integer drawNumber);

    boolean existsByGameTypeAndDrawNumber(GameType gameType, Integer drawNumber);

    List<LotteryDraw> findByGameType(GameType gameType);

    Page<LotteryDraw> findByGameType(GameType gameType, Pageable pageable);

    List<LotteryDraw> findByGameTypeAndDateRange(GameType gameType, LocalDate startDate, LocalDate endDate);

    List<LotteryDraw> findTopNByGameType(GameType gameType, int limit);

    long countByGameType(GameType gameType);

    Optional<LotteryDraw> findLatestByGameType(GameType gameType);

    List<LotteryDraw> findByGameTypeAndDrawNumberRange(GameType gameType, Integer startDrawNumber, Integer endDrawNumber);
}

