package com.example.backend.dto.request;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategorieRequest {
    private Long id;
    private String nom;
    private String description;
    private String type;        // "biens" ou "services"
    private Long parentId;      // ID de la catégorie parente
    private String image;       // URL existante (si pas de nouveau fichier)
}