package com.example.backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RdvRequest {
    private String motif;
    private String dateDebut;
    private String dateFin;
    private Long bienId;
    private Long dossierId;
}