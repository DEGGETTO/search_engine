package org.example.searchengine.exceptions.search;

public class EmptyQueryException extends IllegalArgumentException {
    public EmptyQueryException() {
        super("Query is empty.");
    }
}
