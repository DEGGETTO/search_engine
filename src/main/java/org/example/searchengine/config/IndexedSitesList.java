package org.example.searchengine.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.example.searchengine.exceptions.site_exceptions.EmptyIndexedSitesListException;
import org.example.searchengine.exceptions.site_exceptions.NotIndexedSiteException;
import org.example.searchengine.utils.URIRegex;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "indexing-settings")
public class IndexedSitesList {
    private List<IndexedSite> indexedSites;

    @PostConstruct
    private void postConstruct() {
        List<IndexedSite> sites = new ArrayList<>();
        this.indexedSites.forEach(indexedSite -> {
            String fixed = URIRegex.fixURLFormat(indexedSite.getUrl());
            indexedSite.setUrl(fixed);
            sites.add(indexedSite);
        });
        setIndexedSites(sites.stream().toList());
        log.info("Sites for indexing:");
        if (this.indexedSites.isEmpty()) {
            throw new EmptyIndexedSitesListException();
        }
        this.indexedSites.forEach(indexedSite -> System.out.println(indexedSite.getUrl()));
    }

    public IndexedSite getIndexedSite(String url) {
        return indexedSites.stream()
                .filter(indexedSite -> indexedSite.getUrl().equals(url))
                .findFirst()
                .orElseThrow(() -> new NotIndexedSiteException(url));
    }
}
