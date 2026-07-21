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

    public BienResponse toResponse(BienMunicipal entity) {

        if (entity == null) {
            return null;
        }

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

                entity.getCategorie() != null
                        ? entity.getCategorie().getImage()
                        : null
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