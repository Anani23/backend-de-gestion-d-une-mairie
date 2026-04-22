package com.example.backend.dto.response;

import lombok.Builder;

@Builder
public record ServiceMunicipalResponse(
        Long id,
        String nom,
        String description,
        String pieceAFournir
) {}