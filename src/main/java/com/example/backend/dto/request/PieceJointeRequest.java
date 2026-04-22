package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record PieceJointeRequest(
        @NotBlank(message = "Le nom du fichier est obligatoire")
        String nom,

        @NotBlank(message = "Le type de document est obligatoire (ex: IDENTITE, RESIDENCE)")
        String typeDocument,

        @NotBlank(message = "L'URL ou le chemin du fichier est obligatoire")
        String fileUrl
) {}