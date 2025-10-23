package org.example.searchengine.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "page_index",
        uniqueConstraints = @UniqueConstraint(columnNames = {"page_id", "lemma_id"}))
//@NamedEntityGraph(name = "PageIndexEG-ALL", attributeNodes = {
//        @NamedAttributeNode(value = "page", subgraph = "page-site"),
//        @NamedAttributeNode(value = "lemma")
//},
//        subgraphs = @NamedSubgraph(name = "page-site", attributeNodes = @NamedAttributeNode("site")))
public class PageIndex {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne
    @JoinColumn(nullable = false, updatable = false)
    private Page page;
    @ManyToOne
    @JoinColumn(nullable = false, updatable = false)
    private Lemma lemma;
    @Column(nullable = false, updatable = false)
    private Integer number;

}