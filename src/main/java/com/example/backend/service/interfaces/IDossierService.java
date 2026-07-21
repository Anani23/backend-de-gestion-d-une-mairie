package com.example.backend.service.interfaces;

import com.example.backend.dto.request.DossierCreateRequest;
import com.example.backend.dto.response.DossierDetailsResponse;
import com.example.backend.entity.PieceJointe;
import com.example.backend.entity.enums.StatutDossier;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IDossierService {

    DossierDetailsResponse creerDossier(
            DossierCreateRequest request,
            MultipartFile file,
            Long citoyenId
    );

    List<DossierDetailsResponse> getMesDossiers(Long citoyenId);

    DossierDetailsResponse getDossierById(Long id, Long citoyenId);

    List<DossierDetailsResponse> findPendingDossiers();

    List<DossierDetailsResponse> findAllDossiers();

    DossierDetailsResponse processDossier(
            Long id,
            StatutDossier statut,
            String commentaire
    );

    DossierDetailsResponse findByReference(String reference);

    /**
     * Récupère une pièce jointe pour téléchargement.
     * Un agent/admin peut accéder à n'importe quelle pièce ; un citoyen uniquement
     * à celles rattachées à l'un de ses propres dossiers.
     */
    PieceJointe getPieceJointeForDownload(Long pieceJointeId, Long requesterId, boolean isStaff);
}