package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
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

    private boolean actif;

    // Aligné sur le DTO pour éviter les erreurs de mapping
    private String pieceAFournir;

    @ManyToOne
    @JoinColumn(name = "categorie_id")
    private CategorieBien categorieBien;
}