package com.mx.core.domain.model.lottery;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitarios para LotteryDraw.
 */
class LotteryDrawTest {

    @Test
    void shouldCreateValidDraw() {
        LotteryDraw draw = LotteryDraw.builder()
                .gameType(GameType.MELATE)
                .drawNumber(4567)
                .drawDate(LocalDate.of(2026, 2, 26))
                .numbers(List.of(5, 12, 23, 34, 45, 56))
                .additionalNumber(15)
                .source("https://www.pronosticos.gob.mx")
                .build();

        assertThat(draw.isValid()).isTrue();
    }

    @Test
    void shouldBeInvalidWhenMissingRequiredFields() {
        LotteryDraw draw = LotteryDraw.builder()
                .numbers(List.of(5, 12, 23, 34, 45, 56))
                .build();

        assertThat(draw.isValid()).isFalse();
    }

    @Test
    void shouldBeInvalidWhenNumbersCountIsNot6() {
        LotteryDraw draw = LotteryDraw.builder()
                .gameType(GameType.MELATE)
                .drawNumber(1)
                .drawDate(LocalDate.now())
                .numbers(List.of(1, 2, 3))
                .build();

        assertThat(draw.isValid()).isFalse();
    }

    @Test
    void shouldBeInvalidWhenNumberOutOfRange() {
        LotteryDraw draw = LotteryDraw.builder()
                .gameType(GameType.MELATE)
                .drawNumber(1)
                .drawDate(LocalDate.now())
                .numbers(List.of(1, 2, 3, 4, 5, 60))  // 60 > 56
                .build();

        assertThat(draw.isValid()).isFalse();
    }

    @Test
    void shouldCalculateSumCorrectly() {
        LotteryDraw draw = LotteryDraw.builder()
                .numbers(List.of(1, 2, 3, 4, 5, 6))
                .build();

        assertThat(draw.getSum()).isEqualTo(21);
    }

    @Test
    void shouldCountEvenNumbersCorrectly() {
        LotteryDraw draw = LotteryDraw.builder()
                .numbers(List.of(2, 4, 6, 7, 9, 11))
                .build();

        assertThat(draw.countEvenNumbers()).isEqualTo(3);
    }

    @Test
    void shouldCountOddNumbersCorrectly() {
        LotteryDraw draw = LotteryDraw.builder()
                .numbers(List.of(1, 3, 5, 8, 10, 12))
                .build();

        assertThat(draw.countOddNumbers()).isEqualTo(3);
    }
}

