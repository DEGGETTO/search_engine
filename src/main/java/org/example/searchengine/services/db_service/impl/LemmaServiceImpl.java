package org.example.searchengine.services.db_service.impl;

import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.searchengine.exceptions.lemma_exceptions.LemmaNotFoundException;
import org.example.searchengine.exceptions.site_exceptions.SiteNotFoundException;
import org.example.searchengine.model.Lemma;
import org.example.searchengine.model.Site;
import org.example.searchengine.repositories.LemmaRepository;
import org.example.searchengine.services.db_service.LemmaService;
import org.example.searchengine.services.db_service.SiteService;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LemmaServiceImpl implements LemmaService {
    private final LemmaRepository lemmaRepository;
    private final SiteService siteService;

    @Override
    @Transactional
    public Lemma create(String url, String lemma) {
        Lemma lemmaEntity = new Lemma();
        Site site = siteService.findByUrl(url).orElseThrow(() -> new SiteNotFoundException(url));
        lemmaEntity.setSite(site);
        lemmaEntity.setLemma(lemma);
        lemmaEntity.setFrequency(1);
        return lemmaRepository.save(lemmaEntity);
    }

    @Override
    public Optional<Lemma> findByUrlAndLemma(String url, String lemma) {
        return lemmaRepository.findBySite_UrlAndLemma(url, lemma);
    }

    @Override
    @Transactional
    @Lock(LockModeType.OPTIMISTIC)
    public Lemma createOrIncreaseFrequency(String url, String lemma) {
        Optional<Lemma> optionalLemma = lemmaRepository.findBySite_UrlAndLemma(url, lemma);
        if (optionalLemma.isPresent()) {
            Lemma lemmaEntity = optionalLemma.get();
            lemmaEntity.setFrequency(lemmaEntity.getFrequency() + 1);
            return lemmaEntity;
        } else {
            return create(url, lemma);
        }
    }

    @Override
    @Transactional
    public void deleteOrDecreaseFrequency(String url, String lemma) {
        Lemma lemmaEntity = lemmaRepository.findBySite_UrlAndLemma(url, lemma)
                .orElseThrow(() -> new LemmaNotFoundException(lemma, url));
        if (lemmaEntity.getFrequency() == 1) {
            lemmaRepository.delete(lemmaEntity);
        } else {
            lemmaEntity.setFrequency(lemmaEntity.getFrequency() - 1);
        }
    }

    @Override
    public int countByUrl(String url) {
        return lemmaRepository.countBySite_Url(url);
    }

}
