package com.example.backend.dto.response;

public record BienResponse(
        Long id,
        String nom,
        String description,
        String localisation,
        String categorieLibelle,
        double prixLocation,
        boolean disponible,
        String imageUrl
) {}