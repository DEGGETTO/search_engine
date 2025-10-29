package org.example.searchengine.repositories;

import org.example.searchengine.model.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PageRepository extends JpaRepository<Page, Integer> {
    Optional<Page> findBySite_UrlAndPath(String url, String path);

    void deleteBySite_UrlAndPath(String url, String path);

    int countBySite_Url(String url);

    @Query(value = """
            with recursive reducing_pages (id, arr, n) as (
               select p.id, string_to_array(:query,','), 1
               from page_index pi
               join page p on pi.page_id = p.id
               join lemma l on pi.lemma_id = l.id
               where l.lemma = :rarestLemma
            
               union
            
               select rp.id, rp.arr, (rp.n + 1)
               from page_index pi
               join reducing_pages rp on pi.page_id = rp.id
               join lemma l on pi.lemma_id = l.id
               where l.lemma = rp.arr[rp.n]
            )
            select
               p.*,
               rp.n,
               (
                   select sum(pi."number")
                   from page_index pi
                   join lemma l on pi.lemma_id = l.id
                   where pi.page_id = p.id
                   and l.lemma = any(string_to_array(:query,','))
               ) relevance
            from reducing_pages rp
            join page p on rp.id = p.id
            where rp.n = (select max(rp.n) from reducing_pages rp)
            order by relevance desc;
            """, nativeQuery = true)
    List<Page> findAllRelevantPagesByQuery(String query, String rarestLemma, Pageable pageable);

    @Query(value = """
            with recursive reducing_pages (id, arr, n) as (
               select p.id, string_to_array(:query,','), 1
               from page_index pi
               join page p on pi.page_id = p.id
               join lemma l on pi.lemma_id = l.id
               where l.lemma = :rarestLemma
            
               union
            
               select rp.id, rp.arr, (rp.n + 1)
               from page_index pi
               join reducing_pages rp on pi.page_id = rp.id
               join lemma l on pi.lemma_id = l.id
               where l.lemma = rp.arr[rp.n]
            )
            select count(*)
            from reducing_pages rp
            where rp.n = (select max(rp.n) from reducing_pages rp);
            """, nativeQuery = true)
    int countAllRelevantPagesByQuery(String query, String rarestLemma);

    @Query(value = """
            with recursive reducing_pages (id, arr, n) as (
               select p.id, string_to_array(:query,','), 1
               from page_index pi
               join page p on pi.page_id = p.id
               join lemma l on pi.lemma_id = l.id
               join site s on p.site_id = s.id
               where s.url = :url and l.lemma = :rarestLemma
            
               union
            
               select rp.id, rp.arr, (rp.n + 1)
               from page_index pi
               join reducing_pages rp on pi.page_id = rp.id
               join lemma l on pi.lemma_id = l.id
               where l.lemma = rp.arr[rp.n]
            )
            select
               p.*,
               rp.n,
               (
               select sum(pi."number")
               from page_index pi
               join lemma l on pi.lemma_id = l.id
               where pi.page_id = p.id
               and l.lemma = any(string_to_array(:query,','))
               ) relevance
            from reducing_pages rp
            join page p on rp.id = p.id
            where rp.n = (select max(rp.n) from reducing_pages rp)
            order by relevance desc;
            """, nativeQuery = true)
    List<Page> findAllRelevantPagesByUrlAndQuery(String url, String query, String rarestLemma, Pageable pageable);

    @Query(value = """
            with recursive reducing_pages (id, arr, n) as (
               select p.id, string_to_array(:query,','), 1
               from page_index pi
               join page p on pi.page_id = p.id
               join lemma l on pi.lemma_id = l.id
               join site s on p.site_id = s.id
               where s.url = :url and l.lemma = :rarestLemma
            
               union
            
               select rp.id, rp.arr, (rp.n + 1)
               from page_index pi
               join reducing_pages rp on pi.page_id = rp.id
               join lemma l on pi.lemma_id = l.id
               where l.lemma = rp.arr[rp.n]
            )
            select count(*)
            from reducing_pages rp
            where rp.n = (select max(rp.n) from reducing_pages rp);
            """, nativeQuery = true)
    int countAllRelevantPagesByUrlAndQuery(String url, String query, String rarestLemma);
}
