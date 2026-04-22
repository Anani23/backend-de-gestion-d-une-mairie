package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ServiceMunicipalRequest(
        @NotBlank(message = "Le nom du service est obligatoire")
        String nom,

        @NotBlank(message = "La description est obligatoire")
        String description,

        String pieceAFournir
) {
    // Getters pour la compatibilité avec l'implémentation du service
    public String getNom() { return nom; }
    public String getDescription() { return description; }
    public String getPieceAFournir() { return pieceAFournir; }
}