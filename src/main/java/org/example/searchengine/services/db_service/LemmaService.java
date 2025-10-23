package org.example.searchengine.services.db_service;

import org.example.searchengine.model.Lemma;

import java.util.Optional;


public interface LemmaService {
    Lemma create(String url, String lemma);

    Optional<Lemma> findByUrlAndLemma(String url, String lemma);


    Lemma createOrIncreaseFrequency(String url, String lemma);

    void deleteOrDecreaseFrequency(String url, String lemma);
    int countByUrl(String url);
}
