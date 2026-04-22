package com.example.backend.controller.citoyen;

import com.example.backend.dto.request.ReservationRequest;
import com.example.backend.dto.response.ReservationResponse;
import com.example.backend.service.interfaces.IReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/citoyen/reservations")
@RequiredArgsConstructor
public class MaReservationController {

    private final IReservationService reservationService;

    @PostMapping("/reserver")
    public ResponseEntity<ReservationResponse> effectuerReservation(
            @Valid @RequestBody ReservationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(reservationService.createReservation(request, userDetails.getUsername()));
    }

    @GetMapping("/mes-rdv")
    public ResponseEntity<List<ReservationResponse>> getMesReservations(@AuthenticationPrincipal UserDetails userDetails) {
        // CORRIGÉ : Nom de méthode aligné sur IReservationService
        return ResponseEntity.ok(reservationService.getMyReservations(userDetails.getUsername()));
    }
}