package org.example.searchengine.services.indexing.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.searchengine.config.IndexedSite;
import org.example.searchengine.config.IndexedSitesList;
import org.example.searchengine.exceptions.page.ScanSinglePageException;
import org.example.searchengine.exceptions.site.StartIndexingException;
import org.example.searchengine.exceptions.site.StopIndexingException;
import org.example.searchengine.services.db.SiteService;
import org.example.searchengine.services.indexing.IndexingService;
import org.example.searchengine.services.indexing.siteScanner.SiteScanner;
import org.example.searchengine.utils.URIRegex;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;

@Slf4j
@Service
@RequiredArgsConstructor
public class IndexingServiceImpl implements IndexingService {
    private final IndexedSitesList indexedSitesList;
    private final SiteService siteService;
    private final ObjectProvider<SiteScanner> siteScannerObjectProvider;
    private List<SiteScanner> siteScannerList;
    private boolean isRunning;


    @Override
    public void startIndexing() throws RuntimeException {
        if (!isRunning) {
            ForkJoinPool.commonPool().submit(() -> {
                try {
                    log.info("siteService.deleteAll() is started.;");
                    siteService.deleteAll();
                    log.info("siteService.deleteAll() is executed.;");
                    isRunning = true;

                    long start = System.currentTimeMillis();
                    siteScannerList = indexedSitesList.getIndexedSites().stream()
                            .map(indexedSite -> siteScannerObjectProvider.getObject(indexedSite.getUrl(), indexedSite.getName()))
                            .toList();

                    siteScannerList.stream()
                            .map(siteScanner -> ForkJoinPool.commonPool().submit(siteScanner::scanSite))
                            .toList()
                            .forEach(ForkJoinTask::join);

                    log.info("Execution time: %s".formatted(System.currentTimeMillis() - start));
                } catch (RuntimeException e) {
                    log.error(e.getMessage());
                } finally {
                    isRunning = false;
                    log.info("Indexing is finished.");
                }
            });
        } else {
            throw new StartIndexingException();
        }
    }

    @Override
    public void stopIndexing() throws RuntimeException {
        if (isRunning) {
            siteScannerList.forEach(SiteScanner::stopScanning);
        } else {
            throw new StopIndexingException();
        }
    }

    @Override
    public void indexPage(String link) {
        if (!isRunning) {
            URI uri = URI.create(URIRegex.fixURIFormat(link));
            String url = uri.getScheme() + "://" + uri.getHost();
            String path = uri.getPath();
            IndexedSite indexedSite = indexedSitesList.getIndexedSite(url);
            SiteScanner siteScanner = siteScannerObjectProvider.getObject(indexedSite.getUrl(), indexedSite.getName());
            ForkJoinPool.commonPool().submit(() -> siteScanner.scanSinglePage(path));
        } else {
            throw new ScanSinglePageException();
        }
    }

    @Override
    public boolean isRunning() {
        return isRunning;
    }
}
