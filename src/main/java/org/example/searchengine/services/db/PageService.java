package org.example.searchengine.services.db;

import org.example.searchengine.model.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PageService {

    Page create(String url, String path);

    void update(String url, String path, int code, String content);

    Optional<Page> findByUrlAndPath(String url, String path);

    List<Page> findAllRelevantPagesByQueryList(List<String> queryList, Pageable pageable);

    List<Page> findAllRelevantPagesByUrlAndQueryList(String url, List<String> queryList, Pageable pageable);

    int countAllRelevantPagesByQueryList(List<String> queryList);

    int countAllRelevantPagesByUrlAndQueryList(String url, List<String> queryList);

    void deleteByUrlAndPath(String url, String path);

    int countByUrl(String url);
}
