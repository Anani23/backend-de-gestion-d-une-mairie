package com.example.backend.dto.response;

public record JwtResponse(
        String token,
        String type,
        UserResponse user
) {}