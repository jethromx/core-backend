package com.mx.core.application.service.lottery;

import com.mx.core.application.port.in.lottery.QueryLotteryDrawsUseCase;
import com.mx.core.application.port.out.lottery.LotteryDrawRepositoryPort;
import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.LotteryDraw;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LotteryQueryService implements QueryLotteryDrawsUseCase {

    private final LotteryDrawRepositoryPort repositoryPort;

    @Override
    public LotteryDraw getById(UUID id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Draw not found: " + id));
    }

    @Override
    public LotteryDraw getByGameTypeAndDrawNumber(GameType gameType, Integer drawNumber) {
        return repositoryPort.findByGameTypeAndDrawNumber(gameType, drawNumber)
                .orElseThrow(() -> new RuntimeException("Draw not found: " + gameType + " #" + drawNumber));
    }

    @Override
    public List<LotteryDraw> getAllByGameType(GameType gameType) {
        return repositoryPort.findByGameType(gameType);
    }

    @Override
    public Page<LotteryDraw> getPagedByGameType(GameType gameType, int page, int size) {
        return repositoryPort.findByGameType(gameType, PageRequest.of(page, size));
    }

    @Override
    public List<LotteryDraw> getByDateRange(GameType gameType, LocalDate startDate, LocalDate endDate) {
        return repositoryPort.findByGameTypeAndDateRange(gameType, startDate, endDate);
    }

    @Override
    public List<LotteryDraw> getRecentDraws(GameType gameType, int limit) {
        return repositoryPort.findTopNByGameType(gameType, limit);
    }

    @Override
    public LotteryDraw getLatestDraw(GameType gameType) {
        return repositoryPort.findLatestByGameType(gameType)
                .orElseThrow(() -> new RuntimeException("No draws found for: " + gameType));
    }

    @Override
    public List<LotteryDraw> getByDrawNumberRange(GameType gameType, Integer startDrawNumber, Integer endDrawNumber) {
        return repositoryPort.findByGameTypeAndDrawNumberRange(gameType, startDrawNumber, endDrawNumber);
    }

    @Override
    public long countDraws(GameType gameType) {
        return repositoryPort.countByGameType(gameType);
    }
}

