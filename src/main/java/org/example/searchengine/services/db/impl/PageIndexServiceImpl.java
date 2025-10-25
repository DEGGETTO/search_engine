package org.example.searchengine.services.db.impl;

import lombok.RequiredArgsConstructor;
import org.example.searchengine.exceptions.lemma.LemmaNotFoundException;
import org.example.searchengine.exceptions.page.PageNotFoundException;
import org.example.searchengine.model.Lemma;
import org.example.searchengine.model.Page;
import org.example.searchengine.model.PageIndex;
import org.example.searchengine.repositories.PageIndexRepository;
import org.example.searchengine.services.db.LemmaService;
import org.example.searchengine.services.db.PageIndexService;
import org.example.searchengine.services.db.PageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class PageIndexServiceImpl implements PageIndexService {
    private final PageIndexRepository pageIndexRepository;
    private final PageService pageService;
    private final LemmaService lemmaService;

    @Override
    @Transactional
    public PageIndex create(String url, String path, String lemma, int number) {
        PageIndex pageIndex = new PageIndex();
        Page page = pageService.findByUrlAndPath(url, path).orElseThrow(() -> new PageNotFoundException(url, path));
        Lemma lemmaEntity = lemmaService.findByUrlAndLemma(url, lemma).orElseThrow(() -> new LemmaNotFoundException(url, lemma));
        pageIndex.setPage(page);
        pageIndex.setLemma(lemmaEntity);
        pageIndex.setNumber(number);
        return pageIndexRepository.save(pageIndex);
    }

    @Override
    public List<PageIndex> findAllByUrlAndPath(String url, String path) {
        return pageIndexRepository.findByPage_Site_UrlAndPage_Path(url, path);
    }

    @Override
    public List<PageIndex> findAllByUrlAndLemma(String url, String lemma) {
        return pageIndexRepository.findByPage_Site_UrlAndLemma_Lemma(url, lemma);
    }

    @Override
    public Optional<PageIndex> findByPageAndLemma(Page page, Lemma lemma) {
        return pageIndexRepository.findByPageAndLemma(page, lemma);
    }
}
