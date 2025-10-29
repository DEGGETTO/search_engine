package org.example.searchengine.services.search;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.searchengine.config.IndexedSite;
import org.example.searchengine.config.IndexedSitesList;
import org.example.searchengine.dto.search.DetailedWord;
import org.example.searchengine.dto.search.SearchData;
import org.example.searchengine.dto.search.SearchResponse;
import org.example.searchengine.model.Lemma;
import org.example.searchengine.model.Page;
import org.example.searchengine.model.PageIndex;
import org.example.searchengine.services.db.LemmaService;
import org.example.searchengine.services.db.PageIndexService;
import org.example.searchengine.services.db.PageService;
import org.example.searchengine.utils.lemmaFinder.LemmaFinderService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Slf4j
public class DBModeSearchService implements SearchService {
    private final LemmaFinderService lemmaFinderService;
    private final IndexedSitesList indexedSitesList;
    private final LemmaService lemmaService;
    private final PageIndexService pageIndexService;
    private final PageService pageService;

    @Override
    public SearchResponse search(String query, String url, int offset, int limit) {
        List<String> queryLemmas = lemmaFinderService.getLemmas(query).keySet().stream().toList();
        List<SearchData> searchDataList = new ArrayList<>();
        int relevantPagesCount = 0;
        for (IndexedSite indexedSite : indexedSitesList.getIndexedSites()) {
            if (url.equals("all") || indexedSite.getUrl().equals(url)) {
                List<Lemma> queryLemmaEntities = queryLemmas.stream()
                        .map(lemma -> lemmaService.findByUrlAndLemma(indexedSite.getUrl(), lemma))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .sorted(Comparator.comparing(Lemma::getFrequency))
                        .toList();
                if (queryLemmaEntities.isEmpty()) {
                    continue;
                }
                List<Page> relevantPages = getRelevantPages(indexedSite.getUrl(), queryLemmaEntities);
                relevantPagesCount += relevantPages.size();

                searchDataList.addAll(getSearchDataList(relevantPages, queryLemmaEntities));
            }
        }
        float maxRelevance = searchDataList.stream()
                .map(SearchData::getRelevance)
                .max(Float::compareTo)
                .orElse(1F);
        for (SearchData searchData : searchDataList) {
            searchData.setRelevance(searchData.getRelevance() / maxRelevance);
        }
        searchDataList = searchDataList.stream()
                .sorted(Comparator.comparing(SearchData::getRelevance).reversed())
                .skip(offset)
                .limit(limit)
                .toList();

        return SearchResponse.searchSuccess(searchDataList, relevantPagesCount);
    }


    public List<Page> getRelevantPages(String url, List<Lemma> queryLemmaEntities) {
        List<Page> reducingPages = pageIndexService.findAllByUrlAndLemma(url, queryLemmaEntities.get(0).getLemma()).stream()
                .map(PageIndex::getPage)
                .toList();

        for (Lemma queryLemmaEntity : queryLemmaEntities) {
            reducingPages = reducingPages.stream()
                    .filter(page -> pageIndexService.findByPageAndLemma(page, queryLemmaEntity).isPresent())
                    .toList();
        }

        return reducingPages;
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

    public String getSnippet(String text, List<Lemma> queryLemmaEntities) {
        int snippetLength = 100;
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
