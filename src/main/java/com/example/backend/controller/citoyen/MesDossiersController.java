package com.example.backend.controller.citoyen;

import com.example.backend.dto.request.DossierCreateRequest;
import com.example.backend.dto.response.DossierDetailsResponse;
import com.example.backend.service.interfaces.IDossierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Gestion des démarches administratives du citoyen
 */
@RestController
@RequestMapping("/api/citoyen/dossiers")
@RequiredArgsConstructor
public class MesDossiersController {

    private final IDossierService dossierService;

    // 2.3 Soumettre un dossier (Formulaire de saisie)
    @PostMapping("/soumettre")
    public ResponseEntity<DossierDetailsResponse> soumettreDossier(
            @Valid @RequestBody DossierCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(dossierService.createForUser(request, userDetails.getUsername()));
    }

    // 2.3 Consultation de l'historique et de l'état (En attente / Validé)
    @GetMapping("/historique")
    public ResponseEntity<List<DossierDetailsResponse>> getMonHistorique(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(dossierService.findByUserEmail(userDetails.getUsername()));
    }

    // Détails d'un dossier spécifique
    @GetMapping("/{id}")
    public ResponseEntity<DossierDetailsResponse> getDossierById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(dossierService.findByIdAndUser(id, userDetails.getUsername()));
    }
}