package com.mx.core.domain.model.lottery;

import lombok.Getter;

/**
 * Tipos de juegos de lotería soportados.
 */
@Getter
public enum GameType {
    MELATE("Melate", 56, "Sorteo principal de Melate"),
    REVANCHA("Revancha", 56, "Sorteo Revancha"),
    REVANCHITA("Revanchita", 56, "Sorteo Revanchita");

    private final String displayName;
    private final int maxNumber;
    private final String description;

    GameType(String displayName, int maxNumber, String description) {
        this.displayName = displayName;
        this.maxNumber = maxNumber;
        this.description = description;
    }
}

