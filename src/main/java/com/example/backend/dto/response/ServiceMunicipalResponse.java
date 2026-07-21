package com.example.backend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ServiceMunicipalResponse {

    private Long id;

    private String nom;

    private String description;

    private boolean actif;

    private String piecesPath;

    private Double prix;

    private String moyensPaiement;

    private Long categorieId;

    private String categorieNom;
}