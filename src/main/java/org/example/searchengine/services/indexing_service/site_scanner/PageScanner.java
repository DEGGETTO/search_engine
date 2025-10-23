package org.example.searchengine.services.indexing_service.site_scanner;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.example.searchengine.model.PageIndex;
import org.example.searchengine.services.db_service.LemmaService;
import org.example.searchengine.services.db_service.PageIndexService;
import org.example.searchengine.services.db_service.PageService;
import org.example.searchengine.services.db_service.SiteService;
import org.example.searchengine.utils.lemma_finder.LemmaFinderService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@Scope(BeanDefinition.SCOPE_PROTOTYPE)
public class PageScanner {
    @Autowired
    private ObjectProvider<WebPageScrapper> webPageScrapperObjectProvider;
    @Autowired
    private PageService pageService;
    @Autowired
    private LemmaService lemmaService;
    @Autowired
    private PageIndexService pageIndexService;
    @Autowired
    private LemmaFinderService lemmaFinderService;
    private final String url;
    private final String path;
    @Getter
    private WebPageScrapper webPageScrapper;

    public PageScanner(String url, String path) {
        this.url = url;
        this.path = path;
    }

    public void scanPage() {
        log.info("Page scanner started.; link = %s".formatted(url + path));
        updatePageRecord();

        if (webPageScrapper.getStatusCode() < 400) {
            Map<String, Integer> lemmas = lemmaFinderService.getLemmas(webPageScrapper.getHtmlDocument().text());
            createOrIncreaseFrequencyForAllLemmaRecords(lemmas);
            createAllPageIndexRecords(lemmas);
        }
        log.info("Page scanner finished.; link = %s".formatted(url + path));
    }

    @Transactional
    public void deletePage() {
        log.info("Page deletion is started.; link = %s".formatted(url + path));
        boolean isPresent = pageService.findByUrlAndPath(url, path).isPresent();
        if (isPresent) {
            deleteOrDecreaseFrequencyForAllLemmaRecords();
            log.info("all lemmas deleted");
            pageService.deleteByUrlAndPath(url, path);
        }
        log.info("Page deletion is finished.; link = %s".formatted(url + path));
    }

    public void reserveAndScrapePage() {
        pageService.create(url, path);
        webPageScrapper = webPageScrapperObjectProvider.getObject(url, path);
    }

    private void updatePageRecord() {
        pageService.update(
                url,
                path,
                webPageScrapper.getStatusCode(),
                webPageScrapper.getHtmlDocument().toString());
    }

    private void createOrIncreaseFrequencyForAllLemmaRecords(Map<String, Integer> lemmas) {
        lemmas.keySet().forEach(lemma -> {
            while (true) {
                try {
                    lemmaService.createOrIncreaseFrequency(url, lemma);
                    break;
                } catch (DataIntegrityViolationException | OptimisticLockingFailureException e) {
                    log.error(e.getMessage());
                }
            }
        });
    }

    private void deleteOrDecreaseFrequencyForAllLemmaRecords() {
        List<PageIndex> pageIndices = pageIndexService.findAllByUrlAndPath(url, path);
        pageIndices.forEach(pageIndex -> lemmaService.deleteOrDecreaseFrequency(url, pageIndex.getLemma().getLemma()));
    }

    private void createAllPageIndexRecords(Map<String, Integer> lemmas) {
        lemmas.forEach((key, value) -> pageIndexService.create(url, path, key, value));
    }

}
