package com.example.backend.service.interfaces;

import com.example.backend.dto.request.ReservationRequest;
import com.example.backend.dto.response.ReservationResponse;
import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    // --- Actions Citoyen ---
    ReservationResponse createReservation(ReservationRequest request, String userEmail);
    List<ReservationResponse> getMyReservations(String userEmail);

    // --- Actions Agent / Admin ---
    List<ReservationResponse> getAllReservations();
    List<ReservationResponse> findPendingReservations();
    ReservationResponse updateReservationStatus(Long id, String statut);
    List<ReservationResponse> getReservationsByDate(LocalDate date);
}