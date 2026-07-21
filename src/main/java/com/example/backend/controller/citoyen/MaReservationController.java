package com.example.backend.controller.citoyen;

import com.example.backend.dto.request.ReservationRequest;
import com.example.backend.dto.response.ReservationResponse;
import com.example.backend.service.interfaces.IReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur gérant les réservations du point de vue du citoyen.
 * L'URL commence par /api/citoyen pour correspondre aux règles de SecurityConfig.
 */
@RestController
@RequestMapping("/api/citoyen/reservations")
@RequiredArgsConstructor
public class MaReservationController {

    private final IReservationService reservationService;

    /**
     * Crée une nouvelle réservation pour l'utilisateur connecté.
     */
    @PostMapping
    public ResponseEntity<ReservationResponse> create(
            @Valid @RequestBody ReservationRequest request,
            @AuthenticationPrincipal UserDetails user) {

        // On récupère l'email (username) via le jeton JWT authentifié
        ReservationResponse response = reservationService.createReservation(request, user.getUsername());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Récupère la liste des réservations personnelles du citoyen.
     */
    @GetMapping("/mes-reservations")
    public ResponseEntity<List<ReservationResponse>> getMine(
            @AuthenticationPrincipal UserDetails user) {

        List<ReservationResponse> myReservations = reservationService.getMyReservations(user.getUsername());
        return ResponseEntity.ok(myReservations);
    }

    /**
     * Permet à un citoyen d'annuler sa propre réservation.
     */
    @PutMapping("/{id}/annuler")
    public ResponseEntity<Void> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {

        reservationService.cancelReservation(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }

    /**
     * Récupère les détails d'une réservation spécifique (avec vérification de propriété).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getDetails(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {

        return ResponseEntity.ok(reservationService.getReservationById(id, user.getUsername()));
    }
}