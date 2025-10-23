package org.example.searchengine.services.db_service;


import org.example.searchengine.model.Lemma;
import org.example.searchengine.model.Page;
import org.example.searchengine.model.PageIndex;

import java.util.List;
import java.util.Optional;

public interface PageIndexService {
    PageIndex create(String url, String path, String lemma, int number);

    List<PageIndex> findAllByUrlAndPath(String url, String path);

    List<PageIndex> findAllByUrlAndLemma(String url, String lemma);

    Optional<PageIndex> findByPageAndLemma(Page page, Lemma lemma);
}
