package org.example.searchengine.controllers;

import lombok.RequiredArgsConstructor;
import org.example.searchengine.dto.ApiControllerResponse;
import org.example.searchengine.dto.search.SearchResponse;
import org.example.searchengine.dto.statistics.StatisticsResponse;
import org.example.searchengine.exceptions.search_exception.EmptyQueryException;
import org.example.searchengine.services.indexing_service.IndexingService;
import org.example.searchengine.services.search_service.SearchService;
import org.example.searchengine.services.statistics_service.StatisticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {
    private final StatisticsService statisticsService;
    private final IndexingService indexingService;
    private final SearchService searchService;

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsResponse> statistics() {
        return ResponseEntity.ok(statisticsService.getStatistics());
    }

    @GetMapping("/startIndexing")
    public ResponseEntity<ApiControllerResponse> startIndexing() {
        indexingService.startIndexing();
        return ResponseEntity.ok(ApiControllerResponse.success());
    }

    @GetMapping("/stopIndexing")
    public ResponseEntity<ApiControllerResponse> stopIndexing() {
        indexingService.stopIndexing();
        return ResponseEntity.ok(ApiControllerResponse.success());
    }

    @PostMapping("/indexPage")
    public ResponseEntity<ApiControllerResponse> indexPage(@RequestParam(name = "url") String link) {
        indexingService.indexPage(link);
        return ResponseEntity.ok(ApiControllerResponse.success());
    }

    @GetMapping("/search")
    public ResponseEntity<SearchResponse> search(
            @RequestParam String query,
            @RequestParam(name = "site", defaultValue = "all") String url,
            @RequestParam(required = false, defaultValue = "0") int offset,
            @RequestParam(required = false, defaultValue = "20") int limit
    ) {
        if (query.isEmpty()) {
            throw new EmptyQueryException();
        }
        SearchResponse searchResponse = searchService.search(query, url, offset, limit);
        return ResponseEntity.ok(searchResponse);
    }
}
