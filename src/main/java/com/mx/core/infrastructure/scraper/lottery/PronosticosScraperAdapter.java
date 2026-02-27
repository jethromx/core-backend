package com.mx.core.infrastructure.scraper.lottery;

import com.mx.core.application.port.out.lottery.LotteryScraperPort;
import com.mx.core.domain.model.lottery.GameType;
import com.mx.core.domain.model.lottery.LotteryDraw;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class PronosticosScraperAdapter implements LotteryScraperPort {

    @Value("${lottery.scraper.base-url:https://www.pronosticos.gob.mx}")
    private String baseUrl;

    @Value("${lottery.scraper.timeout-ms:10000}")
    private int timeoutMs;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public List<LotteryDraw> scrapeDraws(GameType gameType) {
        log.info("Starting scraping for game type: {}", gameType);

        try {
            String url = buildUrl(gameType);
            Document doc = Jsoup.connect(url).timeout(timeoutMs).get();
            List<LotteryDraw> draws = parseDraws(doc, gameType, url);
            log.info("Successfully scraped {} draws for {}", draws.size(), gameType);
            return draws;
        } catch (javax.net.ssl.SSLException | java.net.UnknownHostException e) {
            // Errores de conexión/DNS/SSL - propagar como runtime exception
            log.error("Connection error scraping draws for {}: {}", gameType, e.getMessage());
            throw new LotteryScrapingException(
                "Error de conexión al intentar obtener sorteos de " + gameType + ": " + e.getMessage(),
                e
            );
        } catch (java.io.IOException e) {
            log.error("IO error scraping draws for {}: {}", gameType, e.getMessage());
            throw new LotteryScrapingException(
                "Error de red al obtener sorteos de " + gameType + ": " + e.getMessage(),
                e
            );
        } catch (Exception e) {
            log.error("Error scraping draws for {}: {}", gameType, e.getMessage(), e);
            throw new LotteryScrapingException(
                "Error inesperado al obtener sorteos de " + gameType + ": " + e.getMessage(),
                e
            );
        }
    }

    @Override
    public List<LotteryDraw> scrapeRecentDraws(GameType gameType, int limit) {
        return scrapeDraws(gameType).stream().limit(limit).collect(Collectors.toList());
    }

    private String buildUrl(GameType gameType) {
        return switch (gameType) {
            case MELATE -> baseUrl + "/resultados/melate";
            case REVANCHA -> baseUrl + "/resultados/revancha";
            case REVANCHITA -> baseUrl + "/resultados/revanchita";
        };
    }

    private List<LotteryDraw> parseDraws(Document doc, GameType gameType, String sourceUrl) {
        List<LotteryDraw> draws = new ArrayList<>();
        Elements drawElements = doc.select("table tbody tr, .resultado-sorteo");

        for (Element element : drawElements) {
            try {
                LotteryDraw draw = parseDrawElement(element, gameType, sourceUrl);
                if (draw != null && draw.isValid()) {
                    draws.add(draw);
                }
            } catch (Exception e) {
                log.warn("Error parsing draw element: {}", e.getMessage());
            }
        }
        return draws;
    }

    private LotteryDraw parseDrawElement(Element element, GameType gameType, String sourceUrl) {
        try {
            Integer drawNumber = parseNumber(element.select("td:nth-child(1)").text());
            LocalDate drawDate = parseDate(element.select("td:nth-child(2)").text());
            List<Integer> numbers = parseNumbersList(element.select("td:nth-child(3)").text());
            Integer additionalNumber = parseNumber(element.select("td:nth-child(4)").text());

            if (drawNumber == null || drawDate == null || numbers.isEmpty()) {
                return null;
            }

            return LotteryDraw.builder()
                    .gameType(gameType)
                    .drawNumber(drawNumber)
                    .drawDate(drawDate)
                    .numbers(numbers)
                    .additionalNumber(additionalNumber)
                    .source(sourceUrl)
                    .build();
        } catch (Exception e) {
            return null;
        }
    }

    private Integer parseNumber(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(text.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            if (text.matches("\\d{2}/\\d{2}/\\d{4}")) {
                return LocalDate.parse(text, DATE_FORMATTER);
            }
            return LocalDate.parse(text);
        } catch (Exception e) {
            return null;
        }
    }

    private List<Integer> parseNumbersList(String text) {
        if (text == null || text.trim().isEmpty()) return List.of();
        return Arrays.stream(text.split("[,\\s\\-|]+"))
                .map(s -> parseNumber(s))
                .filter(n -> n != null && n >= 1 && n <= 56)
                .collect(Collectors.toList());
    }
}

