package org.example.searchengine.utils.lemmaFinder;

import java.util.Map;

public interface LemmaFinder {
    Map<String, Integer> collectLemmas(String text);

    String getCharsBelongToMorphology();
}
