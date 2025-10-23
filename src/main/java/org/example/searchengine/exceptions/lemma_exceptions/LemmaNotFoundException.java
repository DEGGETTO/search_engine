package org.example.searchengine.exceptions.lemma_exceptions;

public class LemmaNotFoundException extends RuntimeException {
    public LemmaNotFoundException(String siteUrl, String lemma) {
        super("The lemma not found on this site.; site_url = %s, lemma = %s".formatted(siteUrl, lemma));
    }
}
