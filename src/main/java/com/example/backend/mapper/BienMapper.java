package com.example.backend.mapper;

import com.example.backend.dto.request.BienRequest;
import com.example.backend.dto.response.BienResponse;
import com.example.backend.entity.BienMunicipal;
import org.springframework.stereotype.Component;

@Component
public class BienMapper {

    /**
     * Convertit le record BienRequest en entité BienMunicipal
     */
    public BienMunicipal toEntity(BienRequest request) {
        if (request == null) return null;

        BienMunicipal bien = new BienMunicipal();
        // Rappel : Accès Record via .nom(), .description(), etc.
        bien.setNom(request.nom());
        bien.setDescription(request.description());
        bien.setLocalisation(request.localisation());
        bien.setPrixLocation(request.prixLocation());
        bien.setDisponible(request.disponible());

        return bien;
    }

    /**
     * Convertit l'entité BienMunicipal en record BienResponse (8 paramètres)
     */
    public BienResponse toResponse(BienMunicipal entity) {
        if (entity == null) return null;

        // Un record est immuable : on passe tout au constructeur
        return new BienResponse(
                entity.getId(),
                entity.getNom(),
                entity.getDescription(),
                entity.getLocalisation(),
                (entity.getCategorie() != null ? entity.getCategorie().getNom() : "Non spécifiée"),
                entity.getPrixLocation(),
                entity.isDisponible(),
                null // imageUrl (car absent de ton entité BienMunicipal actuelle)
        );
    }

    /**
     * Met à jour une entité existante sans créer de nouvel objet
     */
    public void updateEntityFromDto(BienRequest dto, BienMunicipal entity) {
        if (dto == null || entity == null) return;

        entity.setNom(dto.nom());
        entity.setDescription(dto.description());
        entity.setLocalisation(dto.localisation());
        entity.setPrixLocation(dto.prixLocation());
        entity.setDisponible(dto.disponible());
    }
}