package com.example.backend.controller.publics;

import com.example.backend.dto.response.BienResponse;
import com.example.backend.service.interfaces.IBienService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur pour l'Espace Public - Exploration du Patrimoine
 * Accessible sans authentification.
 */
@RestController
@RequestMapping("/api/publics/biens")
@RequiredArgsConstructor
public class BienPublicController {

    private final IBienService bienService;

    // 1.2 Exploration du Patrimoine - Liste globale
    @GetMapping
    public ResponseEntity<List<BienResponse>> getAllBiensDisponibles() {
        return ResponseEntity.ok(bienService.findAllAvailable());
    }

    // Recherche par ID (Détails d'un bâtiment ou musée)
    @GetMapping("/{id}")
    public ResponseEntity<BienResponse> getBienDetails(@PathVariable Long id) {
        return ResponseEntity.ok(bienService.findById(id));
    }

    // 1.2 Recherche par catégorie (Terrains, Salles, etc.)
    @GetMapping("/categorie/{categorieId}")
    public ResponseEntity<List<BienResponse>> getBiensByCategorie(@PathVariable Long categorieId) {
        return ResponseEntity.ok(bienService.findByCategorie(categorieId));
    }
}