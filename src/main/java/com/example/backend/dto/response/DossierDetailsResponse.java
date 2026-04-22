package com.example.backend.dto.response;

import java.time.LocalDateTime;

public record DossierDetailsResponse(
        Long id,
        String reference,
        String typePrestation,
        String statut,
        LocalDateTime dateSoumission,
        String nomCitoyen,
        String commentaireAgent,
        String descriptionDemande
) {}