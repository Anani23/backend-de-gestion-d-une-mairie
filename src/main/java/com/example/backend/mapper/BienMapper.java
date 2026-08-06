package com.example.backend.mapper;

import com.example.backend.dto.request.BienRequest;
import com.example.backend.dto.response.BienResponse;
import com.example.backend.entity.BienMunicipal;
import org.springframework.stereotype.Component;

@Component
public class BienMapper {

    public BienMunicipal toEntity(BienRequest request) {

        if (request == null) {
            return null;
        }

        return BienMunicipal.builder()
                .nom(request.nom())
                .description(request.description())
                .localisation(request.localisation())
                .prixLocation(request.prixLocation())
                .disponible(request.disponible())
                .moyensPaiement(request.moyensPaiement())
                .build();
    }

    // Meme prefixe que CategorieMapper : les images de categorie sont
    // stockees en base sous forme de simple nom de fichier.
    private static final String IMAGE_BASE_PATH = "/api/files/display/";

    private String formatImage(String rawImage) {
        if (rawImage == null || rawImage.isBlank()) return null;
        if (rawImage.startsWith("http") || rawImage.startsWith("/api/") || rawImage.startsWith("data:")) {
            return rawImage;
        }
        return IMAGE_BASE_PATH + rawImage;
    }

    public BienResponse toResponse(BienMunicipal entity) {

        if (entity == null) {
            return null;
        }

        String rawImage = entity.getImage() != null
                ? entity.getImage()
                : (entity.getCategorie() != null ? entity.getCategorie().getImage() : null);

        return new BienResponse(
                entity.getId(),
                entity.getNom(),
                entity.getDescription(),
                entity.getLocalisation(),

                entity.getCategorie() != null
                        ? entity.getCategorie().getId()
                        : null,

                entity.getCategorie() != null
                        ? entity.getCategorie().getNom()
                        : "Non spécifiée",

                entity.getPrixLocation(),
                entity.isDisponible(),
                entity.getMoyensPaiement(),

                formatImage(rawImage)
        );
    }

    public void updateEntityFromDto(BienRequest dto, BienMunicipal entity) {

        if (dto == null || entity == null) {
            return;
        }

        entity.setNom(dto.nom());
        entity.setDescription(dto.description());
        entity.setLocalisation(dto.localisation());
        entity.setPrixLocation(dto.prixLocation());
        entity.setDisponible(dto.disponible());
        entity.setMoyensPaiement(dto.moyensPaiement());
    }
}