package com.example.backend.controller.citoyen;

import com.example.backend.dto.response.UserResponse;
import com.example.backend.dto.response.StatistiqueDashboardResponse;
import com.example.backend.service.interfaces.IUserService;
import com.example.backend.service.interfaces.IStatistiqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Gestion du profil et du tableau de bord personnel
 */
@RestController
@RequestMapping("/api/citoyen/profil")
@RequiredArgsConstructor
public class MonProfilController {

    private final IUserService userService;
    private final IStatistiqueService statistiqueService;

    // 2.2 Tableau de Bord - Infos utilisateur
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMonProfil(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(userService.findByEmail(userDetails.getUsername()));
    }

    // 2.2 Visualisation rapide des chiffres (dossiers soumis, RDV à venir)
    @GetMapping("/stats")
    public ResponseEntity<StatistiqueDashboardResponse> getMesStats(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(statistiqueService.getUserStats(userDetails.getUsername()));
    }
}