package org.example.searchengine.repositories;

import org.example.searchengine.model.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PageRepository extends JpaRepository<Page, Integer> {
    Optional<Page> findBySite_UrlAndPath(String url, String path);

    void deleteBySite_UrlAndPath(String url, String path);

    int countBySite_Url(String url);
}
