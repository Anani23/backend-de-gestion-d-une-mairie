package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "services_municipaux")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceMunicipal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Builder.Default // Ajouté pour éviter que le Builder n'écrase la valeur par défaut
    private boolean actif = true;

    @Column(name = "pieces_path")
    private String piecesPath;

    @Column(name = "prix")
    private Double prix;

    // Liste des moyens de paiement acceptés, séparés par des virgules (ex: "MIXX_YAS,MOOV_MONEY,CASH")
    @Column(name = "moyens_paiement")
    private String moyensPaiement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id")
    // CHANGEMENT ICI : Le nom doit correspondre au 'mappedBy' dans CategorieBien
    private CategorieBien categorieBien;
}