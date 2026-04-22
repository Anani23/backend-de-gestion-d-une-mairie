package com.example.backend.dto.response;

import lombok.Builder;
import java.time.LocalDateTime;

@Builder
public record ReservationResponse(
        Long id,
        String bienNom,
        String citoyenNom,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        String statut
) {}