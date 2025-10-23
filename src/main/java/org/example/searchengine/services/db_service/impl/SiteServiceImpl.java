package org.example.searchengine.services.db_service.impl;

import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.example.searchengine.exceptions.site_exceptions.SiteNotFoundException;
import org.example.searchengine.model.Site;
import org.example.searchengine.repositories.SiteRepository;
import org.example.searchengine.services.db_service.SiteService;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SiteServiceImpl implements SiteService {
    private final SiteRepository siteRepository;

    @Override
    public Optional<Site> findByUrl(String url) {
        return siteRepository.findByUrl(url);
    }

    @Override
    public Site create(String url, String name) {
        Site site = new Site();
        site.setUrl(url);
        site.setName(name);
        site.setStatus(Site.Status.INDEXING);
        site.setStatusTime(LocalDateTime.now());
        return siteRepository.save(site);
    }

    @Override
    @Transactional
    @Lock(LockModeType.OPTIMISTIC)
    public void update(String url, Site.Status status, String errorMessage) {
        Site site = findByUrl(url).orElseThrow(() -> new SiteNotFoundException(url));
        site.setStatus(status);
        site.setStatusTime(LocalDateTime.now());
        if (errorMessage != null) {
            site.setLastError(errorMessage);
        }
        siteRepository.save(site);
    }

    @Override
    public void deleteAll() {
        siteRepository.deleteAll();
    }
}
