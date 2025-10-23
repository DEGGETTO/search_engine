package org.example.searchengine.exceptions.page_exceptions;

public class ScanSinglePageException extends RuntimeException {
    public ScanSinglePageException() {
        super("Scanning of single page is not available while indexing service is running. Stop indexing to get permission for execution.");
    }
}
