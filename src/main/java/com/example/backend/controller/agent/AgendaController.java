package com.example.backend.controller.agent;

import com.example.backend.dto.response.ReservationResponse;
import com.example.backend.entity.enums.ReservationStatus;
import com.example.backend.entity.enums.StatutRdv;
import com.example.backend.service.interfaces.IReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent/agenda")
@RequiredArgsConstructor
public class AgendaController {

    private final IReservationService reservationService;
    // Injecter ton service de rendez-vous ici (ex: IRdvService ou IRendezVousService)
    // private final IRdvService rdvService;

    // ==========================================
    // 1. GESTION DES RESERVATIONS DE BIENS
    // ==========================================

    /**
     * Récupère toutes les réservations sans filtre de statut (Idéal pour le tableau de l'agent)
     */
    @GetMapping("/reservations")
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    /**
     * Récupère les réservations filtrées par statut (EN_ATTENTE, CONFIRMEE, ANNULEE)
     */
    @GetMapping("/reservations/status/{status}")
    public ResponseEntity<List<ReservationResponse>> getReservationsByStatus(@PathVariable ReservationStatus status) {
        return ResponseEntity.ok(reservationService.getReservationsByStatus(status));
    }

    /**
     * Route unique et flexible pour modifier le statut d'une réservation (Boutons de l'agent)
     */
    @PatchMapping("/reservations/{id}/status")
    public ResponseEntity<ReservationResponse> updateReservationStatus(
            @PathVariable Long id,
            @RequestParam ReservationStatus status) {
        return ResponseEntity.ok(reservationService.updateReservationStatus(id, status));
    }

    // ==========================================
    // 2. GESTION DES RENDEZ-VOUS (A adapter selon ton IRdvService)
    // ==========================================

    /*
    @GetMapping("/rdv")
    public ResponseEntity<List<RdvResponse>> getAllRdv() {
        return ResponseEntity.ok(rdvService.getAllRdv());
    }

    @PatchMapping("/rdv/{id}/status")
    public ResponseEntity<RdvResponse> updateRdvStatus(
            @PathVariable Long id,
            @RequestParam StatutRdv status) {
        return ResponseEntity.ok(rdvService.updateRdvStatus(id, status));
    }
    */
}