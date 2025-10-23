package org.example.searchengine.dto.search;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
@Getter
public class SearchResponse {
    private final boolean result;
    private final Integer count;
    private final SearchData[] data;

    public static SearchResponse searchSuccess(List<SearchData> searchDataList, int count) {
        return new SearchResponse(true, count, searchDataList.toArray(SearchData[]::new));
    }
}