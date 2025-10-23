package org.example.searchengine.exceptions.search_exception;

public class EmptyQueryException extends IllegalArgumentException {
    public EmptyQueryException() {
        super("Query is empty.");
    }
}
