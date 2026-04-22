package com.example.backend.dto.response;

public record JwtResponse(
        String token,
        String type, // Toujours "Bearer"
        UserResponse user
) {}