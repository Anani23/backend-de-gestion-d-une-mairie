package com.example.backend.dto.request;

import lombok.Data;

@Data
public class ServiceMunicipalRequest {

    private String nom;

    private String description;

    private boolean actif;

    private Long categorieId;

    private String piecesPath;

    private double prix;

    private String moyensPaiement;
}