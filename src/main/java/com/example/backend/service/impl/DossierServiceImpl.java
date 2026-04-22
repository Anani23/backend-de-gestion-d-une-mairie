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
import com.example.backend.repository.UserRepository;
import com.example.backend.service.interfaces.IDossierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DossierServiceImpl implements IDossierService {

    private final DossierRepository dossierRepository;
    private final UserRepository userRepository;
    private final DossierMapper dossierMapper;

    @Override
    @Transactional
    public DossierDetailsResponse createForUser(DossierCreateRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", email));

        // 1. Création du dossier de base
        DossierAdministratif dossier = DossierAdministratif.builder()
                .reference("LOME-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .typePrestation(request.typePrestation())
                .description(request.description())
                .statut(StatutDossier.EN_ATTENTE)
                .citoyen(user)
                .build();

        // 2. Gestion des pièces jointes (si présentes dans le DTO)
        if (request.piecesJointes() != null && !request.piecesJointes().isEmpty()) {
            request.piecesJointes().forEach(pjRequest -> {
                PieceJointe pj = PieceJointe.builder()
                        .nom(pjRequest.nom())
                        .typeDocument(pjRequest.typeDocument())
                        .fileUrl(pjRequest.fileUrl())
                        .build();
                dossier.addPieceJointe(pj); // Utilise la méthode utilitaire pour lier les deux
            });
        }

        return dossierMapper.toResponse(dossierRepository.save(dossier));
    }

    @Override
    @Transactional
    public DossierDetailsResponse processDossier(Long id, StatutDossier statut, String commentaire) {
        DossierAdministratif dossier = dossierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier", "id", id));

        dossier.setStatut(statut);
        dossier.setCommentaireAgent(commentaire);

        return dossierMapper.toResponse(dossierRepository.save(dossier));
    }

    @Override
    @Transactional(readOnly = true)
    public DossierDetailsResponse findByReference(String reference) {
        DossierAdministratif dossier = dossierRepository.findByReferenceIgnoreCase(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier", "reference", reference));
        return dossierMapper.toResponse(dossier);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DossierDetailsResponse> findByUserEmail(String email) {
        return dossierRepository.findByCitoyenEmail(email).stream()
                .map(dossierMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DossierDetailsResponse findByIdAndUser(Long id, String email) {
        DossierAdministratif dossier = dossierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier", "id", id));

        // Sécurité : Vérifier que le dossier appartient bien à l'utilisateur qui demande
        if (!dossier.getCitoyen().getEmail().equals(email)) {
            throw new RuntimeException("Accès non autorisé à ce dossier.");
        }

        return dossierMapper.toResponse(dossier);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DossierDetailsResponse> findPendingDossiers() {
        return dossierRepository.findByStatut(StatutDossier.EN_ATTENTE).stream()
                .map(dossierMapper::toResponse)
                .collect(Collectors.toList());
    }
}