package org.example.searchengine.services.db_service;

import org.example.searchengine.model.Site;

import java.util.Optional;

public interface SiteService {

    Site create(String url, String name);

    void deleteAll();

    Optional<Site> findByUrl(String url);

    void update(String url, Site.Status status, String errorMessage);
}
