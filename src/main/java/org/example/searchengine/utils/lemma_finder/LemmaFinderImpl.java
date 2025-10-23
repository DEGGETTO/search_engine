package org.example.searchengine.utils.lemma_finder;

import lombok.Getter;
import org.apache.lucene.morphology.LuceneMorphology;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LemmaFinderImpl implements LemmaFinder {
    private final LuceneMorphology luceneMorphology;
    private final String[] excludedParticles;
    @Getter
    private final String charsBelongToMorphology;

    public LemmaFinderImpl(LuceneMorphology luceneMorphology, String[] excludedParticles, String charsBelongToMorphology) {
        this.luceneMorphology = luceneMorphology;
        this.excludedParticles = excludedParticles;
        this.charsBelongToMorphology = charsBelongToMorphology;
    }

    @Override
    public Map<String, Integer> collectLemmas(String text) {
        return getWordsList(text).stream()
                .filter(s -> luceneMorphology.checkString(s))
                .filter(s -> luceneMorphology.getMorphInfo(s).stream().noneMatch(this::belongToParticle))
                .map(s -> luceneMorphology.getNormalForms(s).get(0))
                .collect(Collectors.groupingBy(
                        s -> s,
                        Collectors.summingInt(value -> 1)));
    }

    private List<String> getWordsList(String text) {
        String[] words = text
                .toLowerCase()
                .replaceAll("[^" + charsBelongToMorphology + "]", " ")
                .trim()
                .split("\\s+");

        return Arrays.stream(words)
                .filter(s -> !s.isBlank())
                .toList();
    }

    private boolean belongToParticle(String morphInfo) {
        for (String particle : excludedParticles) {
            if (morphInfo.contains(particle)) {
                return true;
            }
        }
        return false;
    }

}


