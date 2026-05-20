package com.example.backend.dto.response;

import java.util.List;

public record CategorieResponse(
        Long id,
        String nom,
        String description,
        String image,
        String type,
        Long parentId,
        List<CategorieResponse> sousCategories
) {}
