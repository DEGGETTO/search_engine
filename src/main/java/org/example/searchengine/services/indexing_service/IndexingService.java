package org.example.searchengine.services.indexing_service;

public interface IndexingService {
    void startIndexing();

    void stopIndexing();

    void indexPage(String link);

    boolean isRunning();
}
