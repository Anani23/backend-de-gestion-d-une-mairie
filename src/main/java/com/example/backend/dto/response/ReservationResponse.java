package com.example.backend.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
        private Long id;

        // Informations du Bien
        private Long bienId;
        private String nomBien; // Assurez-vous que c'est "nomBien"

        // Informations du Citoyen
        private Long citoyenId;
        private String nomCitoyen;

        private LocalDateTime dateDebut;
        private LocalDateTime dateFin;
        private String motif;
        private String statut;
}