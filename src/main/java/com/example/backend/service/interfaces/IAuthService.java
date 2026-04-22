package com.example.backend.service.interfaces;

import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.JwtResponse;
import com.example.backend.dto.response.UserResponse;

public interface IAuthService {
    JwtResponse login(LoginRequest request);
    UserResponse register(RegisterRequest request);
}