package com.mx.core.domain.model.lottery;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Entidad de dominio que representa un sorteo de lotería.
 *
 * <p>Soporta tres tipos de juegos de Pronósticos:
 * <ul>
 *   <li><b>Melate:</b> 6 números del 1-56 + número adicional</li>
 *   <li><b>Revancha:</b> 6 números del 1-56 + número adicional</li>
 *   <li><b>Revanchita:</b> 6 números del 1-56 + número adicional</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LotteryDraw {

    private UUID id;

    /**
     * Tipo de juego: MELATE, REVANCHA, REVANCHITA
     */
    private GameType gameType;

    /**
     * Número de sorteo (incremental por juego)
     */
    private Integer drawNumber;

    /**
     * Fecha del sorteo
     */
    private LocalDate drawDate;

    /**
     * Números principales sorteados (6 números)
     */
    private List<Integer> numbers;

    /**
     * Número adicional
     */
    private Integer additionalNumber;

    /**
     * Fuente de donde se obtuvo (URL)
     */
    private String source;

    /**
     * Metadata adicional en formato JSON
     */
    private String metadata;

    /**
     * Validar que el sorteo tiene datos válidos
     */
    public boolean isValid() {
        if (gameType == null || drawNumber == null || drawDate == null) {
            return false;
        }

        if (numbers == null || numbers.size() != 6) {
            return false;
        }

        // Validar rango de números según el juego
        int maxNumber = gameType.getMaxNumber();
        return numbers.stream().allMatch(n -> n >= 1 && n <= maxNumber)
                && (additionalNumber == null || (additionalNumber >= 1 && additionalNumber <= maxNumber));
    }

    /**
     * Calcular la suma de todos los números
     */
    public int getSum() {
        return numbers.stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Contar números pares
     */
    public long countEvenNumbers() {
        return numbers.stream().filter(n -> n % 2 == 0).count();
    }

    /**
     * Contar números impares
     */
    public long countOddNumbers() {
        return numbers.stream().filter(n -> n % 2 != 0).count();
    }
}

