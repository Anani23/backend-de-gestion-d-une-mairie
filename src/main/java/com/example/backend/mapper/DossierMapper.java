package com.example.backend.mapper;

import com.example.backend.dto.response.DossierDetailsResponse;
import com.example.backend.dto.response.PieceJointeResponse;
import com.example.backend.entity.DossierAdministratif;
import com.example.backend.entity.PieceJointe;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DossierMapper {

    public DossierDetailsResponse toDetailsResponse(DossierAdministratif dossier) {

        if (dossier == null) {
            return null;
        }

        // ---------------------------
        // 🔹 CITOYEN (safe access)
        // ---------------------------
        String nomCitoyen = "Inconnu";

        try {
            if (dossier.getCitoyen() != null) {

                String nom = dossier.getCitoyen().getNom();
                String prenom = dossier.getCitoyen().getPrenom();

                nomCitoyen =
                        (nom != null ? nom : "")
                                + " "
                                + (prenom != null ? prenom : "");

                nomCitoyen = nomCitoyen.trim();
            }
        } catch (Exception e) {
            nomCitoyen = "Inconnu";
        }

        // ---------------------------
        // 🔹 PIÈCES JOINTES (safe)
        // ---------------------------
        int nbPieces = 0;
        List<PieceJointeResponse> piecesJointes = List.of();

        try {
            if (dossier.getPiecesJointes() != null) {
                nbPieces = dossier.getPiecesJointes().size();
                piecesJointes = dossier.getPiecesJointes().stream()
                        .map(this::toPieceJointeResponse)
                        .toList();
            }
        } catch (Exception e) {
            nbPieces = 0;
        }

        // ---------------------------
        // 🔹 STATUT
        // ---------------------------
        String statut = "EN_ATTENTE";

        if (dossier.getStatut() != null) {
            statut = dossier.getStatut().name();
        }

        // ---------------------------
        // 🔹 BUILD RESPONSE
        // ---------------------------
        return new DossierDetailsResponse(

                dossier.getId(),
                dossier.getReference(),
                dossier.getTypePrestation(),
                statut,
                dossier.getCreatedAt(),
                nomCitoyen,
                dossier.getCommentaireAgent(),
                dossier.getDescription(),
                nbPieces,
                piecesJointes
        );
    }

    private PieceJointeResponse toPieceJointeResponse(PieceJointe piece) {
        return PieceJointeResponse.builder()
                .id(piece.getId())
                .nom(piece.getNom())
                .typeDocument(piece.getTypeDocument())
                .fileUrl("/api/dossiers/pieces-jointes/" + piece.getId())
                .build();
    }
}