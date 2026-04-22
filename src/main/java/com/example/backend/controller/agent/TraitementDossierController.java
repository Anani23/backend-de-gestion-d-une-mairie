package com.example.backend.controller.agent;

import com.example.backend.dto.response.DossierDetailsResponse;
import com.example.backend.entity.enums.StatutDossier;
import com.example.backend.service.interfaces.IDossierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Console de gestion pour le traitement quotidien des dossiers
 */
@RestController
@RequestMapping("/api/agent/dossiers")
@RequiredArgsConstructor
public class TraitementDossierController {

    private final IDossierService dossierService;

    // 3.1 Alertes sur les nouveaux dossiers en attente
    @GetMapping("/flux-travail")
    public ResponseEntity<List<DossierDetailsResponse>> getDossiersAEnAttente() {
        return ResponseEntity.ok(dossierService.findPendingDossiers());
    }

    // 3.2 Examen des pièces et Validation du statut
    @PatchMapping("/{id}/statut")
    public ResponseEntity<DossierDetailsResponse> updateStatutDossier(
            @PathVariable Long id,
            @RequestParam StatutDossier nouveauStatut,
            @RequestParam(required = false) String commentaire) {
        return ResponseEntity.ok(dossierService.processDossier(id, nouveauStatut, commentaire));
    }

    // Recherche d'un dossier par numéro de référence
    @GetMapping("/recherche")
    public ResponseEntity<DossierDetailsResponse> findByReference(@RequestParam String reference) {
        return ResponseEntity.ok(dossierService.findByReference(reference));
    }
}