package org.example.searchengine.utils.lemma_finder;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class LemmaFinderService {
    private final List<LemmaFinder> lemmaFinderList;

    public Map<String, Integer> getLemmas(String text) {
        Map<String, Integer> allLemmas = new HashMap<>();
        for (LemmaFinder lemmaFinder : lemmaFinderList) {
            allLemmas.putAll(lemmaFinder.collectLemmas(text));
        }
        return allLemmas;
    }

    public boolean belongToAnyMorphology(Character character) {
        for (LemmaFinder lemmaFinder : lemmaFinderList) {
            if (character.toString().matches("[" + lemmaFinder.getCharsBelongToMorphology() + "]")) {
                return true;
            }
        }
        return false;
    }

}
