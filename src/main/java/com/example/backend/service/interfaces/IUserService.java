package com.example.backend.service.interfaces;

import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.UserResponse;
import java.util.List;

public interface IUserService {
    List<UserResponse> findAll();
    UserResponse findById(Long id);
    UserResponse findByEmail(String email); // Celle qui causait l'erreur
    List<UserResponse> search(String query);
    UserResponse adminCreateUser(RegisterRequest request);
    UserResponse validateUser(Long id);
    UserResponse updateRole(Long id, String role);
    void delete(Long id);
    Long countAll();
}