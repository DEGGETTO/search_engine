package org.example.searchengine.exceptions.site_exceptions;

public class NotIndexedSiteException extends IllegalArgumentException {
    public NotIndexedSiteException(String siteUrl) {
        super("Site not contains in indexing list; %s".formatted(siteUrl));
    }
}
