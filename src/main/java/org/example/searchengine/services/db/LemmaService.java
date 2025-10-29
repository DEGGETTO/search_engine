package org.example.searchengine.services.db;

import org.example.searchengine.model.Lemma;

import java.util.List;
import java.util.Optional;


public interface LemmaService {
    Lemma create(String url, String lemma);

    Optional<Lemma> findByUrlAndLemma(String url, String lemma);

    List<Lemma> findByLemma(String lemma);

    Lemma createOrIncreaseFrequency(String url, String lemma);

    void deleteOrDecreaseFrequency(String url, String lemma);
    int countByUrl(String url);
}
