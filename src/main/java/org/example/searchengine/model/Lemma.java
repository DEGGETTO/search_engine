package org.example.searchengine.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.List;

@Data
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"site_id", "lemma"}))
public class Lemma {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne
    @JoinColumn(nullable = false, updatable = false)
    private Site site;
    @Column(nullable = false, updatable = false)
    private String lemma;
    @Column(nullable = false)
    private Integer frequency;
    @OneToMany(mappedBy = "lemma")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<PageIndex> pageIndices;
    @Version
    private Long version;
}
