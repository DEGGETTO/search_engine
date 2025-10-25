package org.example.searchengine.exceptions.site;

public class StopIndexingException extends RuntimeException {
    public StopIndexingException() {
        super("Indexing service is not running");
    }
}
