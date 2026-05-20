package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CategorieRequest(
        @NotBlank(message = "Le nom est obligatoire")
        String nom,
        String description,
        String image,
        @NotBlank(message = "Le type est obligatoire (biens ou services)")
        String type,
        Long parentId
) {}