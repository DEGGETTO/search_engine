package org.example.searchengine.exceptions.page_exceptions;

public class PageNotFoundException extends RuntimeException {
    public PageNotFoundException(String siteUrl, String path) {
        super("'Page' table has no such a record.; site_url = %s, path = %s".formatted(siteUrl, path));
    }
}
