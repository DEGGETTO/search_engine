package org.example.searchengine.exceptions.page_exceptions;

public class PageScrapperException extends RuntimeException {
    public PageScrapperException(String link) {
        super("Failed retrieving page by link.; %s".formatted(link));
    }
}
