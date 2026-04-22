package com.example.backend.dto.response;

public record CategorieResponse(
        Long id,
        String nom,
        String description
) {}