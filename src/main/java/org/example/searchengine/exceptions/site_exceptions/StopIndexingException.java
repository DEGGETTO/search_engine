package org.example.searchengine.exceptions.site_exceptions;

public class StopIndexingException extends RuntimeException {
    public StopIndexingException() {
        super("Indexing service is not running");
    }
}
