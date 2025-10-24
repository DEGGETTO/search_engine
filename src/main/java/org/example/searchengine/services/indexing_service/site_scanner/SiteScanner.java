package org.example.searchengine.services.indexing_service.site_scanner;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.example.searchengine.model.Site;
import org.example.searchengine.services.db_service.PageService;
import org.example.searchengine.services.db_service.SiteService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@Scope(BeanDefinition.SCOPE_PROTOTYPE)
public class SiteScanner {
    @Autowired
    private SiteService siteService;
    @Autowired
    private PageService pageService;
    @Autowired
    private ObjectProvider<PageScanner> pageScannerObjectProvider;
    @Value("${site-scanner-settings.maxDepth:1000}")
    private int maxDepth;
    @Value("#{new java.util.concurrent.Semaphore(${site-scanner-settings.maxConnectionsForSite: 1000}, true)}")
    private Semaphore semaphore;
    private final String url;
    private final String name;
    private final ForkJoinPool indexingPool = new ForkJoinPool();

    public SiteScanner(String url, String name) {
        this.url = url;
        this.name = name;
    }

    public void scanSite() {
        log.info("SiteScanner started.; url = %s".formatted(url));
        siteService.create(url, name);
        RecursivePageScanner recursivePageScanner = new RecursivePageScanner("/", 0);
        indexingPool.submit(recursivePageScanner);
        try {
            indexingPool.awaitQuiescence(Integer.MAX_VALUE, TimeUnit.DAYS);
            indexingPool.shutdown();
            indexingPool.awaitTermination(Integer.MAX_VALUE, TimeUnit.DAYS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (recursivePageScanner.getPageScanner().getWebPageScrapper().getStatusCode() < 400) {
            siteService.update(url, Site.Status.INDEXED, null);
        } else {
            siteService.update(url, Site.Status.FAILED, recursivePageScanner.getPageScanner().getWebPageScrapper().getStatusMessage());
        }
        log.info("SiteScanner finished.; url = %s".formatted(url));
    }

    public void scanSinglePage(String path) {
        boolean isEmpty = siteService.findByUrl(url).isEmpty();
        if (isEmpty) {
            siteService.create(url, name);
        }
        PageScanner pageScanner = pageScannerObjectProvider.getObject(url, path);
        pageScanner.deletePage();
        pageScanner.reserveAndScrapePage();
        pageScanner.scanPage();
    }

    public void stopScanning() {
        indexingPool.shutdownNow();
    }

    private class RecursivePageScanner extends RecursiveAction {
        @Getter
        private PageScanner pageScanner;
        private int currentDepth;

        public RecursivePageScanner(String path, int currentDepth) {
            this.currentDepth = currentDepth;
            this.pageScanner = pageScannerObjectProvider.getObject(url, path);
            try {
                semaphore.acquire();
                pageScanner.reserveAndScrapePage();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } finally {
                semaphore.release();
            }
        }

        @Override
        protected void compute() {
            try {
                pageScanner.scanPage();
                while (true) {
                    try {
                        if (pageScanner.getWebPageScrapper().getStatusCode() < 400) {
                            siteService.update(url, Site.Status.INDEXING, null);
                        } else {
                            siteService.update(url, Site.Status.INDEXING, pageScanner.getWebPageScrapper().getStatusMessage());
                        }
                        break;
                    } catch (OptimisticLockingFailureException e) {
                        log.error(e.getMessage());
                    }
                }

                if (currentDepth == maxDepth) {
                    return;
                }
                pageScanner.getWebPageScrapper().getChildPagePathSet().stream()
                        .filter(path -> !Thread.currentThread().isInterrupted())
                        .filter(path -> pageService.findByUrlAndPath(url, path).isEmpty())
                        .forEach(path -> indexingPool.submit(() -> new RecursivePageScanner(path, currentDepth + 1).compute()));
            } catch (RuntimeException e) {
                log.error(e.getMessage());
            }
        }
    }
}




