package com.example.backend.mapper;

import com.example.backend.dto.response.ReservationResponse;
import com.example.backend.entity.RendezVous;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public ReservationResponse toResponse(RendezVous rdv) {
        if (rdv == null) return null;

        return new ReservationResponse(
                rdv.getId(),
                rdv.getBien() != null ? rdv.getBien().getNom() : "RDV Bureau",
                rdv.getCitoyen().getNom() + " " + rdv.getCitoyen().getPrenom(),
                rdv.getDateDebut(),
                rdv.getDateFin(),
                rdv.getStatut().name()
        );
    }
}