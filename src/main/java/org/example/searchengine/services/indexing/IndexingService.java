package org.example.searchengine.services.indexing;

public interface IndexingService {
    void startIndexing();

    void stopIndexing();

    void indexPage(String link);

    boolean isRunning();
}
