package com.example.backend.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Réponse envoyée vers Angular pour afficher un dossier
 */
public record DossierDetailsResponse(

        Long id,

        String reference,

        String typePrestation,

        String statut,

        LocalDateTime dateSoumission,

        String nomCitoyen,

        String commentaireAgent,

        String description,

        Integer nombrePiecesJointes,

        List<PieceJointeResponse> piecesJointes

) {}