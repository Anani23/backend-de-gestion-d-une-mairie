package com.example.backend.mapper;

import com.example.backend.dto.response.DossierDetailsResponse;
import com.example.backend.entity.DossierAdministratif;
import org.springframework.stereotype.Component;

@Component
public class DossierMapper {

    public DossierDetailsResponse toResponse(DossierAdministratif dossier) {
        if (dossier == null) return null;

        return new DossierDetailsResponse(
                dossier.getId(),
                dossier.getReference(),
                dossier.getTypePrestation(),
                dossier.getStatut().name(),
                dossier.getCreatedAt(), // Hérité de DateAudit
                dossier.getCitoyen().getNom() + " " + dossier.getCitoyen().getPrenom(),
                dossier.getCommentaireAgent(),
                dossier.getDescription()
        );
    }
}