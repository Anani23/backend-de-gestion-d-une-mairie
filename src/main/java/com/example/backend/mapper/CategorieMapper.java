package com.example.backend.mapper;

import com.example.backend.dto.request.CategorieRequest;
import com.example.backend.dto.response.CategorieResponse;
import com.example.backend.entity.CategorieBien;
import org.springframework.stereotype.Component;
import java.util.Collections;

@Component
public class CategorieMapper {

    // Préfixe du endpoint public réel (WebConfig + SecurityConfig), qui sert
    // déjà uploads/pdf/ publiquement — /api/v1/files/ n'était relié à rien.
    private final String IMAGE_BASE_PATH = "/api/files/display/";

    public CategorieResponse toResponse(CategorieBien entity) {
        if (entity == null) return null;

        // Si l'image est une chaîne base64, on ne l'envoie pas pour éviter l'erreur 431
        // On ne construit l'URL que si c'est un nom de fichier normal
        String formattedImage = entity.getImage();
        if (formattedImage != null && !formattedImage.startsWith("http") && !formattedImage.startsWith("data:")) {
            formattedImage = IMAGE_BASE_PATH + formattedImage;
        } else if (formattedImage != null && formattedImage.startsWith("data:")) {
            // Ignorer les images base64 pour éviter l'erreur 431
            formattedImage = null;
        }

        return new CategorieResponse(
                entity.getId(),
                entity.getNom(),
                entity.getDescription(),
                formattedImage,
                entity.getType(),
                entity.getParent() != null ? entity.getParent().getId() : null,
                entity.getParent() != null ? entity.getParent().getNom() : null,
                entity.getSousCategories() != null
                        ? entity.getSousCategories().stream().map(this::toResponse).toList()
                        : Collections.emptyList()
        );
    }

    public void updateEntity(CategorieBien entity, CategorieRequest request) {
        // Trim le nom pour éviter les espaces en début/fin qui causent des doublons
        entity.setNom(request.getNom() != null ? request.getNom().trim() : null);
        entity.setDescription(request.getDescription());
        entity.setType(request.getType());
        // L'image est gérée séparément via le MultipartFile dans le Service
    }
}