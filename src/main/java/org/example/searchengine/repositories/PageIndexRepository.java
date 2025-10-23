package org.example.searchengine.repositories;

import org.example.searchengine.model.Lemma;
import org.example.searchengine.model.Page;
import org.example.searchengine.model.PageIndex;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PageIndexRepository extends JpaRepository<PageIndex, Integer> {

    @EntityGraph(attributePaths = {"lemma"})
    List<PageIndex> findByPage_Site_UrlAndPage_Path(String url, String path);

    @EntityGraph(attributePaths = {"page", "lemma"})
    List<PageIndex> findByPage_Site_UrlAndLemma_Lemma(String url, String lemma);

    @EntityGraph(attributePaths = {"page", "lemma"})
    Optional<PageIndex> findByPageAndLemma(Page page, Lemma lemma);
}
