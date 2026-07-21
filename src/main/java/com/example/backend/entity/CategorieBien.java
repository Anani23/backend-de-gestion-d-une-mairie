package com.example.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categorie_bien")
@Getter
@Setter
@AllArgsConstructor
@Builder
public class CategorieBien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "LONGTEXT")
    private String image;

    @Column
    private String type;

    // =========================
    // PARENT
    // =========================
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "parent_id")
    @JsonIgnoreProperties({
            "parent",
            "sousCategories"
    })
    private CategorieBien parent;

    // =========================
    // SOUS CATEGORIES
    // =========================
    // CORRECTION : On retire @Builder.Default qui cause des conflits à la désérialisation Jackson
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonIgnoreProperties({
            "parent",
            "sousCategories"
    })
    private List<CategorieBien> sousCategories;

    // =========================
    // BIENS
    // =========================
    @JsonIgnore
    @OneToMany(mappedBy = "categorie")
    private List<BienMunicipal> biens;

    // =========================
    // SERVICES
    // =========================
    @JsonIgnore
    @OneToMany(mappedBy = "categorieBien")
    private List<ServiceMunicipal> services;

    // =========================
    // CONSTRUCTEUR SÉCURISÉ (Garantit l'initialisation des listes)
    // =========================
    public CategorieBien() {
        this.sousCategories = new ArrayList<>();
        this.biens = new ArrayList<>();
        this.services = new ArrayList<>();
    }
}