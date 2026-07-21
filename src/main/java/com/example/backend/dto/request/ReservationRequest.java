package com.example.backend.dto.request;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequest {
        private Long bienId;
        private LocalDateTime dateDebut;
        private LocalDateTime dateFin;
        private String motif;
}