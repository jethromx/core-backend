package com.mx.core.application.service.lottery;

import com.mx.core.application.port.in.lottery.SyncLotteryDrawsUseCase;
import com.mx.core.application.port.out.lottery.LotteryDrawRepositoryPort;
import com.mx.core.application.port.out.lottery.LotteryScraperPort;
import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.LotteryDraw;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio de sincronización de sorteos desde sitio oficial de Pronósticos.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LotterySyncService implements SyncLotteryDrawsUseCase {

    private final LotteryScraperPort scraperPort;
    private final LotteryDrawRepositoryPort repositoryPort;

    @Override
    @Transactional
    public SyncResult syncDraws(GameType gameType) {
        log.info("Syncing draws for: {}", gameType);

        List<String> errors = new ArrayList<>();
        List<LotteryDraw> scraped;

        try {
            scraped = scraperPort.scrapeDraws(gameType);
        } catch (Exception e) {
            log.error("Critical error during scraping for {}: {}", gameType, e.getMessage(), e);
            errors.add("Error de scraping: " + e.getMessage());
            return new SyncResult(gameType, 0, 0, 0, errors);
        }

        int newDraws = 0;
        int existingDraws = 0;

        for (LotteryDraw draw : scraped) {
            try {
                if (!repositoryPort.existsByGameTypeAndDrawNumber(gameType, draw.getDrawNumber())) {
                    repositoryPort.save(draw);
                    newDraws++;
                    log.debug("Saved new draw: {} #{}", gameType, draw.getDrawNumber());
                } else {
                    existingDraws++;
                }
            } catch (Exception e) {
                log.error("Error saving draw #{}: {}", draw.getDrawNumber(), e.getMessage());
                errors.add("Draw #" + draw.getDrawNumber() + ": " + e.getMessage());
            }
        }

        log.info("Sync completed for {}: {} new, {} existing, {} errors",
                gameType, newDraws, existingDraws, errors.size());

        return new SyncResult(gameType, scraped.size(), newDraws, existingDraws, errors);
    }

    @Override
    @Transactional
    public List<SyncResult> syncAllGames() {
        log.info("Syncing all games");

        return List.of(
            syncDraws(GameType.MELATE),
            syncDraws(GameType.REVANCHA),
            syncDraws(GameType.REVANCHITA)
        );
    }
}

