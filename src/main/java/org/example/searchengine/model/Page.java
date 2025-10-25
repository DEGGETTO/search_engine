package org.example.searchengine.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.List;

@Data
@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"site_id", "path"})})
public class Page {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne
    @JoinColumn(nullable = false, updatable = false)
    private Site site;
    @Column(length = 1000, nullable = false, updatable = false)
    private String path;
    @Column(nullable = false)
    private int code;
    @Column(columnDefinition = "text", nullable = false)
    private String content;
    @OneToMany(mappedBy = "page")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<PageIndex> pageIndices;
}
