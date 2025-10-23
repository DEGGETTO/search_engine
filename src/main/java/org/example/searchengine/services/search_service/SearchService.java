package org.example.searchengine.services.search_service;

import org.example.searchengine.dto.search.SearchResponse;

public interface SearchService {
    SearchResponse search(String query, String url, int offset, int limit);
}
