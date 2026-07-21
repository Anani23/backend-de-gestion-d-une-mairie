package com.example.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RdvResponse {
    private Long id;
    private String nomCitoyen;
    private String motif;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String statut;
    private String nomBien;
    private Long dossierId;
    private String referenceDossier;
    private String typePrestation;
}