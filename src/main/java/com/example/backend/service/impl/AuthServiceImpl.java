package com.example.backend.service.impl;


import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.JwtResponse;
import com.example.backend.dto.response.UserResponse;
import com.example.backend.entity.User;
import com.example.backend.entity.enums.RoleType;
import com.example.backend.exception.BadRequestException;
import com.example.backend.mapper.UserMapper;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.JwtTokenProvider;
import com.example.backend.service.interfaces.IAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    @Override
    public UserResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email déjà utilisé");
        }

        RoleType role;
        try {
            role = RoleType.valueOf(request.role().toUpperCase());
        } catch (Exception e) {
            throw new BadRequestException("Rôle invalide");
        }

        // Les rôles SUPER_ADMIN et ADMIN ne peuvent pas être auto-enregistrés publiquement
        if (role == RoleType.ROLE_SUPER_ADMIN || role == RoleType.ROLE_ADMIN) {
            throw new BadRequestException("Vous n'avez pas la permission de créer un compte avec ce rôle. Contactez l'administrateur.");
        }

         User user = User.builder()
                .nom(request.nom())
                .prenom(request.prenom())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .telephone(request.telephone())
                .role(role)
                .enabled(true)  // Tous les rôles publics (CITOYEN, AGENT) sont activés automatiquement
                .build();

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public JwtResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        if (user.getEnabled() == null || !user.getEnabled()) {
            throw new DisabledException("Compte non activé");
        }

        String token = tokenProvider.generateToken(
                new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        null,
                        List.of(() -> user.getRole().name())
                )
        );

        return new JwtResponse(
                token,
                "Bearer",
                userMapper.toResponse(user)
        );
    }
}
