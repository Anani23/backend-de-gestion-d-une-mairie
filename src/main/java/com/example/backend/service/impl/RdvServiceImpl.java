package com.example.backend.service.impl;

import com.example.backend.dto.request.RdvRequest;
import com.example.backend.dto.response.RdvResponse;
import com.example.backend.entity.DossierAdministratif;
import com.example.backend.entity.RendezVous;
import com.example.backend.entity.User;
import com.example.backend.entity.enums.StatutRdv;
import com.example.backend.repository.DossierRepository;
import com.example.backend.repository.RendezVousRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.interfaces.IRdvService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;  // ← AJOUTER CET IMPORT
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RdvServiceImpl implements IRdvService {

    private static final Logger log = LoggerFactory.getLogger(RdvServiceImpl.class);
    private final RendezVousRepository rdvRepository;
    private final UserRepository userRepository;
    private final DossierRepository dossierRepository;

    @Override
    @Transactional
    public RdvResponse creerRendezVous(RdvRequest request, String email) {
        try {
            log.info("Création d'un rendez-vous pour l'email: {}", email);
            
            if (email == null || email.trim().isEmpty()) {
                throw new RuntimeException("Email non fourni");
            }
            
            User citoyen = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Citoyen non trouvé avec l'email: " + email));

            DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            LocalDateTime dateDebut = LocalDateTime.parse(request.getDateDebut(), formatter);
            LocalDateTime dateFin = request.getDateFin() != null && !request.getDateFin().isEmpty() ? 
                    LocalDateTime.parse(request.getDateFin(), formatter) : 
                    dateDebut.plusMinutes(30);

            DossierAdministratif dossier = null;
            if (request.getDossierId() != null) {
                dossier = dossierRepository.findById(request.getDossierId())
                        .orElseThrow(() -> new RuntimeException("Dossier non trouvé avec l'ID: " + request.getDossierId()));
            }

            RendezVous rdv = RendezVous.builder()
                    .motif(request.getMotif())
                    .dateDebut(dateDebut)
                    .dateFin(dateFin)
                    .citoyen(citoyen)
                    .dossier(dossier)
                    .statut(StatutRdv.EN_ATTENTE)
                    .build();

            RendezVous savedRdv = rdvRepository.save(rdv);
            log.info("Rendez-vous créé avec succès. ID: {}", savedRdv.getId());
            
            return mapToResponse(savedRdv);
            
        } catch (Exception e) {
            log.error("Erreur lors de la création du rendez-vous: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la création du rendez-vous: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<RdvResponse> listerTout() {
        try {
            log.info("Récupération de tous les rendez-vous");
            List<RendezVous> rdvs = rdvRepository.findAll();
            if (rdvs == null || rdvs.isEmpty()) {
                return new ArrayList<>();
            }
            return rdvs.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Erreur lors de la récupération de tous les RDV: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<RdvResponse> listerParEmail(String email) {
        try {
            log.info("Récupération des rendez-vous pour l'email: {}", email);
            
            if (email == null || email.trim().isEmpty()) {
                log.warn("Email null ou vide, retour d'une liste vide");
                return new ArrayList<>();
            }
            
            // Vérifier d'abord si l'utilisateur existe
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (userOpt.isEmpty()) {
                log.warn("Aucun utilisateur trouvé avec l'email: {}", email);
                return new ArrayList<>();
            }
            
            List<RendezVous> rdvs = rdvRepository.findByCitoyenEmail(email);
            
            if (rdvs == null) {
                log.info("Aucun rendez-vous trouvé pour l'email: {}", email);
                return new ArrayList<>();
            }
            
            log.info("{} rendez-vous trouvés pour l'email: {}", rdvs.size(), email);
            return rdvs.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des RDV pour l'email {}: {}", email, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional
    public RdvResponse mettreAJourStatut(Long id, StatutRdv statut) {
        try {
            log.info("Mise à jour du statut du rendez-vous ID: {} vers {}", id, statut);
            RendezVous rdv = rdvRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Rendez-vous non trouvé avec l'ID: " + id));
            rdv.setStatut(statut);
            RendezVous updated = rdvRepository.save(rdv);
            return mapToResponse(updated);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour du statut: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la mise à jour du statut: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        try {
            log.info("Suppression du rendez-vous ID: {}", id);
            if (!rdvRepository.existsById(id)) {
                throw new RuntimeException("Rendez-vous non trouvé avec l'ID: " + id);
            }
            rdvRepository.deleteById(id);
            log.info("Rendez-vous supprimé avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du rendez-vous: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la suppression du rendez-vous: " + e.getMessage());
        }
    }

    // Helper pour transformer l'Entité en DTO de réponse
    private RdvResponse mapToResponse(RendezVous rdv) {
        if (rdv == null) {
            return null;
        }
        
        String nomBien = null;
        if (rdv.getBien() != null) {
            nomBien = rdv.getBien().getNom();
        }

        Long dossierId = null;
        String referenceDossier = null;
        String typePrestation = null;
        if (rdv.getDossier() != null) {
            dossierId = rdv.getDossier().getId();
            referenceDossier = rdv.getDossier().getReference();
            typePrestation = rdv.getDossier().getTypePrestation();
        }

        String nomCitoyen = "";
        if (rdv.getCitoyen() != null) {
            String nom = rdv.getCitoyen().getNom() != null ? rdv.getCitoyen().getNom() : "";
            String prenom = rdv.getCitoyen().getPrenom() != null ? rdv.getCitoyen().getPrenom() : "";
            nomCitoyen = (nom + " " + prenom).trim();
        }

        return RdvResponse.builder()
                .id(rdv.getId())
                .nomCitoyen(nomCitoyen.isEmpty() ? "Citoyen" : nomCitoyen)
                .motif(rdv.getMotif() != null ? rdv.getMotif() : "Sans motif")
                .dateDebut(rdv.getDateDebut())
                .dateFin(rdv.getDateFin())
                .statut(rdv.getStatut() != null ? rdv.getStatut().name() : StatutRdv.EN_ATTENTE.name())
                .nomBien(nomBien)
                .dossierId(dossierId)
                .referenceDossier(referenceDossier)
                .typePrestation(typePrestation)
                .build();
    }
}