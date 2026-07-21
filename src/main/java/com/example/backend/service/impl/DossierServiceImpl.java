package com.example.backend.service.impl;

import com.example.backend.dto.request.DossierCreateRequest;
import com.example.backend.dto.response.DossierDetailsResponse;
import com.example.backend.entity.DossierAdministratif;
import com.example.backend.entity.PieceJointe;
import com.example.backend.entity.User;
import com.example.backend.entity.enums.StatutDossier;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.mapper.DossierMapper;
import com.example.backend.repository.DossierRepository;
import com.example.backend.repository.PieceJointeRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.interfaces.IDossierService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DossierServiceImpl implements IDossierService {

    private final DossierRepository dossierRepository;
    private final UserRepository userRepository;
    private final DossierMapper dossierMapper;
    private final PieceJointeRepository pieceJointeRepository;

    // =========================
    // CREATE DOSSIER
    // =========================
    @Override
    @Transactional
    public DossierDetailsResponse creerDossier(
            DossierCreateRequest request,
            MultipartFile file,
            Long citoyenId
    ) {

        User user = userRepository.findById(citoyenId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        DossierAdministratif dossier = DossierAdministratif.builder()
                .reference("DOS-" + System.currentTimeMillis())
                .typePrestation(request.getTypePrestation())
                .description(request.getDescription())
                .statut(StatutDossier.EN_ATTENTE)
                .citoyen(user)
                .build();

        if (file != null && !file.isEmpty()) {
            try {
                PieceJointe pj = PieceJointe.builder()
                        .nom(file.getOriginalFilename())
                        .typeDocument(file.getContentType())
                        .data(file.getBytes())
                        .build();

                dossier.addPieceJointe(pj);

            } catch (IOException e) {
                throw new RuntimeException("Erreur upload fichier: " + e.getMessage());
            }
        }

        return dossierMapper.toDetailsResponse(dossierRepository.save(dossier));
    }

    // =========================
    // MES DOSSIERS
    // =========================
    @Override
    public List<DossierDetailsResponse> getMesDossiers(Long citoyenId) {

        User user = userRepository.findById(citoyenId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        return dossierRepository.findByCitoyen(user)
                .stream()
                .map(dossierMapper::toDetailsResponse)
                .toList();
    }

    // =========================
    // DETAILS DOSSIER
    // =========================
    @Override
    public DossierDetailsResponse getDossierById(Long id, Long citoyenId) {

        User user = userRepository.findById(citoyenId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        DossierAdministratif dossier = dossierRepository
                .findByIdAndCitoyen(id, user)
                .orElseThrow(() -> new RuntimeException("Dossier introuvable"));

        return dossierMapper.toDetailsResponse(dossier);
    }

    // =========================
    // DOSSIERS EN ATTENTE
    // =========================
    @Override
    public List<DossierDetailsResponse> findPendingDossiers() {

        return dossierRepository.findByStatutIn(
                        List.of(StatutDossier.EN_ATTENTE, StatutDossier.EN_COURS)
                )
                .stream()
                .map(dossierMapper::toDetailsResponse)
                .toList();
    }

    // =========================
    // TOUS LES DOSSIERS (AGENT/ADMIN)
    // =========================
    @Override
    public List<DossierDetailsResponse> findAllDossiers() {

        return dossierRepository.findAll()
                .stream()
                .map(dossierMapper::toDetailsResponse)
                .toList();
    }

    // =========================
    // TRAITEMENT AGENT
    // =========================
    @Override
    @Transactional
    public DossierDetailsResponse processDossier(
            Long id,
            StatutDossier statut,
            String commentaire
    ) {

        DossierAdministratif dossier = dossierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dossier introuvable"));

        dossier.setStatut(statut);
        dossier.setCommentaireAgent(commentaire);

        return dossierMapper.toDetailsResponse(dossierRepository.save(dossier));
    }

    // =========================
    // RECHERCHE
    // =========================
    @Override
    public DossierDetailsResponse findByReference(String reference) {

        return dossierRepository.findByReference(reference)
                .map(dossierMapper::toDetailsResponse)
                .orElseThrow(() -> new RuntimeException("Référence introuvable"));
    }

    // =========================
    // TÉLÉCHARGEMENT PIÈCE JOINTE
    // =========================
    @Override
    @Transactional(readOnly = true)
    public PieceJointe getPieceJointeForDownload(Long pieceJointeId, Long requesterId, boolean isStaff) {

        PieceJointe piece = pieceJointeRepository.findById(pieceJointeId)
                .orElseThrow(() -> new ResourceNotFoundException("PieceJointe", "id", pieceJointeId));

        if (!isStaff) {
            Long proprietaireId = piece.getDossier().getCitoyen().getId();
            if (!proprietaireId.equals(requesterId)) {
                throw new AccessDeniedException("Vous n'avez pas accès à cette pièce jointe.");
            }
        }

        return piece;
    }
}