package com.mx.core.infrastructure.persistence.entity.lottery;

import com.mx.core.domain.model.lottery.GameType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad JPA para persistir sorteos de lotería.
 */
@Entity
@Table(
    name = "lottery_draws",
    indexes = {
        @Index(name = "idx_game_type", columnList = "game_type"),
        @Index(name = "idx_draw_date", columnList = "draw_date"),
        @Index(name = "idx_draw_number", columnList = "draw_number"),
        @Index(name = "idx_game_draw", columnList = "game_type,draw_number", unique = true)
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LotteryDrawEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "game_type", nullable = false, length = 20)
    private GameType gameType;

    @Column(name = "draw_number", nullable = false)
    private Integer drawNumber;

    @Column(name = "draw_date", nullable = false)
    private LocalDate drawDate;

    /**
     * Números principales separados por comas (ej: "5,12,23,34,45,56")
     */
    @Column(name = "numbers", nullable = false, length = 50)
    private String numbers;

    @Column(name = "additional_number")
    private Integer additionalNumber;

    @Column(name = "source", length = 500)
    private String source;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

