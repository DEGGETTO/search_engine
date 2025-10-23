package org.example.searchengine.exceptions;

public class URIFormatException extends RuntimeException {
    public URIFormatException(String message, String link) {
        super("%s; %s;".formatted(message, link));
    }
}
