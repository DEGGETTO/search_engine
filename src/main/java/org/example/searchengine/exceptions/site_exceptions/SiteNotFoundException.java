package org.example.searchengine.exceptions.site_exceptions;

public class SiteNotFoundException extends RuntimeException {
    public SiteNotFoundException(String siteUrl) {
        super("'Site' table has no record with this url.; url = %s".formatted(siteUrl));
    }
}
