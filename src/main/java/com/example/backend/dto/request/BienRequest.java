package com.example.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BienRequest(

        @NotBlank(message = "Le nom est obligatoire")
        String nom,

        String description,

        String localisation,

        @Min(value = 0, message = "Le prix doit être positif")
        double prixLocation,

        boolean disponible,

        String moyensPaiement,

        @NotNull(message = "La catégorie est obligatoire")
        Long categorieId

) {
}