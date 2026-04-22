package com.example.backend.service.interfaces;

import com.example.backend.dto.response.StatistiqueDashboardResponse;
import java.util.Map;

public interface IStatistiqueService {
    // Stats pour la page d'accueil (Public)
    Map<String, Object> getPublicStats();

    // Stats pour le profil citoyen
    StatistiqueDashboardResponse getUserStats(String email);

    // Dashboard complet pour l'Admin
    StatistiqueDashboardResponse getGlobalDashboard();
}