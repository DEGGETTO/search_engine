package org.example.searchengine.services.db.impl;

import lombok.RequiredArgsConstructor;
import org.example.searchengine.exceptions.page.PageNotFoundException;
import org.example.searchengine.exceptions.site.SiteNotFoundException;
import org.example.searchengine.model.Page;
import org.example.searchengine.model.Site;
import org.example.searchengine.repositories.PageRepository;
import org.example.searchengine.services.db.PageService;
import org.example.searchengine.services.db.SiteService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PageServiceImpl implements PageService {
    private final PageRepository pageRepository;
    private final SiteService siteService;

    @Override
    public Optional<Page> findByUrlAndPath(String url, String path) {
        return pageRepository.findBySite_UrlAndPath(url, path);
    }

    @Override
    public List<Page> findAllRelevantPagesByQueryList(List<String> queryList, Pageable pageable) {
        String rarestLemma = queryList.get(0);
        StringBuilder stringBuilder = new StringBuilder();
        for (String s : queryList) {
            stringBuilder.append(s).append(",");
        }
        stringBuilder.deleteCharAt(stringBuilder.lastIndexOf(","));
        String query = stringBuilder.toString();
        return pageRepository.findAllRelevantPagesByQuery(query, rarestLemma, pageable);
    }

    @Override
    public List<Page> findAllRelevantPagesByUrlAndQueryList(String url, List<String> queryList, Pageable pageable) {
        String rarestLemma = queryList.get(0);
        StringBuilder stringBuilder = new StringBuilder();
        for (String s : queryList) {
            stringBuilder.append(s).append(",");
        }
        stringBuilder.deleteCharAt(stringBuilder.lastIndexOf(","));
        String query = stringBuilder.toString();
        return pageRepository.findAllRelevantPagesByUrlAndQuery(url, query, rarestLemma, pageable);
    }

    @Override
    public int countAllRelevantPagesByQueryList(List<String> queryList) {
        String rarestLemma = queryList.get(0);
        StringBuilder stringBuilder = new StringBuilder();
        for (String s : queryList) {
            stringBuilder.append(s).append(",");
        }
        stringBuilder.deleteCharAt(stringBuilder.lastIndexOf(","));
        String query = stringBuilder.toString();
        return pageRepository.countAllRelevantPagesByQuery(query, rarestLemma);
    }

    @Override
    public int countAllRelevantPagesByUrlAndQueryList(String url, List<String> queryList) {
        String rarestLemma = queryList.get(0);
        StringBuilder stringBuilder = new StringBuilder();
        for (String s : queryList) {
            stringBuilder.append(s).append(",");
        }
        stringBuilder.deleteCharAt(stringBuilder.lastIndexOf(","));
        String query = stringBuilder.toString();
        return pageRepository.countAllRelevantPagesByUrlAndQuery(url, query, rarestLemma);
    }

    @Override
    @Transactional
    public void deleteByUrlAndPath(String url, String path) {
        pageRepository.deleteBySite_UrlAndPath(url, path);
    }

    @Override
    public int countByUrl(String url) {
        return pageRepository.countBySite_Url(url);
    }

    @Override
    @Transactional
    public Page create(String url, String path) {
        Page page = new Page();
        Site site = siteService.findByUrl(url).orElseThrow(() -> new SiteNotFoundException(url));
        page.setSite(site);
        page.setPath(path);
        page.setCode(0);
        page.setContent("");
        return pageRepository.save(page);
    }

    @Override
    @Transactional
    public void update(String url, String path, int code, String content) {
        Page page = findByUrlAndPath(url, path).orElseThrow(() -> new PageNotFoundException(url, path));
        page.setCode(code);
        page.setContent(content);
        pageRepository.save(page);
    }
}
