package org.example.searchengine.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
public class Site {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;
    @Column(name = "status_time", nullable = false)
    private LocalDateTime statusTime;
    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;
    @Column(nullable = false, unique = true, updatable = false)
    private String url;
    @Column(nullable = false)
    private String name;
    @Version
    private Long version;
    @OneToMany(mappedBy = "site", cascade = CascadeType.REMOVE)
    private List<Page> pages;
    @OneToMany(mappedBy = "site", cascade = CascadeType.REMOVE)
    private List<Lemma> lemmas;

    public enum Status {
        INDEXING,
        INDEXED,
        FAILED
    }
}
