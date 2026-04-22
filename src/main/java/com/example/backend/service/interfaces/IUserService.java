package com.example.backend.service.interfaces;

import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.UserResponse;
import java.util.List;

public interface IUserService {
    UserResponse findByEmail(String email);
    UserResponse findById(Long id); // Ajouté pour le contrôleur
    List<UserResponse> findAll();
    List<UserResponse> search(String query); // Ajouté pour le contrôleur
    UserResponse adminCreateUser(RegisterRequest request);
    UserResponse updateRole(Long id, String role);
    void delete(Long id);
    long countAll(); // Ajouté pour le contrôleur
}