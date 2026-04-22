package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record DossierCreateRequest(
        @NotBlank(message = "Le type de prestation est obligatoire")
        String typePrestation,

        String description,

        // Ajoute cette liste pour corriger l'erreur de compilation
        List<PieceJointeRequest> piecesJointes
) {}