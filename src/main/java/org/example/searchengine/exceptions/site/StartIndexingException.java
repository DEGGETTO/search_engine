package org.example.searchengine.exceptions.site;

public class StartIndexingException extends RuntimeException {
    public StartIndexingException() {
        super("Indexing service is already running.");
    }
}
