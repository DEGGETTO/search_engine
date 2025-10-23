package org.example.searchengine.services.db_service;

import org.example.searchengine.model.Page;

import java.util.Optional;

public interface PageService {

    Page create(String url, String path);

    void update(String url, String path, int code, String content);

    Optional<Page> findByUrlAndPath(String url, String path);

    void deleteByUrlAndPath(String url, String path);

    int countByUrl(String url);
}
