package com.example.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ProfileUpdateRequest(
        @NotBlank String nom,
        @NotBlank String prenom,
        @Email String email,
        String telephone
) {}