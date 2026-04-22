package com.example.backend.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReservationRequest(
        @NotNull(message = "Veuillez sélectionner un bien ou une infrastructure")
        Long bienId,

        @NotNull(message = "La date de début est obligatoire")
        @Future(message = "La date de début doit être dans le futur")
        LocalDateTime dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        @Future(message = "La date de fin doit être dans le futur")
        LocalDateTime dateFin
) {
        // Les records en Java génèrent automatiquement :
        // bienId(), dateDebut(), dateFin()
        // Si ton service appelle getBienId(), tu peux garder les méthodes ci-dessous
        // mais par convention Record, on utilise directement request.bienId()
}