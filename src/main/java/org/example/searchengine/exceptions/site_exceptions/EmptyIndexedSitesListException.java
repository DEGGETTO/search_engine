package org.example.searchengine.exceptions.site_exceptions;

public class EmptyIndexedSitesListException extends RuntimeException {
    public EmptyIndexedSitesListException() {
        super("List of indexed sites is empty. Add sites to the configuration file.");
    }
}
