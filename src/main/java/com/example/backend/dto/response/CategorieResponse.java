package com.example.backend.dto.response;

import java.util.List;

public record CategorieResponse(
        Long id,
        String nom,
        String description,
        String image,
        String type,        // "SERVICE" ou "BIEN"
        Long parentId,      // Utile pour savoir qui est le parent direct
        String parentNom,   // Optionnel : pour afficher le nom du parent sans refaire d'appel
        List<CategorieResponse> sousCategories // La magie de la récursivité est ici
) {}