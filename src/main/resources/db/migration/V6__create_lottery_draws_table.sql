-- V6: Crear tabla de sorteos de lotería (Melate, Revancha, Revanchita)
-- Autor: Core Backend Team
-- Descripción: Tabla para almacenar histórico de sorteos con números y análisis

CREATE TABLE lottery_draws (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    game_type VARCHAR(20) NOT NULL CHECK (game_type IN ('MELATE', 'REVANCHA', 'REVANCHITA')),
    draw_number INTEGER NOT NULL,
    draw_date DATE NOT NULL,
    numbers VARCHAR(50) NOT NULL, -- Formato: "5,12,23,34,45,56"
    additional_number INTEGER,
    source VARCHAR(500),
    metadata TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),

    -- Constraint único: un solo sorteo por juego y número
    CONSTRAINT uk_game_draw UNIQUE (game_type, draw_number)
);

-- Índices para optimizar consultas
CREATE INDEX idx_lottery_game_type ON lottery_draws(game_type);
CREATE INDEX idx_lottery_draw_date ON lottery_draws(draw_date);
CREATE INDEX idx_lottery_draw_number ON lottery_draws(draw_number);
CREATE INDEX idx_lottery_game_date ON lottery_draws(game_type, draw_date);

-- Comentarios
COMMENT ON TABLE lottery_draws IS 'Histórico de sorteos de lotería (Melate, Revancha, Revanchita)';
COMMENT ON COLUMN lottery_draws.game_type IS 'Tipo de juego: MELATE, REVANCHA, REVANCHITA';
COMMENT ON COLUMN lottery_draws.draw_number IS 'Número de sorteo (incremental por juego)';
COMMENT ON COLUMN lottery_draws.numbers IS '6 números principales separados por comas';
COMMENT ON COLUMN lottery_draws.additional_number IS 'Número adicional del sorteo';
COMMENT ON COLUMN lottery_draws.source IS 'URL de donde se obtuvo la información';
COMMENT ON COLUMN lottery_draws.metadata IS 'Información adicional en formato JSON';

