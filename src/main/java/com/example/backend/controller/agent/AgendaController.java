package com.example.backend.controller.agent;

import com.example.backend.dto.response.ReservationResponse;
import com.example.backend.service.interfaces.IReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/agent/agenda")
@RequiredArgsConstructor
public class AgendaController {

    private final IReservationService reservationService;

    @GetMapping("/planning")
    public ResponseEntity<List<ReservationResponse>> getPlanningDuJour(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        // CORRIGÉ : Nom de méthode aligné sur IReservationService
        return ResponseEntity.ok(reservationService.getReservationsByDate(date));
    }

    @GetMapping("/reservations/en-attente")
    public ResponseEntity<List<ReservationResponse>> getReservationsAValider() {
        return ResponseEntity.ok(reservationService.findPendingReservations());
    }

    @PatchMapping("/reservations/{id}/statut")
    public ResponseEntity<ReservationResponse> validerReservation(
            @PathVariable Long id,
            @RequestParam String statut) { // Changé en String pour correspondre à l'implémentation
        return ResponseEntity.ok(reservationService.updateReservationStatus(id, statut));
    }
}