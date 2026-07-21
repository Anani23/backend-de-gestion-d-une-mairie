package com.example.backend.service.interfaces;

import com.example.backend.dto.request.ReservationRequest;
import com.example.backend.dto.response.ReservationResponse;
import com.example.backend.entity.enums.ReservationStatus;
import java.util.List;

public interface IReservationService {
    // Actions Citoyen
    ReservationResponse createReservation(ReservationRequest request, String email);
    List<ReservationResponse> getMyReservations(String email);
    ReservationResponse getReservationById(Long id, String email);
    void cancelReservation(Long id, String email);

    // Actions Agent (Agenda)
    List<ReservationResponse> getAllReservations();
    List<ReservationResponse> getReservationsByStatus(ReservationStatus status);
    ReservationResponse updateReservationStatus(Long id, ReservationStatus status);
}