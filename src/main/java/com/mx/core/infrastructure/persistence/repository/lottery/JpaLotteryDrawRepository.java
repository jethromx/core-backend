package com.mx.core.infrastructure.persistence.repository.lottery;

import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.infrastructure.persistence.entity.lottery.LotteryDrawEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio JPA para sorteos de lotería.
 */
@Repository
public interface JpaLotteryDrawRepository extends JpaRepository<LotteryDrawEntity, UUID> {

    /**
     * Buscar sorteo por juego y número de sorteo
     */
    Optional<LotteryDrawEntity> findByGameTypeAndDrawNumber(GameType gameType, Integer drawNumber);

    /**
     * Verificar si existe un sorteo
     */
    boolean existsByGameTypeAndDrawNumber(GameType gameType, Integer drawNumber);

    /**
     * Obtener todos los sorteos de un juego ordenados por fecha
     */
    List<LotteryDrawEntity> findByGameTypeOrderByDrawDateDesc(GameType gameType);

    /**
     * Obtener sorteos por juego con paginación
     */
    Page<LotteryDrawEntity> findByGameType(GameType gameType, Pageable pageable);

    /**
     * Obtener sorteos por juego y rango de fechas
     */
    @Query("SELECT d FROM LotteryDrawEntity d WHERE d.gameType = :gameType " +
           "AND d.drawDate BETWEEN :startDate AND :endDate " +
           "ORDER BY d.drawDate DESC")
    List<LotteryDrawEntity> findByGameTypeAndDateRange(
        @Param("gameType") GameType gameType,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /**
     * Obtener últimos N sorteos de un juego
     */
    @Query("SELECT d FROM LotteryDrawEntity d WHERE d.gameType = :gameType " +
           "ORDER BY d.drawDate DESC, d.drawNumber DESC")
    List<LotteryDrawEntity> findTopNByGameType(@Param("gameType") GameType gameType, Pageable pageable);

    /**
     * Contar sorteos por juego
     */
    long countByGameType(GameType gameType);

    /**
     * Obtener el último sorteo de un juego
     */
    @Query("SELECT d FROM LotteryDrawEntity d WHERE d.gameType = :gameType " +
           "ORDER BY d.drawNumber DESC LIMIT 1")
    Optional<LotteryDrawEntity> findLatestByGameType(@Param("gameType") GameType gameType);

    /**
     * Obtener sorteos por rango de números de sorteo
     */
    @Query("SELECT d FROM LotteryDrawEntity d WHERE d.gameType = :gameType " +
           "AND d.drawNumber BETWEEN :startDrawNumber AND :endDrawNumber " +
           "ORDER BY d.drawNumber DESC")
    List<LotteryDrawEntity> findByGameTypeAndDrawNumberRange(
        @Param("gameType") GameType gameType,
        @Param("startDrawNumber") Integer startDrawNumber,
        @Param("endDrawNumber") Integer endDrawNumber
    );
}

