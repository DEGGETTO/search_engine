package org.example.searchengine.dto.search;


import lombok.Data;

@Data
public class DetailedWord {
    private String word;
    private String normalForm;
    private int startIndex;
    private int endIndex;
}
