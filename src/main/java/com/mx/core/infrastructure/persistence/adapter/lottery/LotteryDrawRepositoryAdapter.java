package com.mx.core.infrastructure.persistence.adapter.lottery;

import com.mx.core.application.port.out.lottery.LotteryDrawRepositoryPort;
import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.LotteryDraw;
import com.mx.core.infrastructure.persistence.entity.lottery.LotteryDrawEntity;
import com.mx.core.infrastructure.persistence.mapper.lottery.LotteryDrawPersistenceMapper;
import com.mx.core.infrastructure.persistence.repository.lottery.JpaLotteryDrawRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de persistencia para sorteos de lotería.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LotteryDrawRepositoryAdapter implements LotteryDrawRepositoryPort {

    private final JpaLotteryDrawRepository jpaRepository;
    private final LotteryDrawPersistenceMapper mapper;

    @Override
    public LotteryDraw save(LotteryDraw draw) {
        log.debug("Saving lottery draw: {} - draw#{}", draw.getGameType(), draw.getDrawNumber());
        LotteryDrawEntity entity = mapper.toEntity(draw);
        LotteryDrawEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public List<LotteryDraw> saveAll(List<LotteryDraw> draws) {
        log.debug("Saving {} lottery draws", draws.size());
        List<LotteryDrawEntity> entities = draws.stream()
                .map(mapper::toEntity)
                .toList();
        List<LotteryDrawEntity> saved = jpaRepository.saveAll(entities);
        return saved.stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<LotteryDraw> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<LotteryDraw> findByGameTypeAndDrawNumber(GameType gameType, Integer drawNumber) {
        return jpaRepository.findByGameTypeAndDrawNumber(gameType, drawNumber)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByGameTypeAndDrawNumber(GameType gameType, Integer drawNumber) {
        return jpaRepository.existsByGameTypeAndDrawNumber(gameType, drawNumber);
    }

    @Override
    public List<LotteryDraw> findByGameType(GameType gameType) {
        return jpaRepository.findByGameTypeOrderByDrawDateDesc(gameType).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Page<LotteryDraw> findByGameType(GameType gameType, Pageable pageable) {
        return jpaRepository.findByGameType(gameType, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public List<LotteryDraw> findByGameTypeAndDateRange(GameType gameType, LocalDate startDate, LocalDate endDate) {
        return jpaRepository.findByGameTypeAndDateRange(gameType, startDate, endDate).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<LotteryDraw> findTopNByGameType(GameType gameType, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return jpaRepository.findTopNByGameType(gameType, pageable).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long countByGameType(GameType gameType) {
        return jpaRepository.countByGameType(gameType);
    }

    @Override
    public Optional<LotteryDraw> findLatestByGameType(GameType gameType) {
        return jpaRepository.findLatestByGameType(gameType)
                .map(mapper::toDomain);
    }

    @Override
    public List<LotteryDraw> findByGameTypeAndDrawNumberRange(GameType gameType, Integer startDrawNumber, Integer endDrawNumber) {
        return jpaRepository.findByGameTypeAndDrawNumberRange(gameType, startDrawNumber, endDrawNumber).stream()
                .map(mapper::toDomain)
                .toList();
    }
}

