package com.example.backend.entity;

import com.example.backend.entity.audit.DateAudit;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "biens_municipaux")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BienMunicipal extends DateAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String localisation;

    private double prixLocation;

    @Builder.Default
    private boolean disponible = true;

    // Liste des moyens de paiement acceptés, séparés par des virgules (ex: "MIXX_YAS,MOOV_MONEY,CASH")
    @Column(name = "moyens_paiement")
    private String moyensPaiement;

    // Image propre au bien (nom de fichier uniquement). Si absente, on retombe
    // sur l'image de la categorie (voir BienMapper).
    private String image;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categorie_id")
    @JsonIgnoreProperties({
            "biens",
            "services",
            "sousCategories",
            "parent"
    })
    private CategorieBien categorie;
}