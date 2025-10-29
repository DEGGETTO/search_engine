package org.example.searchengine.controllers;

import lombok.RequiredArgsConstructor;
import org.example.searchengine.dto.ApiControllerResponse;
import org.example.searchengine.dto.search.SearchResponse;
import org.example.searchengine.dto.statistics.StatisticsResponse;
import org.example.searchengine.exceptions.search.EmptyQueryException;
import org.example.searchengine.services.indexing.IndexingService;
import org.example.searchengine.services.search.SearchService;
import org.example.searchengine.services.statistics.StatisticsService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final StatisticsService statisticsService;
    private final IndexingService indexingService;
    private final SearchService searchService;

    public ApiController(StatisticsService statisticsService, IndexingService indexingService, @Qualifier("DBModeSearchService") SearchService searchService) {
        this.statisticsService = statisticsService;
        this.indexingService = indexingService;
        this.searchService = searchService;
    }

    @GetMapping("/statistics")
    public StatisticsResponse statistics() {
        return statisticsService.getStatistics();
    }

    @GetMapping("/startIndexing")
    public ApiControllerResponse startIndexing() {
        indexingService.startIndexing();
        return ApiControllerResponse.success();
    }

    @GetMapping("/stopIndexing")
    public ApiControllerResponse stopIndexing() {
        indexingService.stopIndexing();
        return ApiControllerResponse.success();
    }

    @PostMapping("/indexPage")
    public ApiControllerResponse indexPage(@RequestParam(name = "url") String link) {
        indexingService.indexPage(link);
        return ApiControllerResponse.success();
    }

    @GetMapping("/search")
    public SearchResponse search(
            @RequestParam String query,
            @RequestParam(name = "site", defaultValue = "all") String url,
            @RequestParam(required = false, defaultValue = "0") int offset,
            @RequestParam(required = false, defaultValue = "20") int limit
    ) {
        if (query.isEmpty()) {
            throw new EmptyQueryException();
        }
        return searchService.search(query, url, offset, limit);
    }
}
