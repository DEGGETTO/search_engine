package org.example.searchengine.utils.lemma_finder;

import java.util.Map;

public interface LemmaFinder {
    Map<String, Integer> collectLemmas(String text);

    String getCharsBelongToMorphology();
}
