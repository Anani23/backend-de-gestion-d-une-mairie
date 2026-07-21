package com.example.backend.mapper;

import com.example.backend.dto.response.ReservationResponse;
import com.example.backend.entity.Reservation;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public ReservationResponse toResponse(Reservation reservation) {
        if (reservation == null) {
            return null;
        }

        return ReservationResponse.builder()
                .id(reservation.getId())
                // Vérifiez si votre DTO utilise bien ces noms de champs exacts
                .bienId(reservation.getBien() != null ? reservation.getBien().getId() : null)
                .nomBien(reservation.getBien() != null ? reservation.getBien().getNom() : null)

                .citoyenId(reservation.getCitoyen() != null ? reservation.getCitoyen().getId() : null)
                .nomCitoyen(reservation.getCitoyen() != null
                        ? reservation.getCitoyen().getNom() + " " + reservation.getCitoyen().getPrenom()
                        : null)

                .dateDebut(reservation.getDateDebut())
                .dateFin(reservation.getDateFin())
                .motif(reservation.getMotif()) // Ne pas oublier le motif pour l'agent
                .statut(reservation.getStatut() != null ? reservation.getStatut().name() : "EN_ATTENTE")
                .build();
    }
}