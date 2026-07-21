package com.example.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "Le prénom est obligatoire") String prenom,
        @NotBlank(message = "L'email est obligatoire") @Email String email,
        @NotBlank(message = "Le mot de passe est obligatoire") @Size(min = 8) String password,
        String telephone, // Optionnel mais présent pour le mapping
        @NotBlank(message = "Le rôle est obligatoire") String role
) {
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getTelephone() { return telephone; }
    public String getRole() { return role; }
}