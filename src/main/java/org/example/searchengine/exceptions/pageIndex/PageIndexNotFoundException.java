package org.example.searchengine.exceptions.pageIndex;

import org.example.searchengine.model.Lemma;
import org.example.searchengine.model.Page;

public class PageIndexNotFoundException extends RuntimeException {
    public PageIndexNotFoundException(Page page, Lemma lemma) {
        super("'page_index' table has no such a record.; lemma_id = %s, page_id = %s".formatted(page.getId(), lemma.getId()));
    }
}
