package com.example.backend.controller.admin;

import com.example.backend.dto.request.BienRequest;
import com.example.backend.dto.response.BienResponse;
import com.example.backend.service.interfaces.IBienService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Gestion du Répertoire et du Patrimoine (Maisons, terrains, actifs)
 */
@RestController
@RequestMapping("/api/admin/patrimoine")
@RequiredArgsConstructor
public class AdminBienController {

    private final IBienService bienService;

    // --- LECTURE (Pour consulter) ---

    /**
     * Liste tous les biens (pour l'inventaire technique de la mairie)
     */
    @GetMapping("/biens")
    public ResponseEntity<List<BienResponse>> getAllBiens() {
        // Note : On utilise findAllAvailable ou on pourrait créer un findAll() global
        // pour l'admin. Ici, utilisons findAllAvailable pour tester.
        return ResponseEntity.ok(bienService.findAllAvailable());
    }

    /**
     * Consulter un bien spécifique par son ID
     */
    @GetMapping("/biens/{id}")
    public ResponseEntity<BienResponse> getBienById(@PathVariable Long id) {
        return ResponseEntity.ok(bienService.findById(id));
    }

    /**
     * Filtrer les biens par catégorie (ex: voir uniquement les "Espaces Marchands")
     */
    @GetMapping("/biens/categorie/{categorieId}")
    public ResponseEntity<List<BienResponse>> getBiensByCategorie(@PathVariable Long categorieId) {
        return ResponseEntity.ok(bienService.findByCategorie(categorieId));
    }

    // --- ECRITURE (Déjà présents) ---

    @PostMapping("/biens")
    public ResponseEntity<BienResponse> addBien(@Valid @RequestBody BienRequest request) {
        return ResponseEntity.ok(bienService.save(request));
    }

    @PutMapping("/biens/{id}")
    public ResponseEntity<BienResponse> updateBien(
            @PathVariable Long id,
            @Valid @RequestBody BienRequest request) {
        return ResponseEntity.ok(bienService.update(id, request));
    }

    @PatchMapping("/biens/{id}/disponibilite")
    public ResponseEntity<Void> toggleDisponibilite(@PathVariable Long id, @RequestParam boolean disponible) {
        bienService.updateAvailability(id, disponible);
        return ResponseEntity.ok().build();
    }
}