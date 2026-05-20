package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CategorieRequest(
        @NotBlank(message = "Le nom est obligatoire")
        String nom,
        String description,
        String image,
        @NotNull(message = "Le type est obligatoire (BIEN ou SERVICE)")
        String type,
        Long parentId
) {}
