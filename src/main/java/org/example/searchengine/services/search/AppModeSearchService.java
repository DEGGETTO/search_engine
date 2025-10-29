package org.example.searchengine.services.search;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.searchengine.config.IndexedSite;
import org.example.searchengine.config.IndexedSitesList;
import org.example.searchengine.dto.search.DetailedWord;
import org.example.searchengine.dto.search.SearchData;
import org.example.searchengine.dto.search.SearchResponse;
import org.example.searchengine.exceptions.pageIndex.PageIndexNotFoundException;
import org.example.searchengine.model.Lemma;
import org.example.searchengine.model.Page;
import org.example.searchengine.model.PageIndex;
import org.example.searchengine.services.db.LemmaService;
import org.example.searchengine.services.db.PageIndexService;
import org.example.searchengine.services.db.PageService;
import org.example.searchengine.utils.lemmaFinder.LemmaFinderService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppModeSearchService implements SearchService {
    private final LemmaFinderService lemmaFinderService;
    private final IndexedSitesList indexedSitesList;
    private final LemmaService lemmaService;
    private final PageIndexService pageIndexService;
    private final PageService pageService;

    @Override
    public SearchResponse search(String query, String url, int offset, int limit) {
        Set<String> queryLemmas = lemmaFinderService.getLemmas(query).keySet();
        List<SearchData> searchDataList = new ArrayList<>();
        int relevantPagesCount = 0;
        if (url.equals("all")) {
            List<Map.Entry<String, Integer>> queryLemmaEntries = queryLemmas.stream()
                    .collect(Collectors.toMap(s -> s,
                            s -> lemmaService.findByLemma(s).stream()
                                    .map(Lemma::getFrequency)
                                    .reduce(Integer::sum)
                                    .orElse(0))
                    ).entrySet().stream()
                    .sorted(Comparator.comparing(Map.Entry::getValue))
                    .toList();
            List<String> sortedQueryLemmas = queryLemmaEntries.stream()
                    .map(Map.Entry::getKey)
                    .toList();
            List<Page> allRelevantPagesByQueryList = pageService.findAllRelevantPagesByQueryList(sortedQueryLemmas, PageRequest.of(offset / limit, limit));
            relevantPagesCount = pageService.countAllRelevantPagesByQueryList(sortedQueryLemmas);
            searchDataList.addAll(getSearchDataListForAllSites(allRelevantPagesByQueryList, sortedQueryLemmas));
        } else {
            for (IndexedSite indexedSite : indexedSitesList.getIndexedSites()) {
                if (indexedSite.getUrl().equals(url)) {
                    List<Lemma> queryLemmaEntities = queryLemmas.stream()
                            .map(s -> lemmaService.findByUrlAndLemma(indexedSite.getUrl(), s))
                            .filter(Optional::isPresent)
                            .map(Optional::get)
                            .sorted(Comparator.comparing(Lemma::getFrequency))
                            .toList();
                    List<String> sortedQueryLemmas = queryLemmaEntities.stream()
                            .map(Lemma::getLemma)
                            .toList();
                    List<Page> allRelevantPagesByQueryList = pageService.findAllRelevantPagesByUrlAndQueryList(url, sortedQueryLemmas, PageRequest.of(offset, limit));
                    relevantPagesCount = pageService.countAllRelevantPagesByUrlAndQueryList(indexedSite.getUrl(), sortedQueryLemmas);
                    searchDataList.addAll(getSearchDataList(allRelevantPagesByQueryList, queryLemmaEntities));
                }
            }
        }
        return SearchResponse.searchSuccess(searchDataList, relevantPagesCount);
    }


    public List<SearchData> getSearchDataList(List<Page> pages, List<Lemma> queryLemmaEntities) {
        List<SearchData> searchDataList = new ArrayList<>();
        for (Page page : pages) {
            SearchData searchData = new SearchData();
            searchData.setSite(page.getSite().getUrl());
            searchData.setSiteName(page.getSite().getName());
            searchData.setUri(page.getPath());

            Document document = Jsoup.parse(page.getContent());
            searchData.setTitle(document.title());

            String text = document.text();
            searchData.setSnippet(getSnippet(text, queryLemmaEntities));

            int absRelevance = 0;
            for (Lemma queryLemmaEntity : queryLemmaEntities) {
                Supplier<PageIndex> supplier = () -> {
                    PageIndex pageIndex = new PageIndex();
                    pageIndex.setNumber(0);
                    return pageIndex;
                };
                PageIndex pageIndex = pageIndexService.findByPageAndLemma(page, queryLemmaEntity).orElse(supplier.get());
                absRelevance += pageIndex.getNumber();
            }
            searchData.setRelevance(absRelevance);

            searchDataList.add(searchData);
        }

        return searchDataList;
    }

    public List<SearchData> getSearchDataListForAllSites(List<Page> pages, List<String> sortedQueryLemmas) {
        List<SearchData> searchDataList = new ArrayList<>();
        for (Page page : pages) {
            SearchData searchData = new SearchData();
            searchData.setSite(page.getSite().getUrl());
            searchData.setSiteName(page.getSite().getName());
            searchData.setUri(page.getPath());

            Document document = Jsoup.parse(page.getContent());
            searchData.setTitle(document.title());

            String text = document.text();
            List<Lemma> queryLemmaEntities = sortedQueryLemmas.stream()
                    .map(lemma -> lemmaService.findByUrlAndLemma(page.getSite().getUrl(), lemma))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();
            searchData.setSnippet(getSnippet(text, queryLemmaEntities));

            int absRelevance = 0;
            for (Lemma queryLemmaEntity : queryLemmaEntities) {
                PageIndex pageIndex = pageIndexService.findByPageAndLemma(page, queryLemmaEntity).orElseThrow(() -> new PageIndexNotFoundException(page, queryLemmaEntity));
                absRelevance += pageIndex.getNumber();
            }
            searchData.setRelevance(absRelevance);

            searchDataList.add(searchData);
        }

        return searchDataList;
    }

    public String getSnippet(String text, List<Lemma> queryLemmaEntities) {
        int snippetLength = 150;
        List<DetailedWord> detailedWordsList = getDetailedWordsList(text);
        String rarestLemma = queryLemmaEntities.get(0).getLemma();
        String snippet = "";

        for (DetailedWord detailedWord : detailedWordsList) {
            if (detailedWord.getNormalForm().equals(rarestLemma)) {
                int startSnippetIndex = detailedWord.getStartIndex() - snippetLength / 2;
                int endSnippetIndex = detailedWord.getEndIndex() + snippetLength / 2;
                String substring = text.substring(
                        startSnippetIndex < 0 ? 0 : startSnippetIndex,
                        endSnippetIndex > text.length() ? text.length() : endSnippetIndex
                );
                String[] split = substring.split("\\s+");

                for (int i = 1; i < split.length - 1; i++) {
                    snippet = snippet.concat(split[i]).concat(" ");
                }
                break;
            }
        }

        List<DetailedWord> detailedWordsListFromSnippet = getDetailedWordsList(snippet);
        for (DetailedWord detailedWord : detailedWordsListFromSnippet) {
            for (Lemma queryLemmaEntity : queryLemmaEntities) {
                if (detailedWord.getNormalForm().equals(queryLemmaEntity.getLemma())) {
                    StringBuilder stringBuilder = new StringBuilder(snippet);
                    stringBuilder.insert(stringBuilder.indexOf(detailedWord.getWord()), "<b>");
                    stringBuilder.insert(stringBuilder.indexOf(detailedWord.getWord()) + detailedWord.getWord().length(), "</b>");
                    snippet = stringBuilder.toString();
                }
            }
        }

        return snippet;
    }

    public List<DetailedWord> getDetailedWordsList(String text) {
        List<Character> characters = new ArrayList<>();
        for (char c : text.toCharArray()) {
            characters.add(Character.valueOf(c));
        }

        StringBuilder sb = new StringBuilder();
        List<DetailedWord> detailedWordsList = new ArrayList<>();

        DetailedWord detailedWord = null;
        for (int i = 0; i < characters.size(); i++) {
            if (lemmaFinderService.belongToAnyMorphology(characters.get(i))) {
                if (sb.isEmpty()) {
                    detailedWord = new DetailedWord();
                    detailedWord.setStartIndex(i);
                }
                sb.append(characters.get(i));
            } else {
                if (!sb.isEmpty()) {
                    String word = sb.toString();
                    List<String> lemmasList = lemmaFinderService.getLemmas(word).keySet().stream().toList();
                    if (!lemmasList.isEmpty()) {
                        detailedWord.setWord(word);
                        detailedWord.setNormalForm(lemmasList.get(0));
                        detailedWord.setEndIndex(i - 1);
                        detailedWordsList.add(detailedWord);
                    }
                    sb.delete(0, sb.length());
                }
            }
        }
        return detailedWordsList;
    }


}
