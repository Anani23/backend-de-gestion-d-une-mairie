package com.example.backend.service.impl;

import com.example.backend.dto.response.StatistiqueDashboardResponse;
import com.example.backend.repository.DossierRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.RendezVousRepository;
import com.example.backend.service.interfaces.IStatistiqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatistiqueServiceImpl implements IStatistiqueService {

    private final DossierRepository dossierRepository;
    private final UserRepository userRepository;
    private final RendezVousRepository rdvRepository;

    @Override
    @Transactional(readOnly = true)
    public StatistiqueDashboardResponse getUserStats(String email) {
        // On appelle les nouvelles méthodes créées dans les repositories
        long nbDossiers = dossierRepository.countByCitoyenEmail(email);
        long nbRdv = rdvRepository.countByCitoyenEmail(email);

        return StatistiqueDashboardResponse.builder()
                .totalDossiers(nbDossiers)
                .totalRendezVous(nbRdv)
                .messageBienvenue("Bienvenue sur votre espace Mairie de Lomé.")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPublicStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("citoyens", userRepository.count());
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public StatistiqueDashboardResponse getGlobalDashboard() {
        return StatistiqueDashboardResponse.builder()
                .totalUtilisateurs(userRepository.count())
                .totalDossiers(dossierRepository.count())
                .build();
    }
}