package com.example.backend.dto.response;

import lombok.Builder;

@Builder // Lombok peut fonctionner sur les records avec les versions récentes
public record UserResponse(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        String role
) {
}