package com.example.backend.dto.response;

import lombok.Builder;

@Builder
public record PieceJointeResponse(
        Long id,
        String nom,
        String typeDocument,
        String fileUrl
) {}