package com.example.backend.service.impl;

import com.example.backend.dto.response.StatistiqueDashboardResponse;
import com.example.backend.entity.User;
import com.example.backend.repository.DossierRepository;  // Changé de DossierAdministratifRepository à DossierRepository
import com.example.backend.repository.RendezVousRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.interfaces.IStatistiqueService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatistiqueServiceImpl implements IStatistiqueService {

    private static final Logger log = LoggerFactory.getLogger(StatistiqueServiceImpl.class);
    
    private final DossierRepository dossierRepository;
    private final RendezVousRepository rendezVousRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public StatistiqueDashboardResponse getUserStats(String email) {
        try {
            log.info("Récupération des stats pour l'utilisateur: {}", email);
            
            if (email == null || email.trim().isEmpty()) {
                log.warn("Email null ou vide");
                return StatistiqueDashboardResponse.builder()
                        .totalDossiers(0L)
                        .totalRendezVous(0L)
                        .messageBienvenue("Bienvenue sur votre espace Mairie de Lomé.")
                        .build();
            }
            
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l'email: " + email));

            long totalDossiers = 0;
            long totalRendezVous = 0;
            
            try {
                totalDossiers = dossierRepository.countByCitoyen(user);
            } catch (Exception e) {
                log.error("Erreur lors du comptage des dossiers: {}", e.getMessage());
            }
            
            try {
                totalRendezVous = rendezVousRepository.countByCitoyenEmail(email);
            } catch (Exception e) {
                log.error("Erreur lors du comptage des rendez-vous: {}", e.getMessage());
            }
            
            return StatistiqueDashboardResponse.builder()
                    .totalDossiers(totalDossiers)
                    .totalRendezVous(totalRendezVous)
                    .messageBienvenue("Bienvenue sur votre espace Mairie de Lomé.")
                    .build();
                    
        } catch (Exception e) {
            log.error("Erreur dans getUserStats: {}", e.getMessage(), e);
            return StatistiqueDashboardResponse.builder()
                    .totalDossiers(0L)
                    .totalRendezVous(0L)
                    .messageBienvenue("Bienvenue sur votre espace Mairie de Lomé.")
                    .build();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPublicStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("citoyens", userRepository.count());
            stats.put("dossiers", dossierRepository.count());
            stats.put("rendezVous", rendezVousRepository.count());
            stats.put("message", "Statistiques publiques");
            return stats;
        } catch (Exception e) {
            log.error("Erreur dans getPublicStats: {}", e.getMessage());
            Map<String, Object> stats = new HashMap<>();
            stats.put("citoyens", 0L);
            stats.put("erreur", e.getMessage());
            return stats;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public StatistiqueDashboardResponse getGlobalDashboard() {
        try {
            long totalUtilisateurs = 0;
            long totalDossiers = 0;
            long totalRendezVous = 0;
            
            try {
                totalUtilisateurs = userRepository.count();
            } catch (Exception e) {
                log.error("Erreur comptage utilisateurs: {}", e.getMessage());
            }
            
            try {
                totalDossiers = dossierRepository.count();
            } catch (Exception e) {
                log.error("Erreur comptage dossiers: {}", e.getMessage());
            }
            
            try {
                totalRendezVous = rendezVousRepository.count();
            } catch (Exception e) {
                log.error("Erreur comptage rendez-vous: {}", e.getMessage());
            }
            
            return StatistiqueDashboardResponse.builder()
                    .totalUtilisateurs(totalUtilisateurs)
                    .totalDossiers(totalDossiers)
                    .totalRendezVous(totalRendezVous)
                    .messageBienvenue("Tableau de bord global")
                    .build();
                    
        } catch (Exception e) {
            log.error("Erreur dans getGlobalDashboard: {}", e.getMessage(), e);
            return StatistiqueDashboardResponse.builder()
                    .totalUtilisateurs(0L)
                    .totalDossiers(0L)
                    .totalRendezVous(0L)
                    .messageBienvenue("Erreur lors du chargement des statistiques")
                    .build();
        }
    }
}