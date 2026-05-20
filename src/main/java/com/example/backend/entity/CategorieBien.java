package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class CategorieBien {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(length = 500)
    private String description;

    private String image;

    @Column(nullable = false)
    private String type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private CategorieBien parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<CategorieBien> sousCategories;

    @OneToMany(mappedBy = "categorie", cascade = CascadeType.ALL)
    private List<BienMunicipal> biens;
}