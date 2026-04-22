package com.example.backend.controller.admin;

import com.example.backend.dto.request.ServiceMunicipalRequest;
import com.example.backend.dto.response.ServiceMunicipalResponse;
import com.example.backend.service.interfaces.IMunicipalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Gestion du Catalogue des Services Municipaux
 * Permet de gérer les prestations (Actes d'état civil, Certificats, etc.)
 */
@RestController
@RequestMapping("/api/admin/services-municipaux")
@RequiredArgsConstructor
public class AdminServiceMunicipalController {

    private final IMunicipalService municipalService;

    // --- 1. CONSULTATION ---

    /**
     * Liste tous les services municipaux enregistrés
     */
    @GetMapping
    public ResponseEntity<List<ServiceMunicipalResponse>> getAllServices() {
        return ResponseEntity.ok(municipalService.findAll());
    }

    /**
     * Consulter un service spécifique par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ServiceMunicipalResponse> getServiceById(@PathVariable Long id) {
        return ResponseEntity.ok(municipalService.findById(id));
    }

    /**
     * Rechercher un service par son nom (ex: "Mariage")
     */
    @GetMapping("/search")
    public ResponseEntity<List<ServiceMunicipalResponse>> searchServices(@RequestParam String query) {
        return ResponseEntity.ok(municipalService.searchByName(query));
    }

    // --- 2. CRÉATION ET MODIFICATION ---

    /**
     * Ajouter une nouvelle prestation au catalogue
     */
    @PostMapping
    public ResponseEntity<ServiceMunicipalResponse> createService(
            @Valid @RequestBody ServiceMunicipalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(municipalService.save(request));
    }

    /**
     * Modifier une prestation existante (Changement de prix, description, etc.)
     */
    @PutMapping("/{id}")
    public ResponseEntity<ServiceMunicipalResponse> updateService(
            @PathVariable Long id,
            @Valid @RequestBody ServiceMunicipalRequest request) {
        return ResponseEntity.ok(municipalService.update(id, request));
    }

    // --- 3. SUPPRESSION ET MAINTENANCE ---

    /**
     * Supprimer un service du catalogue
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        municipalService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Obtenir le nombre total de prestations proposées
     */
    @GetMapping("/stats/count")
    public ResponseEntity<Long> getServicesCount() {
        return ResponseEntity.ok(municipalService.countAll());
    }
}