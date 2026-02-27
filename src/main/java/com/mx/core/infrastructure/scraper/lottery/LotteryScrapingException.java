package com.mx.core.infrastructure.scraper.lottery;

/**
 * Excepción lanzada cuando hay errores durante el web scraping de sorteos.
 */
public class LotteryScrapingException extends RuntimeException {

    public LotteryScrapingException(String message) {
        super(message);
    }

    public LotteryScrapingException(String message, Throwable cause) {
        super(message, cause);
    }
}

