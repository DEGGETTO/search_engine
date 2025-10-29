package org.example.searchengine.repositories;

import org.example.searchengine.model.Lemma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LemmaRepository extends JpaRepository<Lemma, Integer> {

    Optional<Lemma> findBySite_UrlAndLemma(String url, String lemma);

    List<Lemma> findByLemma(String lemma);

    int countBySite_Url(String url);
}
