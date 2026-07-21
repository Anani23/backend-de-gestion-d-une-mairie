package com.example.backend.controller.citoyen;

import com.example.backend.dto.request.RdvRequest;
import com.example.backend.dto.response.RdvResponse;
import com.example.backend.entity.enums.StatutRdv;
import com.example.backend.service.interfaces.IRdvService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rdvs")
@RequiredArgsConstructor
public class RdvController {

    private static final Logger log = LoggerFactory.getLogger(RdvController.class);
    private final IRdvService rdvService;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody RdvRequest request, Principal principal) {
        try {
            log.info("=== DÉBUT create RDV ===");
            log.info("Principal: {}", principal);
            
            if (principal == null || principal.getName() == null) {
                log.warn("Utilisateur non authentifié");
                Map<String, String> error = new HashMap<>();
                error.put("error", "Utilisateur non authentifié");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
            
            log.info("Email: {}", principal.getName());
            log.info("Request motif: {}", request.getMotif());
            log.info("Request dateDebut: {}", request.getDateDebut());
            
            if (request.getMotif() == null || request.getMotif().trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Le motif est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (request.getDateDebut() == null || request.getDateDebut().trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "La date de début est obligatoire");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            RdvResponse response = rdvService.creerRendezVous(request, principal.getName());
            log.info("RDV créé avec succès: {}", response);
            log.info("=== FIN create RDV ===");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur création RDV: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/mes-rdvs")
    public ResponseEntity<List<RdvResponse>> getMesRdvs(Principal principal) {
        try {
            log.info("=== DÉBUT getMesRdvs ===");
            log.info("Principal: {}", principal);
            
            if (principal == null) {
                log.warn("Principal est null");
                return ResponseEntity.ok(new ArrayList<>());
            }
            
            String email = principal.getName();
            log.info("Email récupéré: {}", email);
            
            if (email == null || email.trim().isEmpty()) {
                log.warn("Email est null ou vide");
                return ResponseEntity.ok(new ArrayList<>());
            }
            
            List<RdvResponse> rdvs = rdvService.listerParEmail(email);
            log.info("Nombre de RDV trouvés: {}", rdvs != null ? rdvs.size() : 0);
            log.info("=== FIN getMesRdvs ===");
            
            return ResponseEntity.ok(rdvs != null ? rdvs : new ArrayList<>());
            
        } catch (Exception e) {
            log.error("Erreur getMesRdvs: {}", e.getMessage(), e);
            // Toujours retourner une liste vide en cas d'erreur
            return ResponseEntity.ok(new ArrayList<>());
        }
    }

    @GetMapping
    public ResponseEntity<List<RdvResponse>> getAll() {
        try {
            log.info("Récupération de tous les RDV");
            List<RdvResponse> rdvs = rdvService.listerTout();
            return ResponseEntity.ok(rdvs != null ? rdvs : new ArrayList<>());
        } catch (Exception e) {
            log.error("Erreur getAll: {}", e.getMessage(), e);
            return ResponseEntity.ok(new ArrayList<>());
        }
    }
    
    @PutMapping("/{id}/statut")
    public ResponseEntity<?> updateStatut(@PathVariable Long id, @RequestParam StatutRdv statut, Principal principal) {
        try {
            if (principal == null || principal.getName() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            RdvResponse response = rdvService.mettreAJourStatut(id, statut);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur mise à jour statut: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Principal principal) {
        try {
            if (principal == null || principal.getName() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            rdvService.supprimer(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Rendez-vous supprimé avec succès");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur suppression: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}