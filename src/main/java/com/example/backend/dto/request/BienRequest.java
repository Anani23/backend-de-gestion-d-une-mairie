package com.example.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BienRequest(
        @NotBlank(message = "Le nom du bien est obligatoire")
        String nom,

        @NotBlank(message = "La description technique est obligatoire")
        String description,

        @NotBlank(message = "La localisation précise est requise")
        String localisation,

        @NotNull(message = "La catégorie du bien est obligatoire")
        Long categorieId,

        @Min(value = 0, message = "Le prix de location ne peut pas être négatif")
        double prixLocation,

        boolean disponible
) {}