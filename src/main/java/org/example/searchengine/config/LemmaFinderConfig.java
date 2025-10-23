package org.example.searchengine.config;

import org.apache.lucene.morphology.english.EnglishLuceneMorphology;
import org.apache.lucene.morphology.russian.RussianLuceneMorphology;
import org.example.searchengine.utils.lemma_finder.LemmaFinder;
import org.example.searchengine.utils.lemma_finder.LemmaFinderImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class LemmaFinderConfig {
    @Bean
    public LemmaFinder russianLemmaFinder() throws IOException {
        String[] excludedParticles = {"МЕЖД", "ПРЕДЛ", "СОЮЗ", "ЧАСТ", "МС"};
        String charsBelongToMorphology = "А-Яа-яЁё";
        return new LemmaFinderImpl(new RussianLuceneMorphology(), excludedParticles, charsBelongToMorphology);
    }

    @Bean
    public LemmaFinder englishLemmaFinder() throws IOException {
        String[] excludedParticles = {"ARTICLE", "PREP", "CONJ", "PRON", "PART"};
        String charsBelongToMorphology = "A-Za-z";
        return new LemmaFinderImpl(new EnglishLuceneMorphology(), excludedParticles, charsBelongToMorphology);
    }
}
