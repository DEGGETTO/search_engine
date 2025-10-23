package org.example.searchengine.services.statistics_service.impl;

import lombok.RequiredArgsConstructor;
import org.example.searchengine.config.IndexedSite;
import org.example.searchengine.config.IndexedSitesList;
import org.example.searchengine.dto.statistics.DetailedStatisticsItem;
import org.example.searchengine.dto.statistics.StatisticsData;
import org.example.searchengine.dto.statistics.StatisticsResponse;
import org.example.searchengine.dto.statistics.TotalStatistics;
import org.example.searchengine.services.db_service.LemmaService;
import org.example.searchengine.services.db_service.PageService;
import org.example.searchengine.services.db_service.SiteService;
import org.example.searchengine.services.indexing_service.IndexingService;
import org.example.searchengine.services.statistics_service.StatisticsService;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {
    private final IndexedSitesList sites;
    private final IndexingService indexingService;
    private final SiteService siteService;
    private final PageService pageService;
    private final LemmaService lemmaService;

    @Override
    public StatisticsResponse getStatistics() {
        TotalStatistics total = new TotalStatistics();
        total.setSites(sites.getIndexedSites().size());
        total.setIndexing(indexingService.isRunning());

        List<DetailedStatisticsItem> detailed = new ArrayList<>();
        List<IndexedSite> sitesList = sites.getIndexedSites();
        for (IndexedSite indexedSite : sitesList) {
            DetailedStatisticsItem item = new DetailedStatisticsItem();
            item.setName(indexedSite.getName());
            item.setUrl(indexedSite.getUrl());
            int pages = pageService.countByUrl(indexedSite.getUrl());
            int lemmas = lemmaService.countByUrl(indexedSite.getUrl());
            item.setPages(pages);
            item.setLemmas(lemmas);
            Optional<org.example.searchengine.model.Site> optionalSite = siteService.findByUrl(indexedSite.getUrl());
            if (optionalSite.isPresent()) {
                item.setStatus(optionalSite.get().getStatus().name());
                item.setError(optionalSite.get().getLastError());
                item.setStatusTime(optionalSite.get().getStatusTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
            } else {
                item.setError("Indexed site not found in database.; %s".formatted(indexedSite.getUrl()));
            }
            total.setPages(total.getPages() + pages);
            total.setLemmas(total.getLemmas() + lemmas);
            detailed.add(item);
        }

        StatisticsResponse response = new StatisticsResponse();
        StatisticsData data = new StatisticsData();
        data.setTotal(total);
        data.setDetailed(detailed);
        response.setStatistics(data);
        response.setResult(true);
        return response;
    }
}
