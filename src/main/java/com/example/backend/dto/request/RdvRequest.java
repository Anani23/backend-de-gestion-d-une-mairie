package com.example.backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RdvRequest {
    private String motif;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private Long bienId;
    private Long dossierId;
}
