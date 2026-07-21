package com.example.backend.dto.response;

public record BienResponse(

        Long id,
        String nom,
        String description,
        String localisation,

        Long categorieId,
        String categorieLibelle,

        double prixLocation,
        boolean disponible,
        String moyensPaiement,

        String imageUrl

) {
}