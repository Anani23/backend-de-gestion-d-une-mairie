package com.example.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatistiqueDashboardResponse {
    private Long totalUtilisateurs;
    private Long totalDossiers;
    private Long totalRendezVous;
    private Map<String, Long> dossiersParStatut;
    private String messageBienvenue;
}